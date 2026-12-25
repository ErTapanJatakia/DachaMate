package com.dachamate.app

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.dachamate.app.data.LanguageStore
import com.dachamate.app.data.GardenOverviewWidgetProvider
import com.dachamate.app.ui.DachaMateApp
import com.dachamate.app.ui.theme.DachaMateThemeStore
import com.dachamate.app.ui.theme.DachaMateThemes
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val languageTag = LanguageStore.getLanguageTag(newBase)
        val locale = Locale.forLanguageTag(languageTag)
        Locale.setDefault(locale)
        val configuration = Configuration(newBase.resources.configuration).apply {
            setLocale(locale)
        }
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    override fun onResume() {
        super.onResume()
        GardenOverviewWidgetProvider.refresh(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Apply persisted theme background immediately so cold start never flashes the default color.
        val systemIsDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val initialTheme = DachaMateThemes.resolve(DachaMateThemeStore.loadThemeId(this))
        val initialIsDark = DachaMateThemeStore.loadThemeMode(this).resolveIsDark(systemIsDark)
        val initialPalette = initialTheme.paletteFor(initialIsDark)
        window.setBackgroundDrawable(ColorDrawable(initialPalette.backgroundArgb.toInt()))
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !initialIsDark
            isAppearanceLightNavigationBars = !initialIsDark
        }
        setContent {
            DachaMateApp(
                onLanguageSelected = { languageTag ->
                    LanguageStore.setLanguageTag(this, languageTag)
                    (this as Activity).recreate()
                },
            )
        }
    }
}
