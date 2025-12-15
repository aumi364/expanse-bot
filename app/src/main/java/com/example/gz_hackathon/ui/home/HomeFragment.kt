package com.example.gz_hackathon.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gz_hackathon.R
import com.example.gz_hackathon.data.model.Group
import com.example.gz_hackathon.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private var adapter: GroupAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnGoToDetail.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_createGroup)
        }

        binding.rvGroups.layoutManager = LinearLayoutManager(requireContext())
        viewModel.groupList.observe(viewLifecycleOwner) { groups ->
            adapter = GroupAdapter(groups) { group ->
                navigateToDetail(group)
            }
            binding.rvGroups.adapter = adapter
        }
    }

    private fun navigateToDetail(group: Group) {
        val action = HomeFragmentDirections
            .actionHomeFragmentToDetailFragment(group)
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}