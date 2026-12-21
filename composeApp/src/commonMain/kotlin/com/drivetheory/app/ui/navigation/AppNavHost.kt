package com.drivetheory.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.drivetheory.app.domain.model.Country
import com.drivetheory.app.domain.model.PracticeKind
import com.drivetheory.app.ui.country.CountryScreen
import com.drivetheory.app.ui.drive.DriveScreen
import com.drivetheory.app.ui.drive.DrivesScreen
import com.drivetheory.app.ui.exam.ExamScreen
import com.drivetheory.app.ui.guide.GuideScreen
import com.drivetheory.app.ui.home.HomeActions
import com.drivetheory.app.ui.home.HomeScreen
import com.drivetheory.app.ui.practice.PracticeArgs
import com.drivetheory.app.ui.practice.PracticeScreen
import com.drivetheory.app.ui.settings.SettingsScreen
import com.drivetheory.app.ui.signs.SignsScreen
import com.drivetheory.app.ui.topics.TopicsScreen
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable data object CountryRoute
@Serializable data object HomeRoute
@Serializable data object TopicsRoute
@Serializable data class PracticeRoute(val kind: String, val category: String? = null)
@Serializable data object ExamRoute
@Serializable data object SignsRoute
@Serializable data object GuideRoute
@Serializable data object SettingsRoute
@Serializable data object DrivesRoute
@Serializable data class DriveRoute(val id: String)

private const val DURATION = 340

// Material shared-axis X: forward slides in from the right, back slides in from the left, both with a fade.
private fun AnimatedContentTransitionScope<NavBackStackEntry>.enter(): EnterTransition =
    slideInHorizontally(tween(DURATION)) { it / 4 } + fadeIn(tween(DURATION))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.exit(): ExitTransition =
    slideOutHorizontally(tween(DURATION)) { -it / 4 } + fadeOut(tween(DURATION / 2))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.popEnter(): EnterTransition =
    slideInHorizontally(tween(DURATION)) { -it / 4 } + fadeIn(tween(DURATION))

private fun AnimatedContentTransitionScope<NavBackStackEntry>.popExit(): ExitTransition =
    slideOutHorizontally(tween(DURATION)) { it / 4 } + fadeOut(tween(DURATION / 2))

/** Opens [route] unless it is already on top: a quick double tap never stacks the same screen twice. */
private fun <T : Any> NavHostController.open(route: T) = navigate(route) { launchSingleTop = true }

/**
 * [startAtHome] must stay the same for the life of the host: a changed start destination makes NavHost rebuild its
 * graph and drop the whole back stack.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    startAtHome: Boolean,
    onCountry: (country: Country, onSaved: () -> Unit) -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = if (startAtHome) HomeRoute else CountryRoute,
        enterTransition = { enter() },
        exitTransition = { exit() },
        popEnterTransition = { popEnter() },
        popExitTransition = { popExit() },
    ) {
        composable<CountryRoute> {
            CountryScreen(onCountry = { country ->
                // Open Home once the country is stored, so Home never starts without one.
                onCountry(country) {
                    navController.navigate(HomeRoute) {
                        popUpTo(CountryRoute) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            })
        }
        composable<HomeRoute> {
            HomeScreen(
                viewModel = koinViewModel(),
                actions = HomeActions(
                    onTopics = { navController.open(TopicsRoute) },
                    onExam = { navController.open(ExamRoute) },
                    onDrives = { navController.open(DrivesRoute) },
                    onMistakes = { navController.open(PracticeRoute(PracticeKind.MISTAKES.name)) },
                    onQuick = { navController.open(PracticeRoute(PracticeKind.QUICK.name)) },
                    onSigns = { navController.open(SignsRoute) },
                    onGuide = { navController.open(GuideRoute) },
                    onSettings = { navController.open(SettingsRoute) },
                ),
            )
        }
        composable<TopicsRoute> {
            TopicsScreen(
                viewModel = koinViewModel(),
                onTopic = { key -> navController.open(PracticeRoute(PracticeKind.TOPIC.name, key)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<PracticeRoute> { entry ->
            val route = entry.toRoute<PracticeRoute>()
            val args = PracticeArgs(
                kind = PracticeKind.entries.firstOrNull { it.name == route.kind } ?: PracticeKind.QUICK,
                categoryKey = route.category,
            )
            PracticeScreen(
                viewModel = koinViewModel(key = "${route.kind}:${route.category}") { parametersOf(args) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<ExamRoute> {
            ExamScreen(viewModel = koinViewModel(), onBack = { navController.popBackStack() })
        }
        composable<SignsRoute> {
            SignsScreen(
                viewModel = koinViewModel(),
                onQuiz = { navController.open(PracticeRoute(PracticeKind.TOPIC.name, "signs")) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<GuideRoute> {
            GuideScreen(viewModel = koinViewModel(), onBack = { navController.popBackStack() })
        }
        composable<DrivesRoute> {
            DrivesScreen(
                viewModel = koinViewModel(),
                onDrive = { id -> navController.open(DriveRoute(id)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<DriveRoute> { entry ->
            val route = entry.toRoute<DriveRoute>()
            DriveScreen(
                viewModel = koinViewModel(key = "drive:${route.id}") { parametersOf(route.id) },
                onBack = { navController.popBackStack() },
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(viewModel = koinViewModel(), onBack = { navController.popBackStack() })
        }
    }
}
