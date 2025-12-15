package com.example.gz_hackathon.ui.group_details

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.gz_hackathon.data.model.Expense
import com.example.gz_hackathon.databinding.ItemExpenseBinding
import java.text.NumberFormat
import java.util.Locale

class ExpenseAdapter(private val expenses: List<Expense>, private val member: Int = 1) :
    RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder>() {

    inner class ExpenseViewHolder(val binding: ItemExpenseBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ExpenseViewHolder(binding)
    }

    override fun getItemCount(): Int = expenses.size

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = expenses[position]
        holder.binding.tvDescription.text = expense.description
        holder.binding.tvAmount.text = "${formatAmount(expense.amount)}"
        holder.binding.tvPaidBy.text = "Paid by: ${expense.paidBy}"
        holder.binding.tvSplitType.text = "Split equally · ${formatAmount(expense.amount/member)} per person"
    }

    fun formatAmount(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        return "৳ ${formatter.format(amount)}"
    }
}
