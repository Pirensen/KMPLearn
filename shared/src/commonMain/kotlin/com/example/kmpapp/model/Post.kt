package com.example.kmpapp.model

/**
 * 社区帖子数据模型
 */
data class Post(
    val id: String,
    val title: String,
    val content: String,
    val avatar: String,
    val author: String,
    val timestamp: String,
    val likes: Int = 0,
    val comments: Int = 0,
    val shares: Int = 0,
    val tags: List<String> = emptyList(),
    val isLiked: Boolean = false,
    val isCollected: Boolean = false
)
