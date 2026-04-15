# 服务器驱动 UI 系统 - 快速参考

## 核心概念

### 什么是服务器驱动 UI？

服务器通过下发 JSON 格式的 UI Schema，前端根据 Schema 动态渲染界面。

**优势：**
- 🚀 无需发版即可更新 UI
- 🎯 支持 A/B 测试和灰度发布
- 📱 一套代码在 Android/iOS 均可运行
- 🔄 快速响应业务需求

---

## 文件结构

```
shared/src/commonMain/kotlin/com/example/kmpapp/
├── ui/
│   ├── schema/
│   │   └── UITypes.kt              ← UI Schema 数据模型
│   ├── engine/
│   │   └── UIRenderEngine.kt       ← 渲染引擎
│   └── service/
│       └── UIDataService.kt        ← 数据获取服务

androidApp/src/main/java/com/example/kmpapp/android/ui/
└── compose/
    └── ServerDrivenUIRenderer.kt   ← Android 渲染实现
```

---

## 关键类说明

### 1. UIComponent (基础组件)

```kotlin
UIComponent(
    id = "unique_id",
    type = "BUTTON",                    // 组件类型
    props = mapOf("text" to "Click me"), // 属性
    style = UIStyle(...),               // 样式
    children = listOf(...),             // 子组件
    actions = mapOf(                    // 事件处理
        "click" to UIAction(...)
    )
)
```

**常用组件类型:**
| 类型 | 说明 | 常用属性 |
|------|------|--------|
| TEXT | 文本 | text, maxLines |
| BUTTON | 按钮 | text, enabled, variant |
| CARD | 卡片 | elevation, cornerRadius |
| CONTAINER | 容器 | direction (VERTICAL/HORIZONTAL) |
| LIST | 列表 | dataSource, itemTemplate |
| IMAGE | 图片 | url, width, height |
| INPUT | 输入框 | placeholder, inputType |

### 2. UIStyle (样式)

```kotlin
UIStyle(
    color = "#FF0000",           // 文本颜色
    backgroundColor = "#FFFFFF", // 背景色
    fontSize = 16f,              // 字体大小
    fontWeight = "bold",         // 粗细: normal/bold/semibold
    padding = Spacing.all(8f),   // 内边距
    borderRadius = 8f            // 圆角
)
```

### 3. UIAction (事件处理)

```kotlin
UIAction(
    type = "navigate",              // 事件类型
    target = "/pages/detail",       // 目标
    params = mapOf(
        "id" to "123"
    ),
    showLoading = true
)
```

**事件类型:**
- `navigate` - 页面导航
- `api` - API 请求
- `dialog` - 显示对话框
- `toast` - 提示信息
- `custom` - 自定义事件

### 4. UIRenderEngine (渲染引擎)

```kotlin
val engine = UIRenderEngine()

// 解析 JSON 字符串
val page = engine.parseUIPage(jsonString)

// 处理事件
engine.handleAction(action)

// 数据绑定
val boundComponent = engine.bindData(component, dataContext)
```

### 5. UIPage (完整页面)

```kotlin
UIPage(
    id = "home",
    title = "首页",
    rootComponent = UIComponent(...),
    metadata = PageMetadata(
        version = "1.0",
        cacheTime = 300L  // 缓存 5 分钟
    )
)
```

---

## 快速示例

### 示例 1: 简单文本页面 JSON

```json
{
  "id": "welcome",
  "title": "欢迎",
  "rootComponent": {
    "id": "root",
    "type": "CONTAINER",
    "props": { "direction": "VERTICAL" },
    "children": [
      {
        "id": "title",
        "type": "TEXT",
        "props": { "text": "Hello World" },
        "style": {
          "fontSize": 24,
          "fontWeight": "bold",
          "padding": { "top": 16, "left": 16, "right": 16, "bottom": 16 }
        }
      }
    ]
  }
}
```

### 示例 2: 带点击事件的按钮

```json
{
  "id": "action_button",
  "type": "BUTTON",
  "props": {
    "text": "点赞",
    "variant": "primary"
  },
  "actions": {
    "click": {
      "type": "api",
      "method": "POST",
      "target": "/api/posts/123/like",
      "showLoading": true
    }
  }
}
```

### 示例 3: 列表页面

```json
{
  "id": "posts_list",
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
          "binding": { "source": "title" }
        },
        {
          "id": "post_content",
          "type": "TEXT",
          "binding": { "source": "content" }
        }
      ]
    },
    "pageSize": 10,
    "loadMore": true
  }
}
```

### 示例 4: 数据绑定

```kotlin
// 页面中的组件配置
val component = UIComponent(
    id = "username",
    type = "TEXT",
    binding = PropertyBinding(
        source = "user.profile.name",
        fallback = "Unknown"
    )
)

// 渲染时绑定数据
val dataContext = mapOf(
    "user" to mapOf(
        "profile" to mapOf(
            "name" to "张三"
        )
    )
)

val boundComponent = engine.bindData(component, dataContext)
// 最终显示: "张三"
```

---

## 工作流程

### 页面加载流程

```
┌─────────────┐
│ 用户打开页面 │
└──────┬──────┘
       │
       ▼
┌──────────────────┐
│ 请求 UI Schema   │
│ GET /api/pages/{id}
└──────┬───────────┘
       │
       ▼
┌──────────────────────┐
│ 服务器返回 JSON      │
└──────┬───────────────┘
       │
       ▼
┌──────────────────────┐
│ UIRenderEngine 解析  │
└──────┬───────────────┘
       │
       ▼
┌──────────────────────┐
│ Compose/SwiftUI 渲染 │
└──────┬───────────────┘
       │
       ▼
┌──────────────────────┐
│ 页面显示             │
└──────────────────────┘
```

### 事件处理流程

```
┌──────────────────┐
│ 用户点击按钮      │
└──────┬───────────┘
       │
       ▼
┌──────────────────────────┐
│ 触发 UIAction            │
└──────┬───────────────────┘
       │
       ▼
┌──────────────────────────┐
│ engine.handleAction()    │
└──────┬───────────────────┘
       │
       ▼
┌──────────────────────────┐
│ 执行对应操作             │
│ • API 请求               │
│ • 页面导航               │
│ • 显示对话框             │
└──────────────────────────┘
```

---

## 开发检查清单

### Android (Compose) 实现

- [ ] 创建 ViewModel 管理 UI 状态
- [ ] 实现 UIPage 获取逻辑
- [ ] 使用 ServerDrivenUIRenderer 渲染
- [ ] 实现事件监听器处理交互
- [ ] 测试各种组件类型
- [ ] 性能测试和优化

### iOS (SwiftUI) 实现

- [ ] 创建类似的 Renderer
- [ ] 将 UIComponent 映射到 SwiftUI 视图
- [ ] 实现事件处理
- [ ] 测试各种组件类型
- [ ] 性能测试和优化

### 服务器端实现

- [ ] 设计 UI Schema 数据模型
- [ ] 实现 `/api/pages/{id}` 接口
- [ ] 实现列表数据接口
- [ ] 实现 API 动作接口
- [ ] 版本控制和灰度发布
- [ ] 缓存策略

---

## 调试技巧

### 1. 查看原始 JSON

```kotlin
// 打印获取到的 JSON
val json = engine.json.encodeToString<UIPage>(page)
Log.d("UISchema", json)
```

### 2. 验证 JSON 格式

```kotlin
// 在线验证工具
// https://jsonlint.com/

// 或使用 Kotlin 测试
val page = engine.parseUIPage(jsonString)
assert(page != null) { "Invalid JSON" }
```

### 3. 数据绑定调试

```kotlin
// 打印数据上下文
val dataContext = mapOf(
    "user" to mapOf("name" to "张三")
)
Log.d("DataContext", dataContext.toString())

// 逐步绑定并检查
val bound = engine.bindData(component, dataContext)
Log.d("Bound", bound.props.toString())
```

### 4. 事件处理调试

```kotlin
// 添加事件监听器用于调试
engine.addEventListener(object : UIEventListener {
    override fun onEvent(event: UIEvent) {
        Log.d("UIEvent", "Event: ${event.type}, Target: ${event.target}")
    }
})
```

---

## 性能优化建议

| 优化项 | 方法 | 效果 |
|-------|------|------|
| 缓存 | 利用 PageMetadata.cacheTime | 减少网络请求 |
| 列表优化 | 虚拟滚动、懒加载 | 减少内存占用 |
| 数据压缩 | gzip、增量更新 | 减少传输量 |
| 渲染优化 | Compose/SwiftUI 优化 | 提高渲染速度 |
| CDN | 资源分发网络 | 加快加载速度 |

---

## 常见错误

### 1. 组件类型不支持

```
❌ 错误: "Unknown component: XYZ"

✅ 解决:
- 检查 ComponentType 中是否有该类型
- 在 RenderComponent 中实现对应的 Render 函数
```

### 2. 数据绑定失败

```
❌ 错误: 显示为空或默认值

✅ 解决:
- 检查 PropertyBinding 中的 source 是否正确
- 验证 dataContext 中是否包含该数据
- 使用 fallback 提供默认值
```

### 3. 事件不响应

```
❌ 错误: 点击按钮无反应

✅ 解决:
- 检查 UIAction 的 type 是否正确
- 验证 EventListener 是否已注册
- 查看事件处理回调是否实现
```

---

## 扩展资源

- 📖 完整架构文档: `ARCHITECTURE.md`
- 📝 UI Schema 示例: 本文档中的快速示例
- 🔗 相关代码:
  - `UITypes.kt` - 数据模型
  - `UIRenderEngine.kt` - 渲染引擎
  - `ServerDrivenUIRenderer.kt` - Compose 实现
  - `UIDataService.kt` - 数据服务

---

## 快速开始步骤

1. **理解核心概念**
   - UI Schema = JSON 描述的 UI
   - UIComponent = 最小可渲染单元

2. **查看示例**
   - 本文档中的 JSON 示例
   - `UITypes.kt` 中的数据结构

3. **实现渲染器**
   - Android: 在 Compose 中实现各组件的渲染逻辑
   - iOS: 在 SwiftUI 中实现对应的视图

4. **集成服务**
   - 使用 UIDataService 获取 UI Schema
   - 使用 UIRenderEngine 解析和处理

5. **测试和优化**
   - 测试各种 UI 组件
   - 性能测试和优化

---

**需要帮助?**

查看 ARCHITECTURE.md 了解详细设计细节。
