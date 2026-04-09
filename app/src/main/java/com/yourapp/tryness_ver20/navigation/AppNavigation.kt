package com.yourapp.tryness_ver20.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yourapp.tryness_ver20.ui.screens.*
import com.yourapp.tryness_ver20.ui.viewmodels.*
import java.net.URLDecoder
import java.net.URLEncoder

object AppRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val DECK_DETAILS_ROUTE = "deck_details"
    const val DECK_DETAILS_ARG_ID = "deckId"
    const val DECK_DETAILS_ARG_NAME = "deckName"
    const val DECK_DETAILS = "${DECK_DETAILS_ROUTE}/{$DECK_DETAILS_ARG_ID}/{$DECK_DETAILS_ARG_NAME}"
    const val REVIEW_ROUTE = "review"
    const val REVIEW_ARG_ID = "deckId"
    const val REVIEW = "${REVIEW_ROUTE}/{$REVIEW_ARG_ID}"
    const val PRACTICE_ROUTE = "practice"
    const val PRACTICE_ARG_ID = "deckId"
    const val PRACTICE = "${PRACTICE_ROUTE}/{$PRACTICE_ARG_ID}"
    const val BRAINSTORM_SETUP = "brainstorm_setup"
    const val BRAINSTORM_GAME_ROUTE = "brainstorm_game"
    const val BRAINSTORM_GAME_ARG_IDS = "deckIds"
    const val BRAINSTORM_GAME_ARG_COUNT = "count"
    const val BRAINSTORM_GAME = "${BRAINSTORM_GAME_ROUTE}/{$BRAINSTORM_GAME_ARG_IDS}/{$BRAINSTORM_GAME_ARG_COUNT}"
    const val GAME_RESULT = "game_result"
    const val LOOKUP = "lookup"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val gameResultSharedViewModel: GameResultSharedViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH,
        enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(400)) + fadeIn(animationSpec = tween(400)) },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(400)) + fadeOut(animationSpec = tween(400)) },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -1000 }, animationSpec = tween(400)) + fadeIn(animationSpec = tween(400)) },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { 1000 }, animationSpec = tween(400)) + fadeOut(animationSpec = tween(400)) }
    ) {
        composable(
            AppRoutes.SPLASH,
            enterTransition = { fadeIn(tween(1000)) },
            exitTransition = { fadeOut(tween(500)) }
        ) {
            SplashScreen(onTimeout = { navController.navigate(AppRoutes.HOME) { popUpTo(AppRoutes.SPLASH) { inclusive = true } } })
        }
        composable(AppRoutes.HOME) {
            HomeScreen(
                onDeckClick = { deckId, deckName -> navController.navigateToDeckDetails(deckId, deckName) },
                onLookupClick = { navController.navigate(AppRoutes.LOOKUP) },
                onBrainStormClick = { navController.navigate(AppRoutes.BRAINSTORM_SETUP) }
            )
        }
        composable(
            route = AppRoutes.DECK_DETAILS,
            arguments = listOf(
                navArgument(AppRoutes.DECK_DETAILS_ARG_ID) { type = NavType.LongType },
                navArgument(AppRoutes.DECK_DETAILS_ARG_NAME) { type = NavType.StringType }
            )
        ) {
            val deckId = it.arguments?.getLong(AppRoutes.DECK_DETAILS_ARG_ID) ?: 0L
            val deckName = URLDecoder.decode(it.arguments?.getString(AppRoutes.DECK_DETAILS_ARG_NAME) ?: "", "UTF-8")
            DeckDetailsScreen(
                deckId = deckId, deckName = deckName,
                onNavigateBack = { navController.popBackStack() },
                onReviewClick = { navController.navigate("${AppRoutes.REVIEW_ROUTE}/$deckId") },
                onPracticeClick = { navController.navigate("${AppRoutes.PRACTICE_ROUTE}/$deckId") },
                onLookupClick = { navController.navigate(AppRoutes.LOOKUP) }
            )
        }
        composable(AppRoutes.LOOKUP) {
            LookupScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(
            AppRoutes.PRACTICE, 
            arguments = listOf(navArgument(AppRoutes.PRACTICE_ARG_ID) { type = NavType.LongType }),
            enterTransition = { scaleIn(initialScale = 0.9f) + fadeIn() },
            exitTransition = { scaleOut(targetScale = 1.1f) + fadeOut() }
        ) { backStackEntry ->
            val deckId = backStackEntry.arguments?.getLong(AppRoutes.PRACTICE_ARG_ID) ?: 0L
            PracticeScreen(deckId = deckId) { result -> 
                gameResultSharedViewModel.result = result
                navController.navigate(AppRoutes.GAME_RESULT) { popUpTo(AppRoutes.PRACTICE) { inclusive = true } }
            }
        }
        composable(AppRoutes.BRAINSTORM_SETUP) {
             BrainStormSetupScreen(
                onNavigateBack = { navController.popBackStack() },
                onStartClick = { deckIds, count -> 
                    navController.navigate("${AppRoutes.BRAINSTORM_GAME_ROUTE}/${deckIds.joinToString(",")}/$count") 
                }
            )
        }
        composable(
            route = AppRoutes.BRAINSTORM_GAME,
            arguments = listOf(
                navArgument(AppRoutes.BRAINSTORM_GAME_ARG_IDS) { type = NavType.StringType },
                navArgument(AppRoutes.BRAINSTORM_GAME_ARG_COUNT) { type = NavType.IntType }
            ),
            enterTransition = { expandIn(expandFrom = androidx.compose.ui.Alignment.Center) + fadeIn() },
            exitTransition = { shrinkOut(shrinkTowards = androidx.compose.ui.Alignment.Center) + fadeOut() }
        ) {
            val deckIds = it.arguments?.getString(AppRoutes.BRAINSTORM_GAME_ARG_IDS)?.split(",")?.mapNotNull { id -> id.toLongOrNull() }?.toLongArray() ?: longArrayOf()
            val count = it.arguments?.getInt(AppRoutes.BRAINSTORM_GAME_ARG_COUNT) ?: 60
            BrainStormScreen(
                deckIds = deckIds,
                questionCount = count,
                onNavigateToResult = { result ->
                    gameResultSharedViewModel.result = result
                    navController.navigate(AppRoutes.GAME_RESULT) { popUpTo(AppRoutes.BRAINSTORM_SETUP) { inclusive = true } }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(AppRoutes.GAME_RESULT) {
            val result = gameResultSharedViewModel.result
            if (result != null) {
                GameResultScreen(result = result) {
                    navController.navigate(AppRoutes.HOME) { popUpTo(AppRoutes.HOME) { inclusive = true } }
                }
            } else {
                 navController.popBackStack()
            }
        }
        composable(AppRoutes.REVIEW, arguments = listOf(navArgument(AppRoutes.REVIEW_ARG_ID) { type = NavType.LongType })) { backStackEntry ->
            ReviewScreen(deckId = backStackEntry.arguments?.getLong(AppRoutes.REVIEW_ARG_ID) ?: 0L, onNavigateBack = { navController.popBackStack() })
        }
    }
}

fun NavHostController.navigateToDeckDetails(deckId: Long, deckName: String) {
    val encodedDeckName = URLEncoder.encode(deckName, "UTF-8")
    this.navigate("${AppRoutes.DECK_DETAILS_ROUTE}/$deckId/$encodedDeckName")
}
