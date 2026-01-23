package com.amirhmazesh.hesabketab

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.amirhmazesh.hesabketab.database.AppDatabase
import com.amirhmazesh.hesabketab.database.Transaction
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Date

class AddTransactionActivity : AppCompatActivity() {
    private lateinit var btn_save_transaction: Button
    private lateinit var et_amount: EditText
    private lateinit var et_description: EditText
    private lateinit var appDb: AppDatabase
    private lateinit var spinnerCategory: Spinner
    private lateinit var et_year: EditText
    private lateinit var et_mounth: EditText
    private lateinit var et_day: EditText
    private lateinit var gettype: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_transaction)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        gettype = intent.getStringExtra("type") ?:""
        appDb = AppDatabase.getDatabase(this)

        btn_save_transaction = findViewById(R.id.btn_save_transaction)
        btn_save_transaction.setOnClickListener {
            saveTransaction()
        }

        et_amount = findViewById(R.id.et_amount)
        et_description = findViewById(R.id.et_description)
        spinnerCategory = findViewById(R.id.spinner_category)

        et_year = findViewById(R.id.et_year)
        et_year.setText( LocalDate.now().year.toString())

        et_mounth = findViewById(R.id.et_mounth)
        et_mounth.setText(LocalDate.now().monthValue.toString())

        et_day = findViewById(R.id.et_day)
        et_day.setText(LocalDate.now().dayOfMonth.toString())
        setupCategorySpinner()
    }

    private fun setupCategorySpinner() {
        if(gettype=="income") {
            ArrayAdapter.createFromResource(
                this,
                R.array.income_categories,
                android.R.layout.simple_spinner_item
            ).also { adapter ->

                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

                spinnerCategory.adapter = adapter

            }
            return
        }else if(gettype=="expense") {

        ArrayAdapter.createFromResource(
            this,
            R.array.expense_categories,
            android.R.layout.simple_spinner_item
        ).also { adapter ->

            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

            spinnerCategory.adapter = adapter

        }
        }
    }

    private fun saveTransaction() {
        val category = spinnerCategory.selectedItem.toString()
        val amountStr = et_amount.text.toString()
        val description = et_description.text.toString()

        if (amountStr.isBlank()) {
            Toast.makeText(this, "لطفا مبلغ را وارد کنید", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            var amount: Double
            amount = amountStr.toDouble()

            val transaction = Transaction(
                amount = amount,
                type = gettype,
                category = category,
                date = LocalDate.of(et_year.getText().toString().toInt(),
                    et_mounth.getText().toString().toInt(),
                    et_day.getText().toString().toInt()).toEpochDay(),
                description = description
            )

            lifecycleScope.launch {
                appDb.transactionDao().insert(transaction)
            }

            Toast.makeText(this, "تراکنش با موفقیت ذخیره شد.", Toast.LENGTH_SHORT).show()
            finish()
        }catch (e: Exception){
            Toast.makeText(this, "مشکلی وجود دارد.", Toast.LENGTH_SHORT).show()
        }
    }
}