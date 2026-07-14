package com.example.kmpapp.android.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kmpapp.android.ui.compose.ServerDrivenUIRenderer
import com.example.kmpapp.repository.PostRepository
import com.example.kmpapp.ui.engine.UIEventListener
import com.example.kmpapp.ui.engine.UIRenderEngine
import com.example.kmpapp.ui.mapper.PostSDUIMapper
import com.example.kmpapp.ui.schema.UIPage
import kotlinx.coroutines.delay

/**
 * SDUI 演示页面 - 展示 ServerDrivenUIRenderer 的完整用法
 * 数据来源：PostRepository，通过 PostSDUIMapper 映射为 UIPage Schema。
 * 与 iOS 的 SDUIDemoView.swift 对齐，共享同一套映射逻辑与渲染 Schema。
 */

private sealed class SDUIState {
    object Loading : SDUIState()
    data class Success(val page: UIPage) : SDUIState()
    data class Error(val message: String) : SDUIState()
}

@Composable
fun SDUIDemoScreen() {
    val context = LocalContext.current

    var state by remember { mutableStateOf<SDUIState>(SDUIState.Loading) }
    var reloadTrigger by remember { mutableStateOf(0) }

    // 渲染引擎 + 事件监听器（对齐 iOS 的 iOSUIEventListener）
    val engine = remember {
        UIRenderEngine().apply {
            addEventListener(object : UIEventListener {
                override fun onShowToast(message: String, duration: Int) {
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }

                override fun onNavigate(target: String, params: Map<String, String>) {
                    Toast.makeText(context, "Navigate: $target", Toast.LENGTH_SHORT).show()
                }

                override fun onShowDialog(title: String, message: String) {
                    Toast.makeText(context, "$title: $message", Toast.LENGTH_SHORT).show()
                }

                override fun onCustomAction(type: String, params: Map<String, String>?) {
                    Toast.makeText(context, "Custom: $type", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    // 模拟网络请求：延迟后从 PostRepository 取数据并映射为 UIPage
    LaunchedEffect(reloadTrigger) {
        state = SDUIState.Loading
        delay(500)
        val posts = PostRepository.getPosts()
        state = SDUIState.Success(PostSDUIMapper.buildPostListPage(posts))
    }

    when (val s = state) {
        is SDUIState.Loading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
                Text(
                    text = "加载 SDUI 页面中...",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }

        is SDUIState.Success -> {
            // 核心：将 UIPage 的根组件交给通用渲染器
            ServerDrivenUIRenderer(
                component = s.page.rootComponent,
                engine = engine,
                modifier = Modifier.fillMaxSize()
            )
        }

        is SDUIState.Error -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "⚠️", fontSize = 48.sp)
                Text(
                    text = "加载失败",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Text(
                    text = s.message,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 8.dp, start = 32.dp, end = 32.dp)
                )
                Button(
                    onClick = { reloadTrigger++ },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("重试")
                }
            }
        }
    }
}
