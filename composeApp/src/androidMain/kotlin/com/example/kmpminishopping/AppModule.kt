package com.example.kmpminishopping

import com.example.kmpminishopping.db.createShopDatabase
import com.example.kmpminishopping.network.ProductApi

import com.example.kmpminishopping.repository.AuthRepository
import com.example.kmpminishopping.repository.CartRepository
import com.example.kmpminishopping.repository.OrderRepository
import com.example.kmpminishopping.repository.ProductRepository
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { ProductApi(baseUrl = "https://shopneu.hmos.site") }
    single { ProductRepository(api = get()) }
    single { createShopDatabase() }
    single { AuthRepository(get()) }
    single { CartRepository(get()) }
    single { OrderRepository(get()) }
    viewModel { AuthViewModel(authRepository = get()) }
    viewModel { ShopViewModel(productRepository = get(), cartRepository = get(), orderRepository = get(), authRepository = get()) }
}



fun initAppKoin() {
    if (GlobalContext.getOrNull() != null) return
    startKoin {
        modules(appModule)
    }
}
