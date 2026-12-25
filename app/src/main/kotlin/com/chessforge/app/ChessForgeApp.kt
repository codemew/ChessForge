package com.chessforge.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.chessforge.chess.Move
import com.chessforge.design.SecondaryButton
import com.chessforge.library.LibraryScreen
import com.chessforge.library.LibraryViewModel
import com.chessforge.play.GameActions
import com.chessforge.play.GameScreen
import com.chessforge.play.GameScreenState
import com.chessforge.play.GameViewModel
import com.chessforge.play.HomeScreen
import com.chessforge.play.HomeViewModel
import com.chessforge.play.NewComputerGameScreen
import com.chessforge.play.NewTwoPlayerGameScreen
import com.chessforge.progress.ProgressScreen
import com.chessforge.progress.ProgressViewModel
import com.chessforge.settings.LicencesScreen
import com.chessforge.settings.SettingsScreen
import com.chessforge.settings.SettingsViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.io.IOException
import kotlin.reflect.KClass
import com.chessforge.design.R as DesignR
import com.chessforge.play.R as PlayR

@Serializable internal data object HomeRoute

@Serializable internal data object GamesRoute

@Serializable internal data object ProgressRoute

@Serializable internal data object SettingsRoute

@Serializable internal data object LicencesRoute

@Serializable internal data object NewComputerGameRoute

@Serializable internal data object NewTwoPlayerGameRoute

@Serializable internal data class GameRoute(val id: String)

private enum class Tab(val route: Any, val type: KClass<*>, @DrawableRes val icon: Int, @StringRes val label: Int) {
    PLAY(HomeRoute, HomeRoute::class, DesignR.drawable.ic_play_arrow, R.string.nav_play),
    GAMES(GamesRoute, GamesRoute::class, DesignR.drawable.ic_history, R.string.nav_games),
    PROGRESS(ProgressRoute, ProgressRoute::class, DesignR.drawable.ic_trending_up, R.string.nav_progress),
    SETTINGS(SettingsRoute, SettingsRoute::class, DesignR.drawable.ic_settings, R.string.nav_settings),
}

/**
 * The app's frame. The current screen keeps its place in the composition whether the tabs are at the bottom
 * or the side, so folding, unfolding and resizing never reset it.
 */
@Composable
fun ChessForgeApp(container: AppContainer, activity: Activity) {
    val navigator = rememberNavController()
    val entry by navigator.currentBackStackEntryAsState()
    val tab = Tab.entries.firstOrNull { entry?.destination?.hasRoute(it.type) == true }
    Surface(color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val tabsAtSide = maxWidth >= 600.dp
            Row {
                if (tab != null && tabsAtSide) SideTabs(tab, navigator)
                Column(Modifier.weight(1f)) {
                    Box(Modifier.weight(1f)) { Screens(container, activity, navigator, tabsAtSide) }
                    if (tab != null && !tabsAtSide) BottomTabs(tab, navigator)
                }
            }
        }
    }
}

@Composable
private fun SideTabs(selected: Tab, navigator: NavHostController) {
    NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
        // Keeps the tabs near the middle of the edge, where the thumb rests on a tablet.
        Box(Modifier.weight(1f))
        for (tab in Tab.entries) {
            NavigationRailItem(
                selected = tab == selected,
                onClick = { navigator.open(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
            )
        }
        Box(Modifier.weight(1f))
    }
}

@Composable
private fun BottomTabs(selected: Tab, navigator: NavHostController) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        for (tab in Tab.entries) {
            NavigationBarItem(
                selected = tab == selected,
                onClick = { navigator.open(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
            )
        }
    }
}

private fun NavHostController.open(tab: Tab) = navigate(tab.route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

private const val FADE_MILLIS = 160

@Composable
private fun Screens(container: AppContainer, activity: Activity, navigator: NavHostController, tabsAtSide: Boolean) {
    val files = remember(activity) { GameFiles(activity, container.games) }
    val scope = rememberCoroutineScope()
    // The bottom tabs already keep clear of the bottom edge, and the side tabs of the left one.
    val clearEdges = WindowInsetsSides.Top + if (tabsAtSide) WindowInsetsSides.End + WindowInsetsSides.Bottom else WindowInsetsSides.Horizontal
    val tabPage = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(clearEdges))

    NavHost(
        navigator,
        HomeRoute,
        Modifier.fillMaxSize(),
        enterTransition = { fadeIn(tween(FADE_MILLIS)) },
        exitTransition = { fadeOut(tween(FADE_MILLIS)) },
    ) {
        composable<HomeRoute> {
            val model = viewModel { HomeViewModel(container.games, container.starter) }
            val state by model.state.collectAsStateWithLifecycle()
            HomeScreen(
                state,
                onContinue = { navigator.navigate(GameRoute(it)) { launchSingleTop = true } },
                onPlayComputer = { navigator.navigate(NewComputerGameRoute) { launchSingleTop = true } },
                onTwoPlayers = { navigator.navigate(NewTwoPlayerGameRoute) { launchSingleTop = true } },
                modifier = tabPage,
            )
        }
        composable<NewComputerGameRoute> {
            NewComputerGameScreen(
                onStart = { mode -> navigator.navigate(GameRoute(container.starter.start(mode))) { popUpTo<HomeRoute>() } },
                onLeave = dropUnlessResumed { navigator.popBackStack() },
            )
        }
        composable<NewTwoPlayerGameRoute> {
            NewTwoPlayerGameScreen(
                onStart = { mode -> navigator.navigate(GameRoute(container.starter.start(mode))) { popUpTo<HomeRoute>() } },
                onLeave = dropUnlessResumed { navigator.popBackStack() },
            )
        }
        composable<GameRoute>(
            // The board should be there at once, not fade in over the previous one.
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
        ) { entry ->
            GameDestination(entry.toRoute<GameRoute>().id, container, activity, navigator, files)
        }
        composable<GamesRoute> {
            val model = viewModel { LibraryViewModel(container.games) }
            val state by model.state.collectAsStateWithLifecycle()
            LibraryScreen(
                state,
                onOpen = { navigator.navigate(GameRoute(it)) { launchSingleTop = true } },
                onShare = { scope.launch { files.share(it) } },
                onDelete = model::delete,
                onUndoDelete = model::undoDelete,
                onDeleteSettled = model::settleDelete,
                modifier = tabPage,
            )
        }
        composable<ProgressRoute> {
            val model = viewModel { ProgressViewModel(container.games, container.reviews, container.analyst) }
            LifecycleStartEffect(model) {
                model.setVisible(true)
                onStopOrDispose { model.setVisible(false) }
            }
            val state by model.state.collectAsStateWithLifecycle()
            ProgressScreen(state, model::reviewAll, model::stop, tabPage)
        }
        composable<SettingsRoute> {
            val model = viewModel { SettingsViewModel(container.settings) }
            val settings by model.settings.collectAsStateWithLifecycle()
            val export = rememberExport(activity, container, files)
            settings?.let {
                SettingsScreen(
                    it,
                    version = remember { activity.packageManager.getPackageInfo(activity.packageName, 0).versionName.orEmpty() },
                    onChange = model::change,
                    onExportGames = export,
                    onLicences = { navigator.navigate(LicencesRoute) { launchSingleTop = true } },
                    modifier = tabPage,
                )
            }
        }
        composable<LicencesRoute> { LicencesScreen(onLeave = dropUnlessResumed { navigator.popBackStack() }) }
    }
}

@Composable
private fun GameDestination(id: String, container: AppContainer, activity: Activity, navigator: NavHostController, files: GameFiles) {
    val model = viewModel { GameViewModel(id, container.games, container.reviews, container.opponent, container.analyst, container.clock) }
    LifecycleStartEffect(model) {
        model.setVisible(true)
        onStopOrDispose { model.setVisible(false) }
    }
    val leave = dropUnlessResumed { navigator.popBackStack() }
    val state by model.state.collectAsStateWithLifecycle()
    when (val current = state) {
        GameScreenState.Loading -> Unit
        GameScreenState.Unavailable -> Unavailable(leave)
        is GameScreenState.Ready -> {
            val actions = remember(model, leave) {
                object : GameActions {
                    override fun play(move: Move) = model.play(move)
                    override fun undo() = model.undo()
                    override fun redo() = model.redo()
                    override fun flipBoard() = model.flipBoard()
                    override fun view(ply: Int) = model.view(ply)
                    override fun browse(index: Int) = model.browse(index)
                    override fun askCoach() = model.askCoach()
                    override fun dismissCoach() = model.dismissCoach()
                    override fun review() = model.review()
                    override fun showOverview() = model.showOverview()
                    override fun showVariation(show: Boolean) = model.showVariation(show)
                    override fun resign() = model.resign()
                    override fun agreeDraw() = model.agreeDraw()
                    override fun claimDraw() = model.claimDraw()
                    override fun retryComputer() = model.retryComputer()
                    override fun leave() = leave()

                    override fun share() {
                        model.record?.let(files::share)
                    }

                    override fun playAgain() {
                        val mode = model.record?.mode ?: return
                        navigator.navigate(GameRoute(container.starter.start(mode))) {
                            popUpTo<GameRoute> { inclusive = true }
                        }
                    }
                }
            }
            GameScreen(current.ui, actions, hinge = rememberHinge(activity))
        }
    }
}

@Composable
private fun Unavailable(onLeave: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(32.dp), Arrangement.Center, Alignment.CenterHorizontally) {
        Text(stringResource(PlayR.string.play_unavailable), style = MaterialTheme.typography.bodyLarge)
        SecondaryButton(stringResource(PlayR.string.play_leave), onLeave, Modifier.padding(top = 20.dp))
    }
}

/** Asks where to put the file, then writes every game to it. */
@Composable
private fun rememberExport(activity: Activity, container: AppContainer, files: GameFiles): () -> Unit {
    val launcher = rememberLauncherForActivityResult(CreateDocument("application/x-chess-pgn")) { destination ->
        // Outlives this screen, so that leaving it cannot cut the file short.
        if (destination != null) container.scope.launch {
            val message = try {
                val count = files.export(destination)
                if (count == 0) {
                    activity.getString(R.string.export_none)
                } else {
                    activity.resources.getQuantityString(R.plurals.export_done, count, count)
                }
            } catch (_: IOException) {
                activity.getString(R.string.export_failed)
            }
            activity.runOnUiThread { Toast.makeText(activity, message, Toast.LENGTH_LONG).show() }
        }
    }
    val fileName = stringResource(R.string.export_file_name)
    return {
        try {
            launcher.launch(fileName)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(activity, R.string.export_failed, Toast.LENGTH_LONG).show()
        }
    }
}
