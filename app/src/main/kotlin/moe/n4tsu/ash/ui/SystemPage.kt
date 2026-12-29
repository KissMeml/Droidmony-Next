package moe.n4tsu.ash.ui

import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.*

import android.Manifest
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.*
import androidx.compose.ui.unit.*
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
    Page(t(R.string.system_device), back, d.name) { p -> Zones(zones, s[Settings.ZONE], { zones = false }) { zones = false; set(Settings.ZONE, it) }; Column(p) {
        if (l.on(d.id)) Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MiuixTheme.colorScheme.secondaryContainer, contentColor = MiuixTheme.colorScheme.onSecondaryContainer) { Row(Modifier.padding(16.dp, 12.dp), Arrangement.spacedBy(12.dp)) { Sign(R.drawable.ic_info); Text(t(R.string.harmonyos_is_running_identity_display), style = MiuixTheme.textStyles.body2) } }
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
                row { var v by remember { mutableFloatStateOf(s.number(Settings.STRENGTH, 100).toFloat()) }; BasicComponent(title = t(R.string.strength), startAction = { Sign(R.drawable.ic_contrast, tint = MiuixTheme.colorScheme.onSurfaceVariantSummary) }, endActions = { Text("${v.toInt()}%", style = MiuixTheme.textStyles.body2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary) }, bottomAction = { Slider(v, { v = it }, onValueChangeFinished = { set(Settings.STRENGTH, "${v.toInt()}") }, valueRange = 0f..100f) }) } }
            switch(R.drawable.ic_mic, t(R.string.microphone), null, s.on(Settings.MIC)) { set(Settings.MIC, if (it) "1" else "0"); if (it) home?.ask(Manifest.permission.RECORD_AUDIO) }
            switch(R.drawable.ic_volume_up, t(R.string.volume_keys_for_harmonyos), t(R.string.its_volume_is_its_own), s.on(Settings.VOLUME), set = yes(Settings.VOLUME)) }
        Group(t(R.string.time_system)) { tap(R.drawable.ic_schedule, t(R.string.time_zone), s[Settings.ZONE].ifEmpty { t(R.string.as_androids_system, java.util.TimeZone.getDefault().id) }) { zones = true } }
        Group(t(R.string.deeper)) {
            tap(R.drawable.ic_tune, t(R.string.parameters), "const.*, persist.* …") { open("para") }
            tap(R.drawable.ic_folder, t(R.string.system_files), t(R.string.the_original_of_a_changed)) { open("files") }
            switch(R.drawable.ic_bug_report, t(R.string.developer_mode), t(R.string.from_the_next_start), developer, enabled = !l.on(d.id)) { on -> dev.parentFile?.mkdirs(); Store.write(dev, "const.security.developermode.state=$on\n"); developer = on } }
        Group(t(R.string.recovery), t(R.string.huaweis_own_recovery_restart_factory)) { tap(R.drawable.ic_build, t(R.string.start_into_recovery), enabled = !l.on(d.id)) { power.start(d.id, true) } }
    } } }

@Composable private fun Zones(show: Boolean, now: String, close: () -> Unit, set: (String) -> Unit) { val l = LocalLive.current; var find by remember { mutableStateOf("") }; var expanded by remember { mutableStateOf(false) }; var session by remember { mutableIntStateOf(0) }; var closing by remember { mutableIntStateOf(-1) }
    LaunchedEffect(show) { if (show) session += 1 }
    val pick = { id: String -> closing = session; set(id) }
    val ids = remember { java.util.TimeZone.getAvailableIDs().filter { '/' in it && !it.startsWith("Etc/") && !it.startsWith("SystemV/") }.sorted() }; val s = ids.filter { it.replace('_', ' ').contains(find.trim(), true) }
    OverlayBottomSheet(show = show, title = t(R.string.time_zone), onDismissRequest = { closing = session; close() }, onDismissFinished = { if (!show && closing == session) { find = ""; expanded = false; closing = -1 } }) { Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), Arrangement.spacedBy(12.dp)) {
        SearchBar(
            modifier = Modifier.fillMaxWidth(),
            insideMargin = DpSize(0.dp, 0.dp),
            inputField = { InputField(query = find, onQueryChange = { find = it }, onSearch = { expanded = false }, expanded = expanded, onExpandedChange = { expanded = it }, label = t(R.string.search)) },
            expanded = expanded,
            onExpandedChange = { expanded = it },
        ) {}
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
            item(key = "system", contentType = "zone") { RadioButtonPreference(title = l.t(R.string.as_androids), selected = now.isEmpty(), onClick = { pick("") }, radioButtonLocation = RadioButtonLocation.End) }
            items(count = s.size, key = { s[it] }, contentType = { "zone" }) { i -> RadioButtonPreference(title = s[i], selected = s[i] == now, onClick = { pick(s[i]) }, radioButtonLocation = RadioButtonLocation.End) }
        }
    } } }

/** A single-line parameter field kept in step with a String draft; `error` is shown under it. */
@Composable private fun ParamField(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, label: String, readOnly: Boolean = false, error: String? = null, focus: FocusRequester? = null) {
    val state = rememberTextFieldState(value); val cur = rememberUpdatedState(onChange); val curValue = rememberUpdatedState(value)
    LaunchedEffect(state) { snapshotFlow { state.text.toString() }.collect { if (it != curValue.value) cur.value(it) } }
    LaunchedEffect(value) { if (value != state.text.toString()) state.setTextAndPlaceCursorAtEnd(value) }
    val s = MiuixTheme.colorScheme
    Column(modifier) {
        TextField(
            state = state,
            modifier = Modifier.fillMaxWidth().let { m -> if (focus != null) m.focusRequester(focus) else m },
            colors = TextFieldDefaults.textFieldColors(backgroundColor = s.secondaryContainer, labelColor = if (error != null) s.error else s.onSecondaryContainer, borderColor = if (error != null) s.error else s.primary),
            label = label,
            useLabelAsPlaceholder = label.isNotEmpty(),
            readOnly = readOnly,
            textStyle = MiuixTheme.textStyles.main,
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        if (error != null) Text(error, Modifier.padding(start = 16.dp, top = 4.dp), color = s.error, style = MiuixTheme.textStyles.footnote1)
    }
}

@Composable fun ParametersPage(d: Device, back: () -> Unit) { val l = LocalLive.current; val c = LocalContext.current; val scope = rememberCoroutineScope(); val up = l.answers(d.id); val file = Store.parameters(c, d.id); var mine by remember { mutableStateOf(Params.parse(Store.read(file))) }; var all by remember { mutableStateOf<List<Pair<String, String>>?>(null) }; var find by remember { mutableStateOf("") }; var findOpen by remember { mutableStateOf(false) }; val bar = remember { SnackbarHostState() }
    // one session per opening of the editor; the draft stays in place through the closing animation and is set anew next time
    var editing by remember { mutableStateOf<Pair<String, String>?>(null) }; var editShow by remember { mutableStateOf(false) }; var editSession by remember { mutableIntStateOf(0) }; var editClosing by remember { mutableIntStateOf(-1) }; var pending by remember { mutableStateOf(false) }
    var keyDraft by remember { mutableStateOf("") }; var valueDraft by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }; val keyboard = LocalSoftwareKeyboardController.current
    val editKeyLocked = editing?.first?.isNotEmpty() == true; val keyWrong = keyDraft.isNotEmpty() && !Params.valid(keyDraft.trim(), ""); val valueWrong = valueDraft.isNotEmpty() && !Params.valid("a.b", valueDraft); val ok = Params.valid(keyDraft.trim(), valueDraft)
    val openEdit = { target: Pair<String, String> -> editSession += 1; editing = target; keyDraft = target.first; valueDraft = target.second; pending = false; editClosing = -1; editShow = true }
    LaunchedEffect(editShow, editSession) { if (!editShow) return@LaunchedEffect; var attached = false; for (i in 0 until 10) { try { focus.requestFocus(); attached = true; break } catch (_: Exception) { delay(50) } }; if (attached) { delay(60); keyboard?.show() } }
    LaunchedEffect(up, mine) { all = if (up) withContext(Dispatchers.IO) { Params.parse(Store.shell(c, d.id, "param get", 20).text) } else null }
    fun put(k: String, v: String?) { mine = mine.filter { it.first != k } + if (v == null) emptyList() else listOf(k to v); Store.write(file, mine.joinToString("") { "${it.first}=${it.second}\n" }); if (v != null && up) scope.launch { val r = withContext(Dispatchers.IO) { Store.shell(c, d.id, "param set ${Store.quote(k)} ${Store.quote(v)}", 8).text }; bar.showSnackbar(if ("success" in r) l.t(R.string.set_now_and_at_each) else l.t(R.string.counts_from_the_next_start)) } }
    Page(t(R.string.parameters), back, d.name, snackbar = { SnackbarHost(bar) }, fab = { FloatingActionButton({ openEdit("" to "") }) { Icon(painter = rememberSymbolPainter(MiuixIcons.Symbol.Add), contentDescription = t(R.string.add), tint = MiuixTheme.colorScheme.onPrimary) } }) { p ->
        OverlayDialog(
            show = editShow,
            title = t(R.string.parameter),
            onDismissRequest = { if (editShow) { editShow = false; editClosing = editSession } },
            onDismissFinished = { if (!editShow && editClosing == editSession) { editing = null; pending = false; editClosing = -1 } },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ParamField(value = keyDraft, onChange = { keyDraft = it }, modifier = Modifier.fillMaxWidth(), label = t(R.string.name), readOnly = editKeyLocked, error = if (keyWrong) t(R.string.not_possible_here) else null, focus = if (editKeyLocked) null else focus)
                ParamField(value = valueDraft, onChange = { valueDraft = it }, modifier = Modifier.fillMaxWidth(), label = t(R.string.value), error = if (valueWrong) t(R.string.not_possible_here) else null, focus = if (editKeyLocked) focus else null)
                Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    TextButton(text = t(R.string.cancel), onClick = { if (editShow) { editShow = false; editClosing = editSession } }, modifier = Modifier.weight(1f))
                    TextButton(text = "OK", onClick = { if (editShow && !pending && ok) { pending = true; put(keyDraft.trim(), valueDraft.trim()); editShow = false; editClosing = editSession } }, enabled = ok && !pending, colors = ButtonDefaults.textButtonColorsPrimary(), modifier = Modifier.weight(1f))
                }
            }
        }
        val a = all?.filter { (k, v) -> find.isBlank() || k.contains(find.trim(), true) || v.contains(find.trim(), true) } ?: emptyList()
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = p.calculateTopPadding() + 8.dp, bottom = p.calculateBottomPadding() + 96.dp)) {
            item(key = "mine-title", contentType = "header") { SmallTitle(t(R.string.changed_by_you), insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) }
            if (mine.isEmpty()) item(key = "mine-empty", contentType = "empty") { Text(t(R.string.none), Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = MiuixTheme.colorScheme.onSurfaceVariantSummary) }
            items(count = mine.size, key = { "mine:" + mine[it].first }, contentType = { "mine" }) { i -> val (k, v) = mine[i]; Segment(first = i == 0, last = i == mine.size - 1) { BasicComponent(title = k, summary = v, endActions = { IconButton({ put(k, null) }) { Sign(R.drawable.ic_restart_alt, t(R.string.back_to_the_original)) } }, onClick = { openEdit(k to v) }) } }
            item(key = "all-header", contentType = "header") { Column(Modifier.padding(top = 12.dp, bottom = 8.dp), Arrangement.spacedBy(8.dp)) { SmallTitle(t(R.string.all), insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)); if (up) SearchBar(
                modifier = Modifier.fillMaxWidth(),
                inputField = { InputField(query = find, onQueryChange = { find = it }, onSearch = { findOpen = false }, expanded = findOpen, onExpandedChange = { findOpen = it }, label = t(R.string.search)) },
                expanded = findOpen,
                onExpandedChange = { findOpen = it },
            ) {} else Text(t(R.string.listed_while_harmonyos_runs), Modifier.padding(horizontal = 16.dp), color = MiuixTheme.colorScheme.onSurfaceVariantSummary) } }
            if (up && all == null) item(key = "all-loading", contentType = "loading") { Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) { Busy(36.dp) } }
            items(count = a.size, key = { "all:" + a[it].first }, contentType = { "all" }) { i -> val (k, v) = a[i]; Segment(first = i == 0, last = i == a.size - 1) { BasicComponent(title = k, summary = v.ifEmpty { "—" }, onClick = { openEdit(k to v) }) } } } } }
