package com.example.karchuvecha

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.karchuvecha.ui.navigation.AppNavigation
import com.example.karchuvecha.ui.theme.KarchuVechaTheme
import com.example.karchuvecha.ui.viewmodel.ExpenseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KarchuVechaTheme {
                val viewModel: ExpenseViewModel = viewModel()
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}