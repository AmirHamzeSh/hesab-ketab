package com.amirhmazesh.hesabketab
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.amirhmazesh.hesabketab.database.Transaction
import java.time.LocalDate

class TransactionAdapter(private var transactions: List<Transaction>,
                         private val onItemLongClick: (Transaction) -> Unit) :
    RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.transaction_item, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.bind(transaction)
        holder.itemView.setOnLongClickListener {
            onItemLongClick(transaction)
            true
        }
    }

    override fun getItemCount() = transactions.size

    fun updateData(newTransactions: List<Transaction>) {
        this.transactions = newTransactions
        notifyDataSetChanged()
    }

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val descriptionText: TextView = itemView.findViewById(R.id.tv_item_description)
        private val categoryText: TextView = itemView.findViewById(R.id.tv_item_category)
        private val datetransaction: TextView = itemView.findViewById(R.id.tv_date)
        private val amountText: TextView = itemView.findViewById(R.id.tv_item_amount)

        fun bind(transaction: Transaction) {
            descriptionText.text = transaction.description ?: "بدون توضیحات"
            categoryText.text = transaction.category
            datetransaction.text = LocalDate.ofEpochDay(transaction.date).toString()

            if (transaction.type == "income") {
                amountText.text = "%,.0f+ تومان".format(transaction.amount)
                amountText.setTextColor(Color.parseColor("#008000")) // Green
            } else {
                amountText.text = "%,.0f- تومان".format(transaction.amount)
                amountText.setTextColor(Color.parseColor("#FF0000")) // Red
            }
        }
    }
}
