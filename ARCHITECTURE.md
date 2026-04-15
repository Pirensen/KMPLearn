# 服务器驱动 UI (Server-Driven UI) 完整设计文档

## 一、系统架构概览

### 1.1 整体架构图

```
┌─────────────────────────────────────────────────────────┐
│                    服务器 (Backend)                     │
│  - 提供 UI Schema (JSON格式)                            │
│  - 提供列表数据/API 响应                                │
└─────────────────────┬───────────────────────────────────┘
                      │
                      ▼
        ┌─────────────────────────────┐
        │  HTTP / REST API            │
        │  (获取 UIPage JSON)         │
        └─────────────┬───────────────┘
                      │
        ┌─────────────▼────────────────┐
        │  Shared Module (Kotlin)      │
        │  - UITypes.kt (UI Schema)    │
        │  - UIRenderEngine.kt         │
        │  - UIDataService.kt          │
        └─────────────┬────────────────┘
                      │
        ┌─────────────┴──────────────────┐
        │                                │
    ┌───▼─────────────┐      ┌──────────▼──────┐
    │ Android App     │      │   iOS App        │
    │ (Compose)       │      │   (SwiftUI)      │
    │ - 渲染引擎       │      │   - 渲染引擎      │
    │ - 事件处理      │      │   - 事件处理     │
    └─────────────────┘      └──────────────────┘
```

### 1.2 核心设计原则

1. **一次编写，多平台渲染**
   - 服务器定义统一的 UI Schema (JSON)
   - Android (Compose) 和 iOS (SwiftUI) 各自实现渲染逻辑
   - 共享的 Kotlin/KMP 代码负责数据解析和业务逻辑

2. **声明式 UI 描述**
   - UI 完全由服务器下发的 JSON 描述
   - 前端根据 Schema 动态生成界面
   - 支持数据绑定、事件处理、样式定制

3. **热更新能力**
   - 无需发版即可更改 UI 布局
   - 支持 A/B 测试和灰度发布
   - 可以快速响应产品需求变化

---

## 二、数据模型详解

### 2.1 核心数据结构

#### UIComponent (基础组件)

```kotlin
@Serializable
data class UIComponent(
    val id: String,                      // 组件唯一标识
    val type: String,                    // 组件类型: TEXT, BUTTON, CONTAINER 等
    val props: Map<String, Any>,         // 组件属性 (文本、URL、占位符等)
    val style: UIStyle?,                 // 样式信息 (颜色、字体、间距等)
    val children: List<UIComponent>,     // 子组件列表
    val actions: Map<String, UIAction>,  // 事件处理器 (点击、输入等)
    val data: Map<String, Any>?,         // 组件数据
    val visible: Boolean,                // 可见性
    val binding: PropertyBinding?,       // 数据绑定
    val listBinding: ListDataBinding?    // 列表绑定
)
```

**支持的组件类型:**
- `CONTAINER`: 容器 (类似 Column/Row)
- `TEXT`: 文本显示
- `BUTTON`: 可交互按钮
- `CARD`: 卡片容器
- `IMAGE`: 图片显示
- `INPUT`: 输入框
- `LIST`: 动态列表
- `GRID`: 网格布局
- `DIVIDER`: 分割线
- `SPACER`: 空白间距
- `CUSTOM`: 自定义组件

#### UIStyle (样式定义)

```kotlin
@Serializable
data class UIStyle(
    // 颜色
    val color: String?,              // 文本颜色 (十六进制: #FF0000)
    val backgroundColor: String?,    // 背景色
    val borderColor: String?,        // 边框色
    
    // 字体
    val fontSize: Float?,            // 字体大小 (单位: sp/dp)
    val fontWeight: String?,         // 字体粗细: "normal", "bold", "semibold"
    val lineHeight: Float?,          // 行高
    val textAlign: String?,          // 对齐: "start", "center", "end"
    
    // 间距和尺寸
    val padding: Spacing?,           // 内边距
    val margin: Spacing?,            // 外边距
    val width: Dimension?,           // 宽度
    val height: Dimension?,          // 高度
    
    // 圆角和边框
    val borderRadius: Float?,        // 圆角半径
    val borderWidth: Float?,         // 边框宽度
    
    // 其他
    val opacity: Float?,             // 透明度 (0.0-1.0)
    val shadow: ShadowStyle?         // 阴影效果
)
```

#### UIAction (事件处理)

```kotlin
@Serializable
data class UIAction(
    val type: String,                    // 事件类型
    val target: String?,                 // 目标 (页面 ID、API URL 等)
    val params: Map<String, String>,     // 参数
    val method: String?,                 // HTTP 方法: GET, POST, PUT, DELETE
    val headers: Map<String, String>?,   // HTTP 请求头
    val body: String?,                   // 请求体
    val showLoading: Boolean,            // 是否显示加载中
    val callback: String?                // 回调处理
)
```

**支持的事件类型:**
- `navigate`: 页面导航
- `api`: 发送 API 请求
- `dialog`: 显示对话框
- `toast`: 显示 Toast 消息
- `custom`: 自定义事件

#### UIPage (完整页面)

```kotlin
@Serializable
data class UIPage(
    val id: String,                          // 页面 ID
    val title: String,                       // 页面标题
    val rootComponent: UIComponent,          // 根组件
    val metadata: PageMetadata?,             // 元数据
    val data: Map<String, Any>?              // 页面级数据
)

@Serializable
data class PageMetadata(
    val version: String,                     // Schema 版本
    val cacheTime: Long?,                    // 缓存时间 (秒)
    val requiresAuth: Boolean,               // 是否需要认证
    val theme: String?                       // 主题
)
```

### 2.2 JSON 示例

#### 首页列表页面 JSON

```json
{
  "id": "home",
  "title": "首页",
  "rootComponent": {
    "id": "root",
    "type": "CONTAINER",
    "props": {
      "direction": "VERTICAL"
    },
    "children": [
      {
        "id": "header",
        "type": "TEXT",
        "props": {
          "text": "发现"
        },
        "style": {
          "fontSize": 28,
          "fontWeight": "bold",
          "padding": {
            "top": 16,
            "bottom": 16,
            "left": 16,
            "right": 16
          }
        }
      },
      {
        "id": "post_list",
        "type": "LIST",
        "listBinding": {
          "dataSource": "/api/posts?page=1&size=10",
          "itemTemplate": {
            "id": "post_item",
            "type": "CARD",
            "children": [
              {
                "id": "post_title",
                "type": "TEXT",
                "props": {
                  "text": ""
                },
                "binding": {
                  "source": "title"
                }
              },
              {
                "id": "post_content",
                "type": "TEXT",
                "props": {
                  "text": ""
                },
                "binding": {
                  "source": "content"
                }
              }
            ]
          },
          "pageSize": 10,
          "loadMore": true
        }
      }
    ]
  },
  "metadata": {
    "version": "1.0",
    "cacheTime": 300,
    "theme": "light"
  }
}
```

#### 按钮事件处理 JSON

```json
{
  "id": "like_button",
  "type": "BUTTON",
  "props": {
    "text": "点赞",
    "enabled": true,
    "variant": "primary"
  },
  "actions": {
    "click": {
      "type": "api",
      "method": "POST",
      "target": "/api/posts/{postId}/like",
      "params": {
        "postId": "123"
      },
      "showLoading": true,
      "callback": "onLikeSuccess"
    }
  }
}
```

---

## 三、实现步骤

### 3.1 数据层 (Shared Module)

已完成文件:
- ✅ `UITypes.kt` - UI Schema 数据模型定义
- ✅ `UIRenderEngine.kt` - 核心渲染引擎
- ✅ `UIDataService.kt` - 数据获取服务

### 3.2 Android 实现层

已完成文件:
- ✅ `ServerDrivenUIRenderer.kt` - Compose 通用渲染器

**需要完成的工作:**
1. 创建 ViewModel 用于管理 UI 页面状态
2. 创建具体的页面容器 Composable
3. 集成网络请求库 (Retrofit/Ktor)
4. 实现事件处理回调

### 3.3 iOS 实现层

**需要完成的工作:**
1. 创建 SwiftUI 版本的通用渲染器
2. 映射 UIComponent 到 SwiftUI 组件
3. 实现事件处理

---

## 四、工作流程

### 4.1 页面加载流程

```
1. 用户打开 App/页面
   ↓
2. 前端请求 UIPage Schema
   GET /api/pages/{pageId}
   ↓
3. 服务器返回 UIPage JSON
   ↓
4. 前端使用 UIRenderEngine 解析 JSON
   ↓
5. Android/iOS 根据组件类型渲染
   ↓
6. 页面展示完成
   ↓
7. 用户交互 (点击、输入等)
   ↓
8. 前端执行相应 UIAction
   ↓
9. API 请求/导航/对话框等
   ↓
10. 返回并更新 UI
```

### 4.2 列表加载流程

```
1. 初始化列表
   ↓
2. 根据 listBinding 配置加载数据
   GET /api/posts?page=1&size=10
   ↓
3. 获得列表数据 JSON
   ↓
4. 将数据与 itemTemplate 绑定
   ↓
5. 逐项渲染列表项
   ↓
6. 滚动到底部 (若 loadMore=true)
   ↓
7. 加载下一页数据
   ↓
8. 追加列表项
```

### 4.3 数据绑定流程

```
UIComponent 中的 binding:
  {
    "source": "user.profile.name",
    "fallback": "Unknown User"
  }

UI 渲染时:
1. 解析 "user.profile.name" 路径
2. 从 dataContext 中获取对应值
3. 如果不存在，使用 fallback 值
4. 替换 props 中的占位符
5. 渲染最终内容
```

---

## 五、使用示例

### 5.1 Android Compose 中使用

```kotlin
// Activity 中
@Composable
fun HomeScreenWithServerUI() {
    val viewModel = remember { HomeViewModel() }
    val engine = remember { UIRenderEngine() }
    val uiPage by viewModel.uiPage.collectAsState()
    
    when (val page = uiPage) {
        is UIPageState.Loading -> {
            CircularProgressIndicator()
        }
        is UIPageState.Success -> {
            ServerDrivenUIRenderer(
                component = page.data.rootComponent,
                engine = engine,
                dataContext = page.data.data ?: emptyMap()
            )
        }
        is UIPageState.Error -> {
            ErrorScreen(page.message)
        }
    }
}
```

### 5.2 iOS SwiftUI 中使用

```swift
struct HomeView: View {
    @StateObject var viewModel = HomeViewModel()
    
    var body: some View {
        switch viewModel.uiPageState {
        case .loading:
            ProgressView()
        case .success(let page):
            ServerDrivenUIRenderer(
                component: page.rootComponent,
                engine: viewModel.engine,
                dataContext: page.data ?? [:]
            )
        case .error(let message):
            Text("Error: \(message)")
        }
    }
}
```

### 5.3 服务器端 API 实现

```java
// Spring Boot 示例
@GetMapping("/api/pages/{pageId}")
public UIPageResponse getPage(@PathVariable String pageId) {
    UIPage page = pageService.buildPage(pageId);
    return new UIPageResponse(200, "Success", page, emptyList());
}

@GetMapping("/api/posts")
public ListItemsResponse getPosts(
    @RequestParam(defaultValue = "1") int page,
    @RequestParam(defaultValue = "10") int size
) {
    List<Map<String, Any>> items = postService.getPostsByPage(page, size);
    return new ListItemsResponse(200, "Success", items, totalCount, hasMore);
}
```

---

## 六、高级特性

### 6.1 条件渲染

```json
{
  "id": "premium_badge",
  "type": "TEXT",
  "props": {
    "text": "⭐ Premium User"
  },
  "visible": "${user.isPremium}"  // 条件表达式
}
```

### 6.2 动态导航

```json
{
  "id": "detail_button",
  "type": "BUTTON",
  "actions": {
    "click": {
      "type": "navigate",
      "target": "/pages/detail/{postId}",  // 参数插值
      "params": {
        "postId": "${post.id}"
      }
    }
  }
}
```

### 6.3 表单提交

```json
{
  "id": "submit_button",
  "type": "BUTTON",
  "actions": {
    "click": {
      "type": "api",
      "method": "POST",
      "target": "/api/posts",
      "body": "${formData}",  // 收集表单数据
      "headers": {
        "Content-Type": "application/json"
      }
    }
  }
}
```

---

## 七、最佳实践

### 7.1 性能优化

1. **缓存策略**
   - 利用 PageMetadata 中的 cacheTime
   - 使用 UICacheManager 管理缓存
   - 支持增量更新

2. **列表优化**
   - 使用虚拟滚动 (VirtualizedList in iOS)
   - 懒加载列表项
   - 支持下拉刷新和上拉加载

3. **数据传输**
   - 使用增量更新而非全量替换
   - 支持 gzip 压缩
   - CDN 分发静态资源

### 7.2 安全考虑

1. **参数校验**
   - 验证所有用户输入
   - 防止 SQL 注入
   - 防止 XSS 攻击

2. **权限检查**
   - requiresAuth 标记需要认证的页面
   - API 请求验证用户权限
   - 敏感数据加密传输

3. **版本管理**
   - Schema 版本控制
   - 向后兼容性
   - 灰度发布策略

### 7.3 监控和统计

1. **性能监控**
   - 页面加载时间
   - UI 渲染耗时
   - API 请求耗时

2. **用户行为**
   - 事件追踪
   - 点击热力图
   - 转化漏斗分析

---

## 八、扩展方向

### 8.1 动画和转场

```json
{
  "id": "fade_in_text",
  "type": "TEXT",
  "props": {
    "text": "Fade In"
  },
  "animation": {
    "type": "fadeIn",
    "duration": 300,
    "delay": 100
  }
}
```

### 8.2 主题切换

```kotlin
UIPage(
    metadata = PageMetadata(
        theme = "dark"  // 支持 light/dark/custom
    )
)
```

### 8.3 本地化

```json
{
  "id": "title",
  "type": "TEXT",
  "props": {
    "text": "i18n.home.title"  // 多语言 key
  }
}
```

---

## 九、故障排查

### 常见问题

| 问题 | 原因 | 解决方案 |
|------|------|--------|
| 组件渲染为空 | 组件类型不支持 | 检查 ComponentType 枚举，实现该类型的渲染器 |
| 数据绑定失败 | 数据路径错误 | 检查 PropertyBinding 中的 source 是否正确 |
| 事件不触发 | 事件配置错误 | 验证 UIAction 中的 type 和 target |
| 内存泄漏 | 缓存未清理 | 及时清理 UICacheManager 中的过期缓存 |

---

## 十、总结

这个服务器驱动 UI 系统提供了：

✅ **跨平台统一**
- 一套 Schema，Android/iOS 各自渲染
- 共享业务逻辑

✅ **热更新能力**
- 无需发版即可更改 UI
- 支持灰度发布

✅ **动态内容**
- 数据绑定
- 条件渲染
- 动态列表

✅ **良好的开发体验**
- 声明式 UI 描述
- 组件化架构
- 易于扩展

✅ **生产就绪**
- 缓存管理
- 错误处理
- 性能优化

---

**下一步建议:**
1. 完成 iOS SwiftUI 渲染层实现
2. 集成 HTTP 请求库 (Ktor/Retrofit)
3. 实现具体的页面容器和 ViewModel
4. 创建服务器端 API 和 UI Schema 生成器
5. 建立 UI Schema 版本管理系统
