package com.sakura.money_recorder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.sakura.money_recorder.ui.navigation.MoneyRecorderNavHost
import com.sakura.money_recorder.ui.theme.MoneyRecorderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MoneyRecorderTheme {
                MoneyRecorderApp()
            }
        }
    }
}

@Composable
fun MoneyRecorderApp(
    navController: NavHostController = rememberNavController()
){
    MoneyRecorderNavHost(
        navController = navController
    )
}