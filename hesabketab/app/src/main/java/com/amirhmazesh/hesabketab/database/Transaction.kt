package com.amirhmazesh.hesabketab.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.util.Date

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double,
    val type: String, // "income" یا "expense"
    val category: String,
    val date: Long,
    val description: String? = null
)