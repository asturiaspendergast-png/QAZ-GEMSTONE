package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.qaz.core.QazBootRecoveryManager
import com.example.qaz.ui.QazDesktopRoot
import com.example.qaz.viewmodel.QazDesktopViewModel
import com.example.ui.theme.QazGemstoneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        QazBootRecoveryManager.installUncaughtExceptionHandler(applicationContext)
        enableEdgeToEdge()
        setContent {
            QazGemstoneTheme {
                val vm: QazDesktopViewModel = viewModel()
                QazDesktopRoot(viewModel = vm)
            }
        }
    }
}
