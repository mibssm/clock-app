package com.minimalclock.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.minimalclock.widget.data.ClockPreferences
import com.minimalclock.widget.ui.SettingsScreen
import com.minimalclock.widget.widget.MinimalClockWidgetProvider

class MainActivity : ComponentActivity() {

    private lateinit var preferences: ClockPreferences
    private var configuringWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        preferences = ClockPreferences(this)

        configuringWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (configuringWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, configuringWidgetId)
            setResult(RESULT_OK, resultValue)
        }

        val appWidgetManager = AppWidgetManager.getInstance(this)
        val canPinWidget = appWidgetManager.isRequestPinAppWidgetSupported

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                var config by remember { mutableStateOf(preferences.load()) }

                SettingsScreen(
                    config = config,
                    canPinWidget = canPinWidget,
                    onConfigChange = { updated ->
                        config = updated
                        preferences.save(updated)
                        MinimalClockWidgetProvider.updateAllWidgets(this)
                    },
                    onPinWidget = {
                        val provider = ComponentName(this, MinimalClockWidgetProvider::class.java)
                        appWidgetManager.requestPinAppWidget(provider, null, null)
                    },
                    onResetDefaults = {
                        val defaults = preferences.reset()
                        config = defaults
                        MinimalClockWidgetProvider.updateAllWidgets(this)
                    }
                )
            }
        }
    }
}
