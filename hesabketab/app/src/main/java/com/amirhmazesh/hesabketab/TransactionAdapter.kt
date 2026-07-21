package com.amirhmazesh.hesabketab

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.amirhmazesh.hesabketab.database.Transaction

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
        private val dateText: TextView = itemView.findViewById(R.id.tv_date)
        private val amountText: TextView = itemView.findViewById(R.id.tv_item_amount)
        private val iconContainer: FrameLayout = itemView.findViewById(R.id.icon_container)
        private val iconText: TextView = itemView.findViewById(R.id.tv_item_icon_text)

        fun bind(transaction: Transaction) {
            descriptionText.text = if (transaction.description.isNullOrBlank()) "بدون توضیحات" else transaction.description
            categoryText.text = transaction.category
            
            dateText.text = DateHelper.epochDayToPersianString(transaction.date)

            // Icon text (first letter of category)
            iconText.text = if (transaction.category.isNotEmpty()) transaction.category.take(1) else "?"

            if (transaction.type == "income") {
                amountText.text = "%,.0f+ تومان".format(transaction.amount)
                amountText.setTextColor(ContextCompat.getColor(itemView.context, R.color.income_green))
                iconContainer.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(itemView.context, R.color.income_green))
            } else {
                amountText.text = "%,.0f- تومان".format(transaction.amount)
                amountText.setTextColor(ContextCompat.getColor(itemView.context, R.color.expense_red))
                iconContainer.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(itemView.context, R.color.expense_red))
            }
        }
    }
}
