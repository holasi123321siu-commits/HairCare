package com.example.haircare.navigation.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.haircare.R
import com.example.haircare.databinding.FragmentListBinding
import com.example.haircare.navigation.recycler.ProductAdapter
import com.example.haircare.navigation.viewmodels.ListViewModel
import kotlinx.coroutines.launch

class FavFragment : Fragment(R.layout.fragment_list) {

    private val viewModel: ListViewModel by activityViewModels()

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val binding = FragmentListBinding.bind(view)

        val adapter = ProductAdapter {
            viewModel.toggleFavorite(it)
        }

        binding.rvProducts.adapter = adapter

        binding.rvProducts.layoutManager =
            LinearLayoutManager(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                viewModel.filteredProducts.collect { products ->
                    adapter.submitList(
                        products.filter { it.favorite }
                    )
                }
            }
        }
    }
}