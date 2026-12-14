package com.example.haircare.navigation.fragments

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.haircare.R
import com.example.haircare.databinding.FragmentTabBinding
import com.example.haircare.navigation.viewpager.ViewPagerAdapter
import com.google.android.material.tabs.TabLayoutMediator

class TabFragment : Fragment(R.layout.fragment_tab) {

    private var _binding: FragmentTabBinding? = null
    private val binding get() = _binding!!

    private var mediator: TabLayoutMediator? = null

    private val callback =
        object : ViewPager2.OnPageChangeCallback() {

            override fun onPageSelected(position: Int) {
                _binding?.fabAdd?.isVisible = position == 0
            }
        }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentTabBinding.bind(view)

        binding.viewPager.adapter = ViewPagerAdapter(this)

        mediator = TabLayoutMediator(
            binding.tabLayout,
            binding.viewPager
        ) { tab, position ->

            tab.text = getString(
                if (position == 0) R.string.all_products
                else R.string.favorites
            )
        }

        mediator?.attach()

        binding.viewPager.registerOnPageChangeCallback(callback)

        binding.fabAdd.isVisible =
            binding.viewPager.currentItem == 0
    }

    override fun onDestroyView() {
        binding.viewPager.unregisterOnPageChangeCallback(callback)
        mediator?.detach()
        mediator = null
        binding.viewPager.adapter = null
        _binding = null
        super.onDestroyView()
    }
}