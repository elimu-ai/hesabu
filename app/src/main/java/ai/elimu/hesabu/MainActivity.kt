package ai.elimu.hesabu

import ai.elimu.hesabu.ui.CountingScreen
import ai.elimu.hesabu.ui.theme.HesabuTheme
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HesabuTheme {
                CountingScreen()
            }
        }
    }
}
