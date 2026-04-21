package com.example.pcbbricks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.pcbbricks.navigation.AppNavGraph
import com.example.pcbbricks.ui.theme.PCBBricksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApp()
        }
    }
}

@Composable
fun MyApp() {
    PCBBricksTheme {
        val navController = rememberNavController()
        AppNavGraph(navController = navController)
    }
}
