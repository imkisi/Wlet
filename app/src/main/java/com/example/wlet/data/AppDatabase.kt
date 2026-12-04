package com.example.wlet.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.wlet.data.local.dao.TransactionDao
import com.example.wlet.data.local.dao.SavingTargetDao
import com.example.wlet.data.local.entities.Transaction
import com.example.wlet.data.local.entities.Category
import com.example.wlet.data.local.entities.SavingTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Database(entities = [Transaction::class, Category::class, SavingTarget::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun savingTargetDao(): SavingTargetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "wlet_database"
                )
                    .addCallback(DatabaseCallback(scope))
                    .fallbackToDestructiveMigration() // Fix for schema updates during development
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val scope: CoroutineScope) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch {
                    val dao = database.transactionDao()
                    // Initial Data
                    dao.insertCategory(Category(name = "Makanan & Minuman", type = "EXPENSE"))
                    dao.insertCategory(Category(name = "Belanja", type = "EXPENSE"))
                    dao.insertCategory(Category(name = "Hiburan", type = "EXPENSE"))
                    dao.insertCategory(Category(name = "Simpanan", type = "INCOME"))
                }
            }
        }
    }
}
