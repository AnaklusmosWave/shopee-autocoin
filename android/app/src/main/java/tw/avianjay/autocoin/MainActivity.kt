package tw.avianjay.autocoin

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

private val CONSOLE_LEVEL_PREFIX = Regex("""^(\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}) ([IWE]) """)
private val CONSOLE_ENTRY_LEAVE_PREFIX = Regex("""[←→] (進入直播間|離開直播間)""")
private val CONSOLE_WHEEL_AMOUNT = Regex("""\+\d+\.\d{2}""")
private val CONSOLE_WHEEL_REMAINING = Regex("""今天還能轉 [^｜]+ 次""")
private val CONSOLE_WHEEL_COOLDOWN = Regex("""冷卻 \d+ 分鐘""")
private val CONSOLE_PENDING_AMOUNT = Regex("""待提領 \d+\.\d{2}""")
private val CONSOLE_WATCH_PROGRESS = Regex("""\d+/90""")

internal fun consoleTextWithClaimHighlights(lines: List<String>): SpannableStringBuilder {
    val text = SpannableStringBuilder()
    lines.forEachIndexed { index, line ->
        if (index > 0) text.append("\n")
        val lineStart = text.length
        val prefix = CONSOLE_LEVEL_PREFIX.find(line)
        val displayLine = if (prefix == null) line else {
            line.replaceRange(prefix.range, "${prefix.groupValues[1]} ")
        }
        text.append(displayLine)
        fun colorRange(start: Int, end: Int, color: Int) {
            if (start >= 0 && end > start) {
                text.setSpan(
                    ForegroundColorSpan(color),
                    lineStart + start,
                    lineStart + end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
                )
            }
        }
        fun colorFirst(phrase: String, color: Int) {
            val start = displayLine.indexOf(phrase)
            if (start >= 0) colorRange(start, start + phrase.length, color)
        }

        val messageStart = displayLine.indexOf("領取結果：成功")
        if (prefix?.groupValues?.get(2) == "I" && messageStart >= 0) {
            val confirmationStart = displayLine.indexOf("（確認方式：", messageStart)
            val confirmationEnd = displayLine.indexOf("）", confirmationStart)
            if (confirmationStart >= 0 && confirmationEnd >= 0) {
                colorRange(
                    displayLine.indexOf("領取結果", messageStart),
                    confirmationEnd + 1,
                    ConsoleTextColors.claimSuccess,
                )
            }
        }
        val foregroundStart = displayLine.indexOf("前景是")
        if (foregroundStart >= 0) {
            colorRange(foregroundStart, displayLine.length, ConsoleTextColors.foregroundWarning)
        }

        colorFirst("進房計數", ConsoleTextColors.roomNavigation)
        if ("轉盤成功" in displayLine) {
            colorFirst("轉盤成功", ConsoleTextColors.wheelStatus)
            CONSOLE_WHEEL_AMOUNT.find(displayLine)?.let {
                colorRange(it.range.first, it.range.last + 1, ConsoleTextColors.claimSuccess)
            }
            CONSOLE_WHEEL_REMAINING.find(displayLine)?.let {
                colorRange(it.range.first, it.range.last + 1, ConsoleTextColors.wheelStatus)
            }
        }
        colorFirst("轉盤完成", ConsoleTextColors.wheelStatus)
        CONSOLE_WHEEL_COOLDOWN.find(displayLine)?.let {
            colorRange(it.range.first, it.range.last + 1, ConsoleTextColors.wheelStatus)
        }
        colorFirst("轉盤限粉絲", ConsoleTextColors.wheelFollowRequired)
        colorFirst("轉盤今天的次數用完了", ConsoleTextColors.attentionWarning)
        colorFirst("轉盤沒有結果", ConsoleTextColors.wheelNoResult)
        if ("開始：" in displayLine) colorFirst("開始", ConsoleTextColors.startMessage)
        colorFirst("已停止", ConsoleTextColors.stoppedMessage)

        colorFirst("選房依據", ConsoleTextColors.selectionReason)
        colorFirst("轉盤優先", ConsoleTextColors.selectionStrategy)
        colorFirst("蝦幣效率最高", ConsoleTextColors.selectionStrategy)
        colorFirst("沒有可領蝦幣目標", ConsoleTextColors.attentionWarning)

        colorFirst("直播間沒有「看更多」", ConsoleTextColors.roomUnavailable)
        colorFirst("沒有合適的直播間", ConsoleTextColors.roomUnavailable)
        colorFirst("掃描摘要", ConsoleTextColors.scanSummary)
        CONSOLE_PENDING_AMOUNT.find(displayLine)?.let {
            colorRange(it.range.first, it.range.last + 1, ConsoleTextColors.pendingBalance)
        }
        CONSOLE_WATCH_PROGRESS.find(displayLine)?.let {
            colorRange(it.range.first, it.range.last + 1, ConsoleTextColors.pendingBalance)
        }

        val entryLeave = CONSOLE_ENTRY_LEAVE_PREFIX.find(displayLine)
        if (entryLeave != null) {
            colorRange(
                entryLeave.range.first,
                entryLeave.range.last + 1,
                ConsoleTextColors.roomNavigation,
            )
            val purposeStart = displayLine.indexOf("目的：")
            if (purposeStart >= 0) {
                colorRange(purposeStart, displayLine.length, ConsoleTextColors.roomNavigation)
            }
        }
    }
    return text
}

internal fun updateConsoleText(
    logView: TextView,
    horizontalScroll: HorizontalScrollView,
    verticalScroll: ScrollView,
    lines: List<String>,
): Boolean {
    val updatedText = consoleTextWithClaimHighlights(lines)
    if (logView.text.toString() == updatedText.toString()) return false

    val scrollX = horizontalScroll.scrollX
    val scrollY = verticalScroll.scrollY
    logView.text = updatedText
    logView.post {
        horizontalScroll.scrollTo(scrollX, 0)
        verticalScroll.scrollTo(0, scrollY)
    }
    return true
}

internal data class HomeSummarySections(
    val date: String,
    val liveCoins: String,
    val wheel: String,
    val watch: String,
    val withdrawals: String,
    val todayStart: String,
    val todayGain: String,
    val pending: String,
)

internal fun parseHomeSummary(summary: String): HomeSummarySections {
    val parts = summary.split("｜")
    require(parts.size == 8) { "Unexpected home summary format: ${parts.size} sections" }
    return HomeSummarySections(
        date = parts[0],
        liveCoins = parts[1],
        wheel = parts[2],
        watch = parts[3],
        withdrawals = parts[4],
        todayStart = parts[5],
        todayGain = parts[6],
        pending = parts[7],
    )
}

/** 主畫面：開無障礙設定、開始／停止、自動提領開關、今天的統計和紀錄。 */
class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var serviceState: TextView
    private lateinit var startStop: Button
    private lateinit var badgeVisibility: Button
    private var stopDisplayed = false
    private lateinit var summaryDate: TextView
    private lateinit var coinStats: TextView
    private lateinit var balanceStats: TextView
    private lateinit var withdrawalStats: TextView
    private lateinit var version: TextView
    private lateinit var logView: TextView
    private lateinit var horizontalLogScroll: HorizontalScrollView
    private lateinit var verticalLogScroll: ScrollView

    private val tick = object : Runnable {
        override fun run() {
            refresh()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLog.init(this)
        val settings = Settings(this)
        val pad = (16 * resources.displayMetrics.density).toInt()

        serviceState = TextView(this).apply { textSize = 15f }
        val openSettings = Button(this).apply {
            text = "開啟無障礙設定"
            setOnClickListener { startActivity(Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        startStop = Button(this).apply {
            setOnClickListener {
                val svc = CoinService.instance ?: return@setOnClickListener
                // 按鈕動作跟顯示的文字一致，避免狀態刷新前按「停止」反而重新開始。
                if (stopDisplayed) {
                    svc.stopBot()
                } else {
                    settings.badgeVisible = true
                    svc.setBadgeVisible(true)
                    svc.startBotWithCountdown()
                }
                refresh()
            }
        }
        badgeVisibility = Button(this).apply {
            setOnClickListener {
                val visible = !settings.badgeVisible
                settings.badgeVisible = visible
                CoinService.instance?.setBadgeVisible(visible)
                refresh()
            }
        }
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(startStop, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(badgeVisibility, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        val withdraw = Switch(this).apply {
            text = "自動提領到「我的蝦幣」（每天最多 3 次）"
            isChecked = settings.withdraw
            setOnCheckedChangeListener { _, checked -> settings.withdraw = checked }
        }
        summaryDate = TextView(this).apply {
            textSize = 13f
        }
        coinStats = TextView(this).apply {
            textSize = 13f
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
        }
        balanceStats = TextView(this).apply {
            textSize = 13f
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
        }
        withdrawalStats = TextView(this).apply {
            textSize = 13f
        }
        val pairedStats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(coinStats, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(balanceStats, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        val summary = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, pad / 2, 0, pad / 2)
            addView(summaryDate)
            addView(pairedStats)
            addView(withdrawalStats)
        }
        version = TextView(this).apply {
            textSize = 12f
        }
        val consoleDivider = View(this).apply {
            setBackgroundColor(0x33000000)
        }
        logView = TextView(this).apply {
            typeface = Typeface.MONOSPACE
            textSize = 11f
            setHorizontallyScrolling(true)
            setTextIsSelectable(true)
        }
        horizontalLogScroll = HorizontalScrollView(this).apply {
            isFillViewport = true
            addView(logView)
        }
        verticalLogScroll = ScrollView(this).apply {
            addView(horizontalLogScroll)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            addView(serviceState)
            addView(openSettings)
            addView(controls)
            addView(withdraw)
            addView(summary)
            addView(version, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply {
                topMargin = pad / 2
            })
            addView(
                consoleDivider,
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1).apply {
                    topMargin = pad / 2
                    bottomMargin = pad / 2
                },
            )
            addView(
                verticalLogScroll,
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f),
            )
        }
        setContentView(root)
    }

    override fun onResume() {
        super.onResume()
        handler.post(tick)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(tick)
    }

    private fun refresh() {
        val svc = CoinService.instance
        serviceState.text = if (svc == null) "無障礙服務：未開啟（請在設定裡開啟「蝦幣助手」）"
        else "無障礙服務：已開啟｜${svc.statusText}"
        startStop.isEnabled = svc != null && !svc.stopping
        stopDisplayed = svc?.running == true || svc?.stopping == true || svc?.countingDown == true
        startStop.text = when {
            svc?.stopping == true -> "停止中…"
            svc?.running == true -> "停止"
            svc?.countingDown == true -> "取消開始(${svc.startCountdownSeconds}s)"
            else -> "開始"
        }
        badgeVisibility.text = if (Settings(this).badgeVisible) "隱藏懸浮球" else "顯示懸浮球"
        val stats = parseHomeSummary(Store(this).summary())
        summaryDate.text = stats.date
        coinStats.text = listOf(stats.liveCoins, stats.wheel, stats.watch).joinToString("\n")
        balanceStats.text = listOf(stats.todayStart, stats.todayGain, stats.pending).joinToString("\n")
        withdrawalStats.text = stats.withdrawals
        version.text = "版本：${BuildConfig.BUILD_TIME}\nCommit：${BuildConfig.BUILD_COMMIT}"
        updateConsoleText(
            logView,
            horizontalLogScroll,
            verticalLogScroll,
            AppLog.recent().asReversed(),
        )
    }
}
