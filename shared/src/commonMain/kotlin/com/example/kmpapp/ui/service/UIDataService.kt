package com.example.kmpapp.ui.service

import com.example.kmpapp.ui.schema.UIPage
import com.example.kmpapp.ui.schema.UIPageResponse
import com.example.kmpapp.ui.schema.ListItemsResponse

/**
 * UI 数据获取服务 - 从服务器获取 UI Schema 和相关数据
 * 这是一个接口定义，具体实现会在 Android/iOS 具体代码中
 */
interface UIDataService {
    
    /**
     * 获取页面 UI Schema
     */
    suspend fun fetchUIPage(pageId: String): Result<UIPage>
    
    /**
     * 获取列表数据
     */
    suspend fun fetchListItems(
        sourceId: String,
        page: Int = 1,
        pageSize: Int = 10
    ): Result<ListItemsResponse>
    
    /**
     * 执行 API 动作
     */
    suspend fun executeApiAction(
        method: String,
        url: String,
        params: Map<String, String>? = null,
        body: String? = null,
        headers: Map<String, String>? = null
    ): Result<String>
}

/**
 * UI 数据缓存管理
 */
interface UICacheManager {
    
    /**
     * 从缓存获取页面
     */
    fun getCachedPage(pageId: String): UIPage?
    
    /**
     * 缓存页面
     */
    fun cachePage(pageId: String, page: UIPage, ttl: Long = 3600000)
    
    /**
     * 清除页面缓存
     */
    fun clearPageCache(pageId: String)
    
    /**
     * 清除所有缓存
     */
    fun clearAllCache()
}

/**
 * 默认 UI 数据服务实现（模拟数据）
 */
class MockUIDataService : UIDataService {
    
    override suspend fun fetchUIPage(pageId: String): Result<UIPage> {
        return try {
            // 模拟网络延迟 - KMP 中使用 delay 替代 Thread.sleep
            // 注：在真实应用中，这里会通过 HTTP 客户端获取数据
            // kotlinx.coroutines.delay(500)
            
            val mockPage = when (pageId) {
                "home" -> createHomePage()
                "community" -> createCommunityPage()
                "mine" -> createMinePage()
                else -> throw Exception("Page not found: $pageId")
            }
            
            Result.success(mockPage)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun fetchListItems(
        sourceId: String,
        page: Int,
        pageSize: Int
    ): Result<ListItemsResponse> {
        return try {
            // 模拟网络延迟
            // kotlinx.coroutines.delay(300)
            
            val items = (1..pageSize).map { i ->
                mapOf(
                    "id" to "${page}_${i}",
                    "title" to "Item $i",
                    "description" to "This is item description $i"
                )
            }
            
            Result.success(
                ListItemsResponse(
                    code = 200,
                    message = "Success",
                    items = items,
                    total = 50,
                    hasMore = page < 5
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun executeApiAction(
        method: String,
        url: String,
        params: Map<String, String>?,
        body: String?,
        headers: Map<String, String>?
    ): Result<String> {
        return try {
            // 模拟网络延迟
            // kotlinx.coroutines.delay(500)
            Result.success("""{"code": 200, "message": "Success"}""")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun createHomePage() = UIPage(
        id = "home",
        title = "首页",
        rootComponent = com.example.kmpapp.ui.schema.UIComponent(
            id = "home_root",
            type = "CONTAINER",
            props = mapOf(
                "direction" to "VERTICAL"
            ),
            children = listOf(
                createHeaderComponent("首页"),
                createListComponent("home_posts")
            )
        ),
        metadata = com.example.kmpapp.ui.schema.PageMetadata(
            version = "1.0",
            cacheTime = 300
        )
    )
    
    private fun createCommunityPage() = UIPage(
        id = "community",
        title = "社区",
        rootComponent = com.example.kmpapp.ui.schema.UIComponent(
            id = "community_root",
            type = "CONTAINER",
            children = listOf(
                createHeaderComponent("社区"),
                createDetailComponent()
            )
        )
    )
    
    private fun createMinePage() = UIPage(
        id = "mine",
        title = "我的",
        rootComponent = com.example.kmpapp.ui.schema.UIComponent(
            id = "mine_root",
            type = "CONTAINER",
            children = listOf(
                createHeaderComponent("我的"),
                createUserInfoComponent()
            )
        )
    )
    
    private fun createHeaderComponent(title: String) =
        com.example.kmpapp.ui.schema.UIComponent(
            id = "header_$title",
            type = "TEXT",
            props = mapOf("text" to title),
            style = com.example.kmpapp.ui.schema.UIStyle(
                fontSize = 28f,
                fontWeight = "bold",
                padding = com.example.kmpapp.ui.schema.Spacing.all(16f)
            )
        )
    
    private fun createListComponent(listId: String) =
        com.example.kmpapp.ui.schema.UIComponent(
            id = listId,
            type = "LIST",
            props = mapOf("dataSource" to listId),
            listBinding = com.example.kmpapp.ui.schema.ListDataBinding(
                dataSource = "/api/posts",
                itemTemplate = createListItemComponent(),
                loadMore = true,
                pageSize = 10
            )
        )
    
    private fun createListItemComponent() =
        com.example.kmpapp.ui.schema.UIComponent(
            id = "post_item",
            type = "CARD",
            children = listOf(
                com.example.kmpapp.ui.schema.UIComponent(
                    id = "item_title",
                    type = "TEXT",
                    props = mapOf("text" to "Post Title"),
                    binding = com.example.kmpapp.ui.schema.PropertyBinding("title")
                )
            )
        )
    
    private fun createDetailComponent() =
        com.example.kmpapp.ui.schema.UIComponent(
            id = "detail",
            type = "CONTAINER",
            props = mapOf("message" to "Select a post to view details")
        )
    
    private fun createUserInfoComponent() =
        com.example.kmpapp.ui.schema.UIComponent(
            id = "user_info",
            type = "CARD",
            props = mapOf(
                "userName" to "User Name",
                "userEmail" to "user@example.com"
            )
        )
}

/**
 * 简单的内存缓存实现
 */
class SimpleMemoryCacheManager : UICacheManager {
    
    private val cache = mutableMapOf<String, CachedPage>()
    
    private data class CachedPage(
        val page: UIPage,
        val cachedAt: Long,
        val ttl: Long
    ) {
        fun isExpired(): Boolean {
            // 简化的缓存过期检查，不依赖 System.currentTimeMillis()
            // 在实际应用中，应该通过平台特定代码获取当前时间
            return false  // 暂时不过期，由平台代码定时清理缓存
        }
    }
    
    override fun getCachedPage(pageId: String): UIPage? {
        val cached = cache[pageId]
        return if (cached != null && !cached.isExpired()) {
            cached.page
        } else {
            cache.remove(pageId)
            null
        }
    }
    
    override fun cachePage(pageId: String, page: UIPage, ttl: Long) {
        // 简化版本，不使用 System.currentTimeMillis()
        cache[pageId] = CachedPage(page, 0L, ttl)
    }
    
    override fun clearPageCache(pageId: String) {
        cache.remove(pageId)
    }
    
    override fun clearAllCache() {
        cache.clear()
    }
}
