package com.sunnah365.learn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sunnah365.learn.data.DayContent
import com.sunnah365.learn.ui.AppStrings
import com.sunnah365.learn.ui.screens.AmalScreen
import com.sunnah365.learn.ui.screens.DailyStoryScreen
import com.sunnah365.learn.ui.screens.DayCompleteScreen
import com.sunnah365.learn.ui.screens.HomeScreen
import com.sunnah365.learn.ui.screens.LockedDayScreen
import com.sunnah365.learn.ui.screens.ReflectionScreen
import com.sunnah365.learn.ui.screens.WelcomeScreen
import com.sunnah365.learn.ui.theme.Sunnah365Theme

private object Routes {
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val STORY = "story/{day}"
    const val REFLECTION = "reflection/{day}"
    const val AMAL = "amal/{day}"
    const val COMPLETE = "complete/{day}"
    const val LOCKED = "locked/{day}"

    fun story(day: Int) = "story/$day"
    fun reflection(day: Int) = "reflection/$day"
    fun amal(day: Int) = "amal/$day"
    fun complete(day: Int) = "complete/$day"
    fun locked(day: Int) = "locked/$day"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel()
            val progress by viewModel.progress.collectAsState()

            Sunnah365Theme(languageCode = progress.languageCode) {
                val navController = rememberNavController()
                Sunnah365NavHost(navController = navController, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun Sunnah365NavHost(navController: NavHostController, viewModel: AppViewModel) {
    val progress by viewModel.progress.collectAsState()
    val lang = progress.languageCode
    val days = viewModel.content.all()
    val today = viewModel.todayEpochDay()

    NavHost(
        navController = navController,
        startDestination = if (progress.hasSeenWelcome) Routes.HOME else Routes.WELCOME,
    ) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                titleText = AppStrings.welcomeTitle(lang),
                subtitleText = AppStrings.welcomeSubtitle(lang),
                beginText = AppStrings.beginGently(lang),
                onBegin = {
                    viewModel.setHasSeenWelcome()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.HOME) {
            val unlockedDay = progress.unlockedDay(today)
            HomeScreen(
                languageCode = lang,
                days = days,
                unlockedDay = unlockedDay,
                highestCompletedDay = progress.highestCompletedDay,
                onDayClick = { day ->
                    if (progress.isLocked(day.day, today)) {
                        navController.navigate(Routes.locked(day.day))
                    } else {
                        navController.navigate(Routes.story(day.day))
                    }
                },
                onToggleLanguage = { viewModel.toggleLanguage() },
            )
        }

        composable(
            Routes.STORY,
            arguments = listOf(navArgument("day") { type = NavType.IntType }),
        ) { backStackEntry ->
            val dayNumber = backStackEntry.arguments?.getInt("day") ?: 1
            val day = requireDay(days, dayNumber)
            DailyStoryScreen(
                dayLabel = AppStrings.phaseLabel(lang, day.phase).let { "${AppStrings.dayShort(lang, day.day)} · ${it.substringBefore(" ·")}" },
                title = day.title.forLanguage(lang),
                story = day.story.forLanguage(lang),
                heartLine = day.heartLine.forLanguage(lang),
                continueText = AppStrings.continueLabel(lang),
                onBack = { navController.popBackStack() },
                onContinue = { navController.navigate(Routes.reflection(dayNumber)) },
            )
        }

        composable(
            Routes.REFLECTION,
            arguments = listOf(navArgument("day") { type = NavType.IntType }),
        ) { backStackEntry ->
            val dayNumber = backStackEntry.arguments?.getInt("day") ?: 1
            val day = requireDay(days, dayNumber)
            ReflectionScreen(
                dayLabel = AppStrings.aMomentToReflect(lang, dayNumber),
                question = day.reflection.forLanguage(lang),
                placeholderText = AppStrings.noWrongAnswer(lang),
                skipText = AppStrings.skipForNow(lang),
                continueText = AppStrings.continueLabel(lang),
                onSkip = { navController.navigate(Routes.amal(dayNumber)) },
                onContinue = { navController.navigate(Routes.amal(dayNumber)) },
            )
        }

        composable(
            Routes.AMAL,
            arguments = listOf(navArgument("day") { type = NavType.IntType }),
        ) { backStackEntry ->
            val dayNumber = backStackEntry.arguments?.getInt("day") ?: 1
            val day = requireDay(days, dayNumber)
            AmalScreen(
                dayLabel = AppStrings.aSmallAmal(lang, dayNumber),
                actionText = day.amal.forLanguage(lang),
                commitText = AppStrings.illTryThisToday(lang),
                tomorrowHint = day.tomorrowHint.forLanguage(lang),
                onCommit = {
                    viewModel.markDayCompleted(dayNumber)
                    navController.navigate(Routes.complete(dayNumber)) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                },
            )
        }

        composable(
            Routes.COMPLETE,
            arguments = listOf(navArgument("day") { type = NavType.IntType }),
        ) { backStackEntry ->
            val dayNumber = backStackEntry.arguments?.getInt("day") ?: 1
            DayCompleteScreen(
                celebrationLine = AppStrings.celebrationLine(lang),
                dayCompleteLabel = AppStrings.dayCompleteLabel(lang, dayNumber),
                returnHomeText = AppStrings.returnHome(lang),
                onReturnHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
            )
        }

        composable(
            Routes.LOCKED,
            arguments = listOf(navArgument("day") { type = NavType.IntType }),
        ) { backStackEntry ->
            val dayNumber = backStackEntry.arguments?.getInt("day") ?: 1
            LockedDayScreen(
                backText = AppStrings.back(lang),
                lockedTitle = AppStrings.lockedTitle(lang, dayNumber),
                lockedSubtitle = AppStrings.lockedSubtitle(lang),
                onBack = { navController.popBackStack() },
            )
        }
    }
}

private fun requireDay(days: List<DayContent>, number: Int): DayContent =
    days.first { it.day == number }
