package com.example.kmpapp.ui.mapper

import com.example.kmpapp.model.Post
import com.example.kmpapp.ui.schema.PageMetadata
import com.example.kmpapp.ui.schema.Spacing
import com.example.kmpapp.ui.schema.UIAction
import com.example.kmpapp.ui.schema.UIComponent
import com.example.kmpapp.ui.schema.UIPage
import com.example.kmpapp.ui.schema.UIStyle

/**
 * Post -> SDUI 映射器
 *
 * 将 [Post] 领域数据模型映射为服务端驱动 UI 的 [UIPage] / [UIComponent] Schema。
 * 该映射逻辑位于 commonMain，Android 与 iOS 共享同一套映射，各自用原生框架渲染。
 */
object PostSDUIMapper {

    /** 把帖子列表映射为一个完整的 SDUI 页面 */
    fun buildPostListPage(posts: List<Post>): UIPage {
        return UIPage(
            id = "post_sdui_page",
            title = "社区动态",
            rootComponent = buildRoot(posts),
            metadata = PageMetadata(
                version = "1.0",
                cacheTime = 300L,
                requiresAuth = false,
                theme = null,
                orientation = null
            ),
            data = null
        )
    }

    /** 根容器：标题 + 分割线 + 列表 */
    private fun buildRoot(posts: List<Post>): UIComponent {
        return UIComponent(
            id = "post_root",
            type = "CONTAINER",
            props = mapOf("direction" to "VERTICAL"),
            children = listOf(
                buildHeader(posts.size),
                UIComponent(id = "post_divider", type = "DIVIDER"),
                buildList(posts)
            )
        )
    }

    /** 顶部标题 */
    private fun buildHeader(count: Int): UIComponent {
        return UIComponent(
            id = "post_header",
            type = "TEXT",
            props = mapOf("text" to "社区动态 · 共 $count 条（SDUI 渲染）"),
            style = UIStyle(
                color = "#333333",
                fontSize = 20f,
                fontWeight = "bold",
                textAlign = "center",
                padding = Spacing(left = 16f, right = 16f, top = 20f, bottom = 12f)
            )
        )
    }

    /** 帖子列表 */
    private fun buildList(posts: List<Post>): UIComponent {
        return UIComponent(
            id = "post_list",
            type = "LIST",
            children = posts.map { buildPostCard(it) }
        )
    }

    /** 单个帖子卡片 */
    private fun buildPostCard(post: Post): UIComponent {
        return UIComponent(
            id = "post_card_${post.id}",
            type = "CARD",
            props = mapOf("elevation" to "2", "cornerRadius" to "12"),
            children = listOf(
                buildAuthorRow(post),
                buildTitle(post),
                buildContent(post),
                buildTags(post),
                buildSpacer("post_stats_gap_${post.id}", 6f),
                buildStatsRow(post),
                buildLikeButton(post)
            )
        )
    }

    /** 作者行：头像+作者 | 时间（左右分布） */
    private fun buildAuthorRow(post: Post): UIComponent {
        return UIComponent(
            id = "post_author_row_${post.id}",
            type = "CONTAINER",
            props = mapOf("direction" to "HORIZONTAL"),
            children = listOf(
                UIComponent(
                    id = "post_author_${post.id}",
                    type = "TEXT",
                    props = mapOf("text" to "${post.avatar} ${post.author}"),
                    style = UIStyle(
                        color = "#1A1A1A",
                        fontSize = 15f,
                        fontWeight = "semibold"
                    )
                ),
                UIComponent(
                    id = "post_time_${post.id}",
                    type = "TEXT",
                    props = mapOf("text" to post.timestamp),
                    style = UIStyle(
                        color = "#999999",
                        fontSize = 12f,
                        textAlign = "end"
                    )
                )
            )
        )
    }

    /** 标题 */
    private fun buildTitle(post: Post): UIComponent {
        return UIComponent(
            id = "post_title_${post.id}",
            type = "TEXT",
            props = mapOf("text" to post.title),
            style = UIStyle(
                color = "#1A1A1A",
                fontSize = 17f,
                fontWeight = "bold",
                padding = Spacing(top = 8f, bottom = 4f)
            )
        )
    }

    /** 正文（最多 3 行） */
    private fun buildContent(post: Post): UIComponent {
        return UIComponent(
            id = "post_content_${post.id}",
            type = "TEXT",
            props = mapOf("text" to post.content, "maxLines" to "3"),
            style = UIStyle(
                color = "#666666",
                fontSize = 14f,
                lineHeight = 1.5f,
                padding = Spacing(bottom = 6f)
            )
        )
    }

    /** 标签行 */
    private fun buildTags(post: Post): UIComponent {
        val tagText = if (post.tags.isEmpty()) {
            ""
        } else {
            post.tags.joinToString("  ") { "#$it" }
        }
        return UIComponent(
            id = "post_tags_${post.id}",
            type = "TEXT",
            props = mapOf("text" to tagText),
            style = UIStyle(
                color = "#4A90D9",
                fontSize = 13f,
                fontWeight = "semibold",
                padding = Spacing(top = 2f, bottom = 2f)
            ),
            visible = tagText.isNotEmpty()
        )
    }

    /** 统计行：点赞 / 评论 / 分享 */
    private fun buildStatsRow(post: Post): UIComponent {
        return UIComponent(
            id = "post_stats_${post.id}",
            type = "CONTAINER",
            props = mapOf("direction" to "HORIZONTAL"),
            children = listOf(
                buildStatItem("post_likes_${post.id}", "👍 ${post.likes}"),
                buildStatItem("post_comments_${post.id}", "💬 ${post.comments}"),
                buildStatItem("post_shares_${post.id}", "🔗 ${post.shares}")
            )
        )
    }

    private fun buildStatItem(id: String, text: String): UIComponent {
        return UIComponent(
            id = id,
            type = "TEXT",
            props = mapOf("text" to text),
            style = UIStyle(
                color = "#888888",
                fontSize = 13f
            )
        )
    }

    /** 点赞按钮：点击触发 toast 事件 */
    private fun buildLikeButton(post: Post): UIComponent {
        return UIComponent(
            id = "post_like_btn_${post.id}",
            type = "BUTTON",
            props = mapOf(
                "text" to if (post.isLiked) "已点赞" else "点赞",
                "variant" to "secondary",
                "enabled" to true
            ),
            actions = mapOf(
                "click" to UIAction(
                    type = "toast",
                    params = mapOf(
                        "message" to "你赞了：${post.title}",
                        "duration" to "2000"
                    )
                )
            )
        )
    }

    private fun buildSpacer(id: String, height: Float): UIComponent {
        return UIComponent(
            id = id,
            type = "SPACER",
            props = mapOf("height" to height.toString())
        )
    }
}
