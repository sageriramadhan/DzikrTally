package id.my.sageri.dzikrtally.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import id.my.sageri.dzikrtally.domain.DzikirSession
import id.my.sageri.dzikrtally.ui.theme.DzikrTallyTheme

private const val COUNTER = "counter"
private const val LIST = "list"
private const val DETAIL = "detail"

@Composable
fun DzikrTallyApp(session: DzikirSession) {
    val state by session.state.collectAsState()
    val nav = rememberSwipeDismissableNavController()
    val backToCounter = { nav.popBackStack(COUNTER, inclusive = false); Unit }
    DzikrTallyTheme {
        // Tanpa jam di atas layar, tempatnya dipakai nama dzikir.
        AppScaffold(timeText = {}) {
            SwipeDismissableNavHost(nav, startDestination = COUNTER) {
                composable(COUNTER) {
                    CounterScreen(
                        name = stringResource(nameOf(state.activeId)),
                        dzikir = session.catalog.find(state.activeId),
                        count = state.count,
                        target = session.target(state.activeId, state),
                        onIncrement = session::increment,
                        onDecrement = session::decrement,
                        onReset = session::reset,
                        onOpenList = { nav.navigate(LIST) { launchSingleTop = true } },
                    )
                }
                composable(LIST) {
                    DzikirListScreen(
                        ids = session.catalog.order,
                        activeId = state.activeId,
                        targetOf = { session.target(it, state) },
                        onPick = { session.select(it); backToCounter() },
                        onDetail = { nav.navigate("$DETAIL/$it") { launchSingleTop = true } },
                    )
                }
                composable("$DETAIL/{id}") { entry ->
                    val dzikir = entry.arguments?.getString("id")?.let(session.catalog::find) ?: return@composable
                    DetailScreen(
                        dzikir = dzikir,
                        target = session.target(dzikir.id, state) ?: dzikir.defaultTarget,
                        onTarget = { session.setTarget(dzikir.id, it) },
                        onBack = { nav.popBackStack() },
                        onStart = { session.startFromDetail(dzikir.id); backToCounter() },
                    )
                }
            }
        }
    }
}
