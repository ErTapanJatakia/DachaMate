package com.dachamate.app

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.dachamate.app.data.LanguageStore
import com.dachamate.app.data.GardenOverviewWidgetProvider
import com.dachamate.app.ui.DachaMateApp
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
        super.onCreate(savedInstanceState)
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
