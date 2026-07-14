import SwiftUI
import shared

struct ContentView: View {
	@StateObject private var viewModel = AppViewModel()

	var body: some View {
		TabView(selection: $viewModel.selectedTabIndex) {
			HomeView(viewModel: viewModel)
				.tabItem {
					Label("首页", systemImage: "house.fill")
				}
				.tag(0)
			
			CommunityView(viewModel: viewModel)
				.tabItem {
					Label("社区", systemImage: "person.2.fill")
				}
				.tag(1)

			// SDUI 演示：展示通用渲染器能力
			NavigationStack {
				SDUIDemoView()
			}
			.tabItem {
				Label("SDUI", systemImage: "square.grid.3x3.topleft.filled")
			}
			.tag(2)

			MineView(viewModel: viewModel)
				.tabItem {
					Label("我的", systemImage: "person.fill")
				}
				.tag(3)
		}
	}
}

struct ContentView_Previews: PreviewProvider {
	static var previews: some View {
		ContentView()
	}
}