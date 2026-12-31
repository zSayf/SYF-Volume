package com.agentkosticka.amply.settings.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.agentkosticka.amply.ui.theme.AmplyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ManagerDownloadsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun buttonsOpenTheirOwnReleasePages() {
        val opened = mutableListOf<String>()
        val handler = object : UriHandler {
            override fun openUri(uri: String) { opened.add(uri) }
        }
        compose.setContent {
            CompositionLocalProvider(LocalUriHandler provides handler) {
                AmplyTheme { SettingsPanel { ManagerDownloads() } }
            }
        }
        compose.onNodeWithText("Shizuku").assertIsDisplayed().performClick()
        compose.onNodeWithText("Kirizuku").assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertEquals(listOf(
                "https://github.com/RikkaApps/Shizuku/releases",
                "https://github.com/kasimeka/kirizuku/releases/latest"
            ), opened)
        }
    }
}
