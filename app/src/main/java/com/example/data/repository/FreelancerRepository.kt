package com.example.data.repository

import com.example.data.dao.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

class FreelancerRepository(
    private val transactionDao: TransactionDao,
    private val invoiceDao: InvoiceDao,
    private val clientDao: ClientDao,
    private val userProfileDao: UserProfileDao,
    private val supportDao: SupportDao
) {
    val allTransactions: Flow<List<WalletTransaction>> = transactionDao.getAllTransactions()
    val allInvoices: Flow<List<Invoice>> = invoiceDao.getAllInvoices()
    val allClients: Flow<List<Client>> = clientDao.getAllClients()
    val userProfile: Flow<UserProfile?> = userProfileDao.getUserProfile()
    val allTickets: Flow<List<SupportTicket>> = supportDao.getAllTickets()

    suspend fun getInvoiceById(id: Int) = invoiceDao.getInvoiceById(id)
    suspend fun getClientById(id: Int) = clientDao.getClientById(id)
    suspend fun getUserProfileSync() = userProfileDao.getUserProfileSync()

    suspend fun insertTransaction(transaction: WalletTransaction) =
        transactionDao.insertTransaction(transaction)

    suspend fun deleteTransaction(id: Int) =
        transactionDao.deleteTransactionById(id)

    suspend fun insertInvoice(invoice: Invoice) =
        invoiceDao.insertInvoice(invoice)

    suspend fun deleteInvoice(id: Int) =
        invoiceDao.deleteInvoiceById(id)

    suspend fun insertClient(client: Client) =
        clientDao.insertClient(client)

    suspend fun deleteClient(id: Int) =
        clientDao.deleteClientById(id)

    suspend fun updateUserProfile(profile: UserProfile) =
        userProfileDao.insertUserProfile(profile)

    suspend fun createSupportTicket(subject: String, description: String): Int {
        val ticket = SupportTicket(
            subject = subject,
            description = description,
            status = "OPEN",
            timestamp = System.currentTimeMillis()
        )
        return supportDao.insertTicket(ticket).toInt()
    }

    fun getMessagesForTicket(ticketId: Int): Flow<List<SupportMessage>> =
        supportDao.getMessagesForTicket(ticketId)

    suspend fun insertSupportMessage(message: SupportMessage) =
        supportDao.insertMessage(message)

    suspend fun prepopulateIfEmpty() {
        // Check user profile
        val profile = userProfileDao.getUserProfileSync()
        if (profile == null) {
            userProfileDao.insertUserProfile(
                UserProfile(
                    fullName = "Francis Ogbor",
                    email = "francisogbor86@gmail.com",
                    businessName = "Aura Web Systems",
                    taxId = "TX-99481-C",
                    defaultCurrency = "USD",
                    use2FA = true,
                    biometricsEnabled = false,
                    isLoggedIn = true,
                    themeMode = "SYSTEM"
                )
            )
        }

        // Check clients
        val clients = clientDao.getAllClients().first()
        if (clients.isEmpty()) {
            val list = listOf(
                Client(
                    name = "Acme Global Corp",
                    email = "billing@acmeglobal.com",
                    phone = "+1 (555) 019-2834",
                    company = "Acme Global",
                    country = "United States",
                    preferredCurrency = "USD",
                    notes = "Enterprise-level software design and strategy. Prefers Net-30 payment terms.",
                    isFavorite = true,
                    tags = "Enterprise,Design,Monthly"
                ),
                Client(
                    name = "Stellar Tech Ventures",
                    email = "finance@stellarventures.io",
                    phone = "+44 20 7946 0958",
                    company = "Stellar Tech",
                    country = "United Kingdom",
                    preferredCurrency = "GBP",
                    notes = "Weekly consultancy on Android app development and UI components.",
                    isFavorite = true,
                    tags = "Consultancy,Android,Weekly"
                ),
                Client(
                    name = "Yuki Interactive LLC",
                    email = "accounts@yuki-interactive.jp",
                    phone = "+81 3 5555 0143",
                    company = "Yuki Interactive",
                    country = "Japan",
                    preferredCurrency = "JPY",
                    notes = "Localized graphics assets and game illustration contracts.",
                    isFavorite = false,
                    tags = "Graphics,Game,Contracts"
                ),
                Client(
                    name = "Lagos Innovation Hub",
                    email = "hub@lagosinnovates.ng",
                    phone = "+234 1 234 5678",
                    company = "Lagos Hub",
                    country = "Nigeria",
                    preferredCurrency = "NGN",
                    notes = "Incubator mentorship program and workshops on Kotlin development.",
                    isFavorite = false,
                    tags = "Mentorship,Workshop"
                ),
                Client(
                    name = "Berlin Design Studio GmbH",
                    email = "hallo@berlindesign.de",
                    phone = "+49 30 1234567",
                    company = "Berlin Design Studio",
                    country = "Germany",
                    preferredCurrency = "EUR",
                    notes = "UI/UX consultation and Jetpack Compose migration contract.",
                    isFavorite = true,
                    tags = "UI/UX,Migration,Contract"
                )
            )
            list.forEach { clientDao.insertClient(it) }
        }

        // Check transactions
        val transactions = transactionDao.getAllTransactions().first()
        if (transactions.isEmpty()) {
            val list = listOf(
                WalletTransaction(
                    title = "Inbound Transfer (Stellar Tech)",
                    amount = 4500.0,
                    currency = "GBP",
                    type = "RECEIVED",
                    timestamp = System.currentTimeMillis() - 86400000L * 2, // 2 days ago
                    status = "COMPLETED",
                    recipientOrSender = "Stellar Tech Ventures",
                    conversionRate = 1.28,
                    category = "Invoicing"
                ),
                WalletTransaction(
                    title = "Inbound Invoice #1024 (Acme Corp)",
                    amount = 5800.0,
                    currency = "USD",
                    type = "RECEIVED",
                    timestamp = System.currentTimeMillis() - 86400000L * 4, // 4 days ago
                    status = "COMPLETED",
                    recipientOrSender = "Acme Global Corp",
                    conversionRate = 1.0,
                    category = "Software Dev"
                ),
                WalletTransaction(
                    title = "Bank Withdrawal (To Chase Bank)",
                    amount = -2500.0,
                    currency = "USD",
                    type = "WITHDRAWAL",
                    timestamp = System.currentTimeMillis() - 86400000L * 5,
                    status = "COMPLETED",
                    recipientOrSender = "Chase Bank ****9845",
                    conversionRate = 1.0,
                    category = "Payout"
                ),
                WalletTransaction(
                    title = "Invoice #1025 (Yuki Interactive)",
                    amount = 400000.0,
                    currency = "JPY",
                    type = "RECEIVED",
                    timestamp = System.currentTimeMillis() - 86400000L * 7,
                    status = "COMPLETED",
                    recipientOrSender = "Yuki Interactive LLC",
                    conversionRate = 0.0065,
                    category = "Illustration"
                ),
                WalletTransaction(
                    title = "Colleague Payout (Contract Help)",
                    amount = -450.0,
                    currency = "EUR",
                    type = "SENT",
                    timestamp = System.currentTimeMillis() - 86400000L * 10,
                    status = "COMPLETED",
                    recipientOrSender = "Elena Petrova",
                    conversionRate = 1.08,
                    category = "Operations"
                ),
                WalletTransaction(
                    title = "Inbound Transfer (Lagos Hub)",
                    amount = 350000.0,
                    currency = "NGN",
                    type = "RECEIVED",
                    timestamp = System.currentTimeMillis() - 86400000L * 12,
                    status = "COMPLETED",
                    recipientOrSender = "Lagos Innovation Hub",
                    conversionRate = 0.00067,
                    category = "Mentorship"
                ),
                WalletTransaction(
                    title = "Pending Invoice (Berlin Design)",
                    amount = 1800.0,
                    currency = "EUR",
                    type = "RECEIVED",
                    timestamp = System.currentTimeMillis() - 3600000L * 5, // 5 hours ago
                    status = "PENDING",
                    recipientOrSender = "Berlin Design Studio GmbH",
                    conversionRate = 1.08,
                    category = "Consultation"
                ),
                WalletTransaction(
                    title = "Wallet Deposit (Via Stripe)",
                    amount = 1000.0,
                    currency = "USD",
                    type = "DEPOSIT",
                    timestamp = System.currentTimeMillis() - 86400000L * 1, // 1 day ago
                    status = "COMPLETED",
                    recipientOrSender = "Stripe Gateway",
                    conversionRate = 1.0,
                    category = "Self-Funding"
                )
            )
            list.forEach { transactionDao.insertTransaction(it) }
        }

        // Check invoices
        val invoices = invoiceDao.getAllInvoices().first()
        if (invoices.isEmpty()) {
            val list = listOf(
                Invoice(
                    invoiceNumber = "INV-2026-001",
                    clientName = "Acme Global Corp",
                    clientEmail = "billing@acmeglobal.com",
                    amount = 5800.0,
                    currency = "USD",
                    createdTimestamp = System.currentTimeMillis() - 86400000L * 12,
                    dueDateTimestamp = System.currentTimeMillis() - 86400000L * 2,
                    status = "PAID",
                    taxRate = 5.0,
                    discountRate = 2.0,
                    notes = "Thank you for partnering with us for our Q2 design needs.",
                    itemsJson = """[{"desc":"Web App UI Redesign","qty":1,"rate":4500.0},{"desc":"Kotlin Code Audit","qty":1,"rate":1500.0}]"""
                ),
                Invoice(
                    invoiceNumber = "INV-2026-002",
                    clientName = "Stellar Tech Ventures",
                    clientEmail = "finance@stellarventures.io",
                    amount = 4500.0,
                    currency = "GBP",
                    createdTimestamp = System.currentTimeMillis() - 86400000L * 6,
                    dueDateTimestamp = System.currentTimeMillis() + 86400000L * 8,
                    status = "PAID",
                    taxRate = 0.0,
                    discountRate = 0.0,
                    notes = "Monthly Jetpack Compose Migration Consultancy.",
                    itemsJson = """[{"desc":"Compose Migration Consult (hours)","qty":30,"rate":150.0}]"""
                ),
                Invoice(
                    invoiceNumber = "INV-2026-003",
                    clientName = "Berlin Design Studio GmbH",
                    clientEmail = "hallo@berlindesign.de",
                    amount = 1800.0,
                    currency = "EUR",
                    createdTimestamp = System.currentTimeMillis() - 86400000L * 1,
                    dueDateTimestamp = System.currentTimeMillis() + 86400000L * 13,
                    status = "PENDING",
                    taxRate = 19.0,
                    discountRate = 5.0,
                    notes = "UI/UX layout review and Figma design hand-off.",
                    itemsJson = """[{"desc":"UI Consultation","qty":1,"rate":1800.0}]"""
                ),
                Invoice(
                    invoiceNumber = "INV-2026-004",
                    clientName = "Yuki Interactive LLC",
                    clientEmail = "accounts@yuki-interactive.jp",
                    amount = 400000.0,
                    currency = "JPY",
                    createdTimestamp = System.currentTimeMillis() - 86400000L * 20,
                    dueDateTimestamp = System.currentTimeMillis() - 86400000L * 5,
                    status = "PAID",
                    taxRate = 0.0,
                    discountRate = 0.0,
                    notes = "Illustration background visual design contracts.",
                    itemsJson = """[{"desc":"Visual asset background illustrations","qty":4,"rate":100000.0}]"""
                )
            )
            list.forEach { invoiceDao.insertInvoice(it) }
        }
    }
}
