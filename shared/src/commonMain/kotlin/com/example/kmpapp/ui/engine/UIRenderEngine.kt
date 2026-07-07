package com.example.kmpapp.ui.engine

import com.example.kmpapp.ui.schema.UIComponent
import com.example.kmpapp.ui.schema.UIPage
import com.example.kmpapp.ui.schema.UIAction
import com.example.kmpapp.ui.schema.ActionType
import kotlinx.serialization.json.Json
import kotlin.math.log

/**
 * UI 渲染引擎 - 负责解析和渲染服务器下发的 UI 组件
 */
class UIRenderEngine {
    
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }
    
    private val componentRegistry = mutableMapOf<String, ComponentRenderer>()
    private val eventListeners = mutableListOf<UIEventListener>()
    
    /**
     * 注册自定义组件渲染器
     */
    fun registerComponentRenderer(componentType: String, renderer: ComponentRenderer) {
        componentRegistry[componentType] = renderer
    }
    
    /**
     * 注册事件监听器
     */
    fun addEventListener(listener: UIEventListener) {
        eventListeners.add(listener)
    }
    
    /**
     * 解析 JSON 格式的 UI 页面
     */
    fun parseUIPage(jsonString: String): UIPage? {
        return try {
            json.decodeFromString<UIPage>(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * 解析单个组件
     */
    fun parseComponent(jsonString: String): UIComponent? {
        return try {
            json.decodeFromString<UIComponent>(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * 处理组件事件
     */
    fun handleAction(action: UIAction, context: Map<String, Any> = emptyMap()) {
        val event = UIEvent(
            type = action.type,
            target = action.target,
            params = action.params,
            context = context
        )
        
        eventListeners.forEach { listener ->
            listener.onEvent(event)
        }
        
        // 根据 action 类型执行相应操作
        when (action.type) {
            "navigate" -> handleNavigation(action)
            "api" -> handleApiCall(action)
            "dialog" -> handleDialog(action)
            "toast" -> handleToast(action)
            "custom" -> handleCustomAction(action)
            else -> {}
        }
    }
    
    /**
     * 处理导航事件
     */
    private fun handleNavigation(action: UIAction) {
        eventListeners.forEach { listener ->
            listener.onNavigate(action.target ?: "", action.params)
        }
    }
    
    /**
     * 处理 API 调用
     */
    private fun handleApiCall(action: UIAction) {
        eventListeners.forEach { listener ->
            listener.onApiCall(
                method = action.method ?: "GET",
                url = action.target ?: "",
                params = action.params,
                headers = action.headers
            )
        }
    }
    
    /**
     * 处理对话框
     */
    private fun handleDialog(action: UIAction) {
        eventListeners.forEach { listener ->
            listener.onShowDialog(
                title = action.params?.get("title")?.toString() ?: "",
                message = action.params?.get("message")?.toString() ?: ""
            )
        }
    }
    
    /**
     * 处理 Toast 消息
     */
    private fun handleToast(action: UIAction) {
        eventListeners.forEach { listener ->
            listener.onShowToast(
                message = action.params?.get("message")?.toString() ?: "",
                duration = action.params?.get("duration")?.toString()?.toIntOrNull() ?: 3000
            )
        }
    }
    
    /**
     * 处理自定义事件
     */
    private fun handleCustomAction(action: UIAction) {
        eventListeners.forEach { listener ->
            listener.onCustomAction(action.target ?: "", action.params)
        }
    }
    
    /**
     * 数据绑定 - 将动态数据填充到组件
     */
    fun bindData(component: UIComponent, dataContext: Map<String, Any>): UIComponent {
        val binding = component.binding
        if (binding != null) {
            val value = resolveDataPath(binding.source, dataContext)
            val newProps = component.props.toMutableMap().apply {
                this["text"] = value ?: binding.fallback ?: ""
            }
            return component.copy(props = newProps)
        }
        
        val newChildren = component.children.map { child ->
            bindData(child, dataContext)
        }
        
        return component.copy(children = newChildren)
    }
    
    /**
     * 解析数据路径 (支持点号分隔的路径，如 "user.profile.name")
     */
    private fun resolveDataPath(path: String, dataContext: Map<String, Any>): Any? {
        val parts = path.split(".")
        var current: Any? = dataContext
        
        for (part in parts) {
            if (current == null) return null
            
            current = when (current) {
                is Map<*, *> -> (current as Map<String, Any>)[part]
                else -> null
            }
        }
        
        return current
    }
}

/**
 * 组件渲染接口
 */
interface ComponentRenderer {
    fun render(component: UIComponent): Any
}

/**
 * UI 事件接口
 */
interface UIEventListener {
    fun onEvent(event: UIEvent) {}
    fun onNavigate(target: String, params: Map<String, String>) {}
    fun onApiCall(method: String, url: String, params: Map<String, String>?, headers: Map<String, String>?) {}
    fun onShowDialog(title: String, message: String) {}
    fun onShowToast(message: String, duration: Int) {}
    fun onCustomAction(type: String, params: Map<String, String>?) {}
}

/**
 * UI 事件数据类
 */
data class UIEvent(
    val type: String,
    val target: String?,
    val params: Map<String, String>,
    val context: Map<String, Any>,
    val timestamp: Long = 0L  // 时间戳，由平台特定代码设置
)

/**
 * UI 引擎配置
 */
data class UIEngineConfig(
    val enableCache: Boolean = true,
    val cacheExpireTime: Long = 3600000,  // 1 小时
    val enableDataBinding: Boolean = true,
    val debugMode: Boolean = false
)
