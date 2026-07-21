package com.amirhmazesh.hesabketab.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.Date

data class CategoryExpense(
    val category: String,
    val totalAmount: Double
)


@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: Transaction)

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'income' AND date BETWEEN :startDate AND :endDate")
    fun getIncomeForPeriod(startDate: Long, endDate: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'expense' AND date BETWEEN :startDate AND :endDate")
    fun getExpenseForPeriod(startDate: Long, endDate: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'income'")
    fun getTotalIncome(): Flow<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'expense'")
    fun getTotalExpense(): Flow<Double?>

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("""
            SELECT category, SUM(amount) as totalAmount
            FROM transactions
            WHERE type = 'expense' AND date BETWEEN :startDate AND :endDate
            GROUP BY category
        """)
    fun getExpensesByCategory(startDate: Long, endDate: Long): Flow<List<CategoryExpense>>

    @Query("""
    SELECT category, SUM(amount) as totalAmount
    FROM transactions
    WHERE type = 'income' AND date BETWEEN :startDate AND :endDate
    GROUP BY category
""")
    fun getIncomesByCategory(startDate: Long, endDate: Long): Flow<List<CategoryExpense>>
}