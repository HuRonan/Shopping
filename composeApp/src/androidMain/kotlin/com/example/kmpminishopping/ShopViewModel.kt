package com.example.kmpminishopping

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.kmpminishopping.model.CartItem
import com.example.kmpminishopping.model.Product
import com.example.kmpminishopping.model.ShopOrder
import com.example.kmpminishopping.model.User
import com.example.kmpminishopping.repository.AuthRepository
import com.example.kmpminishopping.repository.CartRepository
import com.example.kmpminishopping.repository.OrderRepository
import com.example.kmpminishopping.repository.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

sealed interface ProductListIntent {
    data object Load : ProductListIntent
    data object Retry : ProductListIntent
    data class AddToCart(val product: Product) : ProductListIntent
    data class Search(val query: String) : ProductListIntent
    data class FilterByCategory(val category: String) : ProductListIntent
}

sealed interface ProductListState {
    data object Loading : ProductListState
    data class Success(val products: List<Product>) : ProductListState
    data class Error(val message: String) : ProductListState
    data object Empty : ProductListState
}

data class ShopUiState(
    val currentTab: Tab = Tab.Home,
    val inDetail: Boolean = false,
    val selectedProductId: String? = null,
    val query: String = "",
    val selectedCategory: String = "全部",
    val products: List<Product> = emptyList(),
    val productListState: ProductListState = ProductListState.Loading,
    val cartItems: List<CartItem> = emptyList(),
    val totalCount: Int = 0,
    val totalPrice: Double = 0.0,
    val orders: List<ShopOrder> = emptyList(),
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMoreProducts: Boolean = true
)

class ShopViewModel(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    var uiState by mutableStateOf(ShopUiState())
        private set

    var currentUser by mutableStateOf<User?>(null)

    val filteredProducts: List<Product>
        get() {
            val normalized = uiState.query.trim()
            var filtered = uiState.products

            // 按分类筛选
            if (uiState.selectedCategory != "全部") {
                filtered = filtered.filter { it.category == uiState.selectedCategory }
            }

            // 按搜索词筛选
            if (normalized.isNotBlank()) {
                filtered = filtered.filter {
                    it.title.contains(normalized, ignoreCase = true) ||
                            it.description.contains(normalized, ignoreCase = true)
                }
            }

            return filtered
        }

    val categories: List<String>
        get() {
            val cats = uiState.products.map { it.category }.distinct().sorted()
            return listOf("全部") + cats
        }

    val selectedProduct: Product?
        get() = uiState.products.firstOrNull { it.id == uiState.selectedProductId }

    init {
        dispatch(ProductListIntent.Load)
        syncCart()
        syncOrders()
        loadCurrentUser()
    }

    fun dispatch(intent: ProductListIntent) {
        when (intent) {
            ProductListIntent.Load,
            ProductListIntent.Retry -> refreshProducts()

            is ProductListIntent.Search -> {
                uiState = uiState.copy(query = intent.query)
            }

            is ProductListIntent.FilterByCategory -> {
                uiState = uiState.copy(selectedCategory = intent.category)
            }

            is ProductListIntent.AddToCart -> {
                val userId = currentUser?.userId ?: return
                cartRepository.add(userId, intent.product)
                syncCart()
            }
        }
    }

    fun refreshProducts() {
        scope.launch {
            productRepository.resetPagination()
            uiState = uiState.copy(productListState = ProductListState.Loading, isRefreshing = true)

            runCatching { productRepository.getProducts() }
                .onSuccess { list ->
                    uiState = uiState.copy(
                        products = list,
                        productListState = if (list.isEmpty()) {
                            ProductListState.Empty
                        } else {
                            ProductListState.Success(list)
                        },
                        isRefreshing = false,
                        hasMoreProducts = productRepository.hasMoreProducts()
                    )
                    syncCart()
                }
                .onFailure {
                    uiState = uiState.copy(
                        productListState = ProductListState.Error(it.message ?: "加载失败"),
                        isRefreshing = false
                    )
                }
        }
    }

    fun onQueryChange(value: String) {
        dispatch(ProductListIntent.Search(value))
    }

    fun selectTab(tab: Tab) {
        uiState = uiState.copy(currentTab = tab)
    }

    fun openDetail(product: Product) {
        uiState = uiState.copy(inDetail = true, selectedProductId = product.id)
    }

    fun closeDetail() {
        uiState = uiState.copy(inDetail = false)
    }

    fun quantityOf(productId: String): Int =
        uiState.cartItems.firstOrNull { it.productId == productId }?.quantity ?: 0

    fun addToCart(product: Product): String {
        val userId = currentUser?.userId ?: return "用户未登录，请先登录"
        dispatch(ProductListIntent.AddToCart(product))
        return "已加入购物车"
    }

    fun increase(productId: String) {
        val userId = currentUser?.userId ?: run {
            return
        }
        cartRepository.increase(userId, productId)
        syncCart()
    }

    fun decrease(productId: String) {
        val userId = currentUser?.userId ?: run {
            return
        }
        cartRepository.decrease(userId, productId)
        syncCart()
    }

    fun remove(productId: String) {
        val userId = currentUser?.userId ?: run {
            return
        }
        cartRepository.remove(userId, productId)
        syncCart()
    }

    fun clear() {
        val userId = currentUser?.userId ?: run {
            return
        }
        cartRepository.clear(userId)
        syncCart()
    }

    fun checkout(): String {
        val userId = currentUser?.userId ?: return "用户未登录"
        val cartItems = cartRepository.items(userId)
        if (cartItems.isEmpty()) {
            return "购物车为空"
        }

        val order = orderRepository.createOrder(userId, cartItems)
            ?: return "创建订单失败"

        cartRepository.clear(userId)
        syncCart()
        syncOrders()
        uiState = uiState.copy(currentTab = Tab.Orders)
        return "下单成功，订单号：${order.orderId}"
    }

    private fun syncCart() {
        val userId = currentUser?.userId
        val items = if (userId != null) {
            cartRepository.items(userId)
        } else {
            emptyList()
        }
        uiState = uiState.copy(
            cartItems = items,
            totalCount = items.sumOf { it.quantity },
            totalPrice = items.sumOf { it.price * it.quantity }
        )
    }

    private fun syncOrders() {
        val userId = currentUser?.userId
        val orders = if (userId != null) {
            orderRepository.getOrdersByUserId(userId)
        } else {
            emptyList()
        }
        uiState = uiState.copy(orders = orders)
    }

    fun syncOrdersForUser() {
        syncOrders()
    }

    fun syncCartForUser() {
        syncCart()
    }

    private fun loadCurrentUser() {
        currentUser = authRepository.getCurrentUser()
    }

    fun updateUserProfile(phoneNumber: String, avatar: String) {
        val user = currentUser ?: return
        scope.launch {
            val success = authRepository.updateUserProfile(user.userId, phoneNumber, avatar)
            if (success) {
                currentUser = User(
                    userId = user.userId,
                    username = user.username,
                    phoneNumber = phoneNumber,
                    avatar = avatar,
                    createdAt = user.createdAt
                )
            }
        }
    }

    fun loadMoreProducts() {
        if (uiState.isLoadingMore || !uiState.hasMoreProducts) return

        scope.launch {
            uiState = uiState.copy(isLoadingMore = true)

            runCatching { productRepository.getProducts() }
                .onSuccess { list ->
                    val newProducts = uiState.products + list
                    uiState = uiState.copy(
                        products = newProducts,
                        isLoadingMore = false,
                        hasMoreProducts = productRepository.hasMoreProducts()
                    )
                    syncCart()
                }
                .onFailure {
                    uiState = uiState.copy(isLoadingMore = false)
                }
        }
    }

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }
}