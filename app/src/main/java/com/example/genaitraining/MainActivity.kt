package com.example.genaitraining

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.genaitraining.ui.hotels.HotelsScreen
import com.example.genaitraining.ui.lifts.LiftsScreen
import com.example.genaitraining.ui.theme.GenAITrainingTheme
import com.example.genaitraining.ui.trails.TrailsScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GenAITrainingTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Lifts") },
                    label = { Text("Lifts") },
                    selected = currentDestination?.route == "lifts",
                    onClick = { navController.navigate("lifts") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Trails") },
                    label = { Text("Trails") },
                    selected = currentDestination?.route == "trails",
                    onClick = { navController.navigate("trails") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Hotels") },
                    label = { Text("Hotels") },
                    selected = currentDestination?.route == "hotels",
                    onClick = { navController.navigate("hotels") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "lifts",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("lifts") {
                LiftsScreen(viewModel = hiltViewModel())
            }
            composable("trails") {
                TrailsScreen(viewModel = hiltViewModel())
            }
            composable("hotels") {
                HotelsScreen(viewModel = hiltViewModel())
            }
        }
    }
}
