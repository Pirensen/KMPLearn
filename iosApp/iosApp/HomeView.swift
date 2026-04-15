import SwiftUI
import shared

struct HomeView: View {
    @ObservedObject var viewModel: AppViewModel
    
    var body: some View {
        NavigationStack {
            List(viewModel.posts, id: \.id) { post in
                NavigationLink(destination: CommunityView(viewModel: viewModel)) {
                    VStack(alignment: .leading, spacing: 8) {
                        // 头部：avatar + author info
                        HStack(spacing: 10) {
                            Circle()
                                .fill(Color.blue.opacity(0.5))
                                .frame(width: 40, height: 40)
                                .overlay(
                                    Text("A")
                                        .font(.system(size: 18, weight: .bold))
                                        .foregroundColor(.white)
                                )
                            
                            VStack(alignment: .leading, spacing: 2) {
                                Text(post.author)
                                    .font(.system(size: 14, weight: .semibold))
                                Text(post.timestamp)
                                    .font(.system(size: 12))
                                    .foregroundColor(.gray)
                            }
                            
                            Spacer()
                        }
                        
                        // 标题
                        Text(post.title)
                            .font(.system(size: 16, weight: .semibold))
                            .lineLimit(2)
                        
                        // 内容预览
                        Text(post.content)
                            .font(.system(size: 14))
                            .foregroundColor(.secondary)
                            .lineLimit(2)
                        
                        // Tags
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 6) {
                                ForEach(post.tags, id: \.self) { tag in
                                    Text(tag)
                                        .font(.system(size: 12))
                                        .padding(.horizontal, 8)
                                        .padding(.vertical, 4)
                                        .background(Color.gray.opacity(0.1))
                                        .cornerRadius(4)
                                }
                            }
                        }
                        
                        // 统计信息
                        HStack(spacing: 16) {
                            HStack(spacing: 4) {
                                Image(systemName: "hand.thumbsup")
                                Text("\(post.likes)")
                                    .font(.system(size: 12))
                            }
                            
                            HStack(spacing: 4) {
                                Image(systemName: "bubble.right")
                                Text("\(post.comments)")
                                    .font(.system(size: 12))
                            }
                            
                            HStack(spacing: 4) {
                                Image(systemName: "paperplane")
                                Text("\(post.shares)")
                                    .font(.system(size: 12))
                            }
                            
                            Spacer()
                        }
                        .font(.system(size: 12))
                        .foregroundColor(.gray)
                    }
                    .padding(.vertical, 8)
                }
                .onTapGesture {
                    viewModel.selectPost(post: post)
                }
            }
            .listStyle(.plain)
            .navigationTitle("首页")
        }
    }
}

#Preview {
    HomeView(viewModel: AppViewModel())
}
