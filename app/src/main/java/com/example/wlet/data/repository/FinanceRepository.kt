package com.example.wlet.data.repository

import com.example.wlet.data.local.dao.TransactionDao
import com.example.wlet.data.local.dao.SavingTargetDao
import com.example.wlet.data.local.entities.Category
import com.example.wlet.data.local.entities.SavingTarget
import com.example.wlet.data.local.entities.Transaction
import kotlinx.coroutines.flow.Flow

class FinanceRepository(
    private val dao: TransactionDao,
    private val savingTargetDao: SavingTargetDao
) {
    val allTransactions = dao.getAllTransactions()
    val allCategories = dao.getAllCategories()
    val allSavingTargets = savingTargetDao.getAllSavingTargets()

    suspend fun addTransaction(transaction: Transaction) {
        dao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: Transaction) {
        dao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        dao.deleteTransaction(transaction)
    }

    suspend fun deleteAllTransactions() {
        dao.deleteAllTransactions()
    }

    suspend fun addCategory(category: Category): Long {
        return dao.insertCategory(category)
    }

    suspend fun deleteCategory(category: Category) {
        dao.deleteCategory(category)
    }

    suspend fun getCategoryByNameAndType(name: String, type: String): Category? {
        return dao.getCategoryByNameAndType(name, type)
    }

    // Saving Targets
    suspend fun addSavingTarget(target: SavingTarget) {
        savingTargetDao.insertSavingTarget(target)
    }

    suspend fun updateSavingTarget(target: SavingTarget) {
        savingTargetDao.updateSavingTarget(target)
    }

    suspend fun deleteSavingTarget(target: SavingTarget) {
        savingTargetDao.deleteSavingTarget(target)
    }

    suspend fun getSavingTargetsList(): List<SavingTarget> {
        return savingTargetDao.getSavingTargetsList()
    }

    suspend fun getTransactionsList(): List<Transaction> {
        return dao.getTransactionsList()
    }

    suspend fun getCategoriesList(): List<Category> {
        return dao.getCategoriesList()
    }

    suspend fun restoreDatabaseData(
        categories: List<Category>,
        transactions: List<Transaction>,
        savingTargets: List<SavingTarget>
    ) {
        dao.deleteAllTransactions()
        savingTargetDao.deleteAllSavingTargets()

        for (cat in categories) {
            dao.insertCategory(cat)
        }
        for (tx in transactions) {
            dao.insertTransaction(tx)
        }
        for (st in savingTargets) {
            savingTargetDao.insertSavingTarget(st)
        }
    }
}
