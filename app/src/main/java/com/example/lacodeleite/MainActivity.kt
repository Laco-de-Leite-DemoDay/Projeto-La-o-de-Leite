package com.example.lacodeleite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

// Entrada do app: a Activity so abre o Compose e entrega o resto para AppRoot.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AppRoot() }
    }
}