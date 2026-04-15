import SwiftUI
import shared

struct CommunityView: View {
    @ObservedObject var viewModel: AppViewModel
    
    var body: some View {
        if let post = viewModel.selectedPost {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    // 作者信息
                    HStack(spacing: 12) {
                        Circle()
                            .fill(Color.blue.opacity(0.5))
                            .frame(width: 50, height: 50)
                            .overlay(
                                Text("A")
                                    .font(.system(size: 24, weight: .bold))
                                    .foregroundColor(.white)
                            )
                        
                        VStack(alignment: .leading, spacing: 4) {
                            Text(post.author)
                                .font(.system(size: 16, weight: .semibold))
                            Text(post.timestamp)
                                .font(.system(size: 13))
                                .foregroundColor(.gray)
                        }
                        
                        Spacer()
                    }
                    .padding(.horizontal)
                    .padding(.top)
                    
                    Divider()
                    
                    // 标题
                    Text(post.title)
                        .font(.system(size: 18, weight: .bold))
                        .padding(.horizontal)
                    
                    // 完整内容
                    Text(post.content)
                        .font(.system(size: 15))
                        .lineSpacing(1.5)
                        .padding(.horizontal)
                    
                    Divider()
                    
                    // Tags
                    VStack(alignment: .leading, spacing: 8) {
                        Text("标签")
                            .font(.system(size: 14, weight: .semibold))
                            .padding(.horizontal)
                        
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 8) {
                                ForEach(post.tags, id: \.self) { tag in
                                    Text(tag)
                                        .font(.system(size: 13))
                                        .padding(.horizontal, 10)
                                        .padding(.vertical, 6)
                                        .background(Color.blue.opacity(0.1))
                                        .cornerRadius(4)
                                }
                            }
                            .padding(.horizontal)
                        }
                    }
                    
                    Divider()
                    
                    // 统计信息
                    VStack(alignment: .leading, spacing: 12) {
                        Text("互动")
                            .font(.system(size: 14, weight: .semibold))
                            .padding(.horizontal)
                        
                        HStack(spacing: 20) {
                            VStack(alignment: .center, spacing: 4) {
                                Text("\(post.likes)")
                                    .font(.system(size: 16, weight: .semibold))
                                Text("赞")
                                    .font(.system(size: 12))
                                    .foregroundColor(.gray)
                            }
                            
                            VStack(alignment: .center, spacing: 4) {
                                Text("\(post.comments)")
                                    .font(.system(size: 16, weight: .semibold))
                                Text("评论")
                                    .font(.system(size: 12))
                                    .foregroundColor(.gray)
                            }
                            
                            VStack(alignment: .center, spacing: 4) {
                                Text("\(post.shares)")
                                    .font(.system(size: 16, weight: .semibold))
                                Text("分享")
                                    .font(.system(size: 12))
                                    .foregroundColor(.gray)
                            }
                            
                            Spacer()
                        }
                        .padding(.horizontal)
                    }
                    
                    Divider()
                    
                    // 操作按钮
                    HStack(spacing: 12) {
                        Button(action: {}) {
                            HStack {
                                Image(systemName: "hand.thumbsup")
                                Text("赞")
                            }
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 10)
                            .foregroundColor(.blue)
                            .border(Color.blue, width: 1)
                        }
                        
                        Button(action: {}) {
                            HStack {
                                Image(systemName: "bubble.right")
                                Text("评论")
                            }
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 10)
                            .foregroundColor(.blue)
                            .border(Color.blue, width: 1)
                        }
                        
                        Button(action: {}) {
                            HStack {
                                Image(systemName: "paperplane")
                                Text("分享")
                            }
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 10)
                            .foregroundColor(.blue)
                            .border(Color.blue, width: 1)
                        }
                    }
                    .padding()
                    
                    Spacer()
                }
            }
            .navigationTitle("社区")
            .navigationBarTitleDisplayMode(.inline)
        } else {
            VStack {
                Text("未选择帖子")
                    .font(.system(size: 16))
                    .foregroundColor(.gray)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(Color(.systemBackground))
        }
    }
}

#Preview {
    let viewModel = AppViewModel()
    viewModel.selectedPost = viewModel.posts.first
    return CommunityView(viewModel: viewModel)
}
