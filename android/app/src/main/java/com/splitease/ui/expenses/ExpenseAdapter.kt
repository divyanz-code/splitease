package com.splitease.ui.expenses

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.splitease.R
import com.splitease.data.local.entities.ExpenseEntity
import com.splitease.databinding.ItemExpenseBinding
import java.text.NumberFormat
import java.util.Locale

class ExpenseAdapter : ListAdapter<ExpenseEntity, ExpenseAdapter.ExpenseViewHolder>(ExpenseDiffCallback()) {

    private val formatter = NumberFormat.getCurrencyInstance(Locale.US)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ExpenseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ExpenseViewHolder(
        private val binding: ItemExpenseBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(expense: ExpenseEntity) {
            binding.tvExpenseDescription.text = expense.description
            binding.tvExpenseAmount.text = formatter.format(expense.amount)
            binding.tvPaidBy.text = "Paid by ${expense.payerName ?: "Unknown"}"
            binding.tvCategory.text = expense.category.replaceFirstChar { it.uppercase() }

            // Category color indicator
            val colorRes = when (expense.category) {
                "food" -> R.color.cat_food
                "transport" -> R.color.cat_transport
                "entertainment" -> R.color.cat_entertainment
                "shopping" -> R.color.cat_shopping
                "utilities" -> R.color.cat_utilities
                "rent" -> R.color.cat_rent
                "travel" -> R.color.cat_travel
                else -> R.color.cat_general
            }
            binding.viewCategoryIndicator.setBackgroundColor(
                binding.root.context.getColor(colorRes)
            )

            // Split type badge
            binding.tvSplitType.text = when (expense.splitType) {
                "equal" -> "Equal"
                "unequal" -> "Unequal"
                "percentage" -> "%"
                else -> expense.splitType
            }
        }
    }

    class ExpenseDiffCallback : DiffUtil.ItemCallback<ExpenseEntity>() {
        override fun areItemsTheSame(oldItem: ExpenseEntity, newItem: ExpenseEntity) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: ExpenseEntity, newItem: ExpenseEntity) =
            oldItem == newItem
    }
}
