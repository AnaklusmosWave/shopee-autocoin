package tw.avianjay.autocoin

import android.graphics.Color
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ConsoleColorTest {
    @Test
    fun successfulLiveCoinClaimColorsThroughConfirmationMethod() {
        val success = "2026-12-17 00:58:00 I 領取結果：成功 +0.35（確認方式：成功提示）｜主播 本輪第 1 次"
        val other = "2026-12-17 00:58:01 I 領取結果：未成功｜主播"
        val displayedSuccess = success.replaceFirst(" I ", " ")
        val displayedOther = other.replaceFirst(" I ", " ")
        val rendered = consoleTextWithClaimHighlights(listOf(success, other))

        assertEquals("$displayedSuccess\n$displayedOther", rendered.toString())
        val span = rendered.getSpans(0, rendered.length, ForegroundColorSpan::class.java).single()
        val messageStart = displayedSuccess.indexOf("領取結果")
        val confirmationEnd = displayedSuccess.indexOf("）", displayedSuccess.indexOf("（確認方式：")) + 1
        assertEquals(Color.rgb(0, 187, 0), span.foregroundColor)
        assertEquals(messageStart, rendered.getSpanStart(span))
        assertEquals(confirmationEnd, rendered.getSpanEnd(span))
    }

    @Test
    fun successfulClaimWithoutConfirmationMethodRemainsUncolored() {
        val rendered = consoleTextWithClaimHighlights(
            listOf("2026-12-17 00:58:00 I 領取結果：成功 +0.35"),
        )

        assertTrue(rendered.getSpans(0, rendered.length, ForegroundColorSpan::class.java).isEmpty())
    }

    @Test
    fun infoWarningAndErrorLabelsAreRemoved() {
        val rendered = consoleTextWithClaimHighlights(
            listOf(
                "2026-12-17 00:58:00 I info message",
                "2026-12-17 00:58:01 W warning message",
                "2026-12-17 00:58:02 E error message",
            ),
        )

        assertEquals(
            "2026-12-17 00:58:00 info message\n" +
                "2026-12-17 00:58:01 warning message\n" +
                "2026-12-17 00:58:02 error message",
            rendered.toString(),
        )
    }

    @Test
    fun linesWithoutSuccessfulClaimRemainUncolored() {
        val rendered = consoleTextWithClaimHighlights(
            listOf(
                "2026-12-17 00:58:00 I 一般訊息",
                "2026-12-17 00:58:01 W 領取結果：成功 +0.35",
            ),
        )

        assertTrue(rendered.getSpans(0, rendered.length, ForegroundColorSpan::class.java).isEmpty())
    }

    @Test
    fun foregroundMessageColorsFromForegroundLabelToLineEnd() {
        val line = "2026-12-17 00:58:00 I 前景是 com.android.launcher，等待返回"
        val displayed = line.replaceFirst(" I ", " ")
        val rendered = consoleTextWithClaimHighlights(listOf(line))
        val span = rendered.getSpans(0, rendered.length, ForegroundColorSpan::class.java).single()

        assertEquals(Color.rgb(255, 128, 0), span.foregroundColor)
        assertEquals(displayed.indexOf("前景是"), rendered.getSpanStart(span))
        assertEquals(displayed.length, rendered.getSpanEnd(span))
    }

    @Test
    fun roomEntryAndExitColorOnlyActionAndPurpose() {
        val entry = "2026-12-17 00:58:00 I → 進入直播間 主播（抽獎，12 人在看）目的：[轉盤]"
        val exit = "2026-12-17 00:58:01 I ← 離開直播間 主播：已完成（這間領了 1 次）目的：[直播間蝦幣]"
        val displayedEntry = entry.replaceFirst(" I ", " ")
        val displayedExit = exit.replaceFirst(" I ", " ")
        val rendered = consoleTextWithClaimHighlights(listOf(entry, exit))
        val greenSpans = rendered.getSpans(0, rendered.length, ForegroundColorSpan::class.java)
            .filter { it.foregroundColor == Color.rgb(0, 145, 0) }

        assertEquals(4, greenSpans.size)
        assertSpanRange(rendered, greenSpans, displayedEntry, "→ 進入直播間")
        assertSpanRange(rendered, greenSpans, displayedEntry, "目的：[轉盤]")
        assertSpanRange(rendered, greenSpans, displayedExit, "← 離開直播間")
        assertSpanRange(rendered, greenSpans, displayedExit, "目的：[直播間蝦幣]")
    }

    private fun assertSpanRange(
        rendered: Spanned,
        spans: List<ForegroundColorSpan>,
        line: String,
        value: String,
    ) {
        val span = spans.single {
            rendered.subSequence(rendered.getSpanStart(it), rendered.getSpanEnd(it)).toString() == value
        }
        val lineStart = rendered.indexOf(line)
        val valueStart = line.indexOf(value)
        assertEquals(lineStart + valueStart, rendered.getSpanStart(span))
        assertEquals(lineStart + valueStart + value.length, rendered.getSpanEnd(span))
    }
}
