package com.mojdesoh.memora.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mojdesoh.memora.repository.MemoraRepository
import com.mojdesoh.memora.ui.MemoraViewModelFactory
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
    fun study(wordSetId: Long) = "study/$wordSetId"
    fun edit(wordSetId: Long) = "edit/$wordSetId"
}

@Composable
fun MemoraNavHost(repository: MemoraRepository) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            val viewModel: HomeViewModel = viewModel(
                factory = MemoraViewModelFactory(repository) { HomeViewModel(it) }
            )
            HomeScreen(
                viewModel = viewModel,
                onImportClick = { navController.navigate(Routes.IMPORT) },
                onWordSetClick = { id -> navController.navigate(Routes.study(id)) },
                onEditClick = { id -> navController.navigate(Routes.edit(id)) }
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
            StudyScreen(viewModel = viewModel)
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
    }
}
