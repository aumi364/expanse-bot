package com.example.gz_hackathon.ui.add_expense

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gz_hackathon.data.model.Expense
import com.example.gz_hackathon.data.model.ExtractedItem
import com.example.gz_hackathon.data.repository.ImageRepository
import com.example.gz_hackathon.databinding.FragmentUploadImageBinding
import kotlinx.coroutines.flow.collectLatest

class UploadImageFragment: Fragment() {
    private var _binding: FragmentUploadImageBinding? = null
    private val binding get() = _binding!!

    private var selectedImageUri: Uri? = null

    private val args: UploadImageFragmentArgs by navArgs()
    private val viewModel: ImageUploadViewModel by viewModels {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return ImageUploadViewModel(ImageRepository()) as T
            }
        }
    }

    private lateinit var adapter: ExtractedItemsAdapter

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.ivPreview.setImageURI(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUploadImageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val group = args.group

        binding.btnPickImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnUploadImage.setOnClickListener {
            selectedImageUri?.let {
//                viewModel.uploadImage(it, requireContext())
                viewModel.uploadAndScanImage(it, requireContext())
            }
        }

        // Setup RecyclerView
        adapter = ExtractedItemsAdapter(emptyList())
        binding.rvItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvItems.adapter = adapter

        // Observe scanResponse
        lifecycleScope.launchWhenStarted {
            viewModel.scanResponse.collectLatest { scanResp ->
                scanResp?.data?.extractedData?.data?.items?.let { items ->
                    val extractedItems = items.map {
                        ExtractedItem(
                            name = it.name,
                            price = it.price,
                            count = it.count
                        )
                    }
                    adapter.updateItems(extractedItems)
                }
                viewModel.total = scanResp?.data?.extractedData?.data?.total ?: 0.0
            }
        }

        lifecycleScope.launchWhenStarted {
            viewModel.errorMessage.collectLatest { err ->
                err?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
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

        binding.btnAddToExpenses.setOnClickListener {
            saveExpense()
        }

        // todo uncomment for check upload image test
//        lifecycleScope.launchWhenStarted {
//            viewModel.uploadResponse.collectLatest { response ->
//                response?.let {
//                    if (it.success) {
//                        Toast.makeText(requireContext(), "Uploaded: ${it.data?.imagePath}", Toast.LENGTH_SHORT).show()
//                    } else {
//                        Toast.makeText(requireContext(), "Upload failed", Toast.LENGTH_SHORT).show()
//                    }
//                }
//            }
//        }
//
//        lifecycleScope.launchWhenStarted {
//            viewModel.errorMessage.collectLatest { error ->
//                error?.let {
//                    Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
//                    viewModel.clearError()
//                }
//            }
//        }
    }

    private fun saveExpense() {
        val description = binding.etDescription.text.toString().trim()
        val amountText = viewModel.total
        val paidBy = binding.etPaidBy.text.toString().trim()
        val splitType = binding.etSplitType.text.toString().trim()

        if (description.isEmpty() || paidBy.isEmpty() || splitType.isEmpty()) { // || amountText.isEmpty()
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountText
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