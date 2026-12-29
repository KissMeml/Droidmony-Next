package moe.n4tsu.ash.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import moe.n4tsu.ash.R
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.ArrowDown
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.ExpandMore1
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Keyboard
import top.yukonga.miuix.kmp.icon.symbol.Lock
import top.yukonga.miuix.kmp.icon.symbol.Menu
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Pause
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.icon.symbol.Power
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Save
import top.yukonga.miuix.kmp.icon.symbol.Schedule
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Share
import top.yukonga.miuix.kmp.icon.symbol.Tune
import top.yukonga.miuix.kmp.icon.symbol.UploadCloud
import top.yukonga.miuix.kmp.preference.*
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.*
import top.yukonga.miuix.kmp.window.WindowDialog

val LocalLive = staticCompositionLocalOf<Live> { error("no Live") }
@Composable @ReadOnlyComposable fun t(@androidx.annotation.StringRes id: Int, vararg x: Any?) = LocalLive.current.say(id, *x)

/** The height of the buttons at the foot of a page and of the rows that carry them. */
val H = 48.dp
/** Position of the moving part while a long task goes on. */
val progressAnimation: FiniteAnimationSpec<Float> = tween(350, easing = FastOutSlowInEasing)

/** Spring and fade curves in MIUIX's feel, in place of Material's motion scheme. */
object Motion {
    fun <T> fastSpatialSpec(): SpringSpec<T> = folmeSpring(damping = 0.9f, response = 0.25f)
    fun <T> defaultSpatialSpec(): SpringSpec<T> = folmeSpring(damping = 0.9f, response = 0.35f)
    fun <T> slowSpatialSpec(): SpringSpec<T> = folmeSpring(damping = 0.9f, response = 0.5f)
    fun <T> fastEffectsSpec(): SpringSpec<T> = folmeSpring(damping = 1f, response = 0.2f)
    fun <T> defaultEffectsSpec(): SpringSpec<T> = folmeSpring(damping = 1f, response = 0.35f)
    fun <T> slowEffectsSpec(): SpringSpec<T> = folmeSpring(damping = 1f, response = 0.5f)
}

/** Text roles of the app, mapped onto MIUIX's [TextStyles]. */
object Type {
    val headlineLargeEmphasized: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.title1.copy(fontWeight = FontWeight.Medium)
    val headlineSmallEmphasized: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.title2.copy(fontWeight = FontWeight.Medium)
    val titleLarge: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.title3
    val titleLargeEmphasized: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.title3.copy(fontWeight = FontWeight.Medium)
    val titleMedium: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.headline1
    val titleMediumEmphasized: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.headline1.copy(fontWeight = FontWeight.Medium)
    val titleSmall: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.subtitle
    val titleSmallEmphasized: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.subtitle.copy(fontWeight = FontWeight.Medium)
    val bodyLarge: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.body1
    val bodyLargeEmphasized: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.body1.copy(fontWeight = FontWeight.Medium)
    val bodyMedium: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.body2
    val bodyMediumEmphasized: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.Medium)
    val bodySmall: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.footnote1
    val labelLarge: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.Medium)
    val labelLargeEmphasized: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.body2.copy(fontWeight = FontWeight.SemiBold)
    val labelMedium: TextStyle @Composable @ReadOnlyComposable get() = MiuixTheme.textStyles.footnote1
}

/** Corner radii of cards and sheets. */
object Shape {
    val large: RoundedCornerShape get() = RoundedCornerShape(16.dp)
    val extraLarge: RoundedCornerShape get() = RoundedCornerShape(28.dp)
}

/** The single root theme of an activity. MonetSystem follows the wallpaper's dynamic colours and system light/dark live. */
@Composable fun Theme(content: @Composable () -> Unit) {
    MiuixTheme(controller = remember { ThemeController(colorSchemeMode = ColorSchemeMode.MonetSystem) }, content = content)
}

/** The MIUIX symbol for the common actions, or null when only the app's own drawable fits (devices, ports and brand marks). */
private fun symbolFor(id: Int): VariableSymbol? = when (id) {
    R.drawable.ic_arrow_back -> MiuixIcons.Symbol.Back
    R.drawable.ic_close -> MiuixIcons.Symbol.Close1
    R.drawable.ic_add -> MiuixIcons.Symbol.Add
    R.drawable.ic_delete -> MiuixIcons.Symbol.Delete
    R.drawable.ic_edit -> MiuixIcons.Symbol.Edit
    R.drawable.ic_more_vert -> MiuixIcons.Symbol.More
    R.drawable.ic_refresh -> MiuixIcons.Symbol.Refresh
    R.drawable.ic_search -> MiuixIcons.Symbol.Search
    R.drawable.ic_download -> MiuixIcons.Symbol.Download
    R.drawable.ic_upload_file -> MiuixIcons.Symbol.UploadCloud
    R.drawable.ic_save -> MiuixIcons.Symbol.Save
    R.drawable.ic_content_copy -> MiuixIcons.Symbol.Copy
    R.drawable.ic_share -> MiuixIcons.Symbol.Share
    R.drawable.ic_play_arrow -> MiuixIcons.Symbol.Play
    R.drawable.ic_pause -> MiuixIcons.Symbol.Pause
    R.drawable.ic_check_circle -> MiuixIcons.Symbol.Ok
    R.drawable.ic_settings -> MiuixIcons.Symbol.Settings
    R.drawable.ic_menu -> MiuixIcons.Symbol.Menu
    R.drawable.ic_expand_more -> MiuixIcons.Symbol.ExpandMore1
    R.drawable.ic_arrow_upward -> MiuixIcons.Symbol.ArrowDown
    R.drawable.ic_lock -> MiuixIcons.Symbol.Lock
    R.drawable.ic_keyboard -> MiuixIcons.Symbol.Keyboard
    R.drawable.ic_power_settings_new -> MiuixIcons.Symbol.Power
    R.drawable.ic_schedule -> MiuixIcons.Symbol.Schedule
    R.drawable.ic_tune -> MiuixIcons.Symbol.Tune
    R.drawable.ic_info -> MiuixIcons.Symbol.Info
    else -> null
}

@Composable fun Sign(id: Int, label: String? = null, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    val symbol = symbolFor(id)
    if (symbol != null) {
        val painter = rememberSymbolPainter(symbol)
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val m = when {
            id == R.drawable.ic_arrow_back && rtl -> modifier.graphicsLayer { scaleX = -1f }
            id == R.drawable.ic_arrow_upward -> modifier.rotate(180f)
            else -> modifier
        }
        Icon(painter, label, m, tint)
    } else Icon(painterResource(id), label, modifier, tint)
}

/** A filled button in the strong colour. */
@Composable fun PrimaryButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) = Button(onClick, modifier, enabled, colors = ButtonDefaults.buttonColorsPrimary(), content = content)

/** A small pill to pick one of a few, as the filter rows of the log do. */
@Composable fun Chip(text: String, on: Boolean, onClick: () -> Unit) = Button(onClick, colors = if (on) ButtonDefaults.buttonColorsPrimary() else ButtonDefaults.buttonColors(), cornerRadius = 18.dp, minHeight = 36.dp, insideMargin = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) { Text(text, style = MiuixTheme.textStyles.footnote1) }

/** A wide floating button with a name, over the pages. */
@Composable fun BigFab(text: String, icon: Int, onClick: () -> Unit) = Surface(onClick, shape = RoundedCornerShape(50), color = MiuixTheme.colorScheme.primary, contentColor = MiuixTheme.colorScheme.onPrimary, shadowElevation = 4.dp) { Row(Modifier.padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { Sign(icon, null, Modifier.size(24.dp)); Text(text, style = MiuixTheme.textStyles.button) } }

/** A row or a set of rows inside one card, as MIUIX groups its lists; `first` and `last` round the corners at the ends of a lazy list. */
@Composable fun Segment(first: Boolean, last: Boolean, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) = Column(modifier.fillMaxWidth().squircleSurface(color = MiuixTheme.colorScheme.surfaceContainer, topStart = if (first) 16.dp else 0.dp, topEnd = if (first) 16.dp else 0.dp, bottomEnd = if (last) 16.dp else 0.dp, bottomStart = if (last) 16.dp else 0.dp), content = content)

/** Droidmony's own icon, round as on the home screen. */
@Composable fun Logo(size: Dp) = Box(Modifier.size(size).clip(CircleShape).background(Color(0xffd3e3fd)), Alignment.Center) { androidx.compose.foundation.Image(painterResource(R.drawable.front), null, Modifier.requiredSize(size * 1.5f)) }
/** The device's picture: a circle, in the strong colour while it runs. */
@Composable fun Face(pc: Boolean, awake: Boolean, size: Dp = 64.dp, modifier: Modifier = Modifier) {
    val back by animateColorAsState(if (awake) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.primaryContainer, Motion.slowEffectsSpec(), label = "colour"); val fore by animateColorAsState(if (awake) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onPrimaryContainer, Motion.slowEffectsSpec(), label = "colour")
    Box(modifier.size(size).background(back, CircleShape), Alignment.Center) { Sign(if (pc) R.drawable.ic_laptop_mac else R.drawable.ic_phone_android, null, Modifier.size(size * .46f), fore) }
}
/** The container as a device with its last picture on the screen; before there is one, the circle. */
@Composable fun Shot(d: droidmony.Device, awake: Boolean) { val c = LocalContext.current; val f = remember(d.id) { moe.n4tsu.ash.Store.picture(c, d.id) }; var at by remember(d.id) { mutableLongStateOf(0L) }
    LaunchedEffect(d.id) { while (true) { at = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { f.lastModified() }; kotlinx.coroutines.delay(1500) } }
    val picture by produceState<ImageBitmap?>(null, d.id, at) { if (at > 0) value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { android.graphics.BitmapFactory.decodeFile(f.path)?.apply { setHasMipMap(true) }?.asImageBitmap() } }
    // always the same place, the device in its middle: so the words of all cards begin on one line, whatever shape the screen has
    val l = LocalLive.current; val s = l.states[d.id]; val g = l.stage(d.id); val shows = awake && s?.asleep != true && g != droidmony.Stage.STOPPING && g.ordinal >= droidmony.Stage.PICTURE.ordinal && g != droidmony.Stage.RECOVERY; val size = if (shows) screenSize() else null
    val p = picture; Box(if (p == null && size == null) Modifier.width(96.dp) else Modifier.size(96.dp), Alignment.Center) { if (p == null && size == null) Face(d.pc, awake) else DeviceFrame(p, d.pc, !awake || s?.asleep == true, size) } }
/** The head of a card: a circle, and right of it what it is and how it stands. */
@Composable fun Head(title: String, below: String, circle: @Composable () -> Unit, end: (@Composable () -> Unit)? = null) = Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) { circle(); Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) { Text(ltr(title), style = Type.titleLargeEmphasized, maxLines = 2, overflow = TextOverflow.Ellipsis); if (below.isNotEmpty()) Text(ltr(below), style = Type.bodyMedium, color = LocalContentColor.current.copy(alpha = .8f), maxLines = 8, overflow = TextOverflow.Ellipsis) }; end?.invoke() }
/** How far something is, around its percentage. */
@Composable fun Ring(whole: Float, size: Dp) { val p by animateFloatAsState(whole, progressAnimation, label = "ring"); val c = LocalContentColor.current
    Box(Modifier.size(size), Alignment.Center) { CircularProgressIndicator({ p }, Modifier.fillMaxSize(), ProgressIndicatorDefaults.progressIndicatorColors(foregroundColor = c, backgroundColor = c.copy(alpha = .2f)), (size / 15).coerceAtLeast(3.dp), size); Text("${(whole * 100).toInt()}%", style = if (size > 80.dp) Type.headlineSmallEmphasized else Type.labelLargeEmphasized) } }
/** The steps of something longer: done, now, later; at the end of a line what there is to say about it. */
@Composable fun StepList(steps: List<String>, now: Int, end: (Int) -> String?) = Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) { steps.forEachIndexed { i, x -> Row(verticalAlignment = Alignment.CenterVertically) { val c = LocalContentColor.current
    Box(Modifier.size(24.dp), Alignment.Center) { if (i < now) Sign(R.drawable.ic_check_circle, modifier = Modifier.size(24.dp)) else if (i == now) Busy(20.dp, c) else Box(Modifier.size(20.dp).border(2.dp, c.copy(alpha = .25f), CircleShape)) }
    Spacer(Modifier.width(16.dp)); Text(x, Modifier.weight(1f), c.copy(alpha = if (i > now) .5f else 1f), style = if (i == now) Type.bodyLargeEmphasized else Type.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis); end(i)?.let { Spacer(Modifier.width(8.dp)); Text(it, style = Type.labelLarge) } } } }

/** Names, versions and sizes without an Arabic letter stay as they are on a page that reads from right to left ("Pura 70 Pro+", not "+Pura 70 Pro"). */
@Composable fun ltr(s: String): String = if (LocalLayoutDirection.current == LayoutDirection.Rtl) android.text.BidiFormatter.getInstance(true).unicodeWrap(s, android.text.TextDirectionHeuristics.ANYRTL_LTR) else s

/** A page: a bar that folds, the way back, and the content below it. Narrow large pages get the collapsible large title; wide pages keep the compact bar. */
@Composable fun Page(title: String, back: (() -> Unit)?, subtitle: String? = null, large: Boolean = false, actions: @Composable RowScope.() -> Unit = {}, fab: @Composable () -> Unit = {}, bottom: @Composable () -> Unit = {}, snackbar: @Composable () -> Unit = {}, content: @Composable (PaddingValues) -> Unit) {
    val scroll = MiuixScrollBehavior()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val nav: @Composable () -> Unit = {
        if (back != null) IconButton(back, Modifier.padding(horizontal = 4.dp)) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                contentDescription = t(R.string.back),
                modifier = Modifier.size(24.dp).graphicsLayer { if (rtl) scaleX = -1f },
            )
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = !large || maxWidth >= 840.dp
        Scaffold(Modifier.fillMaxSize().nestedScroll(scroll.nestedScrollConnection), topBar = {
            if (compact) SmallTopAppBar(title = ltr(title), subtitle = subtitle?.let { ltr(it) } ?: "", navigationIcon = nav, actions = actions, scrollBehavior = scroll)
            else TopAppBar(title = ltr(title), expandable = true, largeTitle = ltr(title), subtitle = subtitle?.let { ltr(it) } ?: "", navigationIcon = nav, actions = actions, scrollBehavior = scroll)
        }, bottomBar = bottom, floatingActionButton = fab, snackbarHost = snackbar, containerColor = MiuixTheme.colorScheme.surface) { p -> content(p) }
    }
}
/** The usual scrolling column of a page, not wider than reads well. The 12.dp gutters around its cards are set here, once. */
@Composable fun Column(p: PaddingValues, content: @Composable ColumnScope.() -> Unit) = Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), Alignment.TopCenter) { Column(Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(p).consumeWindowInsets(p).imePadding().padding(horizontal = 12.dp).padding(top = 8.dp), Arrangement.spacedBy(12.dp)) { content(); Spacer(Modifier.height(8.dp)) } }

/** Pages with one question each: how far it is, the question, and at the foot the ways on. Step -1 is a page before the first, which does not count. */
@Composable fun Steps(step: Int, count: Int, close: (() -> Unit)?, back: (() -> Unit)?, skip: (() -> Unit)? = null, next: @Composable RowScope.(Dp) -> Unit, content: @Composable (Int) -> Unit) {
    val slide = Motion.defaultSpatialSpec<IntOffset>(); val fade = Motion.defaultEffectsSpec<Float>(); val part by animateFloatAsState((step + 1f) / count, progressAnimation, label = "step")
    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (step >= 0) Row(Modifier.fillMaxWidth().padding(12.dp, 8.dp).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) { if (close != null) IconButton(close) { Sign(R.drawable.ic_close, t(R.string.close)) } else Spacer(Modifier.width(4.dp)); LinearProgressIndicator({ part }, Modifier.weight(1f)); Text("${step + 1} / $count", Modifier.padding(end = if (skip == null) 8.dp else 0.dp), style = Type.labelLargeEmphasized); if (skip != null) TextButton(text = t(R.string.later), onClick = skip) }
        androidx.compose.animation.AnimatedContent(step, Modifier.weight(1f).fillMaxWidth(), transitionSpec = { val d = if (targetState >= initialState) 1 else -1; (androidx.compose.animation.slideInHorizontally(slide) { d * it / 3 } + androidx.compose.animation.fadeIn(fade)).togetherWith(androidx.compose.animation.slideOutHorizontally(slide) { -d * it / 3 } + androidx.compose.animation.fadeOut(fade)) }, label = "step") { content(it) }
        val h = H; Row(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(20.dp, 12.dp), Arrangement.spacedBy(8.dp)) {
            if (back != null) Button(back, Modifier.heightIn(min = h), minHeight = h) { Text(t(R.string.back), style = Type.titleMedium) }; next(h) } }
}
/** The button at the foot that leads on. */
@Composable fun RowScope.Onward(text: String, h: Dp, icon: Int? = null, enabled: Boolean = true, onClick: () -> Unit) = PrimaryButton(onClick, Modifier.weight(1f).heightIn(min = h), enabled) { if (icon != null) { Sign(icon); Spacer(Modifier.width(10.dp)) }; Text(text, style = Type.titleMediumEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis) }
@Composable fun Question(icon: Int, title: String, below: String, content: @Composable ColumnScope.() -> Unit) = Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), Alignment.TopCenter) { Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 24.dp), Arrangement.spacedBy(16.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) { Art(icon, 64.dp); Spacer(Modifier.width(16.dp)); Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) { Text(title, style = Type.headlineSmallEmphasized); if (below.isNotEmpty()) Text(below, style = Type.bodyMedium, color = MiuixTheme.colorScheme.onSurfaceVariantSummary) } }; Spacer(Modifier.height(4.dp)); content() } }

class Rows { internal val l = ArrayList<@Composable () -> Unit>(); fun row(r: @Composable () -> Unit) { l += r } }
/** A group of rows as one card under a small title, as MIUIX's lists are. The title sits outside and right before the card. */
// inline: what the rows read belongs to the page around them, so that a changed value makes them anew
@Composable inline fun Group(title: String? = null, note: String? = null, rows: @Composable Rows.() -> Unit) { val r = Rows(); r.rows(); Joined(title, note, r) }
@Composable fun Joined(title: String?, note: String?, r: Rows) { if (r.l.isEmpty()) return
    Column { if (title != null) SmallTitle(title, insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp), textColor = MiuixTheme.colorScheme.onSurfaceVariantSummary)
        Card(Modifier.fillMaxWidth(), cornerRadius = 16.dp) { Column { r.l.forEachIndexed { i, x -> if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), thickness = 0.75.dp, color = MiuixTheme.colorScheme.dividerLine); x() } } }
        if (note != null) Text(note, Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp), MiuixTheme.colorScheme.onSurfaceVariantSummary, style = Type.bodySmall) }
}

fun Rows.tap(icon: Int?, title: String, below: String? = null, enabled: Boolean = true, danger: Boolean = false, end: (@Composable () -> Unit)? = null, onClick: () -> Unit) = row {
    val tint = if (danger) MiuixTheme.colorScheme.error else MiuixTheme.colorScheme.onSurfaceVariantSummary
    BasicComponent(title = title, titleColor = if (danger) BasicComponentDefaults.titleColor(color = tint) else BasicComponentDefaults.titleColor(), summary = below, summaryColor = if (danger) BasicComponentDefaults.summaryColor(color = tint) else BasicComponentDefaults.summaryColor(), startAction = icon?.let { { Sign(it, tint = if (enabled) tint else MiuixTheme.colorScheme.disabledOnSurface) } }, endActions = end?.let { { it() } }, onClick = onClick, enabled = enabled) }
/** An icon on a circle: the same everywhere. */
@Composable fun Art(icon: Int, size: Dp = 44.dp, on: Boolean = false) { val s = MiuixTheme.colorScheme; Box(Modifier.size(size).background(if (on) s.primary else s.primaryContainer, CircleShape), Alignment.Center) { Sign(icon, null, Modifier.size(size * .5f), if (on) s.onPrimary else s.onPrimaryContainer) } }
/** Something is going on: the one sign for it. */
@Composable fun Busy(size: Dp = 24.dp, colour: Color = MiuixTheme.colorScheme.primary) = InfiniteProgressIndicator(color = colour, size = size, strokeWidth = (size / 12).coerceAtLeast(2.dp), orbitingDotSize = (size / 12).coerceAtLeast(2.dp))
/** A row that leads to a page. */
fun Rows.page(icon: Int, title: String, below: String, onClick: () -> Unit) = row { ArrowPreference(title = ltr(title), summary = ltr(below), startAction = { Art(icon) }, onClick = onClick) }
/** One of several, each with a line about it. */
fun Rows.pick(icon: Int, title: String, below: String, on: Boolean, enabled: Boolean = true, onClick: () -> Unit) = row { RadioButtonPreference(title = ltr(title), summary = ltr(below), selected = on, onClick = onClick, startAction = { Art(icon, on = on) }, enabled = enabled, radioButtonLocation = RadioButtonLocation.End) }
/** Something to read that is longer than a value. */
fun Rows.line(icon: Int?, title: String, below: String?) = row { BasicComponent(title = ltr(title), summary = below?.let { ltr(it) }, startAction = icon?.let { { Sign(it, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary) } }) }
/** A long value stands under its title: beside it, it would leave the title one letter of width. */
fun Rows.info(icon: Int?, title: String, value: String) = row { val long = value.sumOf { if (it.code > 0x2e80) 2 else 1 } > 24
    BasicComponent(title = title, summary = if (long) ltr(value) else null, startAction = icon?.let { { Sign(it, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary) } },
        endActions = if (long) null else { { Text(ltr(value), style = Type.bodyMedium, color = MiuixTheme.colorScheme.onSurfaceVariantSummary, textAlign = TextAlign.End) } }) }
fun Rows.switch(icon: Int?, title: String, below: String? = null, on: Boolean, enabled: Boolean = true, set: (Boolean) -> Unit) = row {
    SwitchPreference(checked = on, onCheckedChange = set, title = title, summary = below, startAction = icon?.let { { Sign(it, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary) } }, enabled = enabled) }
/** One of a few, as joined tabs below the title. */
fun <T> Rows.choice(icon: Int?, title: String, options: List<Pair<T, String>>, now: T, enabled: Boolean = true, set: (T) -> Unit) = row {
    BasicComponent(title = title, startAction = icon?.let { { Sign(it, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary) } }, bottomAction = { Choice(options, now, enabled, Modifier.padding(top = 8.dp), set) }) }
/** A value that is typed: the row shows it, a dialog changes it. `check` says what is wrong, or null. */
fun Rows.edit(icon: Int?, title: String, value: String, hint: String = "", number: Boolean = false, enabled: Boolean = true, check: (String) -> String? = { null }, set: (String) -> Unit) = row {
    var open by remember { mutableStateOf(false) }; if (open) Ask(title, value, hint, number, check, { open = false }) { open = false; set(it) }
    BasicComponent(title = title, summary = value.ifEmpty { hint.ifEmpty { "—" } }, startAction = icon?.let { { Sign(it, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary) } }, endActions = { Sign(R.drawable.ic_edit, t(R.string.change), tint = MiuixTheme.colorScheme.onSurfaceVariantSummary) }, onClick = { open = true }, enabled = enabled) }

/** One of a few short ones, as a MIUIX tab strip; longer ones scroll within it. */
@Composable fun <T> Choice(options: List<Pair<T, String>>, now: T, enabled: Boolean = true, modifier: Modifier = Modifier, set: (T) -> Unit) {
    if (options.isEmpty()) return
    val at = options.indexOfFirst { it.first == now }.coerceAtLeast(0)
    TabRow(tabs = options.map { it.second }, selectedTabIndex = at, onTabSelected = { if (enabled && it != at) set(options[it].first) }, modifier = modifier.alpha(if (enabled) 1f else .5f), colors = TabRowDefaults.tabRowColors(backgroundColor = MiuixTheme.colorScheme.secondaryContainer, selectedBackgroundColor = MiuixTheme.colorScheme.surfaceContainer))
}

/** A text field in MIUIX's look, kept in step with a plain String state. `error` is shown under it. */
@Composable fun Field(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, label: String = "", leadingIcon: Int? = null, trailingIcon: (@Composable () -> Unit)? = null, singleLine: Boolean = true, enabled: Boolean = true, readOnly: Boolean = false, error: String? = null, textStyle: TextStyle = MiuixTheme.textStyles.main, keyboardOptions: KeyboardOptions = KeyboardOptions.Default, focus: FocusRequester? = null, onDone: (() -> Unit)? = null) {
    val state = rememberTextFieldState(value); val cur = rememberUpdatedState(onChange); val curValue = rememberUpdatedState(value)
    LaunchedEffect(state) { snapshotFlow { state.text.toString() }.collect { if (it != curValue.value) cur.value(it) } }
    LaunchedEffect(value) { if (value != state.text.toString()) state.setTextAndPlaceCursorAtEnd(value) }
    val s = MiuixTheme.colorScheme
    Column(modifier) {
        TextField(state = state, modifier = Modifier.fillMaxWidth().let { m -> if (focus != null) m.focusRequester(focus) else m }, colors = TextFieldDefaults.textFieldColors(backgroundColor = s.secondaryContainer, labelColor = if (error != null) s.error else s.onSecondaryContainer, borderColor = if (error != null) s.error else s.primary), label = label, useLabelAsPlaceholder = label.isNotEmpty(), enabled = enabled, readOnly = readOnly, textStyle = textStyle, keyboardOptions = keyboardOptions, onKeyboardAction = onDone?.let { action -> KeyboardActionHandler { action() } }, lineLimits = if (singleLine) TextFieldLineLimits.SingleLine else TextFieldLineLimits.Default, leadingIcon = leadingIcon?.let { { Sign(it, tint = s.onSecondaryContainer) } }, trailingIcon = trailingIcon)
        if (error != null) Text(error, Modifier.padding(start = 16.dp, top = 4.dp), color = s.error, style = Type.bodySmall)
    }
}

/** A single-input dialog. The caller keeps it composed while open (closing in `close`/`done` only from `onDismissFinished`), so the draft starts from `value` each time it opens. */
@Composable fun Ask(title: String, value: String, hint: String = "", number: Boolean = false, check: (String) -> String? = { null }, close: () -> Unit, done: (String) -> Unit) {
    var v by remember { mutableStateOf(value) }; var show by remember { mutableStateOf(true) }; var pending by remember { mutableStateOf<String?>(null) }; val wrong = check(v)
    val focus = remember { FocusRequester() }; val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(focus) { try { focus.requestFocus() } catch (_: Exception) { }; keyboard?.show() }
    val submit = { if (pending == null && wrong == null) { pending = v.trim(); show = false } }
    WindowDialog(show = show, title = title, onDismissRequest = { if (pending == null) show = false }, onDismissFinished = { pending?.let(done) ?: close() }) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Field(value = v, onChange = { v = it }, label = hint.ifEmpty { title }, error = wrong, singleLine = true, focus = focus, keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Number else KeyboardType.Text, imeAction = ImeAction.Done), onDone = { submit() })
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) { TextButton(text = t(R.string.cancel), onClick = { if (pending == null) show = false }, modifier = Modifier.weight(1f)); TextButton(text = "OK", onClick = submit, enabled = wrong == null && pending == null, colors = ButtonDefaults.textButtonColorsPrimary(), modifier = Modifier.weight(1f)) }
        }
    }
}
@Composable fun Sure(title: String, text: String, yes: String, danger: Boolean = false, close: () -> Unit, done: () -> Unit) {
    var show by remember { mutableStateOf(true) }; var go by remember { mutableStateOf(false) }
    WindowDialog(show = show, title = title, summary = text, onDismissRequest = { if (!go) show = false }, onDismissFinished = { if (go) { close(); done() } else close() }) {
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) { TextButton(text = t(R.string.cancel), onClick = { if (!go) show = false }, modifier = Modifier.weight(1f)); TextButton(text = yes, onClick = { if (!go) { go = true; show = false } }, colors = if (danger) ButtonDefaults.textButtonColors(color = MiuixTheme.colorScheme.error, textColor = MiuixTheme.colorScheme.onError) else ButtonDefaults.textButtonColorsPrimary(), modifier = Modifier.weight(1f)) }
    }
}

/** Something is not there, or not possible right now. */
@Composable fun Nothing(icon: Int, title: String, below: String, action: (@Composable () -> Unit)? = null) = Card(Modifier.fillMaxWidth(), cornerRadius = 16.dp, insideMargin = PaddingValues(24.dp)) { Column(verticalArrangement = Arrangement.spacedBy(20.dp)) { Head(title, below, { Art(icon, 64.dp) }); action?.invoke() } }
/** The page gives way a little while the back gesture is held. */
fun Modifier.graphicsLayerPulled(p: () -> Float) = graphicsLayer { val k = p(); val s = 1f - .08f * k; scaleX = s; scaleY = s; if (k > 0f) { shape = RoundedCornerShape((32 * k).dp); clip = true } }
/** The arrow of a list, turned to where the page comes from. */
@Composable fun Modifier.turned() = rotate(if (LocalLayoutDirection.current == LayoutDirection.Rtl) 90f else -90f)
/** A round button with its name below; without `tap` only its picture. */
@Composable fun Quick(icon: Int, name: String, on: Boolean = false, size: Dp = 56.dp, tap: (() -> Unit)? = null) = Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) { val s = MiuixTheme.colorScheme; val m = Modifier.size(size); val back = if (on) s.primary else s.secondaryContainer; val fore = if (on) s.onPrimary else s.onSurface; val face = @Composable { Box(contentAlignment = Alignment.Center) { Sign(icon, name, Modifier.size(size * .46f), fore) } }
    if (tap != null) Surface(tap, m, shape = CircleShape, color = back, contentColor = fore, content = face) else Surface(m, shape = CircleShape, color = back, contentColor = fore, content = face); Text(name, style = Type.labelMedium, maxLines = 1) }
