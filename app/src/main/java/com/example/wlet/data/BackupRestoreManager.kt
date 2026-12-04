package com.example.wlet.data

import com.example.wlet.data.local.entities.Category
import com.example.wlet.data.local.entities.SavingTarget
import com.example.wlet.data.local.entities.Transaction
import org.json.JSONArray
import org.json.JSONObject

class BackupRestoreManager(
    private val settingsManager: SettingsManager
) {
    fun exportData(
        transactions: List<Transaction>,
        categories: List<Category>,
        savingTargets: List<SavingTarget>
    ): String {
        val root = JSONObject()

        // Settings
        val settingsObj = JSONObject().apply {
            put("currency", settingsManager.currency)
            put("language", settingsManager.language)
        }
        root.put("settings", settingsObj)

        // Categories
        val categoriesArray = JSONArray()
        for (cat in categories) {
            val obj = JSONObject().apply {
                put("id", cat.id)
                put("name", cat.name)
                put("type", cat.type)
            }
            categoriesArray.put(obj)
        }
        root.put("categories", categoriesArray)

        // Transactions
        val txArray = JSONArray()
        for (tx in transactions) {
            val obj = JSONObject().apply {
                put("id", tx.id)
                put("name", tx.name)
                put("amount", tx.amount)
                put("date", tx.date)
                put("description", tx.description ?: "")
                put("categoryId", tx.categoryId ?: JSONObject.NULL)
                put("transactionType", tx.transactionType)
                put("paymentMethod", tx.paymentMethod)
                put("tags", tx.tags)
            }
            txArray.put(obj)
        }
        root.put("transactions", txArray)

        // Saving Targets
        val targetsArray = JSONArray()
        for (target in savingTargets) {
            val obj = JSONObject().apply {
                put("id", target.id)
                put("title", target.title)
                put("targetAmount", target.targetAmount)
                put("currentAmount", target.currentAmount)
                put("deadlineDate", target.deadlineDate)
                put("icon", target.icon)
            }
            targetsArray.put(obj)
        }
        root.put("savingTargets", targetsArray)

        return root.toString(2)
    }

    data class RestoreData(
        val currency: String,
        val language: String,
        val categories: List<Category>,
        val transactions: List<Transaction>,
        val savingTargets: List<SavingTarget>
    )

    fun parseBackup(jsonString: String): RestoreData {
        val root = JSONObject(jsonString)

        val settingsObj = root.optJSONObject("settings")
        val currency = settingsObj?.optString("currency", "IDR") ?: "IDR"
        val language = settingsObj?.optString("language", "en") ?: "en"

        val categories = mutableListOf<Category>()
        val catArray = root.optJSONArray("categories")
        if (catArray != null) {
            for (i in 0 until catArray.length()) {
                val obj = catArray.getJSONObject(i)
                categories.add(
                    Category(
                        id = obj.optLong("id", 0),
                        name = obj.getString("name"),
                        type = obj.getString("type")
                    )
                )
            }
        }

        val transactions = mutableListOf<Transaction>()
        val txArray = root.optJSONArray("transactions")
        if (txArray != null) {
            for (i in 0 until txArray.length()) {
                val obj = txArray.getJSONObject(i)
                val categoryId = if (obj.isNull("categoryId")) null else obj.getLong("categoryId")
                transactions.add(
                    Transaction(
                        id = obj.optLong("id", 0),
                        name = obj.getString("name"),
                        amount = obj.getDouble("amount"),
                        date = obj.getLong("date"),
                        description = obj.optString("description", "").ifEmpty { null },
                        categoryId = categoryId,
                        transactionType = obj.getString("transactionType"),
                        paymentMethod = obj.optString("paymentMethod", "Cash"),
                        tags = obj.optString("tags", "")
                    )
                )
            }
        }

        val savingTargets = mutableListOf<SavingTarget>()
        val targetsArray = root.optJSONArray("savingTargets")
        if (targetsArray != null) {
            for (i in 0 until targetsArray.length()) {
                val obj = targetsArray.getJSONObject(i)
                savingTargets.add(
                    SavingTarget(
                        id = obj.optLong("id", 0),
                        title = obj.getString("title"),
                        targetAmount = obj.getDouble("targetAmount"),
                        currentAmount = obj.optDouble("currentAmount", 0.0),
                        deadlineDate = obj.optLong("deadlineDate", 0L),
                        icon = obj.optString("icon", "savings")
                    )
                )
            }
        }

        return RestoreData(currency, language, categories, transactions, savingTargets)
    }
}
