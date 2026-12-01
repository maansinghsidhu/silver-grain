package io.appfactory.silvergrain

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import io.appfactory.silvergrain.ui.AppRoot

class MainActivity : ComponentActivity() {
    private val startRouteState = mutableStateOf(ROUTE_METER)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        startRouteState.value = extractRoute(intent)
        setContent {
            AppRoot(initialRoute = startRouteState.value)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        startRouteState.value = extractRoute(intent)
    }

    private fun extractRoute(intent: Intent?): String =
        intent?.getStringExtra(EXTRA_START_ROUTE)?.takeIf {
            it in setOf(ROUTE_METER, ROUTE_LOGBOOK, ROUTE_DARKROOM, ROUTE_SETTINGS)
        } ?: ROUTE_METER

    companion object {
        const val EXTRA_START_ROUTE = "extra_start_route"
        const val ROUTE_METER = "meter"
        const val ROUTE_LOGBOOK = "logbook"
        const val ROUTE_DARKROOM = "darkroom"
        const val ROUTE_SETTINGS = "settings"
    }
}
