package com.example.kmpapp.model

data class User(
    val id: String,
    val username: String,
    val avatar: String,
    val bio: String = ""
)
