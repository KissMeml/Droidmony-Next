package moe.n4tsu.ash.ui

import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.menu.OverlayIconDropdownMenu
import top.yukonga.miuix.kmp.theme.*

import androidx.activity.compose.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.*
import moe.n4tsu.ash.*
import moe.n4tsu.ash.R
import droidmony.*
import droidmony.State
import kotlinx.coroutines.*
import java.io.IOException

@Composable fun FilesPage(d: Device, back: () -> Unit) { val l = LocalLive.current; val c = LocalContext.current; val scope = rememberCoroutineScope(); val tree = remember(d.id) { Tree(c, d.id) }; var path by rememberSaveable { mutableStateOf("") }; var file by rememberSaveable { mutableStateOf<String?>(null) }; var round by remember { mutableIntStateOf(0) }; val bar = remember { SnackbarHostState() }
    val files by produceState<Result<List<Tree.Entry>>?>(null, path, round) { value = withContext(Dispatchers.IO) { runCatching { tree.list(path) } } }
    val up = { path = path.substringBeforeLast('/', "") }; BackHandler(path.isNotEmpty() && file == null) { up() }
    val put = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u -> if (u != null) scope.launch { val n = c.contentResolver.query(u, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null }?.substringAfterLast('/') ?: "file"
        val r = withContext(Dispatchers.IO) { runCatching { tree.write(if (path.isEmpty()) n else "$path/$n") { o -> (c.contentResolver.openInputStream(u) ?: throw IOException(n)).use { it.copyTo(o) } } } }; round++; bar.showSnackbar(r.exceptionOrNull()?.message ?: l.t(R.string.added_files, n)) } }
    file?.let { f -> Editor(d, tree, f, { file = null; round++ }); return }
    Page(t(R.string.files), back, "/$path", actions = { IconButton({ put.launch(arrayOf("*/*")) }) { Sign(R.drawable.ic_upload_file, t(R.string.add_a_file_to_this)) } }, snackbar = { SnackbarHost(bar) }) { p ->
        val r = files; LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = p.calculateTopPadding() + 8.dp, bottom = p.calculateBottomPadding() + 16.dp)) {
            val e = r?.getOrNull() ?: emptyList(); val hasUp = path.isNotEmpty(); val total = e.size + (if (hasUp) 1 else 0)
            if (hasUp) item("..") { Entry("..", R.drawable.ic_arrow_upward, "/" + path.substringBeforeLast('/', ""), true, total == 1) { up() } }
            if (r == null) item { Box(Modifier.fillMaxWidth().padding(48.dp), Alignment.Center) { Busy(36.dp) } } else r.exceptionOrNull()?.let { x -> item { Nothing(R.drawable.ic_lock, t(R.string.not_readable), x.message ?: "") } }
            items(count = e.size, key = { e[it].name }, contentType = { "entry" }) { i -> val f = e[i]; val idx = i + (if (hasUp) 1 else 0); Entry(f.name, if (f.folder) R.drawable.ic_folder else R.drawable.ic_draft, (if (f.folder) "" else Meter.size(f.size) + " · ") + (f.link?.let { "→ $it" } ?: java.text.DateFormat.getDateInstance().format(f.time)), idx == 0, idx == total - 1) { if (f.folder) path = f.path else file = f.path } } } } }
@Composable private fun Entry(name: String, icon: Int, below: String, first: Boolean, last: Boolean, open: () -> Unit) = Segment(first, last) { BasicComponent(title = name, summary = below.ifEmpty { null }, startAction = { Sign(icon, tint = MiuixTheme.colorScheme.primary) }, onClick = open) }

@Composable private fun Editor(d: Device, tree: Tree, path: String, close: () -> Unit) { val l = LocalLive.current; val c = LocalContext.current; val scope = rememberCoroutineScope(); val most = 400000; val bar = remember { SnackbarHostState() }; var again by remember { mutableIntStateOf(0) }; var gone by remember { mutableStateOf(false) }; var leave by remember { mutableStateOf(false) }
    val was by produceState<Result<String?>?>(null, path, again) { value = withContext(Dispatchers.IO) { runCatching { val f = tree.real(path); if (f.length() > most) null else { val b = f.readBytes(); if (b.any { it == 0.toByte() }) null else { val s = String(b); if (s.toByteArray().contentEquals(b)) s else null } } } } }
    // the draft lives in the field; loading and restoring reset it, and the save button compares it with what was read
    val field = rememberTextFieldState(); var base by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(was) { val v = was?.getOrNull(); base = v; if (v != null) field.setTextAndPlaceCursorAtEnd(v) }
    val loaded = was?.getOrNull(); val changed = loaded != null && base == loaded && field.text.toString() != loaded
    val kept = remember(again) { runCatching { tree.backup(path) != null }.getOrDefault(false) }; val shared = remember(again) { runCatching { tree.shared(path) }.getOrDefault(false) }; val users = Fleet.users(d.id, l.devices).size
    val out = { if (changed) leave = true else close() }; BackHandler { out() }
    if (leave) Sure(t(R.string.discard_the_changes), "/$path", t(R.string.discard), true, { leave = false }) { close() }
    if (gone) Sure(t(R.string.delete_files, path.substringAfterLast('/')), "/$path", t(R.string.delete_device), true, { gone = false }) { scope.launch { val r = withContext(Dispatchers.IO) { runCatching { tree.delete(path) } }; r.exceptionOrNull()?.let { bar.showSnackbar(it.message ?: "$it") } ?: close() } }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { u -> if (u != null) scope.launch { val r = withContext(Dispatchers.IO) { runCatching { c.contentResolver.openOutputStream(u, "wt")!!.use { o -> tree.real(path).inputStream().use { it.copyTo(o) } } } }; bar.showSnackbar(r.exceptionOrNull()?.message ?: l.t(R.string.saved)) } }
    Page(path.substringAfterLast('/'), out, "/$path", actions = { if (changed) IconButton({ scope.launch { val t = field.text.toString(); val r = withContext(Dispatchers.IO) { runCatching { tree.write(path) { it.write(t.toByteArray()) } } }; if (r.isSuccess) again++; bar.showSnackbar(r.exceptionOrNull()?.message ?: l.t(R.string.saved_most_files_are_read)) } }, backgroundColor = MiuixTheme.colorScheme.primary) { Sign(R.drawable.ic_save, t(R.string.save), tint = MiuixTheme.colorScheme.onPrimary) }
        val items = listOf(
            DropdownItem(text = t(R.string.save_to_android), icon = { m -> Sign(R.drawable.ic_download, modifier = m) }, onClick = { save.launch(path.substringAfterLast('/')) }),
            DropdownItem(text = t(R.string.back_to_the_original), enabled = kept, icon = { m -> Sign(R.drawable.ic_restart_alt, modifier = m) }, onClick = { scope.launch { val r = withContext(Dispatchers.IO) { runCatching { tree.restore(path) } }; again++; bar.showSnackbar(r.exceptionOrNull()?.message ?: l.t(R.string.restored)) } }),
            DropdownItem(text = t(R.string.delete_device), enabled = !shared, icon = { m -> Sign(R.drawable.ic_delete, modifier = m) }, onClick = { gone = true }))
        OverlayIconDropdownMenu(entry = DropdownEntry(items), content = { Sign(R.drawable.ic_more_vert, t(R.string.more)) }) }, snackbar = { SnackbarHost(bar) }) { p ->
        Column(Modifier.fillMaxSize().padding(top = p.calculateTopPadding()).imePadding().padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
            val note = if (shared) t(R.string.shared_with_another_container_saving, d.name) else if (users > 0 && !path.startsWith("data/")) LocalLive.current.say.count(R.plurals.other_containers_use_the_system, users, d.name) else null
            if (note != null) Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MiuixTheme.colorScheme.secondaryContainer, contentColor = MiuixTheme.colorScheme.onSecondaryContainer) { Row(Modifier.padding(16.dp, 12.dp), Arrangement.spacedBy(12.dp)) { Sign(R.drawable.ic_info); Text(note, style = MiuixTheme.textStyles.body2) } }
            if (was == null) Busy(36.dp) else if (loaded == null) Nothing(R.drawable.ic_draft, t(R.string.not_a_text_to_edit), was?.exceptionOrNull()?.message ?: t(R.string.it_can_be_taken_out))
            else { val s = MiuixTheme.colorScheme; val mono = MiuixTheme.textStyles.body2.copy(fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 17.sp, color = s.onSurfaceContainer)
                TextField(state = field, modifier = Modifier.weight(1f).fillMaxWidth(), colors = TextFieldDefaults.textFieldColors(backgroundColor = s.surfaceContainer, labelColor = s.onSurfaceContainer, borderColor = s.primary), cornerRadius = 28.dp, textStyle = mono) }
            Spacer(Modifier.height(p.calculateBottomPadding())) } } }
