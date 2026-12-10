package com.example.palamigopos.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.palamigopos.data.model.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert
    suspend fun insert(expense: ExpenseEntity)

    @Query("SELECT * FROM expenses ORDER BY createdAt DESC")
    fun getAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT IFNULL(SUM(amount), 0) FROM expenses")
    fun getTotal(): Flow<Double>

    @Query("SELECT IFNULL(SUM(amount), 0) FROM expenses WHERE createdAt BETWEEN :start AND :end")
    fun getTotalBetween(start: Long, end: Long): Flow<Double>

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun delete(id: Int)
}
