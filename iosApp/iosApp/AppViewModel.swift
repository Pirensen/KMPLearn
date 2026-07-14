import Foundation
import shared

class AppViewModel: ObservableObject {
    @Published var selectedTabIndex: Int = 0
    @Published var selectedPost: Post?
    @Published var posts: [Post] = []
    
    // MARK: - 初始化
    
    init() {
        loadPosts()
    }
    
    private func loadPosts() {
        posts = PostRepository().getPosts()
    }
    
    // MARK: - 基础方法
    
    func selectTab(index: Int) {
        selectedTabIndex = index
    }
    
    func selectPost(post: Post) {
        selectedPost = post
        selectedTabIndex = 1
    }
    
    func logout() {
        selectedTabIndex = 0
        selectedPost = nil
    }
}
