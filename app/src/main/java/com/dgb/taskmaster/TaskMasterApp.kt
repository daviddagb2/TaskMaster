package com.dgb.taskmaster

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dgb.taskmaster.data.ThemePreferencesStore
import com.dgb.taskmaster.data.local.database.AppDatabase
import com.dgb.taskmaster.data.repository.TaskRepositoryImpl
import com.dgb.taskmaster.domain.model.ThemeMode
import com.dgb.taskmaster.presentation.navigation.Screen
import com.dgb.taskmaster.presentation.settings.SettingsScreen
import com.dgb.taskmaster.presentation.settings.SettingsViewModel
import com.dgb.taskmaster.presentation.settings.SettingsViewModelFactory
import com.dgb.taskmaster.presentation.taskform.TaskFormScreen
import com.dgb.taskmaster.presentation.taskform.TaskFormViewModel
import com.dgb.taskmaster.presentation.taskform.TaskFormViewModelFactory
import com.dgb.taskmaster.presentation.tasklist.TaskListScreen
import com.dgb.taskmaster.presentation.tasklist.TaskViewModel
import com.dgb.taskmaster.presentation.tasklist.TaskViewModelFactory
import com.dgb.taskmaster.ui.theme.TaskMasterTheme


@Composable
fun TaskMasterApp() {

    val context = LocalContext.current
    val themeStore = remember { ThemePreferencesStore(context) }
    val settingsFactory = remember { SettingsViewModelFactory(themeStore) }
    val settingsViewModel: SettingsViewModel = viewModel(factory = settingsFactory)
    val systemDark = isSystemInDarkTheme()
    val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }

    TaskMasterTheme(darkTheme = darkTheme){

        val navController = rememberNavController()

        val repository = remember {
            val db = AppDatabase.getInstance(context.applicationContext)
            TaskRepositoryImpl(db.taskDao())
        }

        val taskListFactory = remember {
            TaskViewModelFactory(repository)
        }

        val taskViewModel: TaskViewModel = viewModel(factory = taskListFactory)

        NavHost(
            navController = navController,
            startDestination = Screen.TaskList.route,
            modifier = Modifier.fillMaxSize()
        ){
            composable(Screen.TaskList.route){
                TaskListScreen(
                    viewModel = taskViewModel,
                    onOpenSettings = {
                        navController.navigate(Screen.Settings.route)
                    },
                    modifier = Modifier.fillMaxSize(),
                    onAddTask = {
                        navController.navigate(Screen.TaskForm.route)
                    },
                    onEditTask = { taskId ->
                        navController.navigate(
                            Screen.TaskFormWithId.createRoute(taskId)
                        )
                    }
                )
            }

            composable(Screen.Settings.route){
                SettingsScreen(
                    viewModel = settingsViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            composable(Screen.TaskForm.route) {
                val formFactory = remember {
                    TaskFormViewModelFactory(repository = repository)
                }

                val formViewModel: TaskFormViewModel = viewModel(factory = formFactory)
                TaskFormScreen(
                    viewModel = formViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxSize(),
                    )
            }

            composable(
                route = Screen.TaskFormWithId.route,
                arguments = listOf(
                    navArgument("taskId") {
                        type = NavType.IntType
                    }
                ),
                ) { backStackEntry ->

                val taskId = backStackEntry.arguments?.getInt("taskId")
                val formFactory = remember(taskId) {
                    TaskFormViewModelFactory(
                        repository = repository,
                        taskId = taskId
                    )
                }

                val formViewModel: TaskFormViewModel = viewModel(factory = formFactory)
                TaskFormScreen(
                    viewModel = formViewModel,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxSize(),
                    )
            }
        }
    }
}
