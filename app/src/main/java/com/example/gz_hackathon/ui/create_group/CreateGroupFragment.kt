package com.example.gz_hackathon.ui.create_group

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.gz_hackathon.databinding.FragmentCreateGroupBinding

class CreateGroupFragment : Fragment() {
    private var _binding: FragmentCreateGroupBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CreateGroupViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateGroupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnCreateGroup.setOnClickListener {
            binding.progressBar.visibility = View.VISIBLE  // Show loading
            viewModel.createGroup(
                binding.etGroupName.text.toString(),
                binding.etGroupType.text.toString(),
                binding.etTotalMembers.text.toString()
            )
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.isSuccess.observe(viewLifecycleOwner) { success ->
            /*binding.progressBar.visibility = View.GONE  // Hide loading
            Toast.makeText(requireContext(), "Group created", Toast.LENGTH_SHORT).show()*/
            binding.progressBar.visibility = View.GONE
            if (success) {
                Toast.makeText(requireContext(), "Group created", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack() // Navigate back
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            binding.progressBar.visibility = View.GONE  // Hide loading
            Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}