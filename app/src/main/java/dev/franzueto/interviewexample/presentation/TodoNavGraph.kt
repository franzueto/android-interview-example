package dev.franzueto.interviewexample.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.franzueto.interviewexample.presentation.add.AddTodoScreen
import dev.franzueto.interviewexample.presentation.list.TodoListScreen

private object Routes {
    const val LIST = "list"
    const val ADD = "add"
}

@Composable
fun TodoNavGraph() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            TodoListScreen(onAddClick = { nav.navigate(Routes.ADD) })
        }
        composable(Routes.ADD) {
            AddTodoScreen(onBack = { nav.popBackStack() })
        }
    }
}
