package com.promptboost

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.promptboost.ui.navigation.PromptBoostNavGraph
import com.promptboost.ui.theme.PromptBoostTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PromptBoostTheme {
                val navController = rememberNavController()
                PromptBoostNavGraph(navController = navController)
            }
        }
    }
}
