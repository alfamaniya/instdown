package com.alfamaniya.instdown

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.alfamaniya.instdown.core.designsystem.InstDownTheme
import com.alfamaniya.instdown.feature.home.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            InstDownTheme {
                HomeScreen()
            }
        }
    }
}
