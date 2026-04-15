import Foundation
import shared

class AppViewModel: ObservableObject {
    @Published var selectedTabIndex: Int = 0
    @Published var selectedPost: Post?
    @Published var posts: [Post] = []
    
    init() {
        loadPosts()
    }
    
    private func loadPosts() {
        posts = PostRepository().getPosts()
    }
    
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
