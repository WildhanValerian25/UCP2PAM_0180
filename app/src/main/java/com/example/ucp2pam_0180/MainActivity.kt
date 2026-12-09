package com.example.ucp2pam_0180

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ucp2pam_0180.ui.TernakKuApp
import com.example.ucp2pam_0180.ui.theme.TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TernakKUTheme {
                TernakKuApp()
            }
        }
    }
}
