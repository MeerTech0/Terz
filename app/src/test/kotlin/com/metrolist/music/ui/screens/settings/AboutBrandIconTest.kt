package com.metrolist.music.ui.screens.settings

import android.app.Application
import android.graphics.drawable.BitmapDrawable
import android.util.TypedValue
import androidx.test.core.app.ApplicationProvider
import com.metrolist.music.R
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class AboutBrandIconTest {
    @Test
    fun brandIcon_isRasterDrawableForComposePainter() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val value = TypedValue()
        context.resources.getValue(R.drawable.terz_brand_icon, value, true)

        assertTrue(value.string.toString().endsWith(".png"))
        assertTrue(context.resources.getDrawable(R.drawable.terz_brand_icon, context.theme) is BitmapDrawable)

        val launcherValue = TypedValue()
        context.resources.getValue(R.mipmap.ic_launcher, launcherValue, true)
        assertTrue(launcherValue.string.toString().endsWith(".xml"))
    }
}
