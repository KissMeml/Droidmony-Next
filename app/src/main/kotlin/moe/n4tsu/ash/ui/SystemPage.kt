package moe.n4tsu.ash.ui

import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.preference.*
import top.yukonga.miuix.kmp.theme.*
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import top.yukonga.miuix.kmp.window.WindowDialog

import android.Manifest
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.unit.dp
import moe.n4tsu.ash.*
import moe.n4tsu.ash.R
import droidmony.*
import droidmony.State
import kotlinx.coroutines.*
import java.io.File

@Composable fun SystemPage(d: Device, back: () -> Unit, open: (String) -> Unit) { val l = LocalLive.current; val c = LocalContext.current; val home = androidx.activity.compose.LocalActivity.current as? Home; val power = rememberPower(); val base = remember(d.id) { Store.folder(c, d.id) }; val set = { k: String, v: String -> l.set(d.id, k, v) }; val s = d.conf; fun yes(k: String) = { v: Boolean -> set(k, if (v) "1" else "0") }
    val original = remember(d.id, s["device.model"]) { Store.firmware(base, s) }; val dev = File(base, "root/.fake/proc/dsmm/developer"); var developer by remember(d.id) { mutableStateOf("=true" in Store.read(dev)) }; var ask by remember { mutableStateOf<String?>(null) }; var zones by remember { mutableStateOf(false) }
    if (ask == "serial") Sure(t(R.string.new_serial_number), t(R.string.harmonyos_makes_its_device_number), t(R.string.make_a_new_one), true, { ask = null }) { set(Identity.SERIAL, Identity.serial()) }
    if (ask == "imei") Sure(t(R.string.new_imei), t(R.string.both_imei_are_replaced), t(R.string.make_a_new_one), true, { ask = null }) { set(Identity.IMEI, Identity.serial()) }
    Zones(zones, s[Settings.ZONE], { zones = false }) { zones = false; set(Settings.ZONE, it) }
    Page(t(R.string.system_device), back, d.name) { p -> Column(p) {
        if (l.on(d.id)) Surface(Modifier.fillMaxWidth(), shape = Shape.large, color = MiuixTheme.colorScheme.secondaryContainer, contentColor = MiuixTheme.colorScheme.onSurface) { Row(Modifier.padding(16.dp, 12.dp), Arrangement.spacedBy(12.dp)) { Sign(R.drawable.ic_info); Text(t(R.string.harmonyos_is_running_identity_display), style = Type.bodyMedium) } }
        Group(t(R.string.identity), t(R.string.empty_as_in_the_firmware)) {
            for (f in Identity.fields) if (f.key != Identity.SERIAL) edit(when (f.key) { "device.name" -> R.drawable.ic_sell; "device.model" -> R.drawable.ic_phone_android; "device.hardware" -> R.drawable.ic_memory; else -> R.drawable.ic_badge }, l.t(f.text), s[f.key], Identity.original(original, f.key), check = { if (Identity.wrong(f.key, it.trim())) l.t(R.string.not_possible_here) else null }) { set(f.key, it) }
            val f = Identity.field(Identity.SERIAL)!!; edit(R.drawable.ic_key, l.t(f.text), s[f.key], "", check = { if (it.isBlank() || Identity.wrong(f.key, it.trim())) l.t(R.string.n_6_to_32_capitals_and) else null }) { set(f.key, it) }
            tap(R.drawable.ic_refresh, t(R.string.make_a_new_serial_number)) { ask = "serial" }
            if (!d.pc) { line(R.drawable.ic_signal_cellular_alt, "IMEI", "${Identity.imei(s, 0)}\n${Identity.imei(s, 1)}"); tap(R.drawable.ic_refresh, t(R.string.make_new_imei)) { ask = "imei" } } }
        Group(t(R.string.display)) {
            if (d.pc) {
                val (shortPx, ppi) = remember {
                    val dm = c.resources.displayMetrics
                    val b = c.getSystemService(android.view.WindowManager::class.java).maximumWindowMetrics.bounds
                    minOf(b.width(), b.height()) to Panel.physicalPpi(dm.xdpi, dm.ydpi, dm.densityDpi)
                }
                val sizes = Panel.pcSizes(shortPx, ppi)
                choice(R.drawable.ic_laptop_mac, t(R.string.size_of_the_desktop), listOf(sizes[0] to l.t(R.string.large_text), sizes[1] to l.t(R.string.usual), sizes[2] to l.t(R.string.wide), sizes[3] to l.t(R.string.widest)), Panel.pcChoice(shortPx, ppi, s[Settings.SIZE])) { set(Settings.SIZE, it) }
                switch(R.drawable.ic_fullscreen, t(R.string.full_screen), t(R.string.also_beside_the_camera), s.on(Settings.FULL), set = yes(Settings.FULL)) }
            choice(R.drawable.ic_layers, t(R.string.glass), listOf("0" to l.t(R.string.full), "1" to l.t(R.string.less), "2" to l.t(R.string.least), "firmware" to l.t(R.string.as_the_model)), s[Settings.GLASS]) { set(Settings.GLASS, it) }
            if (android.os.Build.VERSION.SDK_INT >= 34) switch(R.drawable.ic_contrast, "HDR", t(R.string.bright_parts_of_photos_and), s.on(Settings.HDR), set = yes(Settings.HDR))
            switch(R.drawable.ic_visibility, t(R.string.keep_the_screen_on), null, s.on(Settings.AWAKE), set = yes(Settings.AWAKE)) }
        Group(t(R.string.devices)) {
            switch(R.drawable.ic_camera, t(R.string.camera), null, s.on(Settings.CAMERA)) { set(Settings.CAMERA, if (it) "1" else "0"); if (it) home?.ask(Manifest.permission.CAMERA) }
            if (s.on(Settings.CAMERA)) { choice(R.drawable.ic_palette, t(R.string.colours), Look.all.map { it.id to l.t(it.text) }, s[Settings.LOOK]) { set(Settings.LOOK, it) }
                row { var v by remember { mutableFloatStateOf(s.number(Settings.STRENGTH, 100).toFloat()) }; BasicComponent(title = t(R.string.strength), startAction = { Sign(R.drawable.ic_contrast, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary) }, endActions = { Text("${v.toInt()}%", style = Type.bodyMedium, color = MiuixTheme.colorScheme.onSurfaceVariantSummary) }, bottomAction = { Slider(v, { v = it }, onValueChangeFinished = { set(Settings.STRENGTH, "${v.toInt()}") }, valueRange = 0f..100f) }) } }
            switch(R.drawable.ic_mic, t(R.string.microphone), null, s.on(Settings.MIC)) { set(Settings.MIC, if (it) "1" else "0"); if (it) home?.ask(Manifest.permission.RECORD_AUDIO) }
            switch(R.drawable.ic_volume_up, t(R.string.volume_keys_for_harmonyos), t(R.string.its_volume_is_its_own), s.on(Settings.VOLUME), set = yes(Settings.VOLUME)) }
        Group(t(R.string.time_system)) { tap(R.drawable.ic_schedule, t(R.string.time_zone), s[Settings.ZONE].ifEmpty { t(R.string.as_androids_system, java.util.TimeZone.getDefault().id) }) { zones = true } }
        Group(t(R.string.deeper)) {
            tap(R.drawable.ic_tune, t(R.string.parameters), "const.*, persist.* …") { open("para") }
            tap(R.drawable.ic_folder, t(R.string.system_files), t(R.string.the_original_of_a_changed)) { open("files") }
            switch(R.drawable.ic_bug_report, t(R.string.developer_mode), t(R.string.from_the_next_start), developer, enabled = !l.on(d.id)) { on -> dev.parentFile?.mkdirs(); Store.write(dev, "const.security.developermode.state=$on\n"); developer = on } }
        Group(t(R.string.recovery), t(R.string.huaweis_own_recovery_restart_factory)) { tap(R.drawable.ic_build, t(R.string.start_into_recovery), enabled = !l.on(d.id)) { power.start(d.id, true) } }
    } } }

@Composable private fun Zones(show: Boolean, now: String, close: () -> Unit, set: (String) -> Unit) { val l = LocalLive.current; var find by remember { mutableStateOf("") }; val ids = remember { java.util.TimeZone.getAvailableIDs().filter { '/' in it && !it.startsWith("Etc/") && !it.startsWith("SystemV/") }.sorted() }; val s = ids.filter { it.replace('_', ' ').contains(find.trim(), true) }
    WindowBottomSheet(show = show, title = t(R.string.time_zone), onDismissRequest = close) { Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), Arrangement.spacedBy(12.dp)) {
        Field(value = find, onChange = { find = it }, modifier = Modifier.fillMaxWidth(), label = t(R.string.search), leadingIcon = R.drawable.ic_search)
        androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxWidth().heightIn(max = 520.dp)) { item { RadioButtonPreference(title = l.t(R.string.as_androids), selected = now.isEmpty(), onClick = { set("") }, radioButtonLocation = RadioButtonLocation.End) }; items(s.size, { s[it] }) { i -> RadioButtonPreference(title = s[i], selected = s[i] == now, onClick = { set(s[i]) }, radioButtonLocation = RadioButtonLocation.End) } } } } }

@Composable fun ParametersPage(d: Device, back: () -> Unit) { val l = LocalLive.current; val c = LocalContext.current; val scope = rememberCoroutineScope(); val up = l.answers(d.id); val file = Store.parameters(c, d.id); var mine by remember { mutableStateOf(Params.parse(Store.read(file))) }; var all by remember { mutableStateOf<List<Pair<String, String>>?>(null) }; var find by remember { mutableStateOf("") }; var edit by remember { mutableStateOf<Pair<String, String>?>(null) }; val bar = remember { SnackbarHostState() }
    LaunchedEffect(up, mine) { all = if (up) withContext(Dispatchers.IO) { Params.parse(Store.shell(c, d.id, "param get", 20).text) } else null }
    fun put(k: String, v: String?) { mine = mine.filter { it.first != k } + if (v == null) emptyList() else listOf(k to v); Store.write(file, mine.joinToString("") { "${it.first}=${it.second}\n" }); if (v != null && up) scope.launch { val r = withContext(Dispatchers.IO) { Store.shell(c, d.id, "param set ${Store.quote(k)} ${Store.quote(v)}", 8).text }; bar.showSnackbar(if ("success" in r) l.t(R.string.set_now_and_at_each) else l.t(R.string.counts_from_the_next_start)) } }
    edit?.let { (k0, v0) -> var k by remember { mutableStateOf(k0) }; var v by remember { mutableStateOf(v0) }; val ok = Params.valid(k.trim(), v)
        WindowDialog(show = true, title = t(R.string.parameter), onDismissRequest = { edit = null }) { Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Field(value = k, onChange = { k = it }, modifier = Modifier.fillMaxWidth(), label = t(R.string.name), singleLine = true, readOnly = k0.isNotEmpty())
            Field(value = v, onChange = { v = it }, modifier = Modifier.fillMaxWidth(), label = t(R.string.value), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) { TextButton(text = t(R.string.cancel), onClick = { edit = null }, modifier = Modifier.weight(1f)); TextButton(text = "OK", onClick = { put(k.trim(), v.trim()); edit = null }, enabled = ok, colors = ButtonDefaults.textButtonColorsPrimary(), modifier = Modifier.weight(1f)) } } } }
    Page(t(R.string.parameters), back, d.name, snackbar = { SnackbarHost(bar) }, fab = { BigFab(t(R.string.add), R.drawable.ic_add) { edit = "" to "" } }) { p ->
        val a = all?.filter { (k, v) -> find.isBlank() || k.contains(find.trim(), true) || v.contains(find.trim(), true) } ?: emptyList()
        androidx.compose.foundation.lazy.LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = p.calculateTopPadding() + 8.dp, bottom = p.calculateBottomPadding() + 96.dp)) {
            item { SmallTitle(t(R.string.changed_by_you), insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) }
            if (mine.isEmpty()) item { Text(t(R.string.none), Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = MiuixTheme.colorScheme.onSurfaceVariantSummary) }
            items(mine.size, { "m" + mine[it].first }) { i -> val (k, v) = mine[i]; Segment(first = i == 0, last = i == mine.size - 1) { BasicComponent(title = k, summary = v, endActions = { IconButton({ put(k, null) }) { Sign(R.drawable.ic_restart_alt, t(R.string.back_to_the_original)) } }, onClick = { edit = k to v }) } }
            item { Column(Modifier.padding(top = 12.dp, bottom = 8.dp), Arrangement.spacedBy(8.dp)) { SmallTitle(t(R.string.all), insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)); if (up) Field(value = find, onChange = { find = it }, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), label = t(R.string.search), leadingIcon = R.drawable.ic_search) else Text(t(R.string.listed_while_harmonyos_runs), Modifier.padding(horizontal = 16.dp), color = MiuixTheme.colorScheme.onSurfaceVariantSummary) } }
            if (up && all == null) item { Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) { Busy(36.dp) } }
            items(a.size, { "a$it" + a[it].first }) { i -> val (k, v) = a[i]; Segment(first = i == 0, last = i == a.size - 1) { BasicComponent(title = k, summary = v.ifEmpty { "—" }, onClick = { edit = k to v }) } } } } }
