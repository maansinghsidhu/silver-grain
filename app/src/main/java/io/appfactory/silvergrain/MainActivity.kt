package io.appfactory.silvergrain

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.appfactory.silvergrain.ui.AppRoot
import io.appfactory.silvergrain.ui.theme.AppFactoryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppFactoryTheme {
                AppRoot()
            }
        }
    }
}
