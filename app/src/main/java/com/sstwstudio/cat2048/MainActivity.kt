package com.sstwstudio.cat2048

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sstwstudio.cat2048.ui.Cat2048App
import com.sstwstudio.cat2048.ui.Cat2048Theme
import com.sstwstudio.cat2048.ui.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            Cat2048Theme {
                val viewModel: GameViewModel = viewModel()
                BackHandler(enabled = viewModel.ui.showEncyclopedia) {
                    viewModel.closeEncyclopedia()
                }
                Cat2048App(viewModel)
            }
        }
    }
}
