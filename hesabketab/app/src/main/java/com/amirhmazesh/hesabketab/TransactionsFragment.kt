package com.amirhmazesh.hesabketab

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.amirhmazesh.hesabketab.database.AppDatabase
import com.amirhmazesh.hesabketab.database.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class TransactionsFragment : Fragment() {
    private lateinit var appDb: AppDatabase
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var tvTotalIncome: TextView
    private lateinit var tvTotalExpense: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootLayout = inflater.inflate(R.layout.fragment_transactions, container, false)

        appDb = AppDatabase.getDatabase(requireContext())
        
        tvTotalIncome = rootLayout.findViewById(R.id.tv_total_income)
        tvTotalExpense = rootLayout.findViewById(R.id.tv_total_expense)
        
        val recyclerView = rootLayout.findViewById<RecyclerView>(R.id.rv_transactions)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        transactionAdapter = TransactionAdapter(emptyList()) { transaction ->
            showDeleteConfirmationDialog(transaction)
        }
        recyclerView.adapter = transactionAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            appDb.transactionDao().getAllTransactions().collect { transactionList ->
                transactionAdapter.updateData(transactionList)
                updateSummary(transactionList)
            }
        }

        return rootLayout
    }

    private fun updateSummary(transactions: List<Transaction>) {
        val totalIncome = transactions.filter { it.type == "income" }.sumOf { it.amount }
        val totalExpense = transactions.filter { it.type == "expense" }.sumOf { it.amount }

        tvTotalIncome.text = "%,.0f تومان".format(totalIncome)
        tvTotalExpense.text = "%,.0f تومان".format(totalExpense)
    }

    private fun showDeleteConfirmationDialog(transaction: Transaction) {
        AlertDialog.Builder(requireContext())
            .setTitle("حذف تراکنش")
            .setMessage("آیا از حذف این تراکنش مطمئن هستید؟")
            .setPositiveButton("بله") { _, _ ->
                lifecycleScope.launch(Dispatchers.IO) {
                    appDb.transactionDao().delete(transaction)
                }
            }
            .setNegativeButton("خیر", null)
            .show()
    }
}
