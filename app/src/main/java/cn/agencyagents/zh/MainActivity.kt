package cn.agencyagents.zh

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Typeface
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.text.HtmlCompat
import java.util.Locale

private data class Agent(
    val category: String,
    val categoryName: String,
    val fileName: String,
    val name: String,
    val description: String,
    val markdown: String
)

class MainActivity : Activity() {
    private lateinit var page: LinearLayout
    private val agents = mutableListOf<Agent>()
    private var selectedCategory = "all"
    private var searchQuery = ""

    private val categoryNames = mapOf(
        "academic" to "学术", "company" to "公司", "design" to "设计",
        "engineering" to "工程", "finance" to "金融", "game-development" to "游戏开发",
        "gis" to "GIS", "healthcare" to "医疗健康", "hr" to "人力资源",
        "legal" to "法务", "marketing" to "营销",
        "paid-media" to "付费媒体", "product" to "产品", "project-management" to "项目管理",
        "research" to "研究", "sales" to "销售", "security" to "安全",
        "spatial-computing" to "空间计算", "specialized" to "专项",
        "strategy" to "战略", "supply-chain" to "供应链", "support" to "支持",
        "testing" to "测试"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(247, 248, 250)
        window.navigationBarColor = Color.rgb(247, 248, 250)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        page = LinearLayout(this)
        loadAgents()
        showHome()
    }

    private fun loadAgents() {
        categoryNames.forEach { (category, label) ->
            assets.list("agents/$category").orEmpty()
                .filter { it.endsWith(".md", ignoreCase = true) }
                .forEach { file ->
                    val markdown = assets.open("agents/$category/$file").bufferedReader().use { it.readText() }
                    val name = Regex("""(?m)^name:\s*["']?(.+?)["']?\s*$""")
                        .find(markdown)?.groupValues?.get(1)?.trim() ?: file.removeSuffix(".md")
                    val description = Regex("""(?m)^description:\s*(.+)$""")
                        .find(markdown)?.groupValues?.get(1)?.trim()?.trim('"', '\'') ?: ""
                    agents += Agent(category, label, file, name, description, markdown)
                }
        }
        agents.sortWith(compareBy<Agent> { it.categoryName }.thenBy { it.name })
    }

    private fun showHome() {
        page.removeAllViews()
        page.orientation = LinearLayout.VERTICAL
        page.setBackgroundColor(Color.rgb(247, 248, 250))
        page.setPadding(dp(20), dp(12), dp(20), 0)

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        content.addView(label("AGENCY AGENTS 中文版", 12, 0xFF0F766E.toInt(), true).apply {
            letterSpacing = 0.08f
            setPadding(0, dp(8), 0, dp(8))
        })
        content.addView(label("找到适合的\nAI 专家角色", 30, 0xFF17212B.toInt(), true).apply {
            setLineSpacing(dp(2).toFloat(), 1f)
            setPadding(0, dp(5), 0, dp(18))
        })

        val search = EditText(this).apply {
            hint = "搜索角色名称或能力"
            textSize = 15f
            setSingleLine(true)
            setPadding(dp(16), 0, dp(16), 0)
            background = roundedBackground(0xFFFFFFFF.toInt(), 16)
        }
        content.addView(search, LinearLayout.LayoutParams(-1, dp(52)))

        val categoriesScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            clipToPadding = false
        }
        val categories = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(16), 0, dp(10))
        }
        categoriesScroll.addView(categories)
        content.addView(categoriesScroll)

        val count = label("", 13, 0xFF687581.toInt(), false).apply {
            setPadding(0, dp(8), 0, dp(10))
        }
        content.addView(count)
        val results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(results)

        fun renderResults() {
            categories.removeAllViews()
            val categoryButtons = listOf("all" to "全部") + categoryNames.map { it.key to it.value }
            categoryButtons.forEach { (key, title) ->
                val active = key == selectedCategory
                val chip = TextView(this).apply {
                    text = title
                    textSize = 13f
                    gravity = Gravity.CENTER
                    setTextColor(if (active) Color.WHITE else 0xFF475569.toInt())
                    setPadding(dp(14), 0, dp(14), 0)
                    background = roundedBackground(if (active) 0xFF17212B.toInt() else 0xFFFFFFFF.toInt(), 30)
                    setOnClickListener { selectedCategory = key; renderResults() }
                }
                categories.addView(chip, LinearLayout.LayoutParams(-2, dp(38)).apply {
                    marginEnd = dp(8)
                })
            }

            val query = searchQuery.lowercase(Locale.ROOT)
            val filtered = agents.filter { agent ->
                (selectedCategory == "all" || agent.category == selectedCategory) &&
                    (query.isBlank() || agent.name.lowercase(Locale.ROOT).contains(query) ||
                        agent.description.lowercase(Locale.ROOT).contains(query) ||
                        agent.fileName.lowercase(Locale.ROOT).contains(query))
            }
            count.text = "${filtered.size} 个角色"
            results.removeAllViews()
            filtered.forEach { agent ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(17), dp(16), dp(17), dp(16))
                    background = roundedBackground(Color.WHITE, 18)
                    elevation = dp(1).toFloat()
                    setOnClickListener { showDetail(agent) }
                }
                card.addView(label(agent.categoryName.uppercase(Locale.ROOT), 11, 0xFF0F766E.toInt(), true))
                card.addView(label(agent.name, 18, 0xFF17212B.toInt(), true).apply {
                    setPadding(0, dp(7), 0, dp(5))
                })
                if (agent.description.isNotBlank()) {
                    card.addView(label(agent.description, 13, 0xFF687581.toInt(), false).apply {
                        maxLines = 3
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        setLineSpacing(dp(2).toFloat(), 1f)
                    })
                }
                results.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(11)
                })
            }
            if (filtered.isEmpty()) {
                results.addView(label("没有找到匹配的角色", 15, 0xFF687581.toInt(), false).apply {
                    gravity = Gravity.CENTER
                    setPadding(0, dp(35), 0, dp(35))
                })
            }
        }

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString().orEmpty()
                renderResults()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        renderResults()
        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(page)
    }

    private fun showDetail(agent: Agent) {
        page.removeAllViews()
        page.orientation = LinearLayout.VERTICAL
        page.setPadding(dp(20), dp(12), dp(20), dp(18))
        page.setBackgroundColor(Color.rgb(247, 248, 250))

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val back = button("‹  返回") { showHome() }
        top.addView(back, LinearLayout.LayoutParams(-2, dp(42)))
        top.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        val copy = button("复制角色提示词") {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText(agent.name, bodyOf(agent.markdown)))
            Toast.makeText(this, "已复制角色提示词", Toast.LENGTH_SHORT).show()
        }
        top.addView(copy, LinearLayout.LayoutParams(-2, dp(42)))
        page.addView(top)

        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(18), 0, dp(28))
        }
        scroll.addView(body)
        body.addView(label(agent.categoryName, 13, 0xFF0F766E.toInt(), true))
        body.addView(label(agent.name, 27, 0xFF17212B.toInt(), true).apply {
            setPadding(0, dp(7), 0, dp(10))
            setLineSpacing(dp(2).toFloat(), 1f)
        })
        if (agent.description.isNotBlank()) {
            body.addView(label(agent.description, 14, 0xFF52606D.toInt(), false).apply {
                setPadding(0, 0, 0, dp(18))
                setLineSpacing(dp(3).toFloat(), 1f)
            })
        }
        val markdownText = TextView(this).apply {
            text = renderMarkdown(bodyOf(agent.markdown))
            textSize = 15f
            setTextColor(0xFF26323B.toInt())
            setLineSpacing(dp(4).toFloat(), 1f)
            setPadding(dp(17), dp(17), dp(17), dp(17))
            background = roundedBackground(Color.WHITE, 18)
            setTextIsSelectable(true)
        }
        body.addView(markdownText, LinearLayout.LayoutParams(-1, -2))
        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(page)
    }

    private fun bodyOf(markdown: String): String {
        return markdown.replace(Regex("(?s)^---\\s*\\n.*?\\n---\\s*\\n"), "").trim()
    }

    private fun renderMarkdown(markdown: String): CharSequence {
        val html = StringBuilder()
        var inCode = false
        markdown.lines().forEach { rawLine ->
            val line = rawLine.trimEnd()
            if (line.trim().startsWith("```")) {
                if (!inCode) html.append("<pre><code>") else html.append("</code></pre>")
                inCode = !inCode
                return@forEach
            }
            val escaped = line.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            if (inCode) {
                html.append(escaped).append("<br>")
            } else when {
                line.startsWith("### ") -> html.append("<h3>").append(escaped.drop(4)).append("</h3>")
                line.startsWith("## ") -> html.append("<h2>").append(escaped.drop(3)).append("</h2>")
                line.startsWith("# ") -> html.append("<h1>").append(escaped.drop(2)).append("</h1>")
                line.startsWith("> ") -> html.append("<blockquote>").append(escaped.drop(2)).append("</blockquote>")
                line.startsWith("- ") || line.startsWith("* ") -> html.append("• ").append(escaped.drop(2)).append("<br>")
                line.isBlank() -> html.append("<br>")
                else -> html.append(escaped).append("<br>")
            }
        }
        if (inCode) html.append("</code></pre>")
        val rendered = HtmlCompat.fromHtml(html.toString(), HtmlCompat.FROM_HTML_MODE_COMPACT)
        val styled = SpannableStringBuilder(rendered)
        val lines = styled.toString().split('\n')
        var offset = 0
        lines.forEach { line ->
            if (line.isNotBlank() && offset + line.length <= styled.length) {
                if (line.length < 90 && (line.endsWith(":") || line.matches(Regex("^[0-9]+\\..*")))) {
                    styled.setSpan(StyleSpan(Typeface.BOLD), offset, offset + line.length, 0)
                }
            }
            offset += line.length + 1
        }
        return styled
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean): TextView = TextView(this).apply {
        this.text = text
        textSize = size.toFloat()
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun button(text: String, action: () -> Unit): TextView = TextView(this).apply {
        this.text = text
        textSize = 13f
        gravity = Gravity.CENTER
        setTextColor(0xFF17212B.toInt())
        setPadding(dp(13), 0, dp(13), 0)
        background = roundedBackground(Color.WHITE, 30)
        setOnClickListener { action() }
    }

    private fun roundedBackground(color: Int, radius: Int): android.graphics.drawable.GradientDrawable =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
