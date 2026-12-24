package id.my.sageri.dzikrtally.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.currentBackStackEntryAsState
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import id.my.sageri.dzikrtally.domain.Phase
import id.my.sageri.dzikrtally.domain.SessionFlow
import id.my.sageri.dzikrtally.ui.theme.DzikrTallyTheme

private const val COUNTER = "counter"
private const val LIST = "list"
private const val DETAIL = "detail"
private const val HISTORY = "history"

@Composable
fun DzikrTallyApp(flow: SessionFlow) {
    val session = flow.session
    val state by session.state.collectAsState()
    val flowState by flow.state.collectAsState()
    val phase = flowState.phase
    val nav = rememberSwipeDismissableNavController()
    val backToCounter = { nav.popBackStack(COUNTER, inclusive = false); Unit }

    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    LaunchedEffect(route) { if (route != null) flow.setCounterVisible(route == COUNTER) }
    // Semua layar sesi kembali ke penghitung, bukan ke Daftar atau Detail.
    LaunchedEffect(phase) { if (phase is Phase.Asking || phase == Phase.Resuming) backToCounter() }

    val name = stringResource(nameOf(state.activeId))
    val dzikir = session.catalog.find(state.activeId)
    val target = session.target(state.activeId, state)

    DzikrTallyTheme {
        // Tanpa jam di atas layar, tempatnya dipakai nama dzikir.
        AppScaffold(timeText = {}) {
            SwipeDismissableNavHost(nav, startDestination = COUNTER) {
                composable(COUNTER) {
                    // Dibaca dari state di sini. Nilai dari luar NavHost bisa tertinggal saat dzikir berganti.
                    CounterScreen(
                        name = stringResource(nameOf(state.activeId)),
                        dzikir = session.catalog.find(state.activeId),
                        count = state.count,
                        target = session.target(state.activeId, state),
                        alternating = flowState.alternating,
                        onToggleMeaning = flow::toggleMeaning,
                        onIncrement = flow::increment,
                        onDecrement = flow::decrement,
                        onReset = flow::reset,
                        onOpenList = { nav.navigate(LIST) { launchSingleTop = true } },
                    )
                }
                composable(LIST) {
                    DzikirListScreen(
                        ids = session.catalog.order,
                        activeId = state.activeId,
                        targetOf = { session.target(it, state) },
                        onPick = { flow.select(it); backToCounter() },
                        onDetail = { nav.navigate("$DETAIL/$it") { launchSingleTop = true } },
                        onHistory = { nav.navigate(HISTORY) { launchSingleTop = true } },
                    )
                }
                composable(HISTORY) {
                    HistoryScreen(
                        history = state.history,
                        today = session.today,
                        onBack = { nav.popBackStack() },
                        onDay = { nav.navigate("$HISTORY/$it") { launchSingleTop = true } },
                    )
                }
                composable("$HISTORY/{day}") { entry ->
                    val day = entry.arguments?.getString("day")?.toLongOrNull() ?: return@composable
                    HistoryDayScreen(
                        day = day,
                        history = state.history,
                        order = session.catalog.order,
                        today = session.today,
                        onBack = { nav.popBackStack() },
                    )
                }
                composable("$DETAIL/{id}") { entry ->
                    val item = entry.arguments?.getString("id")?.let(session.catalog::find) ?: return@composable
                    DetailScreen(
                        dzikir = item,
                        target = session.target(item.id, state) ?: item.defaultTarget,
                        onTarget = { session.setTarget(item.id, it) },
                        onBack = { nav.popBackStack() },
                        onStart = { flow.startFromDetail(item.id); backToCounter() },
                    )
                }
            }
            when (phase) {
                Phase.Counting, Phase.Closed -> Unit
                Phase.Dim -> DimScreen(
                    name, dzikir?.let { stringResource(textOf(it.id).latin) }, state.count, target,
                    onTap = flow::increment, onWake = flow::wake,
                )
                Phase.TargetReached -> TargetReachedScreen(
                    name, stringResource(nameOf(session.nextId())), state.count, target ?: state.count,
                    onNext = flow::goNext, onRepeat = flow::repeatDzikir, onKeepCounting = flow::keepCounting,
                )
                is Phase.Asking -> AskScreen(
                    name, state.count, target, phase.secondsLeft, onYes = flow::answerYes, onNo = flow::answerNo,
                )
                Phase.Resuming -> ResumeScreen(
                    name, state.count, target, onResume = flow::resume, onStartOver = flow::startOver,
                )
            }
        }
    }
}
