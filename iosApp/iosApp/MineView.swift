import SwiftUI
import shared

struct MineView: View {
    @ObservedObject var viewModel: AppViewModel
    
    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                // 用户信息头部
                VStack(spacing: 16) {
                    Circle()
                        .fill(Color.blue.opacity(0.5))
                        .frame(width: 80, height: 80)
                        .overlay(
                            Text("用户")
                                .font(.system(size: 24, weight: .bold))
                                .foregroundColor(.white)
                        )
                    
                    VStack(spacing: 8) {
                        Text("用户昵称")
                            .font(.system(size: 18, weight: .semibold))
                        
                        Text("user@example.com")
                            .font(.system(size: 14))
                            .foregroundColor(.gray)
                    }
                }
                .padding(.vertical, 24)
                .frame(maxWidth: .infinity)
                .background(Color(.systemGray6))
                
                List {
                    Section {
                        NavigationLink(destination: Text("编辑资料")) {
                            Label("编辑资料", systemImage: "pencil")
                        }
                        
                        NavigationLink(destination: Text("我的帖子")) {
                            Label("我的帖子", systemImage: "doc.text")
                        }
                        
                        NavigationLink(destination: Text("我的收藏")) {
                            Label("我的收藏", systemImage: "heart")
                        }
                    } header: {
                        Text("我的")
                    }
                    
                    Section {
                        NavigationLink(destination: Text("账号设置")) {
                            Label("账号设置", systemImage: "gear")
                        }
                        
                        NavigationLink(destination: Text("隐私设置")) {
                            Label("隐私设置", systemImage: "lock")
                        }
                        
                        NavigationLink(destination: Text("帮助与反馈")) {
                            Label("帮助与反馈", systemImage: "questionmark.circle")
                        }
                    } header: {
                        Text("设置")
                    }
                    
                    Section {
                        Button(action: {
                            viewModel.logout()
                        }) {
                            HStack {
                                Spacer()
                                Text("退出登录")
                                    .foregroundColor(.red)
                                Spacer()
                            }
                        }
                    }
                }
                .listStyle(.insetGrouped)
            }
            .navigationTitle("我的")
            .navigationBarTitleDisplayMode(.inline)
        }
    }
}

#Preview {
    MineView(viewModel: AppViewModel())
}
