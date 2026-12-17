package tw.avianjay.autocoin

import android.widget.HorizontalScrollView
import android.widget.ScrollView
import android.widget.TextView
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
}
