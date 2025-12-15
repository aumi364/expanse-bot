package com.example.gz_hackathon.ui.add_expense

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.example.gz_hackathon.data.model.Expense
import com.example.gz_hackathon.data.repository.ExpenseRepository
import com.example.gz_hackathon.databinding.FragmentAddExpenseBinding
import kotlinx.coroutines.flow.collectLatest

class AddExpenseFragment : Fragment() {

    private var _binding: FragmentAddExpenseBinding? = null
    private val binding get() = _binding!!

    private val args: AddExpenseFragmentArgs by navArgs()

    private val viewModel: AddExpenseViewModel by viewModels {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return AddExpenseViewModel(ExpenseRepository()) as T
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSubmitExpense.setOnClickListener {
            saveExpense()
        }

        // Observe loading
        lifecycleScope.launchWhenStarted {
            viewModel.isLoading.collectLatest { loading ->
                binding.btnSubmitExpense.isEnabled = !loading
                binding.btnSubmitExpense.text = if (loading) "Saving..." else "Add Expense"
            }
        }

        // Observe success
        lifecycleScope.launchWhenStarted {
            viewModel.expenseAdded.collectLatest { added ->
                if (added) {
                    Toast.makeText(requireContext(), "Expense added", Toast.LENGTH_SHORT).show()
                    requireActivity().onBackPressed()
                    viewModel.resetAdded()
                }
            }
        }

        // Observe error
        lifecycleScope.launchWhenStarted {
            viewModel.errorMessage.collectLatest { error ->
                error?.let {
                    Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                    viewModel.clearError()
                }
            }
        }
    }

    private fun saveExpense() {
        val description = binding.etDescription.text.toString().trim()
        val amountText = binding.etAmount.text.toString().trim()
        val paidBy = binding.etPaidBy.text.toString().trim()
        val splitType = binding.etSplitType.text.toString().trim()

        if (description.isEmpty() || amountText.isEmpty() || paidBy.isEmpty() || splitType.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountText.toDoubleOrNull()
        if (amount == null) {
            Toast.makeText(requireContext(), "Enter valid amount", Toast.LENGTH_SHORT).show()
            return
        }

        val expense = Expense(
            groupId = args.group.id,
            description = description,
            amount = amount,
            paidBy = paidBy,
            splitType = splitType
        )

        viewModel.addExpense(expense)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}