package io.appfactory.silvergrain

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.appfactory.silvergrain.platform.AppLocaleManager
import io.appfactory.silvergrain.ui.AppRoot

class MainActivity : ComponentActivity() {
    private val startRouteState = mutableStateOf(ROUTE_METER)
    private val routeTriggerState = mutableIntStateOf(0)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            startRouteState.value = extractAndConsumeRoute(intent)
        }
        setContent {
            var isDarkSystemBar by remember { mutableStateOf(true) }
            LaunchedEffect(isDarkSystemBar) {
                val style =
                    if (isDarkSystemBar) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            AppRoot(
                initialRoute = startRouteState.value,
                routeTrigger = routeTriggerState.intValue,
                onDarkThemeChanged = { isDarkSystemBar = it },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        startRouteState.value = extractAndConsumeRoute(intent)
        routeTriggerState.intValue += 1
    }

    private fun extractAndConsumeRoute(intent: Intent?): String {
        val route =
            intent?.getStringExtra(EXTRA_START_ROUTE)?.takeIf {
                it in setOf(ROUTE_METER, ROUTE_LOGBOOK, ROUTE_DARKROOM, ROUTE_SETTINGS)
            } ?: ROUTE_METER
        intent?.removeExtra(EXTRA_START_ROUTE)
        return route
    }

    companion object {
        const val EXTRA_START_ROUTE = "extra_start_route"
        const val ROUTE_METER = "meter"
        const val ROUTE_LOGBOOK = "logbook"
        const val ROUTE_DARKROOM = "darkroom"
        const val ROUTE_SETTINGS = "settings"
        const val ROUTE_AUTH = "auth"
        const val ROUTE_SUBSCRIPTION = "subscription"
    }
}
