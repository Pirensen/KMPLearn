package com.example.kmpapp.android.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kmpapp.model.Post

@Composable
fun CommunityScreen(selectedPost: Post?) {
    if (selectedPost != null) {
        CommunityDetail(post = selectedPost)
    } else {
        CommunityEmpty()
    }
}

@Composable
fun CommunityEmpty() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "点击首页的帖子查看详情",
            fontSize = 16.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun CommunityDetail(post: Post) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // 作者信息
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFF6200EE), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = post.avatar,
                    fontSize = 32.sp,
                    color = Color.White
                )
            }
            
            Column(
                modifier = Modifier.padding(start = 12.dp)
            ) {
                Text(
                    text = post.author,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = post.timestamp,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
        
        Divider(color = Color.LightGray)
        
        // 标题
        Text(
            text = post.title,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier.padding(16.dp)
        )
        
        // 标签
        if (post.tags.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(post.tags) { tag ->
                    Surface(
                        modifier = Modifier,
                        color = Color(0xFFF0F0F0),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "#$tag",
                            fontSize = 12.sp,
                            color = Color(0xFF6200EE),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
        
        // 内容
        Text(
            text = post.content,
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
        
        // 详细内容
        Text(
            text = "这是一篇详细的社区帖子内容。用户可以在这里查看完整的文章、参与讨论、分享观点。支持点赞、评论、分享等互动功能。",
            fontSize = 14.sp,
            color = Color.DarkGray,
            lineHeight = 20.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
        
        Divider(
            modifier = Modifier.padding(16.dp),
            color = Color.LightGray
        )
        
        // 统计信息
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = post.likes.toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "点赞",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = post.comments.toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "评论",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = post.shares.toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "分享",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
        
        Divider(
            modifier = Modifier.padding(16.dp),
            color = Color.LightGray
        )
        
        // 互动按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                onClick = {}
            ) {
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = "点赞",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("点赞")
            }
            
            OutlinedButton(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                onClick = {}
            ) {
                Text("💬 评论")
            }
            
            OutlinedButton(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                onClick = {}
            ) {
                Text("📤 分享")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}
