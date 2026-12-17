package com.example.newsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.newsapp.core.ui.NewsTheme
import com.example.newsapp.feature.dashboard.DashboardRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NewsTheme {
                NavHost(navController = rememberNavController(), startDestination = DASHBOARD) {
                    composable(DASHBOARD) { DashboardRoute() }
                }
            }
        }
    }

    private companion object {
        const val DASHBOARD = "dashboard"
    }
}
