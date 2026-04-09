package com.yourapp.tryness_ver20

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yourapp.tryness_ver20.navigation.AppNavigation
import com.yourapp.tryness_ver20.ui.theme.Tryness_ver20Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Tryness_ver20Theme {
                AppNavigation()
            }
        }
    }
}
