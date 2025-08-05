package com.example.cashnest.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cashnest.databinding.ItemRecentTransactionBinding
import com.example.cashnest.model.Transaction
import java.text.SimpleDateFormat
import java.util.Locale

class RecentTransactionsAdapter(
    private val transactions: List<Transaction>,
    private val currency: String
) : RecyclerView.Adapter<RecentTransactionsAdapter.RecentTransactionViewHolder>() {   //Creates a new ViewHolder for each list item.

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecentTransactionViewHolder {
        val binding = ItemRecentTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RecentTransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecentTransactionViewHolder, position: Int) {  //Binds transaction data to a ViewHolder at a given position
        holder.bind(transactions[position])
    }

    override fun getItemCount(): Int = transactions.size  // tell recyle how man item exist

    inner class RecentTransactionViewHolder(private val binding: ItemRecentTransactionBinding) : //hold references to view
        RecyclerView.ViewHolder(binding.root) {

        private val dateFormatter = SimpleDateFormat("dd MMM", Locale.getDefault())

        fun bind(transaction: Transaction) {
            binding.tvTitle.text = transaction.title
            binding.tvCategory.text = transaction.category
            binding.tvDate.text = dateFormatter.format(transaction.date)

            val amountText = if (transaction.isExpense) {
                "- $currency ${transaction.amount}"
            } else {
                "+ $currency ${transaction.amount}"
            }

            // Compile-time safety - no casting needed
            binding.tvAmount.text = amountText
            binding.tvAmount.setTextColor(
                if (transaction.isExpense) {
                    binding.root.context.getColor(android.R.color.holo_red_dark)
                } else {
                    binding.root.context.getColor(android.R.color.holo_green_dark)
                }
            )
        }
    }
}