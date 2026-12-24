package id.my.sageri.dzikrtally.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.currentBackStackEntryAsState
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import id.my.sageri.dzikrtally.domain.Phase
import id.my.sageri.dzikrtally.domain.SessionFlow
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.ui.theme.DzikrTallyTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow

private const val COUNTER = "counter"
private const val LIST = "list"
private const val DETAIL = "detail"
private const val HISTORY = "history"
private const val SETTINGS = "settings"
private const val SETTINGS_GROUP = "settings_group"
private const val SETTING = "setting"
private const val CUSTOM_MULTIPLE = "custom_multiple"
private const val LANGUAGE = "language"
private const val GUIDE = "guide"
private const val GUIDE_HOW_TO = "guide_how_to"
private const val ABOUT = "about"
private const val CUE_MS = 1_000L

@Composable
fun DzikrTallyApp(flow: SessionFlow, settingsState: StateFlow<Settings>, onSettings: (Settings) -> Unit) {
    val settings by settingsState.collectAsState()
    Localized(settings.language) {
        DzikrTallyTheme(settings.accent) {
            CompositionLocalProvider(LocalReadingScale provides settings.readingScale()) {
                if (settings.welcomed) MainContent(flow, settingsState, onSettings)
                else WelcomeFlow(
                    language = settings.language,
                    onLanguage = { onSettings(settings.copy(language = it)) },
                    onDone = { onSettings(settingsState.value.copy(welcomed = true)) },
                )
            }
        }
    }
}

@Composable
private fun MainContent(flow: SessionFlow, settingsState: StateFlow<Settings>, onSettings: (Settings) -> Unit) {
    val session = flow.session
    val state by session.state.collectAsState()
    val flowState by flow.state.collectAsState()
    // Dibaca sebagai state, karena nilai biasa bisa tertinggal di dalam NavHost.
    val settings by settingsState.collectAsState()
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

    // Nama dzikir baru tampil sebentar. Hitungan pertama langsung menutupnya.
    var lastId by remember { mutableStateOf(state.activeId) }
    var cueVisible by remember { mutableStateOf(false) }
    LaunchedEffect(state.activeId) {
        if (lastId == state.activeId) return@LaunchedEffect
        lastId = state.activeId
        cueVisible = settings.changeCue
        delay(CUE_MS)
        cueVisible = false
    }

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
                    onSettings = { nav.navigate(SETTINGS) { launchSingleTop = true } },
                )
            }
            composable(SETTINGS) {
                SettingsScreen(
                    language = settings.language,
                    onLanguage = { nav.navigate(LANGUAGE) { launchSingleTop = true } },
                    onGuide = { nav.navigate(GUIDE) { launchSingleTop = true } },
                    onAbout = { nav.navigate(ABOUT) { launchSingleTop = true } },
                    onBack = { nav.popBackStack() },
                    onGroup = { nav.navigate("$SETTINGS_GROUP/$it") { launchSingleTop = true } },
                )
            }
            composable("$SETTINGS_GROUP/{group}") { entry ->
                val group = entry.arguments?.getString("group")?.let(SettingsGroup::valueOf) ?: return@composable
                SettingsGroupScreen(
                    group = group,
                    settings = settings,
                    previewArabic = session.catalog.find("tasbih")?.arabic.orEmpty(),
                    onBack = { nav.popBackStack() },
                    onOpen = { nav.navigate("$SETTING/$it") { launchSingleTop = true } },
                )
            }
            composable("$SETTING/{setting}") { entry ->
                val setting = entry.arguments?.getString("setting")?.let(Setting::valueOf) ?: return@composable
                SettingOptionsScreen(
                    setting = setting,
                    settings = settings,
                    onBack = { nav.popBackStack() },
                    onPick = { onSettings(it); nav.popBackStack() },
                    onCustom = { nav.navigate(CUSTOM_MULTIPLE) { launchSingleTop = true } },
                )
            }
            composable(LANGUAGE) {
                LanguageScreen(settings.language, onBack = { nav.popBackStack() }) {
                    onSettings(settings.copy(language = it))
                    nav.popBackStack()
                }
            }
            composable(GUIDE) { GlanceScreen { nav.navigate(GUIDE_HOW_TO) { launchSingleTop = true } } }
            composable(GUIDE_HOW_TO) { HowToScreen(backToCounter) }
            composable(ABOUT) { AboutScreen(onBack = { nav.popBackStack() }) }
            composable(CUSTOM_MULTIPLE) {
                CustomMultipleScreen(
                    current = settings.multiple,
                    onBack = { nav.popBackStack() },
                    onSave = {
                        onSettings(settings.copy(multiple = it))
                        nav.popBackStack("$SETTINGS_GROUP/{group}", inclusive = false)
                    },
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
                    onChangeTarget = { by -> session.target(item.id)?.let { session.setTarget(item.id, it + by) } },
                    onBack = { nav.popBackStack() },
                    onStart = { flow.startFromDetail(item.id); backToCounter() },
                )
            }
        }
        when (phase) {
            Phase.Counting -> if (cueVisible && state.count == 0) ChangeCueScreen(name)
            Phase.Closed -> Unit
            Phase.Dim -> DimScreen(
                name, dzikir?.takeIf { LocalShowsReading.current }?.let { stringResource(textOf(it.id).latin) }, state.count, target,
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
