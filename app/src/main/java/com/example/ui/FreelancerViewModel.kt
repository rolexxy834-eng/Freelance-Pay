package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.FreelancerApplication
import com.example.data.api.GeminiClient
import com.example.data.api.GeminiContent
import com.example.data.api.GeminiPart
import com.example.data.model.*
import com.example.data.repository.FreelancerRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FreelancerViewModel(
    application: Application,
    private val repository: FreelancerRepository
) : AndroidViewModel(application) {

    // --- Database Flows ---
    val transactions: StateFlow<List<WalletTransaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val invoices: StateFlow<List<Invoice>> = repository.allInvoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clients: StateFlow<List<Client>> = repository.allClients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .map { it ?: UserProfile() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val tickets: StateFlow<List<SupportTicket>> = repository.allTickets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- UI/Notification States ---
    private val _notifications = MutableStateFlow<List<String>>(
        listOf(
            "Welcome to FreelancerPay! Secure your account by enabling 2FA.",
            "Stripe integration is ready to accept card payments.",
            "Payment of £4,500.00 from Stellar Tech is completed."
        )
    )
    val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

    fun addNotification(message: String) {
        _notifications.update { listOf(message) + it }
    }

    // --- Exchange Rates & Wallet Balances ---
    // Exchange rates: 1 USD in target currency
    val exchangeRates = mapOf(
        "USD" to 1.0,
        "EUR" to 0.92,
        "GBP" to 0.78,
        "CAD" to 1.36,
        "AUD" to 1.50,
        "NGN" to 1500.0,
        "INR" to 83.5,
        "JPY" to 160.0,
        "ZAR" to 18.2,
        "AED" to 3.67,
        "SGD" to 1.35,
        "CHF" to 0.90,
        "CNY" to 7.25,
        "BTC" to 0.000016, // 1 USD = 0.000016 BTC (approx $62.5k per BTC)
        "ETH" to 0.00029,  // 1 USD = 0.00029 ETH (approx $3.45k per ETH)
        "USDT" to 1.0
    )

    // Convert from currency A to currency B
    fun convertValue(amount: Double, from: String, to: String): Double {
        val rateFrom = exchangeRates[from] ?: 1.0
        val rateTo = exchangeRates[to] ?: 1.0
        val amountInUSD = amount / rateFrom
        return amountInUSD * rateTo
    }

    // Live aggregated Wallet Balances calculated dynamically from transactions
    val walletBalances: StateFlow<Map<String, Double>> = transactions
        .map { txList ->
            val balances = exchangeRates.keys.associateWith { 0.0 }.toMutableMap()
            // Add custom pre-populate seed balance if user just started
            balances["USD"] = 12500.0
            balances["EUR"] = 3400.0
            balances["GBP"] = 2800.0
            balances["BTC"] = 0.12

            txList.forEach { tx ->
                val current = balances[tx.currency] ?: 0.0
                balances[tx.currency] = current + tx.amount
            }
            balances
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Live dynamic aggregates
    val financialStats = combine(transactions, walletBalances, userProfile) { txList, wallets, profile ->
        val defaultCurrency = profile.defaultCurrency
        
        var totalBalanceInDefault = 0.0
        wallets.forEach { (curr, bal) ->
            totalBalanceInDefault += convertValue(bal, curr, defaultCurrency)
        }

        // Available vs Pending
        var pendingInDefault = 0.0
        var availableInDefault = totalBalanceInDefault

        val completedTx = txList.filter { it.status == "COMPLETED" }
        val pendingTx = txList.filter { it.status == "PENDING" }

        pendingTx.forEach { tx ->
            pendingInDefault += convertValue(tx.amount, tx.currency, defaultCurrency)
        }

        // Earnings (sum of RECEIVED or DEPOSIT in current month/all time)
        var totalEarningsInDefault = 0.0
        completedTx.forEach { tx ->
            if (tx.type == "RECEIVED" || tx.type == "DEPOSIT") {
                totalEarningsInDefault += convertValue(tx.amount, tx.currency, defaultCurrency)
            }
        }

        FinancialStats(
            totalBalance = totalBalanceInDefault,
            availableBalance = totalBalanceInDefault - pendingInDefault,
            pendingBalance = pendingInDefault,
            totalEarnings = totalEarningsInDefault,
            defaultCurrency = defaultCurrency
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FinancialStats())

    init {
        // Initial prepopulate triggers in viewModelScope
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    // --- Action Methods ---

    // Wallet Deposit
    fun depositFunds(amount: Double, currency: String, method: String) {
        viewModelScope.launch {
            val tx = WalletTransaction(
                title = "Wallet Deposit (Via $method)",
                amount = amount,
                currency = currency,
                type = "DEPOSIT",
                timestamp = System.currentTimeMillis(),
                status = "COMPLETED",
                recipientOrSender = method,
                conversionRate = 1.0,
                category = "Funding"
            )
            repository.insertTransaction(tx)
            addNotification("Deposited $amount $currency successfully via $method.")
        }
    }

    // Wallet Withdrawal
    fun withdrawFunds(amount: Double, currency: String, bankName: String) {
        viewModelScope.launch {
            val tx = WalletTransaction(
                title = "Bank Withdrawal",
                amount = -amount,
                currency = currency,
                type = "WITHDRAWAL",
                timestamp = System.currentTimeMillis(),
                status = "COMPLETED",
                recipientOrSender = bankName,
                conversionRate = 1.0,
                category = "Payout"
            )
            repository.insertTransaction(tx)
            addNotification("Withdrew $amount $currency to $bankName.")
        }
    }

    // Wallet Conversion
    fun convertFunds(amount: Double, from: String, to: String) {
        viewModelScope.launch {
            val resultAmount = convertValue(amount, from, to)
            
            // Outbound transaction
            val txOut = WalletTransaction(
                title = "Currency Exchange (Sold $from)",
                amount = -amount,
                currency = from,
                type = "CONVERSION",
                timestamp = System.currentTimeMillis(),
                status = "COMPLETED",
                recipientOrSender = "Internal Ledger",
                conversionRate = 1.0,
                category = "Exchange"
            )
            
            // Inbound transaction
            val txIn = WalletTransaction(
                title = "Currency Exchange (Bought $to)",
                amount = resultAmount,
                currency = to,
                type = "CONVERSION",
                timestamp = System.currentTimeMillis() + 100, // microsecond offset
                status = "COMPLETED",
                recipientOrSender = "Internal Ledger",
                conversionRate = convertValue(1.0, from, to),
                category = "Exchange"
            )

            repository.insertTransaction(txOut)
            repository.insertTransaction(txIn)
            addNotification("Converted $amount $from to $resultAmount $to successfully.")
        }
    }

    // Send Payment / Transfer
    fun sendPayment(recipient: String, amount: Double, currency: String, note: String) {
        viewModelScope.launch {
            val tx = WalletTransaction(
                title = "Payment Sent to $recipient",
                amount = -amount,
                currency = currency,
                type = "SENT",
                timestamp = System.currentTimeMillis(),
                status = "COMPLETED",
                recipientOrSender = recipient,
                conversionRate = 1.0,
                category = "Transfer"
            )
            repository.insertTransaction(tx)
            addNotification("Sent $amount $currency to $recipient ($note).")
        }
    }

    // Invoices System Actions
    fun createInvoice(
        clientName: String,
        clientEmail: String,
        amount: Double,
        currency: String,
        notes: String,
        taxPercent: Double,
        discountPercent: Double,
        itemsJson: String = ""
    ) {
        viewModelScope.launch {
            val count = invoices.value.size + 1
            val invoiceNo = "INV-2026-${String.format("%03d", count)}"
            val inv = Invoice(
                invoiceNumber = invoiceNo,
                clientName = clientName,
                clientEmail = clientEmail,
                amount = amount,
                currency = currency,
                createdTimestamp = System.currentTimeMillis(),
                dueDateTimestamp = System.currentTimeMillis() + 86400000L * 14, // 14 days net
                status = "PENDING",
                taxRate = taxPercent,
                discountRate = discountPercent,
                notes = notes,
                itemsJson = itemsJson
            )
            repository.insertInvoice(inv)
            addNotification("Created invoice $invoiceNo for $clientName.")
        }
    }

    fun markInvoiceAsPaid(invoiceId: Int) {
        viewModelScope.launch {
            val inv = repository.getInvoiceById(invoiceId)
            if (inv != null && inv.status != "PAID") {
                val updated = inv.copy(status = "PAID")
                repository.insertInvoice(updated)

                // Trigger automatic transaction
                val tx = WalletTransaction(
                    title = "Payment for Invoice ${inv.invoiceNumber}",
                    amount = inv.amount,
                    currency = inv.currency,
                    type = "RECEIVED",
                    timestamp = System.currentTimeMillis(),
                    status = "COMPLETED",
                    recipientOrSender = inv.clientName,
                    category = "Invoicing"
                )
                repository.insertTransaction(tx)
                addNotification("Invoice ${inv.invoiceNumber} marked as paid! Funds received in wallet.")
            }
        }
    }

    fun duplicateInvoice(invoice: Invoice) {
        viewModelScope.launch {
            val count = invoices.value.size + 1
            val invoiceNo = "INV-2026-${String.format("%03d", count)}"
            val duplicated = invoice.copy(
                id = 0,
                invoiceNumber = invoiceNo,
                createdTimestamp = System.currentTimeMillis(),
                dueDateTimestamp = System.currentTimeMillis() + 86400000L * 14,
                status = "PENDING"
            )
            repository.insertInvoice(duplicated)
            addNotification("Duplicated ${invoice.invoiceNumber} as $invoiceNo.")
        }
    }

    fun deleteInvoice(invoiceId: Int) {
        viewModelScope.launch {
            repository.deleteInvoice(invoiceId)
            addNotification("Invoice deleted.")
        }
    }

    // Clients Management Actions
    fun createClient(
        name: String,
        email: String,
        phone: String,
        company: String,
        country: String,
        currency: String,
        notes: String,
        tags: String
    ) {
        viewModelScope.launch {
            val client = Client(
                name = name,
                email = email,
                phone = phone,
                company = company,
                country = country,
                preferredCurrency = currency,
                notes = notes,
                tags = tags
            )
            repository.insertClient(client)
            addNotification("Added new client $name.")
        }
    }

    fun deleteClient(id: Int) {
        viewModelScope.launch {
            repository.deleteClient(id)
            addNotification("Client removed.")
        }
    }

    fun toggleFavoriteClient(client: Client) {
        viewModelScope.launch {
            val updated = client.copy(isFavorite = !client.isFavorite)
            repository.insertClient(updated)
        }
    }

    // Profile Settings Actions
    fun updateProfile(
        name: String,
        businessName: String,
        taxId: String,
        defaultCurrency: String,
        use2FA: Boolean,
        biometrics: Boolean
    ) {
        viewModelScope.launch {
            val profile = userProfile.value.copy(
                fullName = name,
                businessName = businessName,
                taxId = taxId,
                defaultCurrency = defaultCurrency,
                use2FA = use2FA,
                biometricsEnabled = biometrics
            )
            repository.updateUserProfile(profile)
            addNotification("Profile and preferences updated successfully.")
        }
    }

    // --- Support Chat / Tickets with Gemini API ---

    private val _activeChatMessages = MutableStateFlow<List<SupportMessage>>(emptyList())
    val activeChatMessages: StateFlow<List<SupportMessage>> = _activeChatMessages.asStateFlow()

    private val _isAITyping = MutableStateFlow(false)
    val isAITyping: StateFlow<Boolean> = _isAITyping.asStateFlow()

    var activeTicketId: Int = 0

    fun selectTicket(ticketId: Int) {
        activeTicketId = ticketId
        viewModelScope.launch {
            repository.getMessagesForTicket(ticketId).collect { msgs ->
                _activeChatMessages.value = msgs
            }
        }
    }

    fun startNewTicket(subject: String, initialDescription: String) {
        viewModelScope.launch {
            val ticketId = repository.createSupportTicket(subject, initialDescription)
            activeTicketId = ticketId

            // Insert initial message
            val userMsg = SupportMessage(
                ticketId = ticketId,
                sender = "USER",
                message = initialDescription,
                timestamp = System.currentTimeMillis()
            )
            repository.insertSupportMessage(userMsg)

            // Auto-trigger ticket collection
            selectTicket(ticketId)

            // Trigger AI assistant welcome
            _isAITyping.value = true
            val welcomeText = "Hi! I see you opened a ticket regarding \"$subject\". Let me analyze this request and help you resolve it as quickly as possible. What other details can you provide?"
            val aiMsg = SupportMessage(
                ticketId = ticketId,
                sender = "AI",
                message = welcomeText,
                timestamp = System.currentTimeMillis() + 500
            )
            repository.insertSupportMessage(aiMsg)
            _isAITyping.value = false
        }
    }

    fun sendSupportChatMessage(messageText: String) {
        if (activeTicketId == 0 || messageText.isBlank()) return

        viewModelScope.launch {
            // User message
            val userMsg = SupportMessage(
                ticketId = activeTicketId,
                sender = "USER",
                message = messageText,
                timestamp = System.currentTimeMillis()
            )
            repository.insertSupportMessage(userMsg)

            // Prepare history for Gemini
            val historyContents = _activeChatMessages.value.map { msg ->
                GeminiContent(
                    parts = listOf(
                        GeminiPart(
                            text = if (msg.sender == "USER") "User: ${msg.message}" else "Assistant: ${msg.message}"
                        )
                    )
                )
            }

            // Show typing indicator
            _isAITyping.value = true

            // Call Gemini
            val aiResponse = GeminiClient.chatWithGemini(messageText, historyContents)

            val aiMsg = SupportMessage(
                ticketId = activeTicketId,
                sender = "AI",
                message = aiResponse,
                timestamp = System.currentTimeMillis()
            )
            repository.insertSupportMessage(aiMsg)
            _isAITyping.value = false
        }
    }
}

// --- Data Classes for Financial Stats ---
data class FinancialStats(
    val totalBalance: Double = 12500.0,
    val availableBalance: Double = 10700.0,
    val pendingBalance: Double = 1800.0,
    val totalEarnings: Double = 19500.0,
    val defaultCurrency: String = "USD"
)

// --- ViewModel Factory ---
class FreelancerViewModelFactory(
    private val application: Application,
    private val repository: FreelancerRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FreelancerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FreelancerViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
