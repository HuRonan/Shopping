package com.example.kmpminishopping.repository

import com.example.kmpminishopping.model.Product
import com.example.kmpminishopping.network.ProductApi

class ProductRepository(
    private val api: ProductApi,
    private val fallback: List<Product> = defaultProducts
) {
    private val pageSize = 10
    private var currentPage = 0

    suspend fun getProducts(): List<Product> {
        // 分页加载：每次返回 10 条数据
        val startIndex = currentPage * pageSize
        val endIndex = minOf(startIndex + pageSize, fallback.size)

        // 检查是否已到达末尾
        if (startIndex >= fallback.size) {
            return emptyList()
        }

        currentPage++

        // 返回分页数据，并重新分配分类以保证分类均匀分布
        return fallback.subList(startIndex, endIndex).mapIndexed { index, product ->
            product.copy(category = categories[(startIndex + index) % categories.size])
        }
    }

    fun resetPagination() {
        currentPage = 0
    }

    fun getTotalCount(): Int = fallback.size

    fun hasMoreProducts(): Boolean = currentPage * pageSize < fallback.size

    companion object {
        private val categories = listOf("编程", "数据库", "网络", "框架", "库", "设计", "优化")

        private val defaultProducts = listOf(
            Product("1", "Kotlin 基础教程", 99.0, "学习 Kotlin 编程语言的基础知识", "https://via.placeholder.com/200?text=Kotlin", "编程"),
            Product("2", "Android 开发入门", 129.0, "从零开始学习 Android 应用开发", "https://via.placeholder.com/200?text=Android", "编程"),
            Product("3", "Compose UI 框架", 149.0, "掌握现代 Android UI 开发框架", "https://via.placeholder.com/200?text=Compose", "编程"),
            Product("4", "数据库设计", 89.0, "SQL 和 SQLDelight 数据库设计", "https://via.placeholder.com/200?text=Database", "数据库"),
            Product("5", "网络编程", 119.0, "Ktor 和 HTTP 网络编程", "https://via.placeholder.com/200?text=Network", "网络"),
            Product("6", "依赖注入", 79.0, "Koin 依赖注入框架详解", "https://via.placeholder.com/200?text=DI", "框架"),
            Product("7", "图片加载", 69.0, "Coil 图片加载库使用指南", "https://via.placeholder.com/200?text=Image", "库"),
            Product("8", "KMP 跨平台", 199.0, "Kotlin Multiplatform 跨平台开发", "https://via.placeholder.com/200?text=KMP", "编程"),
            Product("9", "设计模式", 109.0, "Kotlin 中的设计模式应用", "https://via.placeholder.com/200?text=Pattern", "设计"),
            Product("10", "性能优化", 139.0, "Android 应用性能优化技巧", "https://via.placeholder.com/200?text=Performance", "优化"),
            Product("11", "Flow 响应式编程", 99.0, "Kotlin Flow 异步流编程", "https://via.placeholder.com/200?text=Flow", "编程"),
            Product("12", "协程深入", 129.0, "Kotlin 协程高级用法", "https://via.placeholder.com/200?text=Coroutine", "编程"),
            Product("13", "Room 数据库", 89.0, "Android Room 数据库框架", "https://via.placeholder.com/200?text=Room", "数据库"),
            Product("14", "SQLite 优化", 79.0, "SQLite 数据库性能优化", "https://via.placeholder.com/200?text=SQLite", "数据库"),
            Product("15", "REST API 设计", 109.0, "RESTful API 设计最佳实践", "https://via.placeholder.com/200?text=REST", "网络"),
            Product("16", "WebSocket 通信", 119.0, "实时 WebSocket 通信开发", "https://via.placeholder.com/200?text=WebSocket", "网络"),
            Product("17", "Hilt 依赖注入", 89.0, "Android Hilt 依赖注入框架", "https://via.placeholder.com/200?text=Hilt", "框架"),
            Product("18", "Retrofit 网络库", 99.0, "Retrofit HTTP 客户端库", "https://via.placeholder.com/200?text=Retrofit", "库"),
            Product("19", "OkHttp 拦截器", 79.0, "OkHttp 网络拦截器详解", "https://via.placeholder.com/200?text=OkHttp", "库"),
            Product("20", "Glide 图片库", 69.0, "Glide 图片加载和缓存", "https://via.placeholder.com/200?text=Glide", "库"),
            Product("21", "Material Design", 119.0, "Material Design 3 设计系统", "https://via.placeholder.com/200?text=Material", "设计"),
            Product("22", "UI 动画", 99.0, "Android UI 动画实现技巧", "https://via.placeholder.com/200?text=Animation", "设计"),
            Product("23", "内存优化", 109.0, "Android 应用内存优化", "https://via.placeholder.com/200?text=Memory", "优化"),
            Product("24", "电池优化", 89.0, "Android 应用电池优化", "https://via.placeholder.com/200?text=Battery", "优化"),
            Product("25", "启动速度优化", 99.0, "Android 应用启动速度优化", "https://via.placeholder.com/200?text=Startup", "优化"),
            Product("26", "Java 基础", 79.0, "Java 编程语言基础", "https://via.placeholder.com/200?text=Java", "编程"),
            Product("27", "Java 并发", 129.0, "Java 并发编程详解", "https://via.placeholder.com/200?text=Concurrent", "编程"),
            Product("28", "设计原则", 89.0, "SOLID 设计原则详解", "https://via.placeholder.com/200?text=SOLID", "设计"),
            Product("29", "架构设计", 149.0, "Android 应用架构设计", "https://via.placeholder.com/200?text=Architecture", "设计"),
            Product("30", "单元测试", 99.0, "Android 单元测试框架", "https://via.placeholder.com/200?text=Testing", "编程"),
            Product("31", "集成测试", 109.0, "Android 集成测试实践", "https://via.placeholder.com/200?text=Integration", "编程"),
            Product("32", "CI/CD 流程", 119.0, "Android CI/CD 自动化流程", "https://via.placeholder.com/200?text=CICD", "优化"),
            Product("33", "Git 版本控制", 69.0, "Git 版本控制系统", "https://via.placeholder.com/200?text=Git", "编程"),
            Product("34", "Gradle 构建", 99.0, "Gradle 构建系统详解", "https://via.placeholder.com/200?text=Gradle", "编程"),
            Product("35", "ProGuard 混淆", 79.0, "ProGuard 代码混淆和优化", "https://via.placeholder.com/200?text=ProGuard", "优化"),
            Product("36", "NDK 开发", 159.0, "Android NDK 原生开发", "https://via.placeholder.com/200?text=NDK", "编程"),
            Product("37", "JNI 接口", 129.0, "Java Native Interface 详解", "https://via.placeholder.com/200?text=JNI", "编程"),
            Product("38", "OpenGL 图形", 179.0, "OpenGL 3D 图形编程", "https://via.placeholder.com/200?text=OpenGL", "编程"),
            Product("39", "音视频处理", 149.0, "Android 音视频处理", "https://via.placeholder.com/200?text=Media", "编程"),
            Product("40", "蓝牙开发", 109.0, "Android 蓝牙通信开发", "https://via.placeholder.com/200?text=Bluetooth", "编程"),
            Product("41", "NFC 开发", 99.0, "Android NFC 近场通信", "https://via.placeholder.com/200?text=NFC", "编程"),
            Product("42", "GPS 定位", 89.0, "Android GPS 定位服务", "https://via.placeholder.com/200?text=GPS", "编程"),
            Product("43", "传感器开发", 99.0, "Android 传感器应用", "https://via.placeholder.com/200?text=Sensor", "编程"),
            Product("44", "后台服务", 109.0, "Android 后台服务和通知", "https://via.placeholder.com/200?text=Service", "编程"),
            Product("45", "权限管理", 79.0, "Android 权限管理系统", "https://via.placeholder.com/200?text=Permission", "编程"),
            Product("46", "安全加密", 119.0, "Android 应用安全加密", "https://via.placeholder.com/200?text=Security", "编程"),
            Product("47", "数据存储", 89.0, "Android 数据存储方案", "https://via.placeholder.com/200?text=Storage", "数据库"),
            Product("48", "文件管理", 79.0, "Android 文件系统管理", "https://via.placeholder.com/200?text=File", "编程"),
            Product("49", "网络调试", 99.0, "Android 网络调试工具", "https://via.placeholder.com/200?text=Debug", "优化"),
            Product("50", "性能分析", 129.0, "Android 性能分析工具", "https://via.placeholder.com/200?text=Profile", "优化"),
            Product("51", "Jetpack 组件", 139.0, "Android Jetpack 组件库", "https://via.placeholder.com/200?text=Jetpack", "框架"),
            Product("52", "ViewModel 状态", 99.0, "ViewModel 状态管理", "https://via.placeholder.com/200?text=ViewModel", "框架"),
            Product("53", "LiveData 观察", 89.0, "LiveData 数据观察", "https://via.placeholder.com/200?text=LiveData", "框架"),
            Product("54", "Navigation 导航", 109.0, "Navigation 导航框架", "https://via.placeholder.com/200?text=Navigation", "框架"),
            Product("55", "WorkManager 任务", 99.0, "WorkManager 后台任务", "https://via.placeholder.com/200?text=WorkManager", "框架"),
            Product("56", "Paging 分页", 109.0, "Paging 库分页加载", "https://via.placeholder.com/200?text=Paging", "框架"),
            Product("57", "DataStore 存储", 89.0, "DataStore 数据存储", "https://via.placeholder.com/200?text=DataStore", "框架"),
            Product("58", "Hilt 高级用法", 119.0, "Hilt 依赖注入高级", "https://via.placeholder.com/200?text=HiltAdvanced", "框架"),
            Product("59", "Compose 动画", 129.0, "Compose 动画系统", "https://via.placeholder.com/200?text=ComposeAnimation", "设计"),
            Product("60", "Compose 状态", 99.0, "Compose 状态管理", "https://via.placeholder.com/200?text=ComposeState", "编程"),
            Product("61", "Compose 性能", 119.0, "Compose 性能优化", "https://via.placeholder.com/200?text=ComposePerf", "优化"),
            Product("62", "Compose 测试", 109.0, "Compose UI 测试", "https://via.placeholder.com/200?text=ComposeTest", "编程"),
            Product("63", "Compose 主题", 89.0, "Compose 主题系统", "https://via.placeholder.com/200?text=ComposeTheme", "设计"),
            Product("64", "Compose 布局", 99.0, "Compose 布局系统", "https://via.placeholder.com/200?text=ComposeLayout", "编程"),
            Product("65", "Compose 手势", 109.0, "Compose 手势识别", "https://via.placeholder.com/200?text=ComposeGesture", "编程"),
            Product("66", "Compose 列表", 119.0, "Compose LazyList", "https://via.placeholder.com/200?text=ComposeLazy", "编程"),
            Product("67", "Kotlin 扩展", 89.0, "Kotlin 扩展函数", "https://via.placeholder.com/200?text=KotlinExt", "编程"),
            Product("68", "Kotlin DSL", 99.0, "Kotlin DSL 领域特定语言", "https://via.placeholder.com/200?text=KotlinDSL", "编程"),
            Product("69", "Kotlin 反射", 109.0, "Kotlin 反射机制", "https://via.placeholder.com/200?text=KotlinReflect", "编程"),
            Product("70", "Kotlin 委托", 89.0, "Kotlin 委托模式", "https://via.placeholder.com/200?text=KotlinDelegate", "编程"),
            Product("71", "Kotlin 密封类", 79.0, "Kotlin 密封类详解", "https://via.placeholder.com/200?text=KotlinSealed", "编程"),
            Product("72", "Kotlin 内联", 99.0, "Kotlin 内联函数", "https://via.placeholder.com/200?text=KotlinInline", "编程"),
            Product("73", "Kotlin 泛型", 109.0, "Kotlin 泛型编程", "https://via.placeholder.com/200?text=KotlinGeneric", "编程"),
            Product("74", "Kotlin 操作符", 89.0, "Kotlin 操作符重载", "https://via.placeholder.com/200?text=KotlinOperator", "编程"),
            Product("75", "Kotlin 作用域", 99.0, "Kotlin 作用域函数", "https://via.placeholder.com/200?text=KotlinScope", "编程"),
            Product("76", "Kotlin 序列化", 119.0, "Kotlin 序列化框架", "https://via.placeholder.com/200?text=KotlinSerial", "编程"),
            Product("77", "Ktor 服务器", 149.0, "Ktor 服务器开发", "https://via.placeholder.com/200?text=KtorServer", "网络"),
            Product("78", "Ktor 客户端", 129.0, "Ktor 客户端库", "https://via.placeholder.com/200?text=KtorClient", "网络"),
            Product("79", "Ktor 路由", 109.0, "Ktor 路由系统", "https://via.placeholder.com/200?text=KtorRoute", "网络"),
            Product("80", "Ktor 认证", 119.0, "Ktor 认证授权", "https://via.placeholder.com/200?text=KtorAuth", "网络"),
            Product("81", "Ktor 插件", 99.0, "Ktor 插件开发", "https://via.placeholder.com/200?text=KtorPlugin", "网络"),
            Product("82", "SQLDelight 高级", 109.0, "SQLDelight 高级用法", "https://via.placeholder.com/200?text=SQLDelightAdv", "数据库"),
            Product("83", "SQLDelight 迁移", 99.0, "SQLDelight 数据库迁移", "https://via.placeholder.com/200?text=SQLDelightMigr", "数据库"),
            Product("84", "SQLDelight 查询", 89.0, "SQLDelight 查询优化", "https://via.placeholder.com/200?text=SQLDelightQuery", "数据库"),
            Product("85", "Koin 高级", 119.0, "Koin 依赖注入高级", "https://via.placeholder.com/200?text=KoinAdv", "框架"),
            Product("86", "Koin 模块", 99.0, "Koin 模块化设计", "https://via.placeholder.com/200?text=KoinModule", "框架"),
            Product("87", "Koin 测试", 109.0, "Koin 单元测试", "https://via.placeholder.com/200?text=KoinTest", "框架"),
            Product("88", "Coil 高级", 99.0, "Coil 图片加载高级", "https://via.placeholder.com/200?text=CoilAdv", "库"),
            Product("89", "Coil 缓存", 89.0, "Coil 缓存策略", "https://via.placeholder.com/200?text=CoilCache", "库"),
            Product("90", "Coil 变换", 79.0, "Coil 图片变换", "https://via.placeholder.com/200?text=CoilTransform", "库"),
            Product("91", "Moshi JSON", 99.0, "Moshi JSON 序列化", "https://via.placeholder.com/200?text=Moshi", "库"),
            Product("92", "Protobuf 序列化", 129.0, "Protocol Buffers 序列化", "https://via.placeholder.com/200?text=Protobuf", "库"),
            Product("93", "Timber 日志", 69.0, "Timber 日志框架", "https://via.placeholder.com/200?text=Timber", "库"),
            Product("94", "Mockk 测试", 99.0, "Mockk Mock 框架", "https://via.placeholder.com/200?text=Mockk", "库"),
            Product("95", "JUnit 测试", 89.0, "JUnit 单元测试", "https://via.placeholder.com/200?text=JUnit", "库"),
            Product("96", "Espresso 测试", 109.0, "Espresso UI 测试", "https://via.placeholder.com/200?text=Espresso", "库"),
            Product("97", "Robolectric 测试", 119.0, "Robolectric 单元测试", "https://via.placeholder.com/200?text=Robolectric", "库"),
            Product("98", "Detekt 代码检查", 79.0, "Detekt 静态代码分析", "https://via.placeholder.com/200?text=Detekt", "库"),
            Product("99", "Ktlint 代码格式", 69.0, "Ktlint 代码格式化", "https://via.placeholder.com/200?text=Ktlint", "库"),
            Product("100", "Dokka 文档", 89.0, "Dokka API 文档生成", "https://via.placeholder.com/200?text=Dokka", "库"),
        )
    }
}