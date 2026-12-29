package moe.n4tsu.ash.ui

import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.*

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import moe.n4tsu.ash.*
import moe.n4tsu.ash.R
import moe.n4tsu.ash.Job
import droidmony.*
import droidmony.State
import kotlinx.coroutines.*

/** Starting, showing, stopping, with the question it takes when another one runs. */
class Power(private val l: Live, private val scope: CoroutineScope) { var ask by mutableStateOf<Pair<String, Boolean>?>(null)
    fun start(id: String, menu: Boolean = false) { if (l.other(id) != null) ask = id to menu else l.start(id, menu) }
    fun go() { val (id, m) = ask ?: return; ask = null; scope.launch { l.instead(id, m) } } }
@Composable fun rememberPower(): Power { val l = LocalLive.current; val s = rememberCoroutineScope(); val p = remember { Power(l, s) }
    p.ask?.let { (id, _) -> val o = l.other(id); Sure(t(R.string.switch_to, l.device(id)?.name), t(R.string.is_running_it_will_be, o?.name), t(R.string.switch_it), close = { p.ask = null }) { p.go() } }; return p }

/** The first tab: every container as a card, what is being made above them. */
@Composable fun ContainersPage(open: (String) -> Unit) {
    val l = LocalLive.current; val power = rememberPower(); val state = rememberLazyGridState(); val n = l.devices.count { l.on(it.id) }; val jobs = Installer.jobs.filter { !it.done }
    Page(t(R.string.containers), null, if (l.devices.isEmpty()) null else if (n > 0) t(R.string.of_running, n, l.devices.size) else LocalLive.current.say.count(R.plurals.containers_containers, l.devices.size), large = true,
        fab = { if (l.devices.isNotEmpty() || jobs.isNotEmpty()) FloatingActionButton({ open("new") }) { Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Add), contentDescription = t(R.string.create), tint = MiuixTheme.colorScheme.onPrimary) } }) { p ->
        LazyVerticalGrid(GridCells.Adaptive(340.dp), Modifier.fillMaxSize(), state, PaddingValues(16.dp, p.calculateTopPadding() + 8.dp, 16.dp, p.calculateBottomPadding() + 112.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(jobs, key = { "job${it.number}" }, span = { GridItemSpan(maxLineSpan) }, contentType = { "job" }) { j -> JobCard(j, Modifier.animateItem()) { open("job/${j.number}") } }
            if (l.known && l.devices.isEmpty() && jobs.isEmpty()) item(key = "empty", span = { GridItemSpan(maxLineSpan) }, contentType = "empty") { Nothing(R.drawable.ic_phone_android, t(R.string.no_container_yet), t(R.string.one_container_is_one_harmonyos)) { Button({ open("new") }, Modifier.padding(top = 12.dp).heightIn(min = H), colors = ButtonDefaults.buttonColorsPrimary()) { Sign(R.drawable.ic_add); Spacer(Modifier.width(8.dp)); Text(t(R.string.create_the_first_one)) } } }
            items(l.devices, key = { it.id }, contentType = { "device" }) { DeviceCard(it, power, Modifier.animateItem()) { open("device/${it.id}") } }
        }
    }
}

@Composable private fun DeviceCard(d: Device, power: Power, modifier: Modifier, open: () -> Unit) {
    val l = LocalLive.current; val c = LocalContext.current; val g = l.stage(d.id); val on = g != Stage.OFF; val m = l.states[d.id]?.meter; val version by produceState("", d.id, d.conf) { value = withContext(Dispatchers.IO) { Store.version(c, d) } }
    val back by animateColorAsState(if (on) MiuixTheme.colorScheme.primaryContainer else MiuixTheme.colorScheme.surfaceContainer, folmeSpring(damping = 1f, response = 0.5f), label = "card"); val fore = if (on) MiuixTheme.colorScheme.onPrimaryContainer else MiuixTheme.colorScheme.onSurface
    Card(onClick = open, modifier = modifier.fillMaxWidth(), cornerRadius = 16.dp, insideMargin = PaddingValues(24.dp), colors = CardDefaults.defaultColors(color = back, contentColor = fore)) { Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Head(d.name, listOf(if (g.busy) "${(part(g, l.states[d.id]) * 100).toInt()}% " + l.t(g.text) else l.t(g.text), version).filter { it.isNotEmpty() }.joinToString(" · "), { Shot(d, on) })
        AnimatedVisibility(g.busy || g == Stage.STOPPING) { StageBar(g, l.states[d.id]) }
        AnimatedVisibility(g == Stage.READY && m != null) { Row(Modifier.fillMaxWidth()) { Measure(t(R.string.frame_rate), "${m?.fps?.toInt() ?: 0} FPS"); Measure("CPU", "${m?.cpu?.toInt() ?: 0}%"); Measure(t(R.string.memory), Meter.size(m?.memory ?: 0)) } }
        PowerButtons(d, power)
    } }
}
@Composable private fun RowScope.Measure(name: String, value: String) = Column(Modifier.weight(1f)) { Text(ltr(value), style = MiuixTheme.textStyles.headline1); Text(name, style = MiuixTheme.textStyles.footnote1, color = LocalContentColor.current.copy(alpha = .8f)) }
/** 0 to 1; the page may already know that a container starts before it says so itself. */
fun part(g: Stage, s: State?) = if (s != null && s.stage == g) s.part else if (g == Stage.PREPARE) 0f else g.part
@Composable fun StageBar(g: Stage, s: State?) { val c = LocalContentColor.current; val colors = ProgressIndicatorDefaults.progressIndicatorColors(foregroundColor = c, backgroundColor = c.copy(alpha = .2f))
    if (g == Stage.STOPPING) LinearProgressIndicator(Modifier.fillMaxWidth(), null, colors) else { val p by androidx.compose.animation.core.animateFloatAsState(part(g, s), progressAnimation, label = "start"); LinearProgressIndicator({ p }, Modifier.fillMaxWidth(), colors) } }

@Composable fun PowerButtons(d: Device, power: Power, recovery: Boolean = false) {
    val l = LocalLive.current; val g = l.stage(d.id); val scope = rememberCoroutineScope(); var force by remember { mutableStateOf(false) }; val h = H
    if (force) Sure(t(R.string.force_it_to_stop), t(R.string.what_has_not_been_saved), t(R.string.force_stop), true, { force = false }) { scope.launch { l.force(d.id) } }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (g == Stage.OFF) { Button({ power.start(d.id) }, Modifier.weight(1f).heightIn(min = h), colors = ButtonDefaults.buttonColorsPrimary()) { Sign(R.drawable.ic_play_arrow, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text(t(R.string.start)) }
            if (recovery) Button({ power.start(d.id, true) }, Modifier.heightIn(min = h)) { Sign(R.drawable.ic_build, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text(t(R.string.recovery)) } }
        else { Button({ l.show(d.id) }, Modifier.weight(1f).heightIn(min = h), g != Stage.STOPPING, colors = ButtonDefaults.buttonColorsPrimary()) { Sign(R.drawable.ic_open_in_full, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text(t(R.string.show)) }
            Button({ if (g == Stage.STOPPING) force = true else l.stop(d.id) }, Modifier.heightIn(min = h)) { Sign(R.drawable.ic_power_settings_new, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text(if (g == Stage.STOPPING) t(R.string.force) else t(R.string.off)) } }
    }
}

@Composable fun jobLine(j: Job): String = if (j.error == "stopped") t(R.string.stopped) else j.error ?: if (j.done) t(R.string.done_containers) else j.steps.getOrElse(j.step) { "" }
@Composable fun JobCard(j: Job, modifier: Modifier = Modifier, open: (() -> Unit)? = null) { val s = MiuixTheme.colorScheme; val back = if (j.error != null) s.errorContainer else s.primaryContainer; val fore = if (j.error != null) s.onErrorContainer else s.onPrimaryContainer
    Card(onClick = open, modifier = modifier.fillMaxWidth(), cornerRadius = 16.dp, insideMargin = PaddingValues(24.dp), colors = CardDefaults.defaultColors(color = back, contentColor = fore)) { Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Head(j.title, listOfNotNull(if (j.running && j.waiting) t(R.string.waiting_for_the_network) else jobLine(j), jobLeft(j)).joinToString(" · "), { if (j.running) Ring(j.whole, 64.dp) else Sign(if (j.error != null) R.drawable.ic_error else R.drawable.ic_check_circle, modifier = Modifier.size(48.dp)) }) { if (!j.running) IconButton({ Installer.jobs.remove(j) }) { Sign(R.drawable.ic_close, t(R.string.close)) } }
    } } }
@Composable fun jobLeft(j: Job): String? = j.left?.takeIf { j.running && !j.waiting }?.let { if (it < 60) t(R.string.under_a_minute_left) else t(R.string.about_min_left, (it + 59) / 60) }
