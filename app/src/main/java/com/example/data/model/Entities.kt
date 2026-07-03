package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class WalletTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val amount: Double,
    val currency: String,
    val type: String, // "DEPOSIT", "WITHDRAWAL", "SENT", "RECEIVED", "CONVERSION"
    val timestamp: Long,
    val status: String, // "COMPLETED", "PENDING", "FAILED"
    val recipientOrSender: String = "",
    val conversionRate: Double = 1.0,
    val category: String = "General"
)

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String,
    val clientName: String,
    val clientEmail: String,
    val amount: Double,
    val currency: String,
    val createdTimestamp: Long,
    val dueDateTimestamp: Long,
    val status: String, // "PAID", "PENDING", "DRAFT", "OVERDUE"
    val taxRate: Double = 0.0,
    val discountRate: Double = 0.0,
    val notes: String = "",
    val itemsJson: String = "" // Simple JSON string of invoice items
)

@Entity(tableName = "clients")
data class Client(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String = "",
    val company: String = "",
    val country: String = "United States",
    val preferredCurrency: String = "USD",
    val notes: String = "",
    val isFavorite: Boolean = false,
    val tags: String = "" // Comma-separated tags
)

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single profile record
    val fullName: String = "John Doe",
    val email: String = "john.doe@freelancer.com",
    val businessName: String = "Apex Creative Studio",
    val taxId: String = "XX-XXXXXXX",
    val defaultCurrency: String = "USD",
    val use2FA: Boolean = false,
    val biometricsEnabled: Boolean = false,
    val isLoggedIn: Boolean = true,
    val themeMode: String = "SYSTEM" // "LIGHT", "DARK", "SYSTEM"
)

@Entity(tableName = "support_tickets")
data class SupportTicket(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val description: String,
    val status: String, // "OPEN", "RESOLVED"
    val timestamp: Long
)

@Entity(tableName = "support_messages")
data class SupportMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ticketId: Int,
    val sender: String, // "USER", "AI"
    val message: String,
    val timestamp: Long
)
