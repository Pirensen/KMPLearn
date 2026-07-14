import SwiftUI
import shared

/// SDUI 演示页面 - 展示 ServerDrivenUIRenderer 的完整用法
/// 数据来源：PostRepository，通过 PostSDUIMapper 映射为 UIPage Schema。
/// 对齐 Android 的 SDUIDemoScreen，共享同一套映射逻辑与渲染 Schema。
struct SDUIDemoView: View {
    @StateObject private var sduiViewModel = SDUIDemoViewModel()

    var body: some View {
        Group {
            switch sduiViewModel.state {
            case .loading:
                VStack(spacing: 16) {
                    ProgressView()
                        .scaleEffect(1.5)
                    Text("加载 SDUI 页面中...")
                        .font(.system(size: 14))
                        .foregroundColor(.gray)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background(Color(.systemGroupedBackground))

            case .success(let page):
                // 核心：将 UIPage 的根组件交给通用渲染器
                ScrollView {
                    ServerDrivenUIRenderer(
                        component: page.rootComponent,
                        engine: sduiViewModel.engine,
                        dataContext: sduiViewModel.dataContext
                    )
                    .frame(maxWidth: .infinity)
                }
                .refreshable {
                    sduiViewModel.refresh()
                }

            case .error(let message):
                VStack(spacing: 16) {
                    Image(systemName: "exclamationmark.triangle")
                        .font(.system(size: 48))
                        .foregroundColor(.orange)
                    Text("加载失败")
                        .font(.system(size: 18, weight: .semibold))
                    Text(message)
                        .font(.system(size: 14))
                        .foregroundColor(.gray)
                        .multilineTextAlignment(.center)
                        .padding(.horizontal, 32)
                    Button("重试") {
                        sduiViewModel.retry()
                    }
                    .buttonStyle(.bordered)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background(Color(.systemGroupedBackground))
            }
        }
        .navigationTitle("SDUI 演示")
        .navigationBarTitleDisplayMode(.inline)
        .onAppear {
            sduiViewModel.retry()
        }
    }
}

/// SDUI 演示 ViewModel
class SDUIDemoViewModel: ObservableObject {
    @Published var state: State = .loading

    enum State {
        case loading
        case success(UIPage)
        case error(String)
    }

    let engine: UIRenderEngine
    let dataContext: [String: Any]

    private let eventListener: iOSUIEventListener

    init() {
        self.engine = UIRenderEngine()
        self.eventListener = iOSUIEventListener()
        self.dataContext = [:]

        setupEventListeners()
    }

    private func setupEventListeners() {
        engine.addEventListener(listener: eventListener)

        eventListener.onNavigateAction = { target, params in
            print("[SDUI] Navigate to: \(target), params: \(params)")
        }

        eventListener.onShowToastAction = { message, duration in
            print("[SDUI] Toast: \(message)")
        }

        eventListener.onShowDialogAction = { title, message in
            print("[SDUI] Dialog: \(title) - \(message)")
        }

        eventListener.onCustomActionAction = { type, params in
            print("[SDUI] CustomAction: \(type), params: \(params ?? [:])")
        }
    }

    func retry() {
        state = .loading

        // 延迟模拟网络请求，然后从 PostRepository 取数据并映射为 UIPage
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { [weak self] in
            guard let self = self else { return }
            let posts = PostRepository().getPosts()
            let page = PostSDUIMapper().buildPostListPage(posts: posts)
            self.state = .success(page)
        }
    }

    func refresh() {
        retry()
    }
}

#Preview {
    NavigationStack {
        SDUIDemoView()
    }
}
