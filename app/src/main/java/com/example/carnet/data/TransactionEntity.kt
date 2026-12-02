package com.example.carnet.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType { INCOME, EXPENSE }

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    val amount: Long,          // Ariary, sans décimales
    val label: String,
    val createdAt: Long        // millisecondes depuis 1970
)
