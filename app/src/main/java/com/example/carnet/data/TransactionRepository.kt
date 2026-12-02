package com.example.carnet.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val dao: TransactionDao
) {
    val latest: Flow<List<TransactionEntity>> = dao.observeLatest()
    val totalIncome: Flow<Long> = dao.observeTotalIncome()
    val totalExpense: Flow<Long> = dao.observeTotalExpense()

    suspend fun add(type: TransactionType, amount: Long, label: String) {
        dao.insert(
            TransactionEntity(
                type = type,
                amount = amount,
                label = label.trim(),
                createdAt = System.currentTimeMillis()
            )
        )
    }
}
