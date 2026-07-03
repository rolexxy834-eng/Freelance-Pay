package com.example.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.data.model.*
import com.example.data.dao.*

@Database(
    entities = [
        WalletTransaction::class,
        Invoice::class,
        Client::class,
        UserProfile::class,
        SupportTicket::class,
        SupportMessage::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun clientDao(): ClientDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun supportDao(): SupportDao
}
