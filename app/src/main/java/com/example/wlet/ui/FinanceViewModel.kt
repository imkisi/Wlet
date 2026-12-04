package com.example.wlet.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.wlet.data.BackupRestoreManager
import com.example.wlet.data.SettingsManager
import com.example.wlet.data.local.entities.Category
import com.example.wlet.data.local.entities.SavingTarget
import com.example.wlet.data.local.entities.Transaction
import com.example.wlet.data.repository.FinanceRepository
import com.example.wlet.ui.widget.updateWletWidget
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Shared ViewModel for all screens.
 * Manages transactions, categories, saving targets, and application settings.
 */
class FinanceViewModel(
    application: Application,
    private val repository: FinanceRepository,
    private val settingsManager: SettingsManager
) : AndroidViewModel(application) {

    private val backupRestoreManager = BackupRestoreManager(settingsManager)

    val allTransactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCategories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSavingTargets: StateFlow<List<SavingTarget>> = repository.allSavingTargets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currency = MutableStateFlow(settingsManager.currency)
    val currency: StateFlow<String> = _currency

    private val _language = MutableStateFlow(settingsManager.language)
    val language: StateFlow<String> = _language

    /**
     * Helper to trigger Widget update
     */
    private fun triggerWidgetUpdate() {
        viewModelScope.launch {
            updateWletWidget(getApplication())
        }
    }

    /**
     * Inserts a new transaction into the database.
     */
    fun insert(transaction: Transaction) = viewModelScope.launch {
        repository.addTransaction(transaction)
        triggerWidgetUpdate()
    }

    /**
     * Updates an existing transaction.
     */
    fun update(transaction: Transaction) = viewModelScope.launch {
        repository.updateTransaction(transaction)
        triggerWidgetUpdate()
    }

    /**
     * Deletes a specific transaction.
     */
    fun delete(transaction: Transaction) = viewModelScope.launch {
        repository.deleteTransaction(transaction)
        triggerWidgetUpdate()
    }

    /**
     * Updates the application currency and clears transaction history.
     */
    fun updateCurrency(newCurrency: String) = viewModelScope.launch {
        repository.deleteAllTransactions()
        settingsManager.currency = newCurrency
        _currency.value = newCurrency
        triggerWidgetUpdate()
    }

    /**
     * Updates the application language.
     */
    fun updateLanguage(newLanguage: String) {
        settingsManager.language = newLanguage
        _language.value = newLanguage
    }

    /**
     * Deletes all transactions.
     */
    fun deleteAllTransactions() = viewModelScope.launch {
        repository.deleteAllTransactions()
        triggerWidgetUpdate()
    }

    /**
     * Adds a new category.
     */
    fun insertCategory(category: Category) = viewModelScope.launch {
        repository.addCategory(category)
    }

    /**
     * Deletes a category.
     */
    fun deleteCategory(category: Category) = viewModelScope.launch {
        repository.deleteCategory(category)
    }

    /**
     * Returns an existing category ID or creates a new one if not found.
     */
    suspend fun getOrCreateCategory(name: String, type: String): Long {
        val existing = repository.getCategoryByNameAndType(name, type)
        return existing?.id ?: repository.addCategory(Category(name = name, type = type))
    }

    // Saving Targets operations
    fun insertSavingTarget(target: SavingTarget) = viewModelScope.launch {
        repository.addSavingTarget(target)
    }

    fun updateSavingTarget(target: SavingTarget) = viewModelScope.launch {
        repository.updateSavingTarget(target)
    }

    fun deleteSavingTarget(target: SavingTarget) = viewModelScope.launch {
        repository.deleteSavingTarget(target)
    }

    fun addFundsToSavingTarget(target: SavingTarget, amountToAdd: Double) = viewModelScope.launch {
        val updated = target.copy(currentAmount = target.currentAmount + amountToAdd)
        repository.updateSavingTarget(updated)
    }

    // Backup & Restore
    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val txs = repository.getTransactionsList()
        val cats = repository.getCategoriesList()
        val targets = repository.getSavingTargetsList()
        backupRestoreManager.exportData(txs, cats, targets)
    }

    fun restoreBackupJson(jsonString: String, onComplete: (Boolean, String?) -> Unit) = viewModelScope.launch {
        try {
            val data = withContext(Dispatchers.IO) {
                backupRestoreManager.parseBackup(jsonString)
            }
            settingsManager.currency = data.currency
            settingsManager.language = data.language
            _currency.value = data.currency
            _language.value = data.language

            repository.restoreDatabaseData(data.categories, data.transactions, data.savingTargets)
            triggerWidgetUpdate()
            onComplete(true, null)
        } catch (e: Exception) {
            onComplete(false, e.localizedMessage ?: "Unknown error")
        }
    }
}

class FinanceViewModelFactory(
    private val application: Application,
    private val repository: FinanceRepository,
    private val settingsManager: SettingsManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FinanceViewModel(application, repository, settingsManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
