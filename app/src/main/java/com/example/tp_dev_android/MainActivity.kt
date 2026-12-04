package com.example.tp_dev_android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.tp_dev_android.ui.navigation.AppNavHost
import com.example.tp_dev_android.ui.theme.TP_dev_androidTheme

/**
 * Unique Activity de l'app : elle applique le thème et affiche le NavHost,
 * qui se charge ensuite de tous les écrans.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TP_dev_androidTheme {
                AppNavHost()
            }
        }
    }
}
