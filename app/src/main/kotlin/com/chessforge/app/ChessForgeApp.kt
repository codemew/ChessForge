package com.chessforge.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.annotation.StringRes
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.chessforge.analysis.Cause
import com.chessforge.analysis.Ground
import com.chessforge.analysis.MoveReview
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.MoveTree
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.data.EntryKind
import com.chessforge.data.Example
import com.chessforge.data.JournalEntry
import com.chessforge.data.Note
import com.chessforge.data.Rating
import com.chessforge.data.RepertoireLine
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ForgeBackground
import com.chessforge.design.SecondaryButton
import com.chessforge.design.forge
import com.chessforge.engine.EngineLine
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.GameDetails
import com.chessforge.game.GameMode
import com.chessforge.game.Style
import com.chessforge.game.TimeControl
import com.chessforge.knowledge.Course
import com.chessforge.knowledge.JournalTheme
import com.chessforge.knowledge.Lesson
import com.chessforge.knowledge.Trap
import com.chessforge.lab.EditorScreen
import com.chessforge.lab.LabActions
import com.chessforge.lab.LabPanel
import com.chessforge.lab.LabScreen
import com.chessforge.lab.LabSource
import com.chessforge.lab.LabViewModel
import com.chessforge.lab.NotesActions
import com.chessforge.lab.NotesScreen
import com.chessforge.lab.OpeningsActions
import com.chessforge.lab.OpeningsScreen
import com.chessforge.lab.OpeningsViewModel
import com.chessforge.lab.PhotoStore
import com.chessforge.lab.PhotoViewModel
import com.chessforge.learn.AcademyActions
import com.chessforge.learn.AcademyScreen
import com.chessforge.learn.AcademyViewModel
import com.chessforge.learn.StudyActions
import com.chessforge.learn.StudyKind
import com.chessforge.learn.StudyScreen
import com.chessforge.learn.StudyViewModel
import com.chessforge.library.ImportScreen
import com.chessforge.library.ImportViewModel
import com.chessforge.library.LibraryScreen
import com.chessforge.library.LibraryViewModel
import com.chessforge.opponent.openingOf
import com.chessforge.play.GameActions
import com.chessforge.play.GameScreen
import com.chessforge.play.GameScreenState
import com.chessforge.play.GameViewModel
import com.chessforge.play.HomeActions
import com.chessforge.play.HomeScreen
import com.chessforge.play.HomeState
import com.chessforge.play.HomeViewModel
import com.chessforge.play.NewComputerGameScreen
import com.chessforge.play.NewGameViewModel
import com.chessforge.play.NewTwoPlayerGameScreen
import com.chessforge.play.PracticeActions
import com.chessforge.play.PracticeScreen
import com.chessforge.play.PracticeViewModel
import com.chessforge.player.Ability
import com.chessforge.player.Advice
import com.chessforge.player.Challenge
import com.chessforge.player.Confidence
import com.chessforge.player.Drill
import com.chessforge.player.Mastery
import com.chessforge.player.Measure
import com.chessforge.player.NextLesson
import com.chessforge.player.ReminderMode
import com.chessforge.player.Span
import com.chessforge.progress.Claim
import com.chessforge.progress.EntryActions
import com.chessforge.progress.EntryScreen
import com.chessforge.progress.EntryViewModel
import com.chessforge.progress.EvidenceScreen
import com.chessforge.progress.EvidenceViewModel
import com.chessforge.progress.JournalActions
import com.chessforge.progress.JournalScreen
import com.chessforge.progress.JournalViewModel
import com.chessforge.progress.MistakesActions
import com.chessforge.progress.MistakesScreen
import com.chessforge.progress.MistakesViewModel
import com.chessforge.progress.ProgressActions
import com.chessforge.progress.ProgressScreen
import com.chessforge.progress.ProgressViewModel
import com.chessforge.progress.RecordActions
import com.chessforge.progress.RecordScreen
import com.chessforge.progress.RecordViewModel
import com.chessforge.remind.ReminderQuestion
import com.chessforge.remind.ReminderSettings
import com.chessforge.settings.LicencesScreen
import com.chessforge.settings.SettingsScreen
import com.chessforge.settings.SettingsViewModel
import com.chessforge.sound.LocalSounds
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounding
import com.chessforge.sync.PairingDialog
import com.chessforge.sync.SyncGreeting
import com.chessforge.sync.SyncQuestion
import com.chessforge.sync.SyncSettings
import com.chessforge.train.AmbushesScreen
import com.chessforge.train.EndgameActions
import com.chessforge.train.EndgameScreen
import com.chessforge.train.EndgameViewModel
import com.chessforge.train.EndgamesScreen
import com.chessforge.train.GreatGamesScreen
import com.chessforge.train.SparringActions
import com.chessforge.train.SparringScreen
import com.chessforge.train.SparringViewModel
import com.chessforge.train.SparringsScreen
import com.chessforge.train.SparringsViewModel
import com.chessforge.train.TrainActions
import com.chessforge.train.TrainScreen
import com.chessforge.train.TrainViewModel
import com.chessforge.update.Arrival
import com.chessforge.update.UpdateActions
import com.chessforge.update.UpdateNotice
import com.chessforge.update.UpdateQuestion
import com.chessforge.update.UpdateSettings
import com.chessforge.update.Updater
import java.io.IOException
import java.util.UUID
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import com.chessforge.play.R as PlayR

@Serializable internal data object HomeRoute

@Serializable internal data object LearnRoute

/** [kind] is the name of a [StudyKind], [id] that of a lesson or a course. */
@Serializable internal data class StudyRoute(val kind: String, val id: String)

@Serializable internal data object TrainRoute

@Serializable internal data object GamesRoute

@Serializable internal data object ImportRoute

@Serializable internal data object ProgressRoute

@Serializable internal data object SettingsRoute

@Serializable internal data object LicencesRoute

/**
 * [level] is the opponent chosen before, or 0. [style] is the name of their [Style], or null for their own.
 *
 * @property opening a line to play along, with its name; see `openingOf`.
 * @property from the position to begin with, unless it is the usual one.
 */
@Serializable internal data class NewComputerGameRoute(
    val level: Int = 0, val style: String? = null, val opening: String? = null, val openingName: String? = null, val from: String? = null,
)

/** [minutes] and [increment] are the clock chosen before, or 0. */
@Serializable internal data class NewTwoPlayerGameRoute(val minutes: Int = 0, val increment: Int = 0)

/** [reviewAt] opens a finished game with its review at that move, unless it is 0. */
@Serializable internal data class GameRoute(val id: String, val reviewAt: Int = 0)

/**
 * The laboratory, with a game after [ply] moves, with something saved, or with a position and moves in UCI.
 *
 * @property panel the name of a [LabPanel].
 */
@Serializable internal data class LabRoute(
    val gameId: String? = null, val ply: Int = 0, val noteId: String? = null, val fen: String? = null, val moves: String = "", val panel: String = LabPanel.MOVES.name,
)

@Serializable internal data object EndgamesRoute

@Serializable internal data object AmbushesRoute

@Serializable internal data class EndgameRoute(val id: String)

@Serializable internal data object GreatGamesRoute

@Serializable internal data object SparringsRoute

/** An opening with Professor Hoot on the other side, after [moves] in UCI. [name] is null for all openings. */
@Serializable internal data class SparringRoute(val moves: String, val asWhite: Boolean, val name: String?)

/** Pieces can be put anywhere, beginning with [fen]. */
@Serializable internal data class EditorRoute(val fen: String? = null, val noteId: String? = null, val name: String? = null)

@Serializable internal data object NotesRoute

@Serializable internal data object OpeningsRoute

/** Weeks, months and the way so far. */
@Serializable internal data object RecordRoute

@Serializable internal data object JournalRoute

/** One entry of the journal, with what it is about if it is new. [kind] is the name of an [EntryKind]. */
@Serializable internal data class EntryRoute(val id: String, val kind: String? = null, val fen: String? = null, val gameId: String? = null, val ply: Int = -1)

/** Own mistakes that are due or, with a [gameId], the decisions of one game. */
@Serializable internal data class PracticeRoute(val gameId: String? = null, val ply: Int? = null)

@Serializable internal data object MistakesRoute

/** The names of a [Cause] or else of a [Measure]. */
@Serializable internal data class EvidenceRoute(val cause: String? = null, val measure: String? = null, val happened: Boolean = true)

private enum class Tab(val route: Any, val type: KClass<*>, val art: Art, @StringRes val label: Int) {
    PLAY(HomeRoute, HomeRoute::class, Art.PAWN, R.string.nav_play),
    LEARN(LearnRoute, LearnRoute::class, Art.BOOKS, R.string.nav_learn),
    TRAIN(TrainRoute, TrainRoute::class, Art.TARGET, R.string.nav_train),
    GAMES(GamesRoute, GamesRoute::class, Art.SCROLL, R.string.nav_games),
    YOU(ProgressRoute, ProgressRoute::class, Art.CHART, R.string.nav_you),
}

/**
 * The app's frame. The current screen keeps its place in the composition whether the tabs are at the bottom
 * or the side, so folding, unfolding and resizing never reset it.
 */
@Composable
fun ChessForgeApp(container: AppContainer, activity: Activity) {
    val navigator = rememberNavController()
    SoundOfGoingBack(navigator)
    val entry by navigator.currentBackStackEntryAsState()
    val tab = Tab.entries.firstOrNull { entry?.destination?.hasRoute(it.type) == true }
    // Another app has sent something. The page for it takes it from the container.
    val received by container.received.collectAsStateWithLifecycle()
    LaunchedEffect(received != null, entry == null) {
        if (received != null && entry != null) navigator.navigate(ImportRoute) { launchSingleTop = true }
    }
    LifecycleStartEffect(container.sync) {
        container.sync.setVisible(true)
        onStopOrDispose { container.sync.setVisible(false) }
    }
    PairingDialog(container.sync)
    ForgeBackground {
        GameDrop(activity, { container.received.value = it }) {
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
    NavigationRail(containerColor = Color.Transparent) {
        // Keeps the tabs near the middle of the edge, where the thumb rests on a tablet.
        Box(Modifier.weight(1f))
        for (tab in Tab.entries) {
            Sounding(Sound.TAB) {
                NavigationRailItem(
                    selected = tab == selected,
                    onClick = { navigator.open(tab) },
                    icon = { ArtImage(tab.art, 26.dp, alpha = if (tab == selected) 1f else 0.6f) },
                    label = { Text(stringResource(tab.label)) },
                )
            }
        }
        Box(Modifier.weight(1f))
    }
}

@Composable
private fun BottomTabs(selected: Tab, navigator: NavHostController) {
    NavigationBar(containerColor = MaterialTheme.forge.card) {
        for (tab in Tab.entries) {
            Sounding(Sound.TAB) {
                NavigationBarItem(
                    selected = tab == selected,
                    onClick = { navigator.open(tab) },
                    icon = { ArtImage(tab.art, 26.dp, alpha = if (tab == selected) 1f else 0.6f) },
                    label = { Text(stringResource(tab.label)) },
                )
            }
        }
    }
}

/** A page that is left by swiping or with a key is heard like one that is left with its button. */
@Composable
private fun SoundOfGoingBack(navigator: NavHostController) {
    val sounds = LocalSounds.current
    val way = rememberSaveable { arrayListOf<String>() }
    DisposableEffect(navigator, sounds) {
        val listener = NavController.OnDestinationChangedListener { controller, _, _ ->
            val page = controller.currentBackStackEntry?.id ?: return@OnDestinationChangedListener
            val place = way.indexOf(page)
            if (place < 0) {
                way += page
            } else if (place < way.lastIndex) {
                way.subList(place + 1, way.size).clear()
                sounds.play(Sound.BACK)
            }
        }
        navigator.addOnDestinationChangedListener(listener)
        onDispose { navigator.removeOnDestinationChangedListener(listener) }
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
            val model = viewModel { HomeViewModel(container.games, container.practice, container.reviews, container.study, container.twin, container::academy, container.experience, container.clock) }
            val state by model.state.collectAsStateWithLifecycle()
            val actions = remember(navigator) {
                object : HomeActions {
                    override fun resume(gameId: String) = navigator.navigate(GameRoute(gameId)) { launchSingleTop = true }
                    override fun playComputer(level: ComputerLevel?, style: Style?) =
                        navigator.navigate(NewComputerGameRoute(level?.number ?: 0, style?.name)) { launchSingleTop = true }
                    override fun playFriend(time: TimeControl?) =
                        navigator.navigate(NewTwoPlayerGameRoute(time?.minutes ?: 0, time?.increment ?: 0)) { launchSingleTop = true }
                    override fun record() = navigator.record(container)
                    override fun practise() = navigator.navigate(PracticeRoute()) { launchSingleTop = true }
                    override fun learn(next: NextLesson) = navigator.study(next)
                    override fun showProgress() = navigator.open(Tab.YOU)
                    override fun setUp() = navigator.navigate(EditorRoute()) { launchSingleTop = true }
                    override fun spar() = navigator.navigate(SparringsRoute) { launchSingleTop = true }
                }
            }
            HomeScreen(state, actions, tabPage) {
                val wishes by container.settings.settings.collectAsStateWithLifecycle(null)
                // Not before the player knows whether they like it here.
                val knowsUs = ((state as? HomeState.Ready)?.games ?: 0) >= GAMES_BEFORE_ASKING
                // Whoever has just updated already knows the app, and has something to share.
                val isUpdated = remember { isUpdated(activity) }
                if (isUpdated) SyncGreeting(container.sync)
                if (knowsUs && wishes?.hasAnsweredReminders == false && wishes?.reminders == ReminderMode.OFF) ReminderQuestion(container.reminders, container::change)
                // And whoever is new here may have everything on another device.
                else if (!isUpdated) SyncQuestion(container.sync)
                val updater = container.updater ?: return@HomeScreen
                val update by updater.state.collectAsStateWithLifecycle()
                val settings by container.settings.settings.collectAsStateWithLifecycle(null)
                val isAllowed by updater.isAllowed.collectAsStateWithLifecycle()
                settings?.let { UpdateNotice(update, Arrival.of(it.updates, updater.isQuiet, isAllowed), updater.actions()) }
                // Only here: nobody wants to be asked in the middle of a game.
                val release by updater.question.collectAsStateWithLifecycle(null)
                UpdateQuestion(release, update, "${updater.installed}", updater::noteAnswer, updater.actions())
            }
        }
        composable<NewComputerGameRoute> { entry ->
            val route = entry.toRoute<NewComputerGameRoute>()
            // The results are read first, so that the level does not jump while the page is open.
            val model = viewModel { NewGameViewModel(container.games, container.reviews, container.twin, container.experience) }
            val known by model.state.collectAsStateWithLifecycle()
            val openings by produceState(emptyList()) { value = container.openings() }
            val settings by container.settings.settings.collectAsStateWithLifecycle(null)
            val usual = settings?.coaching ?: return@composable
            known?.let { (challenge, twin, beaten, start, isStranger, experience) ->
                NewComputerGameScreen(
                    suggested = challenge,
                    onStart = { mode ->
                        // A serious game says nothing about how much the player wants to hear in others.
                        (mode as? GameMode.VersusComputer)?.takeIf { it.takebacksAllowed }?.let { container.setCoaching(it.coaching) }
                        val from = route.from?.let(Fen::parseOrNull) ?: Position.START
                        navigator.navigate(GameRoute(container.starter.start(mode, from))) { popUpTo<HomeRoute>() }
                    },
                    onLeave = dropUnlessResumed { navigator.popBackStack() },
                    chosen = ComputerLevel.entries.firstOrNull { it.number == route.level },
                    chosenStyle = Style.entries.firstOrNull { it.name == route.style },
                    usual = usual,
                    // A position from the middle of a game has no opening.
                    openings = if (route.from == null) openings else emptyList(),
                    line = route.opening?.let { it to route.openingName.orEmpty() },
                    twin = twin,
                    beaten = beaten,
                    start = start,
                    experience = experience,
                    onExperience = if (isStranger) container::setExperience else null,
                )
            }
        }
        composable<NewTwoPlayerGameRoute> { entry ->
            val route = entry.toRoute<NewTwoPlayerGameRoute>()
            NewTwoPlayerGameScreen(
                onStart = { mode -> navigator.navigate(GameRoute(container.starter.start(mode))) { popUpTo<HomeRoute>() } },
                onLeave = dropUnlessResumed { navigator.popBackStack() },
                chosen = TimeControl.CHOICES.firstOrNull { it.minutes == route.minutes && it.increment == route.increment },
            )
        }
        composable<GameRoute>(
            // The board should be there at once, not fade in over the previous one.
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
        ) { entry ->
            GameDestination(entry.toRoute(), container, activity, navigator, files)
        }
        composable<LearnRoute> {
            val model = viewModel { AcademyViewModel(container::academy, container.study, container.reviews, container.clock) }
            val state by model.state.collectAsStateWithLifecycle()
            val actions = remember(navigator) {
                object : AcademyActions {
                    override fun open(lesson: Lesson) = navigator.study(StudyKind.LESSON, lesson.id)
                    override fun revise(lesson: Lesson) = navigator.study(StudyKind.REVISION, lesson.id)
                    override fun examine(course: Course) = navigator.study(StudyKind.EXAMINATION, course.id)
                }
            }
            AcademyScreen(state, actions, tabPage)
        }
        composable<StudyRoute> { entry -> StudyDestination(entry.toRoute(), container, activity, navigator) }
        composable<TrainRoute> {
            val model = viewModel { 
                TrainViewModel(container::academy, container.study, container.reviews, container.practice, container.notebook, container.settings, container.clock)
            }
            val state by model.state.collectAsStateWithLifecycle()
            val actions = remember(navigator, model) {
                object : TrainActions {
                    override fun train(kind: StudyKind, theme: String) = navigator.study(kind, theme)
                    override fun practise() = navigator.navigate(PracticeRoute()) { launchSingleTop = true }
                    override fun askConfidence(isWanted: Boolean) = model.askConfidence(isWanted)
                    override fun openAmbushes() = navigator.navigate(AmbushesRoute) { launchSingleTop = true }
                    override fun openSparring() = navigator.navigate(SparringsRoute) { launchSingleTop = true }
                    override fun openEndgames() = navigator.navigate(EndgamesRoute) { launchSingleTop = true }
                    override fun openGames() = navigator.navigate(GreatGamesRoute) { launchSingleTop = true }
                    override fun openLaboratory() = navigator.navigate(NotesRoute) { launchSingleTop = true }
                    override fun openOpenings() = navigator.navigate(OpeningsRoute) { launchSingleTop = true }
                }
            }
            TrainScreen(state, actions, tabPage)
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
                onImport = { navigator.navigate(ImportRoute) { launchSingleTop = true } },
                onRecord = { navigator.record(container) },
                textOf = files::text,
                modifier = tabPage,
            )
        }
        composable<ProgressRoute> {
            val model = viewModel {
                ProgressViewModel(
                    container.games, container.reviews, container.practice, container.study, container.notebook, container.journal,
                    container::academy, container.settings, container.analyst, container.clock,
                )
            }
            LifecycleStartEffect(model) {
                model.setVisible(true)
                onStopOrDispose { model.setVisible(false) }
            }
            val state by model.state.collectAsStateWithLifecycle()
            val actions = remember(model) {
                object : ProgressActions {
                    override fun openSettings() = navigator.navigate(SettingsRoute) { launchSingleTop = true }
                    override fun reviewAll() = model.reviewAll()
                    override fun stop() = model.stop()
                    override fun setMinutes(minutes: Int) = model.setMinutes(minutes)
                    override fun practise() = navigator.navigate(PracticeRoute()) { launchSingleTop = true }
                    override fun learn(next: NextLesson) = navigator.study(next)
                    override fun play(challenge: Challenge) =
                        navigator.navigate(NewComputerGameRoute(challenge.level.number, challenge.style.name)) { launchSingleTop = true }
                    override fun train(drill: Drill) = navigator.train(drill)
                    override fun follow(advice: Advice) = navigator.follow(advice)
                    override fun openRecord() = navigator.navigate(RecordRoute) { launchSingleTop = true }
                    override fun openJournal() = navigator.navigate(JournalRoute) { launchSingleTop = true }
                    override fun openLibrary() = navigator.navigate(MistakesRoute) { launchSingleTop = true }
                    override fun improve(ability: Ability) {
                        scope.launch { navigator.improve(ability, container) }
                    }
                    override fun showEvidence(cause: Cause) = navigator.navigate(EvidenceRoute(cause = cause.name)) { launchSingleTop = true }
                    override fun showEvidence(measure: Measure, happened: Boolean) =
                        navigator.navigate(EvidenceRoute(measure = measure.name, happened = happened)) { launchSingleTop = true }
                }
            }
            ProgressScreen(state, actions, tabPage)
        }
        composable<RecordRoute> {
            val model = viewModel {
                RecordViewModel(
                    container.games, container.reviews, container.practice, container.study, container.notebook, container.journal,
                    container::academy, container.endgames, container.clock, words = container.openingWords,
                )
            }
            val state by model.state.collectAsStateWithLifecycle()
            val leave = dropUnlessResumed { navigator.popBackStack() }
            val actions = remember(model, leave) {
                object : RecordActions {
                    override fun show(span: Span) = model.show(span)
                    override fun earlier() = model.earlier()
                    override fun later() = model.later()
                    override fun reflect() = navigator.write(EntryKind.LESSON)
                    override fun openJournal() = navigator.navigate(JournalRoute) { launchSingleTop = true }
                    override fun showEvidence(cause: Cause) = navigator.navigate(EvidenceRoute(cause = cause.name)) { launchSingleTop = true }
                    override fun rate(source: String, value: Int) = model.rate(source, value)
                    override fun delete(rating: Rating) = model.delete(rating)
                    override fun leave() = leave()
                }
            }
            RecordScreen(state, actions)
        }
        composable<JournalRoute> {
            val model = viewModel { JournalViewModel(container.journal, container::journalThemes) }
            val state by model.state.collectAsStateWithLifecycle()
            val leave = dropUnlessResumed { navigator.popBackStack() }
            val actions = remember(model, leave) {
                object : JournalActions {
                    override fun write() = navigator.write(EntryKind.OBSERVATION)
                    override fun open(entry: JournalEntry) = navigator.navigate(EntryRoute(entry.id)) { launchSingleTop = true }
                    override fun show(kind: EntryKind?) = model.show(kind)
                    override fun show(theme: JournalTheme) = model.show(theme)
                    override fun learn(lesson: String) = navigator.study(StudyKind.LESSON, lesson)
                    override fun leave() = leave()
                }
            }
            JournalScreen(state, actions)
        }
        composable<EntryRoute> { entry -> EntryDestination(entry.toRoute(), container, navigator) }
        composable<EvidenceRoute> { entry ->
            val route = entry.toRoute<EvidenceRoute>()
            val claim = route.cause?.let { Claim.Mistake(Cause.valueOf(it)) } ?: Claim.Counted(Measure.valueOf(checkNotNull(route.measure)), route.happened)
            val model = viewModel { EvidenceViewModel(claim, container.reviews) }
            val examples by model.examples.collectAsStateWithLifecycle()
            EvidenceScreen(
                claim,
                examples,
                onOpen = { game, ply -> navigator.navigate(GameRoute(game, reviewAt = ply)) { launchSingleTop = true } },
                onLeave = dropUnlessResumed { navigator.popBackStack() },
                onSimilar = { navigator.study(StudyKind.PUZZLES, it) },
                onAmbush = { theme -> scope.launch { navigator.navigate(GameRoute(container.startAmbush(theme))) { launchSingleTop = true } } },
            )
        }
        composable<MistakesRoute> {
            val model = viewModel { MistakesViewModel(container.practice, container.reviews) }
            val state by model.state.collectAsStateWithLifecycle()
            val leave = dropUnlessResumed { navigator.popBackStack() }
            val actions = remember(model, leave) {
                object : MistakesActions {
                    override fun choose(mastery: Mastery?) = model.choose(mastery)
                    override fun choose(cause: Cause?) = model.choose(cause)
                    override fun open(gameId: String, ply: Int) = navigator.navigate(GameRoute(gameId, reviewAt = ply)) { launchSingleTop = true }
                    override fun practise(gameId: String, ply: Int) = navigator.navigate(PracticeRoute(gameId, ply)) { launchSingleTop = true }
                    override fun similar(theme: String) = navigator.study(StudyKind.PUZZLES, theme)
                    override fun learn(example: Example) {
                        scope.launch { example.review.cause?.let { container.lessonFor(it, example.review.lapse?.ground) }?.let(navigator::study) }
                    }
                    override fun leave() = leave()
                }
            }
            MistakesScreen(state, model::example, actions)
        }
        composable<PracticeRoute> { entry -> PracticeDestination(entry.toRoute(), container, activity, navigator) }
        composable<ImportRoute> { ImportDestination(container, navigator, files) }
        composable<AmbushesRoute> {
            val records by container.ambushRecords.collectAsStateWithLifecycle(emptyList())
            AmbushesScreen(
                records,
                onStart = { theme -> scope.launch { navigator.navigate(GameRoute(container.startAmbush(theme))) { launchSingleTop = true } } },
                onLeave = dropUnlessResumed { navigator.popBackStack() },
            )
        }
        composable<EndgamesRoute> {
            val studied by container.study.lessons.collectAsStateWithLifecycle(emptyMap())
            EndgamesScreen(
                container.endgames, studied, remember { container.clock() },
                onOpen = { navigator.navigate(EndgameRoute(it.id)) { launchSingleTop = true } },
                onLeave = dropUnlessResumed { navigator.popBackStack() },
            )
        }
        composable<EndgameRoute> { entry -> EndgameDestination(entry.toRoute(), container, activity, navigator) }
        composable<SparringsRoute> {
            val model = viewModel { SparringsViewModel(container.study, container::answers) }
            val state by model.state.collectAsStateWithLifecycle()
            SparringsScreen(
                state, model::choose,
                onOpen = { row, side -> navigator.spar(row.moves, side, row.guide?.name) },
                onLeave = dropUnlessResumed { navigator.popBackStack() },
            )
        }
        composable<SparringRoute> { entry -> SparringDestination(entry.toRoute(), container, activity, navigator) }
        composable<GreatGamesRoute> {
            val studied by container.study.lessons.collectAsStateWithLifecycle(emptyMap())
            val games by produceState(emptyList()) { value = container.academy().games.lessons }
            val picked by produceState<String?>(null) { value = container.gameToStudy()?.id }
            GreatGamesScreen(games, studied, onOpen = { navigator.study(StudyKind.GAME, it.id) }, onLeave = dropUnlessResumed { navigator.popBackStack() }, picked = picked)
        }
        composable<LabRoute> { entry -> LabDestination(entry.toRoute(), container, activity, navigator, files) }
        composable<EditorRoute> { entry ->
            val route = entry.toRoute<EditorRoute>()
            // Saved again under the same name, it is the same position with a change. Another name makes another one.
            var saved by rememberSaveable { mutableStateOf(route.noteId to route.name.orEmpty()) }
            val photos = viewModel { PhotoViewModel(createSavedStateHandle(), PhotoStore(activity.applicationContext), container::photoReader) }
            val photo by photos.state.collectAsStateWithLifecycle()
            EditorScreen(
                start = route.fen?.let(Fen::parseOrNull) ?: Position.START,
                name = saved.second,
                photo = photo,
                photoActions = photos,
                onSave = { position, name ->
                    val id = saved.first?.takeIf { name == saved.second } ?: UUID.randomUUID().toString()
                    container.notebook.save(id, name, MoveTree(position), null)
                    saved = id to name
                },
                onShowSaved = { if (!navigator.popBackStack<NotesRoute>(inclusive = false)) navigator.navigate(NotesRoute) { launchSingleTop = true } },
                // The way back leads here, to change something and ask again.
                onAsk = { position -> navigator.navigate(LabRoute(fen = position.fen, panel = LabPanel.ENGINE.name)) { launchSingleTop = true } },
                onUse = { position -> navigator.navigate(LabRoute(fen = position.fen)) { launchSingleTop = true } },
                onChangeView = container::changeView,
                onLeave = dropUnlessResumed { navigator.popBackStack() },
                hinge = rememberHinge(activity),
            )
        }
        composable<NotesRoute> {
            val notes by container.notebook.notes.collectAsStateWithLifecycle(null)
            val leave = dropUnlessResumed { navigator.popBackStack() }
            val actions = remember(navigator, leave) {
                object : NotesActions {
                    override fun begin() = navigator.navigate(LabRoute(panel = LabPanel.OPENING.name)) { launchSingleTop = true }
                    override fun setUp() = navigator.navigate(EditorRoute()) { launchSingleTop = true }
                    override fun open(note: Note) = navigator.navigate(LabRoute(noteId = note.id)) { launchSingleTop = true }
                    override fun ask(note: Note) = navigator.navigate(LabRoute(noteId = note.id, panel = LabPanel.ENGINE.name)) { launchSingleTop = true }
                    override fun change(note: Note) = navigator.navigate(EditorRoute(note.tree.start.fen, note.id, note.name)) { launchSingleTop = true }
                    override fun rename(note: Note, name: String) = container.notebook.save(note.id, name, note.tree, note.gameId)
                    override fun delete(note: Note) = container.notebook.delete(note.id)
                    override fun leave() = leave()
                }
            }
            NotesScreen(notes, actions)
        }
        composable<OpeningsRoute> {
            val model = viewModel { OpeningsViewModel(container.notebook, container.study, container::openings, container.clock, container.openingWords) }
            val state by model.state.collectAsStateWithLifecycle()
            val leave = dropUnlessResumed { navigator.popBackStack() }
            val actions = remember(navigator, model, leave) {
                object : OpeningsActions {
                    override fun search(text: String) = model.search(text)
                    override fun open(moves: List<Move>) =
                        navigator.navigate(LabRoute(moves = moves.joinToString(" ") { it.uci }, panel = LabPanel.OPENING.name)) { launchSingleTop = true }
                    override fun practise() = navigator.study(StudyKind.REPERTOIRE, "")
                    override fun drop(line: RepertoireLine) = model.drop(line)
                    override fun leave() = leave()
                }
            }
            OpeningsScreen(state, actions)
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
                    onSaveEverything = rememberSaveEverything(activity, container),
                    onRestore = rememberRestore(activity, container),
                    onForgetPlayer = container.reviews::forgetPlayer,
                    onLicences = { navigator.navigate(LicencesRoute) { launchSingleTop = true } },
                    onLeave = dropUnlessResumed { navigator.popBackStack() },
                    modifier = Modifier.safeDrawingPadding(),
                    devices = { SyncSettings(container.sync) },
                    reminders = { ReminderSettings(container.reminders, it, model::change) },
                ) {
                    val updater = container.updater ?: return@SettingsScreen
                    val update by updater.state.collectAsStateWithLifecycle()
                    val isAllowed by updater.isAllowed.collectAsStateWithLifecycle()
                    UpdateSettings(update, "${updater.installed}", updater.isQuiet, isAllowed, it, model::change, updater.actions())
                }
            }
        }
        composable<LicencesRoute> { LicencesScreen(onLeave = dropUnlessResumed { navigator.popBackStack() }) }
    }
}

/** So many finished games. */
private const val GAMES_BEFORE_ASKING = 3

@Composable
private fun Updater.actions() = remember(this) {
    object : UpdateActions {
        override fun check() = this@actions.check()
        override fun fetchAndInstall() = this@actions.fetchAndInstall()
        override fun install() = this@actions.install()
    }
}

/** Whether there was an earlier version of the app here. */
private fun isUpdated(activity: Activity): Boolean = activity.packageManager.getPackageInfo(activity.packageName, 0).run { lastUpdateTime > firstInstallTime }

/** Opens a board on which a game can be written down that is played on a real one. */
private fun NavHostController.record(container: AppContainer) =
    navigate(GameRoute(container.starter.start(GameMode.Imported("", "", side = null, title = "")))) { launchSingleTop = true }

@Composable
private fun GameDestination(route: GameRoute, container: AppContainer, activity: Activity, navigator: NavHostController, files: GameFiles) {
    val model = viewModel {
        GameViewModel(
            route.id, container.games, container.reviews, container.newOpponent(), container.analyst, container.clock,
            container::teacherFor, container::setCoaching, container.journal, container::noteAmbush,
            reviewAt = route.reviewAt.takeIf { it > 0 }, loreFor = container::loreFor,
        ).also { it.addCloseable(container.sync.hold()) }
    }
    LifecycleStartEffect(model) {
        model.setVisible(true)
        onStopOrDispose { model.setVisible(false) }
    }
    val leave = dropUnlessResumed { navigator.popBackStack() }
    val scope = rememberCoroutineScope()
    val state by model.state.collectAsStateWithLifecycle()
    when (val current = state) {
        GameScreenState.Loading -> Unit
        GameScreenState.Unavailable -> Unavailable(leave)
        is GameScreenState.Ready -> {
            val actions = remember(model, leave) {
                object : GameActions {
                    override fun changeBlindfold() = model.changeBlindfold()
                    override fun explore() {
                        model.lookUp()
                        navigator.navigate(LabRoute(gameId = route.id, ply = model.shownPly)) { launchSingleTop = true }
                    }
                    override fun setUp() {
                        val ui = (model.state.value as? GameScreenState.Ready)?.ui ?: return
                        model.lookUp()
                        navigator.navigate(EditorRoute(ui.game.positionAt(ui.shownPly).fen)) { launchSingleTop = true }
                    }
                    override fun write() {
                        val ui = (model.state.value as? GameScreenState.Ready)?.ui ?: return
                        // During the game it is about what to do next, and afterwards about what is to be remembered.
                        navigator.write(if (ui.game.isOver) EntryKind.LESSON else EntryKind.PLAN, ui.game.positionAt(ui.shownPly), route.id, ui.shownPly)
                    }
                    override fun decideAgain() = navigator.navigate(PracticeRoute(route.id)) { launchSingleTop = true }
                    override fun learnAbout(cause: Cause, ground: Ground?) {
                        scope.launch { container.lessonFor(cause, ground)?.let(navigator::study) }
                    }
                    override fun learn(trap: Trap) = navigator.study(StudyKind.LESSON, "trap-${trap.id}")
                    override fun practise(theme: String) = navigator.study(StudyKind.PUZZLES, theme)
                    override fun play(move: Move) = model.play(move)
                    override fun undo() = model.undo()
                    override fun redo() = model.redo()
                    override fun flipBoard() = model.flipBoard()
                    override fun changeView() = container.changeView()
                    override fun view(ply: Int) = model.view(ply)
                    override fun browse(index: Int) = model.browse(index)
                    override fun askCoach() = model.askCoach()
                    override fun revealTalk() = model.revealTalk()
                    override fun acceptLesson() = model.acceptLesson()
                    override fun setCoaching(coaching: Coaching) = model.setCoaching(coaching)
                    override fun dismissCoach() = model.dismissCoach()
                    override fun review() = model.review()
                    override fun showOverview() = model.showOverview()
                    override fun showVariation(show: Boolean) = model.showVariation(show)
                    override fun resign() = model.resign()
                    override fun agreeDraw() = model.agreeDraw()
                    override fun describe(details: GameDetails) = model.describe(details)
                    override fun offerDraw() = model.offerDraw()
                    override fun claimDraw() = model.claimDraw()
                    override fun retryComputer() = model.retryComputer()
                    override fun leave() = leave()

                    override fun share() {
                        model.record?.let(files::share)
                    }

                    override fun playAgain() {
                        val record = model.record ?: return
                        navigator.navigate(GameRoute(container.starter.start(record.mode.again(), record.game.start))) {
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
private fun EndgameDestination(route: EndgameRoute, container: AppContainer, activity: Activity, navigator: NavHostController) {
    val index = container.endgames.indexOfFirst { it.id == route.id }.coerceAtLeast(0)
    val model = viewModel { EndgameViewModel(container.endgames[index], container.study, container.analyst) }
    LifecycleStartEffect(model) {
        model.setVisible(true)
        onStopOrDispose { model.setVisible(false) }
    }
    val leave = dropUnlessResumed { navigator.popBackStack() }
    val state by model.state.collectAsStateWithLifecycle()
    val actions = remember(model, leave) {
        object : EndgameActions {
            override fun play(move: Move) = model.play(move)
            override fun help() = model.help()
            override fun tryAgain() = model.tryAgain()
            override fun startOver() = model.startOver()
            override fun changeView() = container.changeView()
            override fun leave() = leave()
            override fun next() {
                val next = container.endgames.getOrNull(index + 1) ?: return leave()
                navigator.navigate(EndgameRoute(next.id)) { popUpTo<EndgameRoute> { inclusive = true } }
            }
        }
    }
    EndgameScreen(state, actions, hinge = rememberHinge(activity))
}

@Composable
private fun EntryDestination(route: EntryRoute, container: AppContainer, navigator: NavHostController) {
    val model = viewModel {
        val kind = route.kind?.let { name -> EntryKind.entries.firstOrNull { it.name == name } }
        EntryViewModel(EntryViewModel.blank(route.id, kind, container.clock(), route.fen, route.gameId, route.ply.takeIf { it >= 0 }), container.journal)
    }
    // Another app may take over at any time, and never give the screen back.
    LifecycleStartEffect(model) { onStopOrDispose { model.save() } }
    val leave = dropUnlessResumed { navigator.popBackStack() }
    val state by model.state.collectAsStateWithLifecycle()
    val actions = remember(model, leave) {
        object : EntryActions {
            override fun write(text: String) = model.write(text)
            override fun choose(kind: EntryKind) = model.choose(kind)
            override fun leave() = leave()
            override fun delete() {
                model.delete()
                leave()
            }

            override fun explore() {
                model.state.value?.position?.let { navigator.navigate(LabRoute(fen = it.fen)) { launchSingleTop = true } }
            }
        }
    }
    EntryScreen(state, actions)
}

/** Opens an empty page of the journal, about a position if there is one. */
private fun NavHostController.write(kind: EntryKind, position: Position? = null, gameId: String? = null, ply: Int = -1) =
    navigate(EntryRoute("${UUID.randomUUID()}", kind.name, position?.fen, gameId, ply)) { launchSingleTop = true }

private fun NavHostController.train(drill: Drill) = when (drill) {
    Drill.PUZZLES -> study(StudyKind.PUZZLES, "")
    Drill.THINKING -> study(StudyKind.THINKING, "")
    Drill.OPENINGS -> study(StudyKind.REPERTOIRE, "")
    Drill.ENDGAMES -> navigate(EndgamesRoute) { launchSingleTop = true }
}

/** What makes somebody better at one thing: the training for it, or the next lesson, or simply a game. */
private suspend fun NavHostController.improve(ability: Ability, container: AppContainer) {
    when (ability) {
        Ability.TACTICS, Ability.PATTERNS -> study(StudyKind.PUZZLES, "")
        Ability.CALCULATION -> study(StudyKind.CALCULATION, "")
        Ability.DEFENCE -> study(StudyKind.PUZZLES, "defensiveMove")
        Ability.VISION -> study(StudyKind.STILL, "")
        Ability.TIME -> study(StudyKind.THINKING, "")
        Ability.ENDGAMES -> navigate(EndgamesRoute) { launchSingleTop = true }
        Ability.DECISIONS -> navigate(NewComputerGameRoute()) { launchSingleTop = true }
        Ability.OPENINGS, Ability.POSITION, Ability.PAWNS, Ability.PLANNING -> container.lessonAbout(ability)?.let(::study) ?: open(Tab.LEARN)
    }
}

/** Where a piece of advice can be put into practice. */
private fun NavHostController.follow(advice: Advice) = when (advice) {
    is Advice.Revise -> open(Tab.LEARN)
    is Advice.LookTwice, is Advice.LookAhead, is Advice.SlowDown -> train(Drill.THINKING)
    is Advice.TrustYourself -> train(Drill.PUZZLES)
    is Advice.LessHelp -> navigate(NewComputerGameRoute()) { launchSingleTop = true }
    is Advice.Strengthen -> when (advice.skill.measure) {
        Measure.OPENING -> navigate(OpeningsRoute) { launchSingleTop = true }
        Measure.ENDGAME -> train(Drill.ENDGAMES)
        Measure.TACTICS -> train(Drill.PUZZLES)
        else -> train(Drill.THINKING)
    }
}

private fun NavHostController.spar(moves: List<Move>, side: Side, name: String?) =
    navigate(SparringRoute(moves.joinToString(" ") { it.uci }, side == Side.WHITE, name)) { launchSingleTop = true }

@Composable
private fun SparringDestination(route: SparringRoute, container: AppContainer, activity: Activity, navigator: NavHostController) {
    val model = viewModel {
        SparringViewModel(
            route.moves.split(' ').filter { it.isNotEmpty() }.map(Move::parseUci), if (route.asWhite) Side.WHITE else Side.BLACK, route.name,
            container.study, container.analyst, container.random, container.clock, container::answers,
        )
    }
    val leave = dropUnlessResumed { navigator.popBackStack() }
    val ui by model.state.collectAsStateWithLifecycle()
    val actions = remember(model, leave) {
        object : SparringActions {
            override fun play(move: Move) = model.play(move)
            override fun show() = model.show()
            override fun goOn(instead: Move?) = model.goOn(instead)
            override fun tryAgain() = model.tryAgain()
            override fun replyWith(move: Move) = model.replyWith(move)
            override fun back() = model.back()
            override fun again() = model.again()
            override fun explore() = navigator.navigate(LabRoute(moves = model.state.value.game.moves.joinToString(" ") { it.uci }, panel = LabPanel.OPENING.name)) { launchSingleTop = true }
            override fun playOn() = navigator.navigate(NewComputerGameRoute(opening = openingOf(model.state.value.game.moves), openingName = model.state.value.opening?.name)) { launchSingleTop = true }
            override fun changeView() = container.changeView()
            override fun leave() = leave()
        }
    }
    SparringScreen(ui, actions, hinge = rememberHinge(activity))
}

@Composable
private fun LabDestination(route: LabRoute, container: AppContainer, activity: Activity, navigator: NavHostController, files: GameFiles) {
    val model = viewModel {
        val source = when {
            route.gameId != null -> LabSource.Played(route.gameId, route.ply)
            route.noteId != null -> LabSource.Saved(route.noteId)
            else -> LabSource.Setup(route.fen, route.moves.split(' ').filter { it.isNotEmpty() }.map(Move::parseUci))
        }
        LabViewModel(source, container.games, container.notebook, container.analyst, container::openingBooks, LabPanel.valueOf(route.panel), container::variations)
    }
    LifecycleStartEffect(model) {
        model.setVisible(true)
        onStopOrDispose { model.setVisible(false) }
    }
    val leave = dropUnlessResumed { navigator.popBackStack() }
    val state by model.state.collectAsStateWithLifecycle()
    val actions = remember(model, leave) {
        object : LabActions {
            override fun play(move: Move) = model.play(move)
            override fun follow(line: EngineLine) = model.follow(line)
            override fun showBetter(review: MoveReview) = model.showBetter(review)
            override fun goTo(path: List<Move>) = model.goTo(path)
            override fun back() = model.back()
            override fun forward() = model.forward()
            override fun returnToGame() = model.returnToGame()
            override fun show(panel: LabPanel) = model.show(panel)
            override fun flip() = model.flip()
            override fun remove() = model.remove()
            override fun promote() = model.promote()
            override fun comment(words: String) = model.comment(words)
            override fun save(name: String) = model.save(name)
            override fun ask(isWanted: Boolean) = model.ask(isWanted)
            override fun keep(side: Side) = model.keep(side)
            override fun learn(trap: Trap) = navigator.study(StudyKind.LESSON, "trap-${trap.id}")
            override fun spar() {
                model.state.value?.let { navigator.spar(it.path, it.orientation, it.opening?.name?.name) }
            }

            override fun changeView() = container.changeView()
            override fun leave() = leave()
            override fun share() {
                model.state.value?.let { files.share(it.name, it.tree) }
            }

            override fun write() {
                model.state.value?.let { navigator.write(EntryKind.IDEA, it.position) }
            }

            override fun setUp() {
                navigator.navigate(EditorRoute(model.state.value?.position?.fen)) { popUpTo<EditorRoute> { inclusive = true } }
            }

            /** From the usual position the opening is played along; from any other the game simply begins there. */
            override fun playOn() {
                val ui = model.state.value ?: return
                val isOpening = ui.tree.start == Position.START && ui.path.isNotEmpty()
                navigator.navigate(
                    if (isOpening) NewComputerGameRoute(opening = openingOf(ui.path), openingName = ui.opening?.name?.name) else NewComputerGameRoute(from = ui.position.fen),
                ) { launchSingleTop = true }
            }
        }
    }
    val settings by container.settings.settings.collectAsStateWithLifecycle(null)
    // Whoever has sent him to sleep does not want him here either.
    LabScreen(state, actions, hinge = rememberHinge(activity), hasTeacher = settings.let { it != null && it.coaching != Coaching.OFF })
}

@Composable
private fun ImportDestination(container: AppContainer, navigator: NavHostController, files: GameFiles) {
    val model = viewModel { ImportViewModel(container.games, container.clock) }
    val state by model.state.collectAsStateWithLifecycle()
    val received by container.received.collectAsStateWithLifecycle()
    LaunchedEffect(received) {
        val intent = received ?: return@LaunchedEffect
        container.received.value = null
        model.read { files.read(intent) }
    }
    val launcher = rememberLauncherForActivityResult(OpenDocument()) { source -> if (source != null) model.read { files.read(source) } }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    ImportScreen(
        state,
        onOpenFile = {
            try {
                // Hardly any app knows the type of a PGN file, so everything is on offer.
                launcher.launch(arrayOf("*/*"))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, R.string.import_failed, Toast.LENGTH_LONG).show()
            }
        },
        onPaste = {
            scope.launch {
                val text = clipboard.getClipEntry()?.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
                model.read { text }
            }
        },
        onChoose = model::choose,
        onImport = {
            val ids = model.import()
            navigator.popBackStack()
            ids.singleOrNull()?.let { navigator.navigate(GameRoute(it)) }
        },
        onLeave = dropUnlessResumed { navigator.popBackStack() },
    )
}

@Composable
private fun PracticeDestination(route: PracticeRoute, container: AppContainer, activity: Activity, navigator: NavHostController) {
    val model = viewModel { PracticeViewModel(container.practice, container.reviews, container.analyst, container.clock, route.gameId, route.ply) }
    LifecycleStartEffect(model) {
        model.setVisible(true)
        onStopOrDispose { model.setVisible(false) }
    }
    val leave = dropUnlessResumed { navigator.popBackStack() }
    val state by model.state.collectAsStateWithLifecycle()
    val actions = remember(model, leave) {
        object : PracticeActions {
            override fun play(move: Move) = model.play(move)
            override fun hint() = model.hint()
            override fun tryAgain() = model.tryAgain()
            override fun next() = model.next()
            override fun openGame(gameId: String, ply: Int) = navigator.navigate(GameRoute(gameId, reviewAt = ply)) { launchSingleTop = true }
            override fun similar(theme: String) = navigator.study(StudyKind.PUZZLES, theme)
            override fun changeView() = container.changeView()
            override fun leave() = leave()
        }
    }
    PracticeScreen(state, actions, hinge = rememberHinge(activity))
}

private fun NavHostController.study(kind: StudyKind, id: String) = navigate(StudyRoute(kind.name, id)) { launchSingleTop = true }

private fun NavHostController.study(next: NextLesson) = study(if (next is NextLesson.Revise) StudyKind.REVISION else StudyKind.LESSON, next.lesson.id)

@Composable
private fun StudyDestination(route: StudyRoute, container: AppContainer, activity: Activity, navigator: NavHostController) {
    val model = viewModel { 
        StudyViewModel(
            StudyKind.valueOf(route.kind), route.id, container::academy, container.study, container.analyst, container.clock,
            playing = { container.reviews.player.first().strength },
            asksConfidence = { container.settings.settings.first().askConfidence },
            repertoire = { container.notebook.repertoire.first().map { it.copy(name = container.openingWords.say(it.name)) } },
        )
    }
    LifecycleStartEffect(model) {
        model.setVisible(true)
        onStopOrDispose { model.setVisible(false) }
    }
    val leave = dropUnlessResumed { navigator.popBackStack() }
    val state by model.state.collectAsStateWithLifecycle()
    val actions = remember(model, leave) {
        object : StudyActions {
            override fun play(move: Move) = model.play(move)
            override fun touch(square: Square) = model.touch(square)
            override fun answer(index: Int) = model.answer(index)
            override fun help() = model.help()
            override fun tryAgain() = model.tryAgain()
            override fun next() = model.next()
            override fun back() = model.back()
            override fun changeView() = container.changeView()
            override fun leave() = leave()
            override fun none() = model.none()
            override fun sure(confidence: Confidence) = model.sure(confidence)
            override fun open(lesson: Lesson) = replace(StudyRoute(if (route.kind == StudyKind.GAME.name) route.kind else StudyKind.LESSON.name, lesson.id))
            override fun again() = replace(route)

            private fun replace(next: StudyRoute) = navigator.navigate(next) { popUpTo<StudyRoute> { inclusive = true } }
        }
    }
    StudyScreen(state, actions, hinge = rememberHinge(activity))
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
