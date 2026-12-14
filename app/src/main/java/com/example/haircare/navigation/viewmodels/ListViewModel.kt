package com.example.haircare.navigation.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.haircare.R
import com.example.haircare.navigation.recycler.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ListViewModel(application: Application) :
    AndroidViewModel(application) {

    private val context = application

    private var products = listOf(
        Product(1, R.string.product_1, R.string.description_1),
        Product(2, R.string.product_2, R.string.description_2),
        Product(3, R.string.product_3, R.string.description_3),
        Product(4, R.string.product_4, R.string.description_4),
        Product(5, R.string.product_5, R.string.description_5),
        Product(6, R.string.product_6, R.string.description_6)
    )

    private var query = ""
    private var ascending = true

    private val _filteredProducts =
        MutableStateFlow<List<Product>>(emptyList())

    val filteredProducts = _filteredProducts.asStateFlow()

    init {
        updateProducts()
    }

    fun filterProducts(text: String) {
        query = text
        updateProducts()
    }

    fun sortProducts() {
        ascending = !ascending
        updateProducts()
    }

    fun toggleFavorite(product: Product) {
        products = products.map {
            if (it.id == product.id) {
                it.copy(favorite = !it.favorite)
            } else {
                it
            }
        }
        updateProducts()
    }

    private fun updateProducts() {

        val filtered = products.filter {
            context.getString(it.name)
                .contains(query, ignoreCase = true)
        }

        _filteredProducts.value = if (ascending) {
            filtered.sortedBy {
                context.getString(it.name).lowercase()
            }
        } else {
            filtered.sortedByDescending {
                context.getString(it.name).lowercase()
            }
        }
    }
}