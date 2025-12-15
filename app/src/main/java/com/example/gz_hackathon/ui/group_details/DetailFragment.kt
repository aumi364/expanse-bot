package com.example.gz_hackathon.ui.group_details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gz_hackathon.data.repository.ExpenseRepository
import com.example.gz_hackathon.databinding.FragmentDetailsBinding
import kotlinx.coroutines.flow.collectLatest

class DetailFragment : Fragment() {
    private var _binding: FragmentDetailsBinding? = null
    private val binding get() = _binding!!

    private val args: DetailFragmentArgs by navArgs()

    private val viewModel: DetailViewModel by viewModels {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return DetailViewModel(ExpenseRepository()) as T
            }
        }
    }

    private lateinit var adapter: ExpenseAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set group title
        binding.tvGroupTitle.text = args.group.groupName

        // Navigate to AddExpenseFragment when button clicked
        binding.btnAddExpense.setOnClickListener {
            val action = DetailFragmentDirections
                .actionDetailFragmentToAddExpenseFragment(args.group)
            findNavController().navigate(action)
        }

        binding.btnAddExpenseWithImage.setOnClickListener {
            val action = DetailFragmentDirections
                .actionDetailFragmentToUploadImageFragment(args.group)
            findNavController().navigate(action)
        }

        // Setup RecyclerView
        binding.rvExpenses.layoutManager = LinearLayoutManager(requireContext())
        adapter = ExpenseAdapter(emptyList())
        binding.rvExpenses.adapter = adapter

        // Observe ViewModel
        lifecycleScope.launchWhenStarted {
            viewModel.expenses.collectLatest { expenses ->
                // Set adapter
                adapter = ExpenseAdapter(expenses, args.group.totalMembers)
                binding.rvExpenses.adapter = adapter

                // Calculate total amount
                val totalAmount = expenses.sumOf { it.amount }

                // Total members from args
                val totalMembers = args.group.totalMembers

                // Avoid divide by zero
                val splitAmount = if (totalMembers > 0) {
                    totalAmount / totalMembers
                } else {
                    0.0
                }

                // Bind UI
                bindSummary(
                    totalAmount = totalAmount,
                    totalMembers = totalMembers,
                    splitAmount = splitAmount
                )
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.errorMessage.collectLatest { error ->
                error?.let {
                    Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                    viewModel.clearError()
                }
            }
        }

        // Load expenses for this group
        viewModel.loadExpenses(args.group.id)
    }

    private fun bindSummary(
        totalAmount: Double,
        totalMembers: Int,
        splitAmount: Double
    ) {
        binding.tvTotalPrice.text =
            "Total Cost - %.2f".format(totalAmount)

        binding.tvTotalMember.text =
            "$totalMembers Members"

        binding.tvSplitAmount.text =
            "Cost per person %.2f".format(splitAmount)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}