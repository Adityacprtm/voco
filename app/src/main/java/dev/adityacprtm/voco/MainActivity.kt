package dev.adityacprtm.voco

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import dev.adityacprtm.voco.presentation.navigation.VocoNavHost
import dev.adityacprtm.voco.presentation.theme.VocoTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VocoTheme {
                VocoNavHost()
            }
        }
    }
}
