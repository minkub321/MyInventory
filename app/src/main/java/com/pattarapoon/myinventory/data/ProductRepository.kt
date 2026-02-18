package com.pattarapoon.myinventory.data

import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getAllProductsStream(): Flow<List<Product>>
    fun getProductStream(id: Int): Flow<Product?>
    suspend fun insertProduct(product: Product)
    suspend fun deleteProduct(product: Product)
    suspend fun updateProduct(product: Product)
}

class OfflineProductRepository(private val productDao: ProductDao) : ProductRepository {
    override fun getAllProductsStream(): Flow<List<Product>> = productDao.getAllProducts()
    override fun getProductStream(id: Int): Flow<Product?> = productDao.getProduct(id)
    override suspend fun insertProduct(product: Product) = productDao.insert(product)
    override suspend fun deleteProduct(product: Product) = productDao.delete(product)
    override suspend fun updateProduct(product: Product) = productDao.update(product)
}
