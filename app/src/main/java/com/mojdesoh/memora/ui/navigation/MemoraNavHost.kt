package com.mojdesoh.memora.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mojdesoh.memora.repository.MemoraRepository
import com.mojdesoh.memora.ui.MemoraViewModelFactory
import com.mojdesoh.memora.ui.details.WordSetDetailsScreen
import com.mojdesoh.memora.ui.details.WordSetDetailsViewModel
import com.mojdesoh.memora.ui.edit.EditWordSetScreen
import com.mojdesoh.memora.ui.edit.EditWordSetViewModel
import com.mojdesoh.memora.ui.home.HomeScreen
import com.mojdesoh.memora.ui.home.HomeViewModel
import com.mojdesoh.memora.ui.importflow.ImportScreen
import com.mojdesoh.memora.ui.importflow.ImportViewModel
import com.mojdesoh.memora.ui.study.StudyScreen
import com.mojdesoh.memora.ui.study.StudyViewModel

private object Routes {
    const val HOME = "home"
    const val IMPORT = "import"
    const val STUDY = "study/{wordSetId}"
    const val EDIT = "edit/{wordSetId}"
    const val DETAILS = "details/{wordSetId}"
    fun study(wordSetId: Long) = "study/$wordSetId"
    fun edit(wordSetId: Long) = "edit/$wordSetId"
    fun details(wordSetId: Long) = "details/$wordSetId"
}

@Composable
fun MemoraNavHost(repository: MemoraRepository) {
    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == Routes.HOME,
                    onClick = {
                        if (currentRoute != Routes.HOME) {
                            navController.popBackStack(Routes.HOME, inclusive = false)
                        }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
            }
        }
    ) { outerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(outerPadding)
        ) {
            composable(Routes.HOME) {
                val viewModel: HomeViewModel = viewModel(
                    factory = MemoraViewModelFactory(repository) { HomeViewModel(it) }
                )
                HomeScreen(
                    viewModel = viewModel,
                    onImportClick = { navController.navigate(Routes.IMPORT) },
                    onWordSetClick = { id -> navController.navigate(Routes.study(id)) },
                    onEditClick = { id -> navController.navigate(Routes.edit(id)) },
                    onDetailsClick = { id -> navController.navigate(Routes.details(id)) }
                )
            }
            composable(Routes.IMPORT) {
                val viewModel: ImportViewModel = viewModel(
                    factory = MemoraViewModelFactory(repository) { ImportViewModel(it) }
                )
                ImportScreen(
                    viewModel = viewModel,
                    onDone = {
                        navController.popBackStack(Routes.HOME, inclusive = false)
                    },
                    onCancel = {
                        navController.popBackStack(Routes.HOME, inclusive = false)
                    }
                )
            }
            composable(
                route = Routes.STUDY,
                arguments = listOf(navArgument("wordSetId") { type = NavType.LongType })
            ) { backStackEntry ->
                val wordSetId = backStackEntry.arguments?.getLong("wordSetId") ?: 0L
                val viewModel: StudyViewModel = viewModel(
                    factory = MemoraViewModelFactory(repository) { StudyViewModel(it, wordSetId) }
                )
                StudyScreen(
                    viewModel = viewModel,
                    onHome = { navController.popBackStack(Routes.HOME, inclusive = false) }
                )
            }
            composable(
                route = Routes.EDIT,
                arguments = listOf(navArgument("wordSetId") { type = NavType.LongType })
            ) { backStackEntry ->
                val wordSetId = backStackEntry.arguments?.getLong("wordSetId") ?: 0L
                val viewModel: EditWordSetViewModel = viewModel(
                    factory = MemoraViewModelFactory(repository) { EditWordSetViewModel(it, wordSetId) }
                )
                EditWordSetScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.DETAILS,
                arguments = listOf(navArgument("wordSetId") { type = NavType.LongType })
            ) { backStackEntry ->
                val wordSetId = backStackEntry.arguments?.getLong("wordSetId") ?: 0L
                val viewModel: WordSetDetailsViewModel = viewModel(
                    factory = MemoraViewModelFactory(repository) { WordSetDetailsViewModel(it, wordSetId) }
                )
                WordSetDetailsScreen(viewModel = viewModel)
            }
        }
    }
}
