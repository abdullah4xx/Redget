package com.redget.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.core.glasmioColorScheme
import io.github.neoruaa.glasmio.core.GlassDimensions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w393dp-h852dp-xxhdpi")
class HomeScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun renderHome() {
        compose.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(3f, base.fontScale)) {
                GlasmioTheme(
                    isDark = true,
                    colorScheme = glasmioColorScheme(isDark = true, accent = Color(0xFFFF4245)),
                    dimensions = GlassDimensions(
                        regularCornerRadius = 14.dp,
                        compactCornerRadius = 12.dp,
                        sheetCornerRadius = 20.dp,
                    ),
                ) { RedGetHome() }
            }
        }
        compose.onRoot().captureRoboImage("/downloads/redget-home-compose-3x.png")
    }
}
