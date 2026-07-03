package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.database.AppDatabase
import com.example.data.repository.FreelancerRepository

class FreelancerApplication : Application() {
    
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "freelancer_pay_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    val repository: FreelancerRepository by lazy {
        FreelancerRepository(
            transactionDao = database.transactionDao(),
            invoiceDao = database.invoiceDao(),
            clientDao = database.clientDao(),
            userProfileDao = database.userProfileDao(),
            supportDao = database.supportDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
    }
}
