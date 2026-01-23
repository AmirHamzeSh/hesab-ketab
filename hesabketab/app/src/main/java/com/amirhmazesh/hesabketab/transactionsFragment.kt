package com.amirhmazesh.hesabketab

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.amirhmazesh.hesabketab.database.AppDatabase
import com.amirhmazesh.hesabketab.database.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class transactionsFragment : Fragment() {
    private lateinit var appDb: AppDatabase
    private lateinit var transactionAdapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        var rootlayout =  inflater.inflate(R.layout.fragment_transactions, container, false)

        appDb = AppDatabase.getDatabase(requireContext())
        val recyclerView = rootlayout.findViewById<RecyclerView>(R.id.rv_transactions)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        transactionAdapter = TransactionAdapter(emptyList()){ transaction ->
            showDeleteConfirmationDialog(transaction)
        }
        recyclerView.adapter = transactionAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            appDb.transactionDao().getAllTransactions().collect { transactionList ->
                transactionAdapter.updateData(transactionList) }
        }

        return  rootlayout
    }
    private fun showDeleteConfirmationDialog(transaction: Transaction) {
        AlertDialog.Builder(requireContext())
            .setTitle("حذف تراکنش")
            .setMessage("آیا از حذف این تراکنش مطمئن هستید؟")
            .setPositiveButton("بله") { _, _ ->
                // در صورت تأیید، تراکنش را حذف کن
                lifecycleScope.launch(Dispatchers.IO) { // عملیات دیتابیس در ترد IO
                    appDb.transactionDao().delete(transaction)
                }
            }
            .setNegativeButton("خیر", null)
            .show()
    }
}