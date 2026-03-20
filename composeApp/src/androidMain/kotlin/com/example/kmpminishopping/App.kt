package com.example.kmpminishopping

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.items as staggeredItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.example.kmpminishopping.model.AuthState
import com.example.kmpminishopping.model.CartItem
import com.example.kmpminishopping.model.Product
import com.example.kmpminishopping.model.ShopOrder
import com.example.kmpminishopping.model.User
import kotlinx.coroutines.launch
import kotlin.let
import org.koin.androidx.compose.koinViewModel

enum class Tab { Home, Cart, Orders, Profile }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    MaterialTheme {
        val authVm: AuthViewModel = koinViewModel()
        val authState = authVm.authState

        when (authState) {
            is AuthState.LoggedIn -> {
                val shopVm: ShopViewModel = koinViewModel()
                // 将登陆用户信息传给 ShopViewModel
                shopVm.currentUser = authState.user
                ShopApp(shopVm, authVm)
            }
            else -> AuthScreen(
                authState = authState,
                username = authVm.username,
                password = authVm.password,
                phoneNumber = authVm.phoneNumber,
                verificationCode = authVm.verificationCode,
                errorMessage = authVm.errorMessage,
                isCodeSent = authVm.isCodeSent,
                codeSendLoading = authVm.codeSendLoading,
                verificationCodeDisplay = authVm.verificationCodeDisplay,
                countdownSeconds = authVm.countdownSeconds,
                onUsernameChange = authVm::onUsernameChange,
                onPasswordChange = authVm::onPasswordChange,
                onPhoneNumberChange = authVm::onPhoneNumberChange,
                onVerificationCodeChange = authVm::onVerificationCodeChange,
                onLogin = authVm::login,
                onRegister = authVm::register,
                onSendCode = authVm::sendVerificationCode,
                onRegisterWithPhone = authVm::registerWithPhoneNumber,
                onClearInputs = authVm::clearInputs
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShopApp(vm: ShopViewModel, authVm: AuthViewModel) {
    val scope = rememberCoroutineScope()
    val ui = vm.uiState

    // 当用户改变时，重新加载订单和购物车
    LaunchedEffect(authVm.authState) {
        if (authVm.authState is AuthState.LoggedIn) {
            val user = (authVm.authState as AuthState.LoggedIn).user
            vm.currentUser = user
            vm.syncCartForUser()
            vm.syncOrdersForUser()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            ui.inDetail -> "商品详情"
                            ui.currentTab == Tab.Home -> "Shopping"
                            ui.currentTab == Tab.Cart -> "购物车"
                            ui.currentTab == Tab.Orders -> "订单列表"
                            else -> "个人资料"
                        }
                    )
                },
                actions = {
                    if (ui.inDetail) {
                        TextButton(onClick = { vm.closeDetail() }) { Text("返回") }
                    } else if (ui.currentTab != Tab.Orders && ui.currentTab != Tab.Profile) {
                        Text(
                            text = "共 ${ui.totalCount} 件",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (!ui.inDetail) {
                NavigationBar {
                    NavigationBarItem(
                        selected = ui.currentTab == Tab.Home,
                        onClick = { vm.selectTab(Tab.Home) },
                        icon = { Text("🏠") },
                        label = { Text("商品") }
                    )
                    NavigationBarItem(
                        selected = ui.currentTab == Tab.Cart,
                        onClick = { vm.selectTab(Tab.Cart) },
                        icon = { Text("🛒") },
                        label = { Text("购物车(${ui.totalCount})") }
                    )
                    NavigationBarItem(
                        selected = ui.currentTab == Tab.Orders,
                        onClick = { vm.selectTab(Tab.Orders) },
                        icon = { Text("📦") },
                        label = { Text("订单") }
                    )
                    NavigationBarItem(
                        selected = ui.currentTab == Tab.Profile,
                        onClick = { vm.selectTab(Tab.Profile) },
                        icon = { Text("👤") },
                        label = { Text("我的") }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            when {
                ui.inDetail -> ProductDetailScreen(
                    product = vm.selectedProduct,
                    quantity = vm.selectedProduct?.let { vm.quantityOf(it.id) } ?: 0,
                    onAdd = { vm.addToCart(it) }
                )

                ui.currentTab == Tab.Home -> ProductListScreen(
                    state = ui.productListState,
                    products = vm.filteredProducts,
                    totalProducts = vm.filteredProducts.size,
                    query = ui.query,
                    categories = vm.categories,
                    selectedCategory = ui.selectedCategory,
                    quantityOf = vm::quantityOf,
                    onQueryChange = vm::onQueryChange,
                    onCategoryChange = { vm.dispatch(ProductListIntent.FilterByCategory(it)) },
                    onRetry = { vm.dispatch(ProductListIntent.Retry) },
                    onAdd = { vm.addToCart(it) },
                    onClick = vm::openDetail,
                    isRefreshing = ui.isRefreshing,
                    onRefresh = { vm.refreshProducts() },
                    isLoadingMore = ui.isLoadingMore,
                    hasMoreProducts = ui.hasMoreProducts,
                    onLoadMore = { vm.loadMoreProducts() }
                )

                ui.currentTab == Tab.Cart -> CartScreen(
                    items = ui.cartItems,
                    totalPrice = ui.totalPrice,
                    onInc = vm::increase,
                    onDec = vm::decrease,
                    onRemove = vm::remove,
                    onClear = vm::clear,
                    onCheckout = { vm.checkout() }
                )

                ui.currentTab == Tab.Orders -> OrderScreen(ui.orders)

                else -> ProfileScreen(
                    currentUser = vm.currentUser,
                    onLogout = {
//                        vm.logout()
                        authVm.logout()
                    },
                    onUpdateProfile = { phoneNumber, avatar -> vm.updateUserProfile(phoneNumber, avatar) }
                )
            }
        }
    }
}

@Composable
private fun ProductListScreen(
    state: ProductListState,
    products: List<Product>,
    totalProducts: Int,
    query: String,
    categories: List<String>,
    selectedCategory: String,
    quantityOf: (String) -> Int,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onAdd: (Product) -> Unit,
    onClick: (Product) -> Unit,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    isLoadingMore: Boolean = false,
    hasMoreProducts: Boolean = true,
    onLoadMore: () -> Unit = {}
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                label = { Text("搜索商品") },
                placeholder = { Text("输入标题或描述") },
                shape = RoundedCornerShape(8.dp)
            )

            // 分类选择器
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 0.dp)
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = category == selectedCategory,
                        onClick = { onCategoryChange(category) },
                        label = { Text(category) }
                    )
                }
            }

            Text(
                text = "共 $totalProducts 条 · 当前显示 ${products.size} 条",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when (state) {
                ProductListState.Loading -> EmptyState("⏳ 加载中...")

                is ProductListState.Error -> {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "加载失败：${state.message}",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Medium
                            )
                            Button(onClick = onRetry) { Text("重试") }
                        }
                    }
                }

                ProductListState.Empty -> EmptyState("没有匹配的商品")

                is ProductListState.Success -> {
                    val gridState = rememberLazyStaggeredGridState()

                    LaunchedEffect(selectedCategory, query) {
                        gridState.scrollToItem(0)
                    }

                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(2),
                        verticalItemSpacing = 12.dp,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize(),
                        state = gridState
                    ) {
                        staggeredItems(products, key = { it.id }) { p ->
                            ElevatedCard(
                                onClick = { onClick(p) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ProductCover(p.imageUrl)
                                    Text(
                                        p.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2
                                    )
                                    PriceTag(p.price)
                                    Text(
                                        p.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Button(
                                            onClick = { onAdd(p) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(36.dp),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text("加购", style = MaterialTheme.typography.labelSmall)
                                        }
                                        val q = quantityOf(p.id)
                                        if (q > 0) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "x$q",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (hasMoreProducts && products.isNotEmpty()) {
                            item {
                                LaunchedEffect(Unit) {
                                    onLoadMore()
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLoadingMore) {
                                        Text("⏳ 加载中...", style = MaterialTheme.typography.bodySmall)
                                    } else {
                                        Text("👇 上拉加载更多", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductDetailScreen(
    product: Product?,
    quantity: Int,
    onAdd: (Product) -> Unit
) {
    if (product == null) {
        EmptyState("商品不存在")
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductCover(product.imageUrl)
                Text(
                    product.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                PriceTag(product.price)
                Text(
                    product.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (quantity > 0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            "当前已加购：$quantity",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(12.dp),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { onAdd(product) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("加入购物车", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CartScreen(
    items: List<CartItem>,
    totalPrice: Double,
    onInc: (String) -> Unit,
    onDec: (String) -> Unit,
    onRemove: (String) -> Unit,
    onClear: () -> Unit,
    onCheckout: () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (items.isEmpty()) {
            EmptyState("购物车为空")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 120.dp)
            ) {
                items(items) { item ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    item.title,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "¥${formatPrice(item.price * item.quantity)}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "¥${formatPrice(item.price)} × ${item.quantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(4.dp)
                                        ) {
                                            SmallOpButton("-") { onDec(item.productId) }
                                            Text(
                                                "${item.quantity}",
                                                modifier = Modifier.width(32.dp),
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            SmallOpButton("+") { onInc(item.productId) }
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onRemove(item.productId) },
                                        modifier = Modifier.height(32.dp),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("移除", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "总件数",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "${items.sumOf { it.quantity }}",
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "合计",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "¥${formatPrice(totalPrice)}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = onClear,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("清空购物车")
                        }
                        Button(
                            onClick = onCheckout,
                            modifier = Modifier
                                .weight(1.5f)
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("立即结算", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderScreen(orders: List<ShopOrder>) {
    if (orders.isEmpty()) {
        EmptyState("还没有订单")
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders) { order ->
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 订单号和状态
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "订单号：${order.orderId}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                order.status,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // 下单时间
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "下单时间",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            formatDate(order.createdAt),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // 分割线
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )

                    // 商品列表
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        order.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "x${item.quantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 分割线
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    )

                    // 总价和商品数
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "商品数：${order.items.sumOf { it.quantity }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "¥${formatPrice(order.totalPrice)}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductCover(url: String) {
    val coverModifier = Modifier
        .fillMaxWidth()
        .height(150.dp)
        .clip(RoundedCornerShape(12.dp))

    if (url.isNotBlank()) {
        SubcomposeAsyncImage(
            model = url,
            contentDescription = null,
            modifier = coverModifier,
            contentScale = ContentScale.Crop,
            loading = {
                Image(
                    painter = painterResource(id = R.drawable.compose_logo),
                    contentDescription = null,
                    modifier = coverModifier,
                    contentScale = ContentScale.Crop
                )
            },
            error = {
                Image(
                    painter = painterResource(id = R.drawable.compose_logo),
                    contentDescription = null,
                    modifier = coverModifier,
                    contentScale = ContentScale.Crop
                )
            },
            success = { SubcomposeAsyncImageContent() }
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.compose_logo),
            contentDescription = null,
            modifier = coverModifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun SmallOpButton(text: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick) {
        Text(text)
    }
}

@Composable
private fun PriceTag(price: Double) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = "¥${formatPrice(price)}",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun EmptyState(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🧺", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(8.dp))
            Text(text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun formatPrice(price: Double): String = "%.2f".format(price)

private fun formatDate(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
    return dateFormat.format(date)
}

@Composable
private fun ProfileScreen(
    currentUser: User?,
    onLogout: () -> Unit,
    onUpdateProfile: (String, String) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var editPhoneNumber by remember { mutableStateOf(currentUser?.phoneNumber ?: "") }
    var editAvatar by remember { mutableStateOf(currentUser?.avatar ?: "") }

    if (currentUser == null) {
        EmptyState("未登录")
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 用户头像和基本信息
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .width(80.dp)
                            .height(80.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                currentUser.avatar.ifBlank { "👤" },
                                style = MaterialTheme.typography.headlineLarge
                            )
                        }
                    }
                    Text(
                        currentUser.username,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "ID: ${currentUser.userId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 用户信息
        if (!isEditing) {
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "手机号",
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                currentUser.phoneNumber.ifBlank { "未设置" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "注册时间",
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                formatDate(currentUser.createdAt),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { isEditing = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("编辑信息", fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            // 编辑模式
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = editPhoneNumber,
                            onValueChange = { editPhoneNumber = it },
                            label = { Text("手机号") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        OutlinedTextField(
                            value = editAvatar,
                            onValueChange = { editAvatar = it },
                            label = { Text("头像（emoji）") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("例如: 😊") },
                            shape = RoundedCornerShape(8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    isEditing = false
                                    editPhoneNumber = currentUser.phoneNumber
                                    editAvatar = currentUser.avatar
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("取消")
                            }

                            Button(
                                onClick = {
                                    onUpdateProfile(editPhoneNumber, editAvatar)
                                    isEditing = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("保存", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(16.dp))
        }

        // 登出按钮
        item {
            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "登出",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}