package com.example.kmpapp.android.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.kmpapp.model.Post
import com.example.kmpapp.repository.PostRepository

class AppViewModel {
    var selectedTabIndex by mutableIntStateOf(0)
        private set
    
    var selectedPost by mutableStateOf<Post?>(null)
        private set
    
    var posts by mutableStateOf<List<Post>>(emptyList())
        private set
    
    init {
        loadPosts()
    }
    
    private fun loadPosts() {
        posts = PostRepository.getPosts()
    }
    
    fun selectTab(index: Int) {
        selectedTabIndex = index
    }
    
    fun selectPost(post: Post) {
        selectedPost = post
        selectedTabIndex = 1
    }
    
    fun logout() {
        // TODO: 实现退出登录逻辑
        selectedTabIndex = 0
        selectedPost = null
    }
}
