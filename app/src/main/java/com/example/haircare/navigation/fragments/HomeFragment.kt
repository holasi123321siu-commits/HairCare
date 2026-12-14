package com.example.haircare.navigation.fragments

import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.GravityCompat
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.example.haircare.R
import com.example.haircare.databinding.FragmentHomeBinding
import com.example.haircare.navigation.viewmodels.ListViewModel

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ListViewModel by activityViewModels()

    private lateinit var homeController: NavController

    private lateinit var toggle: ActionBarDrawerToggle

    private val destinationListener =
        NavController.OnDestinationChangedListener {
                _, destination, _ ->

            binding.navigationView.setCheckedItem(destination.id)

            if (destination.id != R.id.tabFragment) {

                binding.toolbar.collapseActionView()

                viewModel.filterProducts("")
            }

            requireActivity().invalidateOptionsMenu()
        }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentHomeBinding.bind(view)

        val navHost = childFragmentManager
            .findFragmentById(R.id.homeNavHost)
                as NavHostFragment

        homeController = navHost.navController

        setupToolbar()
        setupDrawer()
        setupBottomNavigation()
        setupBackButton()
        setupMenu()

        homeController.addOnDestinationChangedListener(
            destinationListener
        )
    }

    // Configuración de la barra superior.
    private fun setupToolbar() {

        val activity =
            requireActivity() as AppCompatActivity

        activity.setSupportActionBar(binding.toolbar)

        activity.supportActionBar?.title =
            getString(R.string.app_name)

        toggle = ActionBarDrawerToggle(
            activity,
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )

        binding.drawerLayout.addDrawerListener(toggle)

        toggle.syncState()
    }

    // Configuración del menú inferior.
    private fun setupBottomNavigation() {

        binding.bottomNavigation
            .setupWithNavController(homeController)
    }

    // Configuración del menú lateral.
    private fun setupDrawer() {

        val header =
            binding.navigationView.getHeaderView(0)

        val email =
            arguments?.getString("user_email").orEmpty()

        header.findViewById<TextView>(
            R.id.tvUserEmail
        ).text = email

        header.findViewById<TextView>(
            R.id.tvUserName
        ).text = email.substringBefore("@")
            .ifBlank { getString(R.string.user) }

        binding.navigationView
            .setNavigationItemSelectedListener { item ->

                if (item.itemId == R.id.logout) {

                    binding.drawerLayout.closeDrawers()

                    viewModel.filterProducts("")

                    findNavController().navigate(
                        R.id.action_home_to_login
                    )

                    true

                } else {

                    val handled =
                        NavigationUI.onNavDestinationSelected(
                            item,
                            homeController
                        )

                    binding.drawerLayout.closeDrawers()

                    handled
                }
            }
    }

    // Configuración de la búsqueda y la ordenación.
    private fun setupMenu() {

        requireActivity().addMenuProvider(
            object : MenuProvider {

                override fun onCreateMenu(
                    menu: Menu,
                    menuInflater: MenuInflater
                ) {

                    menuInflater.inflate(
                        R.menu.toolbar_menu,
                        menu
                    )

                    val searchItem =
                        menu.findItem(R.id.action_search)

                    val searchView =
                        searchItem.actionView as SearchView

                    searchView.queryHint =
                        getString(R.string.search)

                    searchView.setOnQueryTextListener(
                        object : SearchView.OnQueryTextListener {

                            override fun onQueryTextSubmit(
                                query: String?
                            ): Boolean {

                                viewModel.filterProducts(
                                    query.orEmpty()
                                )

                                searchView.clearFocus()

                                return true
                            }

                            override fun onQueryTextChange(
                                newText: String?
                            ): Boolean {

                                viewModel.filterProducts(
                                    newText.orEmpty()
                                )

                                return true
                            }
                        }
                    )

                    searchItem.setOnActionExpandListener(
                        object : MenuItem.OnActionExpandListener {

                            override fun onMenuItemActionExpand(
                                item: MenuItem
                            ): Boolean = true

                            override fun onMenuItemActionCollapse(
                                item: MenuItem
                            ): Boolean {

                                viewModel.filterProducts("")

                                return true
                            }
                        }
                    )
                }

                override fun onPrepareMenu(menu: Menu) {

                    val showOptions =
                        homeController.currentDestination?.id ==
                                R.id.tabFragment

                    menu.findItem(
                        R.id.action_search
                    )?.isVisible = showOptions

                    menu.findItem(
                        R.id.action_sort
                    )?.isVisible = showOptions
                }

                override fun onMenuItemSelected(
                    menuItem: MenuItem
                ): Boolean {

                    return when (menuItem.itemId) {

                        R.id.action_sort -> {

                            viewModel.sortProducts()

                            true
                        }

                        else -> false
                    }
                }
            },
            viewLifecycleOwner,
            Lifecycle.State.RESUMED
        )
    }

    // Cierra primero el Drawer al pulsar Atrás.
    private fun setupBackButton() {

        requireActivity().onBackPressedDispatcher
            .addCallback(
                viewLifecycleOwner,
                object : OnBackPressedCallback(true) {

                    override fun handleOnBackPressed() {

                        when {

                            binding.drawerLayout.isDrawerOpen(
                                GravityCompat.START
                            ) -> {

                                binding.drawerLayout.closeDrawer(
                                    GravityCompat.START
                                )
                            }

                            binding.toolbar.hasExpandedActionView() -> {

                                binding.toolbar.collapseActionView()
                            }

                            homeController.popBackStack() -> Unit

                            else -> {

                                isEnabled = false

                                requireActivity()
                                    .onBackPressedDispatcher
                                    .onBackPressed()

                                isEnabled = true
                            }
                        }
                    }
                }
            )
    }

    override fun onDestroyView() {

        homeController.removeOnDestinationChangedListener(
            destinationListener
        )

        binding.drawerLayout.removeDrawerListener(toggle)

        (requireActivity() as AppCompatActivity)
            .setSupportActionBar(null)

        _binding = null

        super.onDestroyView()
    }
}