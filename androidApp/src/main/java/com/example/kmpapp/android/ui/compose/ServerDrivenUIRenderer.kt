package com.example.kmpapp.android.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.kmpapp.ui.engine.UIEventListener
import com.example.kmpapp.ui.engine.UIRenderEngine
import com.example.kmpapp.ui.schema.UIComponent
import com.example.kmpapp.ui.schema.UIStyle

/**
 * Android Compose 实现的通用 UI 渲染器
 * 可以根据服务器下发的 UIComponent 动态渲染界面
 */

@Composable
fun ServerDrivenUIRenderer(
    component: UIComponent,
    engine: UIRenderEngine,
    dataContext: Map<String, Any> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val boundComponent = engine.bindData(component, dataContext)
    RenderComponent(boundComponent, engine, modifier)
}

@Composable
private fun RenderComponent(
    component: UIComponent,
    engine: UIRenderEngine,
    modifier: Modifier = Modifier
) {
    if (!component.visible) return
    
    when (component.type) {
        "CONTAINER" -> RenderContainer(component, engine, modifier)
        "TEXT" -> RenderText(component, modifier)
        "BUTTON" -> RenderButton(component, engine, modifier)
        "CARD" -> RenderCard(component, engine, modifier)
        "IMAGE" -> RenderImage(component, modifier)
        "INPUT" -> RenderInput(component, engine, modifier)
        "LIST" -> RenderList(component, engine, modifier)
        "DIVIDER" -> RenderDivider(component, modifier)
        "SPACER" -> RenderSpacer(component, modifier)
        else -> RenderPlaceholder(component, modifier)
    }
}

@Composable
private fun RenderContainer(
    component: UIComponent,
    engine: UIRenderEngine,
    modifier: Modifier = Modifier
) {
    val direction = component.props["direction"] as? String ?: "VERTICAL"
    val style = component.style
    
    val containerModifier = modifier
        .then(
            if (style != null) {
                Modifier
                    .apply {
                        style.backgroundColor?.let { bg ->
                            background(Color(android.graphics.Color.parseColor(bg)))
                        }
                    }
                    .padding(style.padding?.let {
                        PaddingValues(it.left.dp, it.top.dp, it.right.dp, it.bottom.dp)
                    } ?: PaddingValues(0.dp))
            } else {
                Modifier
            }
        )
    
    if (direction == "VERTICAL") {
        Column(modifier = containerModifier) {
            component.children.forEach { child ->
                RenderComponent(child, engine)
            }
        }
    } else {
        Row(modifier = containerModifier) {
            component.children.forEach { child ->
                RenderComponent(child, engine, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RenderText(
    component: UIComponent,
    modifier: Modifier = Modifier
) {
    val text = component.props["text"]?.toString() ?: "Text"
    val style = component.style
    
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                if (style?.padding != null) {
                    val p = style.padding
                    PaddingValues(p.left.dp, p.top.dp, p.right.dp, p.bottom.dp)
                } else {
                    PaddingValues(0.dp)
                }
            ),
        fontSize = style?.fontSize?.sp ?: 14.sp,
        fontWeight = when (style?.fontWeight) {
            "bold" -> FontWeight.Bold
            "semibold" -> FontWeight.SemiBold
            else -> FontWeight.Normal
        },
        color = style?.color?.let { Color(android.graphics.Color.parseColor(it)) } ?: Color.Black,
        textAlign = when (style?.textAlign) {
            "center" -> TextAlign.Center
            "end" -> TextAlign.End
            else -> TextAlign.Start
        },
        maxLines = component.props["maxLines"]?.toString()?.toIntOrNull() ?: Int.MAX_VALUE
    )
}

@Composable
private fun RenderButton(
    component: UIComponent,
    engine: UIRenderEngine,
    modifier: Modifier = Modifier
) {
    val text = component.props["text"]?.toString() ?: "Button"
    val enabled = component.props["enabled"] as? Boolean ?: true
    val action = component.actions["click"]
    val variant = component.props["variant"] as? String ?: "primary"
    
    val colors = when (variant) {
        "secondary" -> ButtonDefaults.outlinedButtonColors()
        "danger" -> ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFF6B6B)
        )
        else -> ButtonDefaults.buttonColors()
    }
    
    Button(
        onClick = {
            if (action != null) {
                engine.handleAction(action)
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .height(40.dp),
        enabled = enabled,
        colors = colors
    ) {
        Text(text)
    }
}

@Composable
private fun RenderCard(
    component: UIComponent,
    engine: UIRenderEngine,
    modifier: Modifier = Modifier
) {
    val elevation = component.props["elevation"]?.toString()?.toFloatOrNull() ?: 4f
    val cornerRadius = component.props["cornerRadius"]?.toString()?.toFloatOrNull() ?: 8f
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation.dp),
        shape = RoundedCornerShape(cornerRadius.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            component.children.forEach { child ->
                RenderComponent(child, engine)
            }
        }
    }
}

@Composable
private fun RenderImage(
    component: UIComponent,
    modifier: Modifier = Modifier
) {
    val url = component.props["url"]?.toString() ?: ""
    val width = component.props["width"]?.toString()?.toFloatOrNull()?.dp ?: 100.dp
    val height = component.props["height"]?.toString()?.toFloatOrNull()?.dp ?: 100.dp
    
    AsyncImage(
        model = url,
        contentDescription = component.props["contentDescription"]?.toString(),
        modifier = modifier
            .width(width)
            .height(height),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun RenderInput(
    component: UIComponent,
    engine: UIRenderEngine,
    modifier: Modifier = Modifier
) {
    var text by remember { mutableStateOf("") }
    val placeholder = component.props["placeholder"]?.toString() ?: ""
    
    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        label = { Text(placeholder) },
        singleLine = component.props["multiline"] as? Boolean != true
    )
}

@Composable
private fun RenderList(
    component: UIComponent,
    engine: UIRenderEngine,
    modifier: Modifier = Modifier
) {
    val listBinding = component.listBinding
    
    if (listBinding != null) {
        // TODO: 从 dataSource 加载列表数据
        LazyColumn(modifier = modifier.fillMaxSize()) {
            items(5) { index ->
                RenderComponent(listBinding.itemTemplate, engine)
            }
        }
    } else {
        LazyColumn(modifier = modifier.fillMaxSize()) {
            items(component.children) { child ->
                RenderComponent(child, engine)
            }
        }
    }
}

@Composable
private fun RenderDivider(
    component: UIComponent,
    modifier: Modifier = Modifier
) {
    Divider(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        color = Color.LightGray
    )
}

@Composable
private fun RenderSpacer(
    component: UIComponent,
    modifier: Modifier = Modifier
) {
    val height = component.props["height"]?.toString()?.toFloatOrNull()?.dp ?: 8.dp
    Spacer(modifier = modifier.height(height))
}

@Composable
private fun RenderPlaceholder(
    component: UIComponent,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp)
            .background(Color.LightGray),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "Unknown component: ${component.type}",
            color = Color.Gray
        )
    }
}
