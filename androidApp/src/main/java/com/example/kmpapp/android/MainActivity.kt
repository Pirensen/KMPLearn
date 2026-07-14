package com.example.kmpapp.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.kmpapp.android.viewmodel.AppViewModel
import com.example.kmpapp.android.ui.screen.HomeScreen
import com.example.kmpapp.android.ui.screen.CommunityScreen
import com.example.kmpapp.android.ui.screen.MineScreen
import com.example.kmpapp.android.ui.screen.SDUIDemoScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainApp()
                }
            }
        }
    }
}

@Composable
fun MainApp() {
    val viewModel = remember { AppViewModel() }
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "首页") },
                    label = { Text("首页") },
                    selected = viewModel.selectedTabIndex == 0,
                    onClick = { viewModel.selectTab(0) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Notifications, contentDescription = "社区") },
                    label = { Text("社区") },
                    selected = viewModel.selectedTabIndex == 1,
                    onClick = { viewModel.selectTab(1) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "SDUI") },
                    label = { Text("SDUI") },
                    selected = viewModel.selectedTabIndex == 2,
                    onClick = { viewModel.selectTab(2) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = "我的") },
                    label = { Text("我的") },
                    selected = viewModel.selectedTabIndex == 3,
                    onClick = { viewModel.selectTab(3) }
                )
            }
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (viewModel.selectedTabIndex) {
                0 -> HomeScreen(
                    onPostClick = { post ->
                        viewModel.selectPost(post)
                    }
                )
                1 -> CommunityScreen(selectedPost = viewModel.selectedPost)
                2 -> SDUIDemoScreen()
                3 -> MineScreen(
                    onLogout = {
                        viewModel.logout()
                    }
                )
            }
        }
    }
}

@Preview
@Composable
fun DefaultPreview() {
    MyApplicationTheme {
        MainApp()
    }
}
