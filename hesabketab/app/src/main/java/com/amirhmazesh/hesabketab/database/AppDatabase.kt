package com.amirhmazesh.hesabketab.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Transaction::class, Category::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hesabketab_database"
                )
                    .addCallback(DatabaseCallback(context))
                    .allowMainThreadQueries()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.categoryDao())
                    }
                }
            }

            private suspend fun populateInitialData(categoryDao: CategoryDao) {
                val expenseCategories = listOf("قبض","خرید", "خوراک", "سرویس خودرو","تعمیرخودرو", "اجاره خانه", "تفریح", "درمان")
                val incomeCategories = listOf("حقوق", "طلب","یارانه","سایر درآمد ها")

                expenseCategories.forEach { categoryDao.insert(Category(name = it, type = "expense")) }
                incomeCategories.forEach { categoryDao.insert(Category(name = it, type = "income")) }
            }
        }
    }
}
