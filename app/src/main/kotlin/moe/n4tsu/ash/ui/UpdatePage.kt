package moe.n4tsu.ash.ui

import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.*

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import moe.n4tsu.ash.*
import moe.n4tsu.ash.R
import droidmony.*
import droidmony.Settings
import kotlinx.coroutines.*
import java.text.DateFormat
import java.util.Date

@Composable private fun Notes.Kind.text() = t(when (this) { Notes.Kind.BEFORE -> R.string.before_updating; Notes.Kind.NEW -> R.string.new_in_it; Notes.Kind.FIXED -> R.string.fixed_in_it; Notes.Kind.SYSTEM -> R.string.container_system; Notes.Kind.KNOWN -> R.string.known_issues })
/** A release's text as it is meant: the line that sums it up, then its parts as lists. */
@Composable private fun NotesText(n: Notes) = Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { val s = MiuixTheme.colorScheme
    if (n.intro.isNotEmpty()) Text(n.intro, style = MiuixTheme.textStyles.body1, color = s.onSurface)
    for ((k, l) in n.parts) Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { Text(k.text(), Modifier.semantics { heading() }, if (k == Notes.Kind.BEFORE) s.error else s.primary, style = MiuixTheme.textStyles.subtitle); for (x in l) Row { Text("•", Modifier.width(16.dp), s.onSurfaceVariantSummary); Text(x, style = MiuixTheme.textStyles.body2, color = s.onSurface) } } }

/** What the newer versions bring, and the way to them. */
@Composable fun UpdateDialog(all: List<Release>, close: () -> Unit) { val c = LocalContext.current; val r = all.firstOrNull() ?: return; val lang = Updates.language(c)
    var show by remember { mutableStateOf(true) }; var action by remember { mutableStateOf<(() -> Unit)?>(null) }
    OverlayDialog(show = show, title = t(R.string.droidmony_is_available, r.version), onDismissRequest = { show = false }, onDismissFinished = { action?.invoke() ?: close() }) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()), Arrangement.spacedBy(20.dp)) {
                for (x in all) { val n = remember(x, lang) { Notes.read(x.text, lang) }; if (all.size > 1) Text(t(R.string.version_settings, x.version), Modifier.semantics { heading() }, MiuixTheme.colorScheme.onSurface, style = MiuixTheme.textStyles.headline1.copy(fontWeight = FontWeight.Medium)); NotesText(n) } }
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                TextButton(text = t(R.string.later), onClick = { if (show) { action = { Store.app(c, Settings.LATER, "${r.version}"); close() }; show = false } }, modifier = Modifier.weight(1f))
                TextButton(text = t(R.string.download), onClick = { if (show) { web(c, r.apk.ifEmpty { r.page }); action = { close() }; show = false } }, colors = ButtonDefaults.textButtonColorsPrimary(), modifier = Modifier.weight(1f)) } }
    } }

private val Changed.Area.sign get() = when (this) { Changed.Area.RECOVERY -> R.drawable.ic_build; Changed.Area.GPU -> R.drawable.ic_memory; Changed.Area.SCREEN -> R.drawable.ic_fullscreen; Changed.Area.SOUND -> R.drawable.ic_volume_up; Changed.Area.VIDEO -> R.drawable.ic_play_arrow; Changed.Area.CAMERA -> R.drawable.ic_camera; Changed.Area.WIFI -> R.drawable.ic_wifi; Changed.Area.SIM -> R.drawable.ic_signal_cellular_alt; Changed.Area.SECURITY -> R.drawable.ic_lock; Changed.Area.MOUSE -> R.drawable.ic_tune; Changed.Area.LIBRARY -> R.drawable.ic_layers; Changed.Area.START -> R.drawable.ic_settings }
private val Changed.Area.text get() = when (this) { Changed.Area.RECOVERY -> R.string.area_recovery; Changed.Area.GPU -> R.string.area_gpu; Changed.Area.SCREEN -> R.string.area_screen; Changed.Area.SOUND -> R.string.area_sound; Changed.Area.VIDEO -> R.string.area_video; Changed.Area.CAMERA -> R.string.area_camera; Changed.Area.WIFI -> R.string.area_wifi; Changed.Area.SIM -> R.string.area_sim; Changed.Area.SECURITY -> R.string.area_security; Changed.Area.MOUSE -> R.string.area_mouse; Changed.Area.LIBRARY -> R.string.area_library; Changed.Area.START -> R.string.area_start }

/** What one upgrade of a container has changed in its system: in words, if the release said it, and by the files. */
@Composable fun UpgradePage(d: Device, number: Int, back: () -> Unit) { val c = LocalContext.current; val l = LocalLive.current
    class Seen(val e: Record.Event, val files: List<Changed>?, val words: List<Pair<Version, List<String>>>)
    val x by produceState<Seen?>(null, d.id, number) { value = withContext(Dispatchers.IO) { val f = Store.folder(c, d.id); Record.events(Record.read(f)).getOrNull(number - 1)?.let { e -> val a = Version.of(e.from); val b = Version.of(e.to)
        Seen(e, Record.changes(f, number), if (a == null || b == null) emptyList() else Updates.known(c).filter { it.version > a && it.version <= b }.map { it.version to Notes.read(it.text, Updates.language(c))[Notes.Kind.SYSTEM] }.filter { it.second.isNotEmpty() }) } } }
    Page(t(R.string.upgrade_details), back, d.name) { p -> Column(p) { val s = x ?: return@Column; val e = s.e
        Group { info(R.drawable.ic_info, "Droidmony", (if (e.from.isEmpty() || e.from == e.to) "" else e.from + " → ") + e.to); info(R.drawable.ic_schedule, t(R.string.time), DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(e.at))); if (e.old != e.new) info(R.drawable.ic_account_tree, t(R.string.format_of_the_container), "${e.old} → ${e.new}") }
        if (s.words.isNotEmpty()) Group(t(R.string.what_has_changed)) { for ((v, w) in s.words) for (i in w) line(R.drawable.ic_check_circle, i, if (s.words.size > 1) "$v" else null) }
        val f = s.files; if (f == null) Nothing(R.drawable.ic_description, t(R.string.no_list_of_files), t(R.string.which_files_an_upgrade_changes)) else if (f.isEmpty()) Nothing(R.drawable.ic_check_circle, t(R.string.no_file_has_changed), "")
        else Group(t(R.string.changed_system_files), t(R.string.apps_data_and_settings_were)) { for ((a, m) in f.groupBy { it.area }.entries.sortedWith(compareBy({ it.key == Changed.Area.RECOVERY }, { it.key }))) line(a.sign, l.t(a.text), m.joinToString("\n") { l.t(when (it.how) { Changed.How.ADDED -> R.string.file_added; Changed.How.CHANGED -> R.string.file_changed; Changed.How.REMOVED -> R.string.file_removed }, it.path.substringAfterLast('/')) }) }
    } } }
