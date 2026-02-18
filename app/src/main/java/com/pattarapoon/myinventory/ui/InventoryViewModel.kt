package com.pattarapoon.myinventory.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pattarapoon.myinventory.InventoryApplication
import com.pattarapoon.myinventory.data.Product
import com.pattarapoon.myinventory.data.ProductRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InventoryViewModel(private val productRepository: ProductRepository) : ViewModel() {

    val homeUiState: StateFlow<HomeUiState> =
        productRepository.getAllProductsStream().map { HomeUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = HomeUiState()
            )

    var productUiState by mutableStateOf(ProductUiState())
        private set

    fun updateUiState(productDetails: ProductDetails) {
        productUiState = ProductUiState(productDetails = productDetails, isEntryValid = validateInput(productDetails))
    }

    private fun validateInput(uiState: ProductDetails = productUiState.productDetails): Boolean {
        return with(uiState) {
            name.isNotBlank() && price.isNotBlank() && quantity.isNotBlank()
        }
    }

    suspend fun saveProduct() {
        if (validateInput()) {
            productRepository.insertProduct(productUiState.productDetails.toProduct())
        }
    }

    suspend fun updateProduct() {
        if (validateInput()) {
            productRepository.updateProduct(productUiState.productDetails.toProduct())
        }
    }

    suspend fun deleteProduct(product: Product) {
        productRepository.deleteProduct(product)
    }

    fun setProduct(product: Product) {
        productUiState = ProductUiState(productDetails = product.toProductDetails(), isEntryValid = true)
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as InventoryApplication)
                InventoryViewModel(application.container.productRepository)
            }
        }
    }
}

data class HomeUiState(val itemList: List<Product> = listOf())

data class ProductUiState(
    val productDetails: ProductDetails = ProductDetails(),
    val isEntryValid: Boolean = false
)

data class ProductDetails(
    val id: Int = 0,
    val name: String = "",
    val price: String = "",
    val quantity: String = ""
)

fun ProductDetails.toProduct(): Product = Product(
    id = id,
    name = name,
    price = price.toDoubleOrNull() ?: 0.0,
    quantity = quantity.toIntOrNull() ?: 0
)

fun Product.toProductDetails(): ProductDetails = ProductDetails(
    id = id,
    name = name,
    price = price.toString(),
    quantity = quantity.toString()
)
