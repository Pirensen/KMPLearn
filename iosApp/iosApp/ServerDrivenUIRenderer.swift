import SwiftUI
import shared

// MARK: - 颜色解析工具

/// 将十六进制颜色字符串转换为 SwiftUI Color
private func parseColor(_ hex: String) -> Color {
    var hex = hex.trimmingCharacters(in: .whitespacesAndNewlines).uppercased()
    if hex.hasPrefix("#") { hex.removeFirst() }

    var rgb: UInt64 = 0
    Scanner(string: hex).scanHexInt64(&rgb)

    let r = Double((rgb >> 16) & 0xFF) / 255.0
    let g = Double((rgb >> 8) & 0xFF) / 255.0
    let b = Double(rgb & 0xFF) / 255.0

    return Color(red: r, green: g, blue: b)
}

/// 从 UIStyle.padding 转为 SwiftUI EdgeInsets
private func edgeInsets(from spacing: Spacing?) -> EdgeInsets {
    guard let s = spacing else { return EdgeInsets() }
    return EdgeInsets(
        top: CGFloat(s.top),
        leading: CGFloat(s.left),
        bottom: CGFloat(s.bottom),
        trailing: CGFloat(s.right)
    )
}

// MARK: - Props 取值辅助

/// 从 UIComponent.props 安全获取字符串值
private func propString(_ props: [String: Any]?, _ key: String, default: String = "") -> String {
    guard let value = props?[key] else { return `default` }
    return value as? String ?? String(describing: value)
}

/// 从 UIComponent.props 安全获取布尔值
private func propBool(_ props: [String: Any]?, _ key: String, default: Bool = false) -> Bool {
    guard let value = props?[key] else { return `default` }
    return (value as? Bool) ?? (propString(props, key) == "true")
}

/// 从 UIComponent.props 安全获取 Float 值
private func propFloat(_ props: [String: Any]?, _ key: String, default: Float = 0) -> Float {
    guard let value = props?[key] else { return `default` }
    if let f = value as? Float { return f }
    if let d = value as? Double { return Float(d) }
    if let i = value as? Int { return Float(i) }
    return Float(propString(props, key)) ?? `default`
}

/// 从 props 安全获取字典（将 Kotlin Map 桥接为 Swift 字典）
private func propDict(_ value: Any?) -> [String: Any]? {
    guard let value = value else { return nil }
    if let dict = value as? [String: Any] { return dict }
    // Kotlin Map 桥接后可能为 NSDictionary
    if let nsDict = value as? NSDictionary {
        return nsDict as? [String: Any]
    }
    return nil
}

// MARK: - iOS UIEventListener 实现

/// 实现了 shared 模块 UIEventListener 协议的事件处理器
class iOSUIEventListener: UIEventListener {

    var onNavigateAction: ((String, [String: String]) -> Void)?
    var onApiCallAction: ((String, String, [String: String]?, [String: String]?) -> Void)?
    var onShowDialogAction: ((String, String) -> Void)?
    var onShowToastAction: ((String, Int32) -> Void)?
    var onCustomActionAction: ((String, [String: String]?) -> Void)?

    // UIEventListener 在 KMP 中导出为 protocol，不能用 override
    // 使用 shared.UIEvent 避免与 UIKit.UIEvent 冲突
    @objc func onEvent(event: shared.UIEvent) {}

    @objc func onNavigate(target: String, params: [String: String]) {
        onNavigateAction?(target, params)
    }

    @objc func onApiCall(method: String, url: String, params: [String: String]?, headers: [String: String]?) {
        onApiCallAction?(method, url, params, headers)
    }

    @objc func onShowDialog(title: String, message: String) {
        onShowDialogAction?(title, message)
    }

    @objc func onShowToast(message: String, duration: Int32) {
        onShowToastAction?(message, duration)
    }

    @objc func onCustomAction(type: String, params: [String: String]?) {
        onCustomActionAction?(type, params)
    }
}

// MARK: - 入口组件

/// iOS SwiftUI 实现的通用 SDUI 渲染器
/// 对齐 Android 的 ServerDrivenUIRenderer (Compose)
struct ServerDrivenUIRenderer: View {
    let component: UIComponent
    let engine: UIRenderEngine
    let dataContext: [String: Any]

    init(component: UIComponent, engine: UIRenderEngine, dataContext: [String: Any] = [:]) {
        self.component = component
        self.engine = engine
        self.dataContext = dataContext
    }

    var body: some View {
        let bound = engine.bindData(component: component, dataContext: dataContext)
        RenderComponentView(component: bound, engine: engine)
    }
}

// MARK: - 组件分发

/// 根据 component.type 分发到对应的渲染 View
private struct RenderComponentView: View {
    let component: UIComponent
    let engine: UIRenderEngine

    init(component: UIComponent, engine: UIRenderEngine) {
        self.component = component
        self.engine = engine
    }

    var body: some View {
        if component.visible {
            switch component.type {
            case "CONTAINER": RenderContainerView(component: component, engine: engine)
            case "TEXT":      RenderTextView(component: component)
            case "BUTTON":    RenderButtonView(component: component, engine: engine)
            case "CARD":      RenderCardView(component: component, engine: engine)
            case "IMAGE":     RenderImageView(component: component)
            case "INPUT":     RenderInputView(component: component, engine: engine)
            case "LIST":      RenderListView(component: component, engine: engine)
            case "DIVIDER":   RenderDividerView(component: component)
            case "SPACER":    RenderSpacerView(component: component)
            default:          RenderPlaceholderView(type: component.type)
            }
        }
    }
}

// MARK: - 各组件渲染实现

/// CONTAINER → VStack / HStack
private struct RenderContainerView: View {
    let component: UIComponent
    let engine: UIRenderEngine

    var body: some View {
        let direction = propString(component.props, "direction", default: "VERTICAL")
        let bgColor: Color? = {
            guard let bg = component.style?.backgroundColor else { return nil }
            return parseColor(bg)
        }()
        let padding = edgeInsets(from: component.style?.padding)

        Group {
            if direction == "HORIZONTAL" {
                HStack(spacing: 0) {
                    ForEach(Array(component.children.enumerated()), id: \.offset) { _, child in
                        RenderComponentView(component: child, engine: engine)
                    }
                }
            } else {
                VStack(spacing: 0) {
                    ForEach(Array(component.children.enumerated()), id: \.offset) { _, child in
                        RenderComponentView(component: child, engine: engine)
                    }
                }
            }
        }
        .background(bgColor ?? Color.clear)
        .padding(padding)
    }
}

/// TEXT → SwiftUI Text
private struct RenderTextView: View {
    let component: UIComponent

    var body: some View {
        let text = propString(component.props, "text", default: "Text")
        let maxLines = Int(propFloat(component.props, "maxLines", default: Float(Int.max)))
        let padding = edgeInsets(from: component.style?.padding)

        Text(text)
            .font(.system(
                size: CGFloat(component.style?.fontSize ?? 14),
                weight: swiftUIWeight(from: component.style?.fontWeight)
            ))
            .foregroundColor(
                component.style?.color.map { parseColor($0) } ?? Color.primary
            )
            .multilineTextAlignment(swiftUIAlignment(from: component.style?.textAlign))
            .lineLimit(maxLines == Int.max ? nil : maxLines)
            .lineSpacing(CGFloat(component.style?.lineHeight ?? 0))
            .frame(maxWidth: .infinity, alignment: swiftUIFrameAlignment(from: component.style?.textAlign))
            .padding(padding)
    }
}

/// BUTTON → SwiftUI Button
private struct RenderButtonView: View {
    let component: UIComponent
    let engine: UIRenderEngine

    var body: some View {
        let text = propString(component.props, "text", default: "Button")
        let enabled = propBool(component.props, "enabled", default: true)
        let variant = propString(component.props, "variant", default: "primary")

        // 根据 variant 决定按钮样式
        let colors = buttonColors(for: variant)

        Button(action: {
            // 取出 "click" 事件并交给引擎处理
            if let action = component.actions["click"] as? shared.UIAction {
                engine.handleAction(action: action, context: [:])
            }
        }) {
            Text(text)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 10)
        }
        .disabled(!enabled)
        .frame(maxWidth: .infinity, maxHeight: 40)
        .padding(.horizontal, 8)
        .background(colors.background)
        .foregroundColor(colors.foreground)
        .cornerRadius(8)
        .overlay(
            RoundedRectangle(cornerRadius: 8)
                .stroke(colors.border, lineWidth: variant == "secondary" ? 1 : 0)
        )
    }
}

/// CARD → 卡片容器（带阴影+圆角的 VStack）
private struct RenderCardView: View {
    let component: UIComponent
    let engine: UIRenderEngine

    var body: some View {
        let elevation = propFloat(component.props, "elevation", default: 4)
        let cornerRadius = propFloat(component.props, "cornerRadius", default: 8)

        VStack(spacing: 0) {
            ForEach(Array(component.children.enumerated()), id: \.offset) { _, child in
                RenderComponentView(component: child, engine: engine)
            }
        }
        .padding(12)
        .frame(maxWidth: .infinity)
        .background(Color(.systemBackground))
        .cornerRadius(CGFloat(cornerRadius))
        .shadow(radius: CGFloat(elevation))
        .padding(8)
    }
}

/// IMAGE → AsyncImage
private struct RenderImageView: View {
    let component: UIComponent

    var body: some View {
        let url = propString(component.props, "url")
        let width = CGFloat(propFloat(component.props, "width", default: 100))
        let height = CGFloat(propFloat(component.props, "height", default: 100))

        if let imageUrl = URL(string: url), !url.isEmpty {
            AsyncImage(url: imageUrl) { phase in
                switch phase {
                case .success(let image):
                    image
                        .resizable()
                        .aspectRatio(contentMode: .fill)
                        .frame(width: width, height: height)
                        .clipped()
                case .failure:
                    placeholderImage(width: width, height: height)
                case .empty:
                    ProgressView()
                        .frame(width: width, height: height)
                @unknown default:
                    placeholderImage(width: width, height: height)
                }
            }
        } else {
            placeholderImage(width: width, height: height)
        }
    }

    private func placeholderImage(width: CGFloat, height: CGFloat) -> some View {
        Rectangle()
            .fill(Color.gray.opacity(0.2))
            .frame(width: width, height: height)
            .overlay(Image(systemName: "photo").foregroundColor(.gray))
    }
}

/// INPUT → TextField
private struct RenderInputView: View {
    let component: UIComponent
    let engine: UIRenderEngine

    @State private var text: String = ""

    var body: some View {
        let placeholder = propString(component.props, "placeholder", default: "请输入")
        let multiline = propBool(component.props, "multiline", default: false)

        Group {
            if multiline {
                TextEditor(text: $text)
                    .frame(minHeight: 100)
            } else {
                TextField(placeholder, text: $text)
            }
        }
        .padding(10)
        .background(Color(.systemGray6))
        .cornerRadius(8)
        .padding(.horizontal, 8)
    }
}

/// LIST → ScrollView 内嵌列表
private struct RenderListView: View {
    let component: UIComponent
    let engine: UIRenderEngine

    var body: some View {
        let listBinding = component.listBinding

        if let binding = listBinding {
            // 有 listBinding：使用 itemTemplate 渲染占位项（对齐 Android 的 LazyColumn + items(5)）
            ScrollView {
                LazyVStack(spacing: 0) {
                    ForEach(0..<5, id: \.self) { _ in
                        RenderComponentView(component: binding.itemTemplate, engine: engine)
                    }
                }
            }
        } else {
            // 无 listBinding：直接渲染 children
            ScrollView {
                LazyVStack(spacing: 0) {
                    ForEach(Array(component.children.enumerated()), id: \.offset) { _, child in
                        RenderComponentView(component: child, engine: engine)
                    }
                }
            }
        }
    }
}

/// DIVIDER → Divider
private struct RenderDividerView: View {
    let component: UIComponent

    var body: some View {
        Divider()
            .padding(.horizontal, 8)
    }
}

/// SPACER → Spacer
private struct RenderSpacerView: View {
    let component: UIComponent

    var body: some View {
        let height = CGFloat(propFloat(component.props, "height", default: 8))
        Spacer()
            .frame(height: height)
    }
}

/// 兜底占位：未知组件类型
private struct RenderPlaceholderView: View {
    let type: String

    var body: some View {
        ZStack {
            Rectangle()
                .fill(Color.gray.opacity(0.2))
                .frame(maxWidth: .infinity, minHeight: 100)
            Text("Unknown component: \(type)")
                .foregroundColor(.gray)
        }
        .padding(8)
    }
}

// MARK: - 样式映射工具

/// Kotlin fontWeight 字符串 → SwiftUI Font.Weight
private func swiftUIWeight(from weight: String?) -> Font.Weight {
    switch weight {
    case "bold":     return .bold
    case "semibold": return .semibold
    case "medium":   return .medium
    case "light":    return .light
    default:         return .regular
    }
}

/// Kotlin textAlign 字符串 → SwiftUI TextAlignment
private func swiftUIAlignment(from align: String?) -> TextAlignment {
    switch align {
    case "center": return .center
    case "end":    return .trailing
    default:       return .leading
    }
}

/// Kotlin textAlign 字符串 → SwiftUI frame alignment
private func swiftUIFrameAlignment(from align: String?) -> SwiftUI.Alignment {
    switch align {
    case "center": return .center
    case "end":    return .trailing
    default:       return .leading
    }
}

/// 按钮 variant → 颜色方案
private struct ButtonColorScheme {
    let background: Color
    let foreground: Color
    let border: Color
}

private func buttonColors(for variant: String) -> ButtonColorScheme {
    switch variant {
    case "secondary":
        return ButtonColorScheme(
            background: Color.clear,
            foreground: Color.accentColor,
            border: Color.accentColor
        )
    case "danger":
        return ButtonColorScheme(
            background: Color(red: 1.0, green: 0.42, blue: 0.42), // #FF6B6B
            foreground: Color.white,
            border: Color.clear
        )
    default: // primary
        return ButtonColorScheme(
            background: Color.accentColor,
            foreground: Color.white,
            border: Color.clear
        )
    }
}
