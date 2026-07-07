package com.example.kmpapp.ui.schema

import kotlinx.serialization.Serializable
import kotlinx.serialization.Contextual

/**
 * 服务器驱动 UI 系统核心类型定义
 */

// ===================== 枚举类型 =====================

enum class ComponentType {
    CONTAINER,      // 容器 (Column/Row)
    TEXT,           // 文本
    IMAGE,          // 图片
    BUTTON,         // 按钮
    CARD,           // 卡片
    LIST,           // 列表
    GRID,           // 网格
    INPUT,          // 输入框
    DIVIDER,        // 分割线
    SPACER,         // 间距
    CUSTOM          // 自定义组件
}

enum class LayoutDirection {
    VERTICAL,       // Column
    HORIZONTAL     // Row
}

enum class Alignment {
    START,
    CENTER,
    END,
    SPACE_BETWEEN,
    SPACE_AROUND,
    SPACE_EVENLY
}

enum class ActionType {
    NAVIGATE,       // 页面导航
    API,            // API 请求
    DIALOG,         // 显示对话框
    TOAST,          // 显示 Toast
    CUSTOM,         // 自定义事件
    CALLBACK        // 回调函数
}

// ===================== 尺寸单位 =====================

@Serializable
data class Dimension(
    val value: Float,
    val unit: String = "dp"  // "dp", "px", "%", "sp"
)

@Serializable
data class Spacing(
    val left: Float = 0f,
    val right: Float = 0f,
    val top: Float = 0f,
    val bottom: Float = 0f
) {
    companion object {
        fun all(value: Float) = Spacing(value, value, value, value)
        fun horizontal(h: Float, v: Float = 0f) = Spacing(h, h, v, v)
        fun vertical(v: Float, h: Float = 0f) = Spacing(h, h, v, v)
    }
}

// ===================== 样式定义 =====================

@Serializable
data class UIStyle(
    // 颜色
    val color: String? = null,
    val backgroundColor: String? = null,
    val borderColor: String? = null,
    
    // 字体
    val fontSize: Float? = null,
    val fontWeight: String? = null,  // "normal", "bold", "semibold"
    val lineHeight: Float? = null,
    val textAlign: String? = null,   // "start", "center", "end"
    
    // 间距
    val padding: Spacing? = null,
    val margin: Spacing? = null,
    
    // 尺寸
    val width: Dimension? = null,
    val height: Dimension? = null,
    
    // 圆角和边框
    val borderRadius: Float? = null,
    val borderWidth: Float? = null,
    
    // 布局
    val alignment: String? = null,
    val justifyContent: String? = null,
    
    // 其他
    val opacity: Float? = null,
    val shadow: ShadowStyle? = null
)

@Serializable
data class ShadowStyle(
    val color: String = "#000000",
    val offsetX: Float = 0f,
    val offsetY: Float = 4f,
    val blurRadius: Float = 8f,
    val spreadRadius: Float = 0f
)

// ===================== 组件属性 =====================

@Serializable
data class TextProps(
    val text: String,
    val maxLines: Int? = null,
    val overflow: String? = null,  // "ellipsis", "clip"
    val style: UIStyle? = null
)

@Serializable
data class ImageProps(
    val url: String,
    val width: Dimension? = null,
    val height: Dimension? = null,
    val contentMode: String? = null,  // "fill", "fit", "crop"
    val placeholder: String? = null,
    val style: UIStyle? = null
)

@Serializable
data class ButtonProps(
    val text: String,
    val enabled: Boolean = true,
    val onClick: UIAction? = null,
    val style: UIStyle? = null,
    val variant: String? = null  // "primary", "secondary", "danger"
)

@Serializable
data class CardProps(
    val elevation: Float = 4f,
    val cornerRadius: Float = 8f,
    val backgroundColor: String = "#FFFFFF",
    val style: UIStyle? = null
)

@Serializable
data class InputProps(
    val placeholder: String? = null,
    val hint: String? = null,
    val inputType: String? = null,  // "text", "password", "email", "number"
    val maxLength: Int? = null,
    val multiline: Boolean = false,
    val style: UIStyle? = null
)

// ===================== 交互和事件 =====================

@Serializable
data class UIAction(
    val type: String,  // "navigate", "api", "dialog", "toast", "custom"
    val target: String? = null,
    val params: Map<String, String> = emptyMap(),
    val method: String? = null,  // POST, GET, PUT, DELETE
    val headers: Map<String, String>? = null,
    val body: String? = null,
    val showLoading: Boolean = false,
    val callback: String? = null
)

@Serializable
data class EventHandler(
    val event: String,  // "click", "change", "focus", "blur"
    val action: UIAction
)

// ===================== 数据绑定 =====================

@Serializable
data class ListDataBinding(
    val dataSource: String,      // API 端点或本地数据源标识
    val itemTemplate: UIComponent,
    val loadMore: Boolean = false,
    val pageSize: Int = 10,
    val keyField: String = "id"  // 列表项唯一标识字段
)

@Serializable
data class PropertyBinding(
    val source: String,          // 数据源路径 "user.name"
    val fallback: String? = null // 默认值
)

// ===================== 核心组件 =====================

@Serializable
data class UIComponent(
    val id: String,
    val type: String,  // 使用 ComponentType 的字符串值
    val props: Map<String, @Contextual Any> = emptyMap(),
    val style: UIStyle? = null,
    val children: List<UIComponent> = emptyList(),
    val actions: Map<String, UIAction> = emptyMap(),
    val data: Map<String, @Contextual Any>? = null,
    val visible: Boolean = true,
    val binding: PropertyBinding? = null,
    val listBinding: ListDataBinding? = null
)

// ===================== 页面定义 =====================

@Serializable
data class UIPage(
    val id: String,
    val title: String,
    val rootComponent: UIComponent,
    val metadata: PageMetadata? = null,
    val data: Map<String, @Contextual Any>? = null
)

@Serializable
data class PageMetadata(
    val version: String,
    val cacheTime: Long? = null,       // 缓存时间（秒）
    val requiresAuth: Boolean = false,
    val theme: String? = null,
    val orientation: String? = null    // "portrait", "landscape"
)

// ===================== API 响应 =====================

@Serializable
data class UIPageResponse(
    val code: Int,
    val message: String,
    val data: UIPage? = null,
    val errors: List<String> = emptyList()
)

@Serializable
data class ListItemsResponse(
    val code: Int,
    val message: String,
    val items: List<Map<String, @Contextual Any>> = emptyList(),
    val total: Int = 0,
    val hasMore: Boolean = false
)
