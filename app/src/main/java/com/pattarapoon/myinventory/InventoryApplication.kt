package com.pattarapoon.myinventory

import android.app.Application
import com.pattarapoon.myinventory.data.InventoryDatabase
import com.pattarapoon.myinventory.data.OfflineProductRepository
import com.pattarapoon.myinventory.data.ProductRepository

class InventoryApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}

interface AppContainer {
    val productRepository: ProductRepository
}

class AppDataContainer(private val context: android.content.Context) : AppContainer {
    override val productRepository: ProductRepository by lazy {
        OfflineProductRepository(InventoryDatabase.getDatabase(context).productDao())
    }
}
