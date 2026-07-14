package com.example.kmpapp.repository

import com.example.kmpapp.model.Post

object PostRepository {
    fun getPosts(): List<Post> {
        return listOf(
            Post(
                id = "1",
                title = "Kotlin Multiplatform 入门指南",
                content = "介绍如何快速开始使用 KMP 开发跨平台应用...",
                avatar = "👤",
                author = "张三",
                timestamp = "2 小时前",
                likes = 128,
                comments = 24,
                shares = 12,
                tags = listOf("Kotlin", "Multiplatform", "教程"),
                isLiked = false,
                isCollected = false
            ),
            Post(
                id = "2",
                title = "Compose UI 最佳实践",
                content = "分享在 Jetpack Compose 中实现高效 UI 的技巧...",
                avatar = "👨",
                author = "李四",
                timestamp = "4 小时前",
                likes = 89,
                comments = 15,
                shares = 8,
                tags = listOf("Compose", "UI", "最佳实践"),
                isLiked = false,
                isCollected = false
            ),
            Post(
                id = "3",
                title = "移动应用性能优化",
                content = "如何优化应用的内存使用和启动速度...",
                avatar = "👩",
                author = "王五",
                timestamp = "6 小时前",
                likes = 256,
                comments = 42,
                shares = 34,
                tags = listOf("性能", "优化", "内存"),
                isLiked = false,
                isCollected = false
            ),
            Post(
                id = "4",
                title = "数据库最佳实践",
                content = "讨论在移动应用中合理使用本地数据库...",
                avatar = "👤",
                author = "赵六",
                timestamp = "8 小时前",
                likes = 145,
                comments = 31,
                shares = 18,
                tags = listOf("数据库", "SQLite", "Room"),
                isLiked = false,
                isCollected = false
            ),
            Post(
                id = "5",
                title = "网络请求处理",
                content = "如何正确处理网络请求和错误重试机制...",
                avatar = "👨",
                author = "孙111",
                timestamp = "10 小时前",
                likes = 98,
                comments = 19,
                shares = 11,
                tags = listOf("网络", "Retrofit", "错误处理"),
                isLiked = false,
                isCollected = false
            )
        )
    }
    
    fun getPostById(id: String): Post? {
        return getPosts().find { it.id == id }
    }
}
