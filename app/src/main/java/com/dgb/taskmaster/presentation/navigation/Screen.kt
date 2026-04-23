package com.dgb.taskmaster.presentation.navigation

sealed class Screen(val route: String) {

    data object TaskList : Screen("tasks")

    data object Settings : Screen("settings")

    data object TaskForm : Screen("task_form")

    data object TaskFormWithId : Screen("task_form/{taskId}") {

        fun createRoute(taskId: Int): String = "task_form/$taskId"

    }

}