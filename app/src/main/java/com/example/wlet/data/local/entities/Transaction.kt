package com.example.wlet.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["date"]),
        Index(value = ["categoryId"]),
        Index(value = ["paymentMethod"])
    ]
)
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: Double,
    val date: Long,
    val description: String?,
    val categoryId: Long?,
    val transactionType: String, // "INCOME" or "EXPENSE"
    val paymentMethod: String = "Cash", // e.g. "Cash", "Credit Card", "Bank", "E-Wallet"
    val tags: String = "" // comma-separated tags
)
