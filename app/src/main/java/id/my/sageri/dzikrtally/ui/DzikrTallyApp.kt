package id.my.sageri.dzikrtally.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.currentBackStackEntryAsState
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import id.my.sageri.dzikrtally.data.LocationSource
import id.my.sageri.dzikrtally.domain.Phase
import id.my.sageri.dzikrtally.domain.SessionFlow
import id.my.sageri.dzikrtally.domain.Settings
import id.my.sageri.dzikrtally.ui.theme.DzikrTallyTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withTimeoutOrNull

private const val COUNTER = "counter"
private const val LIST = "list"
private const val DETAIL = "detail"
private const val HISTORY = "history"
private const val SETTINGS = "settings"
private const val SETTINGS_GROUP = "settings_group"
private const val SETTING = "setting"
private const val CUSTOM_MULTIPLE = "custom_multiple"
private const val REMINDER = "reminder"
private const val REMINDER_PRAYER = "reminder_prayer"
private const val REMINDER_DZIKIR = "reminder_dzikir"
private const val DZIKIR_DELAY = "dzikir_delay"
private const val REMINDER_TIPS = "reminder_tips"
private const val PRAYER = "prayer"
private const val CITY = "city"
private const val LANGUAGE = "language"
private const val GUIDE = "guide"
private const val GUIDE_HOW_TO = "guide_how_to"
private const val ABOUT = "about"
private const val CUE_MS = 1_000L
private const val PAGE_READY_MS = 1_000L

@Composable
fun DzikrTallyApp(
    flow: SessionFlow,
    settingsState: StateFlow<Settings>,
    systemPinch: StateFlow<Boolean>,
    locations: LocationSource,
    openPrayer: MutableStateFlow<Boolean>,
    onSettings: (Settings) -> Unit,
) {
    val settings by settingsState.collectAsState()
    Localized(settings.language) {
        DzikrTallyTheme(settings.accent) {
            CompositionLocalProvider(LocalReadingScale provides settings.readingScale()) {
                if (settings.welcomed && settings.reminderAsked) MainContent(flow, settingsState, systemPinch, locations, openPrayer, onSettings)
                else if (settings.welcomed) {
                    // Pinch tidak boleh menghitung selama pertanyaan ini tampil.
                    LaunchedEffect(Unit) { flow.setCounterVisible(false) }
                    ReminderPromptScreen(settings) { onSettings(settingsState.value.copy(reminder = it, reminderAsked = true)) }
                } else WelcomeFlow(
                    catalog = flow.session.catalog,
                    language = settings.language,
                    onLanguage = { onSettings(settings.copy(language = it)) },
                    onDone = { onSettings(settingsState.value.copy(welcomed = true)) },
                )
            }
        }
    }
}

@Composable
private fun MainContent(
    flow: SessionFlow,
    settingsState: StateFlow<Settings>,
    systemPinch: StateFlow<Boolean>,
    locations: LocationSource,
    openPrayer: MutableStateFlow<Boolean>,
    onSettings: (Settings) -> Unit,
) {
    val session = flow.session
    val state by session.state.collectAsState()
    val flowState by flow.state.collectAsState()
    // Dibaca sebagai state, karena nilai biasa bisa tertinggal di dalam NavHost.
    val settings by settingsState.collectAsState()
    val systemPinchReady by systemPinch.collectAsState()
    val phase = flowState.phase
    val nav = rememberSwipeDismissableNavController()
    val backToCounter = { nav.popBackStack(COUNTER, inclusive = false); Unit }

    // Halaman daftar yang sedang tampil.
    var shownList by remember { mutableStateOf<TransformingLazyColumnState?>(null) }
    // Menunggu animasi pindah halaman selesai di balik panel, supaya tidak terlihat.
    val pageReady: suspend () -> Unit = {
        val page = nav.currentBackStackEntry
        withTimeoutOrNull(PAGE_READY_MS) {
            while (nav.currentBackStackEntry == page && page?.lifecycle?.currentState != Lifecycle.State.RESUMED) {
                withFrameMillis { }
            }
        }
    }
    val sheetScope = rememberCoroutineScope()
    val sheet = remember(nav) {
        ListSheet(
            scope = sheetScope,
            showList = { panelList ->
                nav.navigate(LIST) { launchSingleTop = true }
                val page = nav.currentBackStackEntry
                pageReady()
                // Selama menunggu, panel sudah bisa digulir. Posisinya diteruskan ke halaman daftar.
                while (panelList.isScrollInProgress) withFrameMillis { }
                if (nav.currentBackStackEntry == page && panelList.canScrollBackward) {
                    shownList?.scrollToItem(panelList.anchorItemIndex, panelList.anchorItemScrollOffset)
                    withFrameMillis { }
                }
            },
            leaveList = backToCounter,
            counterReady = pageReady,
        )
    }
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    LaunchedEffect(route, sheet.active) { if (route != null) flow.setCounterVisible(route == COUNTER && !sheet.active) }
    // Semua layar sesi kembali ke penghitung, bukan ke Daftar atau Detail.
    LaunchedEffect(phase) {
        if (phase is Phase.Asking || phase == Phase.Resuming) {
            sheet.cancel()
            backToCounter()
        }
    }

    // Menunggu pertanyaan lanjut sesi dijawab, karena layar itu selalu kembali ke penghitung.
    val prayerRequested by openPrayer.collectAsState()
    LaunchedEffect(prayerRequested, phase) {
        if (!prayerRequested || phase != Phase.Counting) return@LaunchedEffect
        openPrayer.value = false
        sheet.cancel()
        nav.navigate(PRAYER) { launchSingleTop = true }
    }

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

    // Dibaca dari state di sini. Nilai dari luar NavHost bisa tertinggal saat dzikir berganti.
    val counter: @Composable () -> Unit = {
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
            onOpenList = sheet::open,
        )
    }

    val dzikirList: @Composable (TransformingLazyColumnState) -> Unit = { listState ->
        DzikirListScreen(
            ids = session.catalog.order,
            activeId = state.activeId,
            targetOf = { session.target(it, state) },
            onPick = { flow.select(it); backToCounter() },
            onDetail = { nav.navigate("$DETAIL/$it") { launchSingleTop = true } },
            onHistory = { nav.navigate(HISTORY) { launchSingleTop = true } },
            onPrayer = { nav.navigate(PRAYER) { launchSingleTop = true } },
            onSettings = { nav.navigate(SETTINGS) { launchSingleTop = true } },
            listState = listState,
        )
    }

    // Tanpa jam di atas layar, tempatnya dipakai nama dzikir.
    AppScaffold(
        modifier = Modifier.listSheetGesture(
            sheet,
            canOpen = { nav.currentDestination?.route == COUNTER && flow.state.value.phase == Phase.Counting },
            // Hanya di posisi paling atas. Di bawahnya, tarikan turun menggulir daftar.
            canClose = {
                val list = if (sheet.active) sheet.list else shownList
                nav.currentDestination?.route == LIST && list?.canScrollBackward == false
            },
        ),
        timeText = {},
    ) {
        SwipeDismissableNavHost(nav, startDestination = COUNTER) {
            composable(COUNTER) {
                counter()
            }
            composable(LIST) {
                val listState = rememberTransformingLazyColumnState()
                DisposableEffect(listState) {
                    shownList = listState
                    onDispose { if (shownList === listState) shownList = null }
                }
                dzikirList(listState)
            }
            composable(SETTINGS) {
                SettingsScreen(
                    language = settings.language,
                    reminder = reminderSummary(settings),
                    onReminder = { nav.navigate(REMINDER) { launchSingleTop = true } },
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
                    systemPinch = systemPinchReady,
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
                    onPick = {
                        onSettings(it)
                        // Kecerahan redup menampilkan contoh dulu, supaya tingkatnya bisa dibandingkan.
                        if (setting != Setting.DIM_LEVEL) nav.popBackStack()
                    },
                    onCustom = { nav.navigate(CUSTOM_MULTIPLE) { launchSingleTop = true } },
                )
            }
            composable(PRAYER) {
                PrayerScreen(
                    settings = settings,
                    locations = locations,
                    today = session.today,
                    // Pencarian bisa lama, jadi perubahannya ditambahkan ke pengaturan terbaru.
                    onChange = { change -> onSettings(settingsState.value.change()) },
                    onBack = { nav.popBackStack() },
                    onPickCity = { nav.navigate(CITY) { launchSingleTop = true } },
                )
            }
            composable(CITY) {
                ProvinceScreen(locations, onBack = { nav.popBackStack() }) { nav.navigate("$CITY/${Uri.encode(it)}") { launchSingleTop = true } }
            }
            composable("$CITY/{province}") { entry ->
                val province = entry.arguments?.getString("province") ?: return@composable
                CityScreen(province, settings.city, locations, onBack = { nav.popBackStack() }) {
                    onSettings(settingsState.value.copy(city = it))
                    nav.popBackStack(PRAYER, inclusive = false)
                }
            }
            composable(REMINDER) {
                ReminderScreen(
                    settings = settings,
                    locations = locations,
                    onSettings = onSettings,
                    onBack = { nav.popBackStack() },
                    onPrayer = { nav.navigate(REMINDER_PRAYER) { launchSingleTop = true } },
                    onDzikir = { nav.navigate(REMINDER_DZIKIR) { launchSingleTop = true } },
                    onPlace = { nav.navigate(PRAYER) { launchSingleTop = true } },
                    onTips = { nav.navigate(REMINDER_TIPS) { launchSingleTop = true } },
                )
            }
            composable(REMINDER_PRAYER) {
                PrayerReminderScreen(
                    settings = settings,
                    onSettings = onSettings,
                    onBack = { nav.popBackStack() },
                    onTips = { nav.navigate(REMINDER_TIPS) { launchSingleTop = true } },
                )
            }
            composable(REMINDER_DZIKIR) {
                DzikirReminderScreen(
                    settings = settings,
                    locations = locations,
                    onSettings = onSettings,
                    onBack = { nav.popBackStack() },
                    onTime = { nav.navigate("$REMINDER/$it") { launchSingleTop = true } },
                    onDelay = { nav.navigate(DZIKIR_DELAY) { launchSingleTop = true } },
                    onPlace = { nav.navigate(PRAYER) { launchSingleTop = true } },
                )
            }
            composable(DZIKIR_DELAY) {
                DzikirDelayScreen(settings, onBack = { nav.popBackStack() }) {
                    onSettings(settings.copy(dzikirDelay = it))
                    nav.popBackStack()
                }
            }
            composable(REMINDER_TIPS) { ReminderTipsScreen { nav.popBackStack() } }
            composable("$REMINDER/{index}") { entry ->
                val index = entry.arguments?.getString("index")?.toIntOrNull()?.takeIf { it in settings.reminderTimes.indices }
                    ?: return@composable
                ReminderTimeScreen(
                    index = index,
                    settings = settings,
                    onBack = { nav.popBackStack() },
                    onSave = { time ->
                        onSettings(settings.copy(reminderTimes = settings.reminderTimes.mapIndexed { i, old -> if (i == index) time else old }))
                        nav.popBackStack()
                    },
                )
            }
            composable(LANGUAGE) {
                LanguageScreen(settings.language, onBack = { nav.popBackStack() }) {
                    onSettings(settings.copy(language = it))
                    nav.popBackStack()
                }
            }
            composable(GUIDE) { GlanceScreen { nav.navigate(GUIDE_HOW_TO) { launchSingleTop = true } } }
            composable(GUIDE_HOW_TO) { TourScreen(session.catalog, settings.language, backToCounter) }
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
        ListSheetOverlay(sheet, counter) { dzikirList(sheet.list) }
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
