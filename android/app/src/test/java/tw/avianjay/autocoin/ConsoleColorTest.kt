package tw.avianjay.autocoin

import android.graphics.Color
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
}
