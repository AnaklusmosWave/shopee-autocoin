package tw.avianjay.autocoin

import android.widget.HorizontalScrollView
import android.widget.ScrollView
import android.widget.TextView
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ConsoleLayoutTest {
    @Test
    fun consoleUsesHorizontalScrollingWithoutAutomaticWrapping() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).create()
        val activity = controller.get()
        val logView = ReflectionHelpers.getField<TextView>(activity, "logView")

        assertTrue(logView.isHorizontallyScrollable)
        assertTrue(logView.parent is HorizontalScrollView)
        assertTrue(logView.parent.parent is ScrollView)

        controller.destroy()
    }

    @Test
    fun unchangedConsoleTextIsNotReassignedOnRefresh() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).create()
        val activity = controller.get()
        val logView = ReflectionHelpers.getField<TextView>(activity, "logView")
        val horizontalScroll = ReflectionHelpers.getField<HorizontalScrollView>(activity, "horizontalLogScroll")
        val verticalScroll = ReflectionHelpers.getField<ScrollView>(activity, "verticalLogScroll")
        val line = "2026-12-17 22:46:00 I a console message"
        val currentText = consoleTextWithClaimHighlights(listOf(line))
        logView.text = currentText

        assertFalse(updateConsoleText(logView, horizontalScroll, verticalScroll, listOf(line)))
        assertEquals(currentText.toString(), logView.text.toString())

        controller.destroy()
    }
}
