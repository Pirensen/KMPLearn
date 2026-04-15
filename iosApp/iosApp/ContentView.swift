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
			
			MineView(viewModel: viewModel)
				.tabItem {
					Label("我的", systemImage: "person.fill")
				}
				.tag(2)
		}
	}
}

struct ContentView_Previews: PreviewProvider {
	static var previews: some View {
		ContentView()
	}
}