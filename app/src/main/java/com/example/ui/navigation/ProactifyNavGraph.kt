package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AddTaskScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.viewmodel.MainViewModel
import kotlinx.serialization.Serializable

@Serializable
object HomeDestination

@Serializable
object AddTaskDestination

@Serializable
object SettingsDestination

@Composable
fun ProactifyNavGraph(viewModelFactory: ViewModelProvider.Factory) {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel(factory = viewModelFactory)
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()
    val isPrioritizing by viewModel.isPrioritizing.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val aiVoice by viewModel.aiVoice.collectAsStateWithLifecycle()
    val quote by viewModel.randomQuote.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = HomeDestination) {
        composable<HomeDestination> {
            HomeScreen(
                tasks = tasks,
                isPrioritizing = isPrioritizing,
                userName = userName,
                quote = quote,
                onAddTaskClick = { navController.navigate(AddTaskDestination) },
                onPrioritizeClick = { viewModel.prioritizeWithAi() },
                onSettingsClick = { navController.navigate(SettingsDestination) },
                onToggleTask = { viewModel.toggleTaskCompletion(it) },
                onDeleteTask = { viewModel.deleteTask(it) }
            )
        }
        composable<AddTaskDestination> {
            AddTaskScreen(
                onSaveTask = { title, desc ->
                    viewModel.addTask(title, desc)
                    navController.popBackStack()
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable<SettingsDestination> {
            SettingsScreen(
                userName = userName,
                aiVoice = aiVoice,
                onUserNameChanged = { viewModel.updateUserName(it) },
                onAiVoiceChanged = { viewModel.updateAiVoice(it) },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
