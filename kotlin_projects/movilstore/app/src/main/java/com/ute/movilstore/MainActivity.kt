package com.ute.movilstore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ute.movilstore.ui.theme.MovilstoreTheme
import com.ute.movilstore.ui.MovilStoreNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MovilstoreTheme {
                MovilStoreNavGraph()
            }
        }
    }
}