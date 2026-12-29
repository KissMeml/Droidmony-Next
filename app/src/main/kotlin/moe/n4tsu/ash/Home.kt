package moe.n4tsu.ash

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import moe.n4tsu.ash.ui.*
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Layers
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.*
import droidmony.Settings
import kotlinx.coroutines.*
import kotlinx.coroutines.Job as CoroutineJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop

/** Droidmony's own pages. They have a process of their own, so that neither side can take the other down. */
class Home : ComponentActivity() {
    private lateinit var live: Live
    override fun onCreate(saved: Bundle?) {
        super.onCreate(saved); enableEdgeToEdge(); live = live(this); Installer.ready(this); Installer.tidy(this); page(intent)
        if (saved == null) lifecycleStart()
        // One root MiuixTheme per activity. Its Scaffold hosts the app-wide Overlay* popups above every page.
        setContent { Theme { CompositionLocalProvider(LocalLive provides live) {
            Scaffold(Modifier.fillMaxSize(), containerColor = MiuixTheme.colorScheme.surface, contentWindowInsets = WindowInsets(0)) { Box(Modifier.fillMaxSize()) { Pages() } }
        } } }
    }
    override fun onNewIntent(i: android.content.Intent) { super.onNewIntent(i); page(i) }
    /** From the notification: to the work that goes on. */
    private var wanted by mutableStateOf<String?>(null); private fun page(i: android.content.Intent) { if (i.getStringExtra("page") == "jobs") { i.removeExtra("page"); wanted = Installer.jobs.firstOrNull { it.big }?.let { "job/${it.number}" } }; if (i.getStringExtra("page") == "update") { i.removeExtra("page"); if (live.updates.isNotEmpty()) live.news = true else MainScope().launch { live.check(true) } }; i.getStringExtra("route")?.takeIf { Regex("device/[a-z0-9-]+(/[a-z]+)?").matches(it) }?.let { i.removeExtra("route"); wanted = it } }
    /** Sees the window's touches before the pages do; true: they are not for the pages (Practice.kt). */
    var first: ((android.view.MotionEvent) -> Boolean)? = null; private var away = false
    override fun dispatchTouchEvent(e: android.view.MotionEvent): Boolean { val mine = first?.invoke(e) == true; if (!mine) { away = false; return super.dispatchTouchEvent(e) }
        if (!away) { away = true; val c = android.view.MotionEvent.obtain(e); c.action = android.view.MotionEvent.ACTION_CANCEL; super.dispatchTouchEvent(c); c.recycle() }; return true }
    private var front by mutableStateOf(false)
    override fun onStart() { super.onStart(); front = true }
    override fun onStop() { super.onStop(); front = false }

    /** The user can have the last device start together with Droidmony; once for each start of the app, so that leaving HarmonyOS leads here and not back. */
    private fun lifecycleStart() { if (started) return; started = true; if (Store.app(this).on(Settings.CHECK)) MainScope().launch { live.check(false) }; MainScope().launch(Dispatchers.IO) { if (Store.app(this@Home).on(Settings.AUTOSTART) && Store.running().isEmpty()) { val id = Store.last(this@Home); if (Store.installed(this@Home, id)) withContext(Dispatchers.Main) { live.start(id) } } } }

    @Composable private fun Pages() {
        LaunchedEffect(front) { if (front) live.watch() }
        // a route per page: "", "app", "device/ID", "device/ID/logs" ...
        val stack = rememberSaveable(saver = listSaver({ it.toList() }, { mutableStateListOf(*it.toTypedArray()) })) { mutableStateListOf(if (Store.app(this).on(Settings.SETUP)) "" else "setup") }; val hold = rememberSaveableStateHolder()
        val back = { if (stack.size > 1) { hold.removeState(stack.last()); stack.removeAt(stack.size - 1) } }; val open = { r: String -> if (stack.last() != r) stack.add(r) }
        var tab by rememberSaveable { mutableIntStateOf(0) }; LaunchedEffect(wanted) { wanted?.let { w -> wanted = null; while (stack.size > 1) stack.removeAt(stack.size - 1); val p = w.split('/'); if (p[0] == "device" && p.size > 2) open("device/${p[1]}"); open(w) } }
        if (live.news && stack[0] != "setup") UpdateDialog(live.updates) { live.news = false; Updates.quiet(this) }
        BackHandler(stack.size == 1 && tab == 1 && stack[0] == "") { tab = 0 }
        var pulled by remember { mutableFloatStateOf(0f) }
        PredictiveBackHandler(stack.size > 1) { p -> try { p.collect { pulled = it.progress }; back() } finally { pulled = 0f } }
        val space = folmeSpring<IntOffset>(damping = 0.9f, response = 0.35f); val fade = folmeSpring<Float>(damping = 1f, response = 0.35f)
        AnimatedContent(stack.toList(), transitionSpec = { val s = if (targetState.size >= initialState.size) 1 else -1; (slideInHorizontally(space) { s * it / 4 } + fadeIn(fade)) togetherWith (slideOutHorizontally(space) { -s * it / 4 } + fadeOut(fade)) }, contentKey = { it.last() }, label = "page") { st ->
            androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.graphicsLayerPulled { pulled }) { hold.SaveableStateProvider(st.last()) { val w = st.last().split('/'); val id = w.getOrElse(1) { "" }
                val d = live.device(id)
                when { w[0] == "" -> Tabs(tab, { tab = it }, open); w[0] == "licenses" -> LicensesPage(back, open); w[0] == "license" -> LicensePage(id, back); w[0] == "processes" -> ProcessPage(back)
                    w[0] == "setup" -> { val first = stack.first() == "setup"; val done = { Store.app(this@Home, Settings.SETUP, "1"); if (first) stack[0] = "" else back() }; SetupPage(first, done, if (live.known && live.devices.isEmpty() && Installer.jobs.isEmpty()) ({ done(); open("new") }) else null) }
                    w[0] == "new" -> CreatePage(live.device(id), back) { j -> back(); open("job/${j.number}") }
                    w[0] == "job" -> { val j = Installer.jobs.firstOrNull { "${it.number}" == id }; if (j == null) LaunchedEffect(Unit) { if (stack.last() == st.last()) back() } else JobPage(j, back) { r -> back(); open(r) } }
                    d == null -> LaunchedEffect(live.devices) { if (live.devices.isNotEmpty() && stack.last() == st.last()) { while (stack.size > 1) stack.removeAt(stack.size - 1) } }
                    else -> when (w.getOrNull(2)) { null -> DevicePage(d, back, open); "speed" -> SpeedPage(d, back); "net" -> NetPage(d, back); "apps" -> AppsPage(d, back); "logs" -> LogsPage(d, back); "files" -> FilesPage(d, back); "about" -> w.getOrNull(3)?.toIntOrNull()?.let { UpgradePage(d, it, back) } ?: AboutPage(d, back) { open("device/$id/about/$it") }; "system" -> SystemPage(d, back) { open("device/$id/$it") }; "para" -> ParametersPage(d, back); "shell" -> ShellPage(d, back) } } } }
        }
    }

    @Composable private fun Tabs(tab: Int, set: (Int) -> Unit, open: (String) -> Unit) {
        val hold = rememberSaveableStateHolder()
        val containers = remember { MiuixIcons.Symbol.Layers.toImageVector() }; val settings = remember { MiuixIcons.Symbol.Settings.toImageVector() }
        val pagerState = rememberPagerState(initialPage = tab, pageCount = { 2 })
        val selection = rememberShellSelection(pagerState)
        // The parent's tab is the saved choice; the pager follows it, and reports back once the page actually changes.
        LaunchedEffect(pagerState) { snapshotFlow { pagerState.currentPage }.distinctUntilChanged().drop(1).collect { set(it) } }
        LaunchedEffect(tab) { if (tab != selection.selectedIndex) selection.select(tab) }
        // The shell is transparent: the pages paint the surface, and it stays continuous behind the floating bar.
        Scaffold(Modifier.fillMaxSize(), containerColor = Color.Transparent, contentWindowInsets = WindowInsets(0), bottomBar = {
            Box(Modifier.fillMaxWidth()) { FloatingNavigationBar {
                FloatingNavigationBarItem(selection.selectedIndex == 0, { selection.select(0) }, containers, t(R.string.containers))
                FloatingNavigationBarItem(selection.selectedIndex == 1, { selection.select(1) }, settings, t(R.string.settings)) } }
        }) { innerPadding ->
            Box(Modifier.fillMaxSize().background(MiuixTheme.colorScheme.surface)) {
                // The shell's inner padding is applied and consumed once, at the pager boundary.
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding), overscrollEffect = null) { k ->
                    hold.SaveableStateProvider(k) { if (k == 0) ContainersPage(open) else SettingsPage(open) }
                }
            }
        }
    }

    /** What HarmonyOS needs Android's leave for, asked for by the page where it is switched on. */
    fun ask(vararg p: String) { val n = p.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }; if (n.isNotEmpty()) { asked = android.os.SystemClock.uptimeMillis(); requestPermissions(n.toTypedArray(), 1) } }
    private var asked = 0L
    /** Refused twice, Android asks no more and answers at once: then only its settings can change it. */
    override fun onRequestPermissionsResult(code: Int, p: Array<String>, r: IntArray) { super.onRequestPermissionsResult(code, p, r); if (p.isNotEmpty() && r.all { it != PackageManager.PERMISSION_GRANTED } && p.none { shouldShowRequestPermissionRationale(it) } && android.os.SystemClock.uptimeMillis() - asked < 400) Limits.details(this) }
    companion object { private var shared: Live? = null; fun live(c: android.content.Context) = shared ?: Live(c.applicationContext).also { shared = it }; private var started = false }
}

/** One selection owner for the floating bar and the pager: synchronous intent lock, unlocked from the settled current page. */
@Stable
private class ShellSelection(private val pagerState: PagerState, private val scope: CoroutineScope) {
    var selectedIndex by mutableIntStateOf(pagerState.currentPage); private set
    var isNavigating by mutableStateOf(false); private set

    private var generation = 0
    private var activeJob: CoroutineJob? = null

    fun select(target: Int) {
        if (target !in 0 until pagerState.pageCount) return
        val token = ++generation
        activeJob?.cancel()
        selectedIndex = target
        isNavigating = true
        val job = scope.launch(start = CoroutineStart.LAZY) {
            try {
                // Two peer pages: an ease-in-out of about 300 ms rather than a spring.
                pagerState.animateScrollToPage(target, animationSpec = tween(300, easing = FastOutSlowInEasing))
            } finally {
                if (token == generation) {
                    isNavigating = false
                    selectedIndex = pagerState.currentPage
                    activeJob = null
                }
            }
        }
        activeJob = job
        job.start()
    }

    fun onUserSwipeTakeover() {
        generation++
        activeJob?.cancel()
        activeJob = null
        isNavigating = false
        selectedIndex = pagerState.currentPage
    }

    fun syncFromCurrentPage(currentPage: Int) { if (!isNavigating) selectedIndex = currentPage }
}

@Composable private fun rememberShellSelection(pagerState: PagerState): ShellSelection {
    val scope = rememberCoroutineScope()
    val coordinator = remember(pagerState, scope) { ShellSelection(pagerState, scope) }
    LaunchedEffect(pagerState, coordinator) {
        snapshotFlow { pagerState.currentPage }.distinctUntilChanged().collect { coordinator.syncFromCurrentPage(it) }
    }
    LaunchedEffect(pagerState, coordinator) {
        // A drag that starts while a programmatic snap is running takes over immediately.
        pagerState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start && coordinator.isNavigating) coordinator.onUserSwipeTakeover()
        }
    }
    return coordinator
}
