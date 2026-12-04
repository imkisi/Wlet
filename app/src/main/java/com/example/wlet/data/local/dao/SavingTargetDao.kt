package com.example.wlet.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.wlet.data.local.entities.SavingTarget
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingTargetDao {
    @Query("SELECT * FROM saving_targets")
    fun getAllSavingTargets(): Flow<List<SavingTarget>>

    @Query("SELECT * FROM saving_targets")
    suspend fun getSavingTargetsList(): List<SavingTarget>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingTarget(target: SavingTarget): Long

    @Update
    suspend fun updateSavingTarget(target: SavingTarget)

    @Delete
    suspend fun deleteSavingTarget(target: SavingTarget)

    @Query("DELETE FROM saving_targets")
    suspend fun deleteAllSavingTargets()
}
