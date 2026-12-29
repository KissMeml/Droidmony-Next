package moe.n4tsu.ash.ui

import top.yukonga.miuix.kmp.basic.*
import top.yukonga.miuix.kmp.theme.*

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import moe.n4tsu.ash.R
import droidmony.*
import kotlinx.coroutines.*

private const val SOURCE = Release.SOURCE
private fun text(c: Context, f: String) = c.assets.open("licenses/$f").use { it.readBytes().decodeToString() }
private var read: List<Parts>? = null
private fun parts(c: Context) = read ?: Licences.read(text(c, "list.txt")).also { read = it }
private fun droidmony() = Part("Droidmony", "", "AGPL-3.0", "NarYuki", SOURCE, "agpl-3.0.txt", "@license_droidmony")
/** What list.txt says of a part: a text of res/values/strings.xml by its name, or as it stands. */
private fun about(c: Context, s: String): String { if (!s.startsWith("@")) return s; val id = c.resources.getIdentifier(s.drop(1), "string", c.packageName); return if (id != 0) c.getString(id) else "" }
fun web(c: Context, url: String) { try { c.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))) } catch (_: android.content.ActivityNotFoundException) {} }

/** Droidmony's own licence, and everything in it that others made. */
@Composable fun LicensesPage(back: () -> Unit, open: (String) -> Unit) { val c = LocalContext.current; val s = MiuixTheme.colorScheme; val all = remember { parts(c) }
    Page(t(R.string.licenses), back) { p -> Column(p) {
        Card(Modifier.fillMaxWidth(), cornerRadius = 16.dp, insideMargin = PaddingValues(24.dp), colors = CardDefaults.defaultColors(color = s.primaryContainer, contentColor = s.onPrimaryContainer)) { Column(Modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Head("Droidmony", "AGPL-3.0 · © 2026 NarYuki", { Art(R.drawable.ic_license, 64.dp, true) }); Text(t(R.string.license_droidmony), style = MiuixTheme.textStyles.body2)
            val h = H; Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button({ open("license/own") }, Modifier.weight(1f).heightIn(min = h), colors = ButtonDefaults.buttonColorsPrimary()) { Text(t(R.string.read_it), maxLines = 1) }; Button({ web(c, SOURCE) }, Modifier.weight(1f).heightIn(min = h)) { Text(t(R.string.source_code), maxLines = 1) } } } }
        all.forEachIndexed { g, x -> Group(about(c, x.name)) { x.list.forEachIndexed { i, q -> tap(null, q.name, listOf(q.version, q.licence).filter { it.isNotEmpty() }.joinToString(" · "), end = { Sign(R.drawable.ic_expand_more, null, Modifier.turned(), s.onSurfaceVariantSummary) }) { open("license/$g-$i") } } } }
    } } }

/** One of them: whose it is, where it comes from, and the whole text of its licence. */
@Composable fun LicensePage(which: String, back: () -> Unit) { val c = LocalContext.current; val s = MiuixTheme.colorScheme
    val q = remember(which) { if (which == "own") droidmony() else which.split('-').let { n -> parts(c).getOrNull(n[0].toIntOrNull() ?: -1)?.list?.getOrNull(n.getOrNull(1)?.toIntOrNull() ?: -1) } } ?: return
    val body by produceState(emptyList<String>(), q.file) { value = withContext(Dispatchers.IO) { Licences.flow(text(c, q.file)) } }
    Page(q.name, back, listOf(q.version, q.licence).filter { it.isNotEmpty() }.joinToString(" · ")) { p -> SelectionContainer { LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, p.calculateTopPadding() + 8.dp, 16.dp, p.calculateBottomPadding() + 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        item(key = "header", contentType = "header") { Column(Modifier.widthIn(max = 720.dp).padding(bottom = 20.dp), Arrangement.spacedBy(20.dp)) { val about = about(c, q.about); if (about.isNotEmpty()) Text(about, Modifier.padding(horizontal = 8.dp), style = MiuixTheme.textStyles.body1)
            Group { tap(R.drawable.ic_open_in_new, q.url.removePrefix("https://"), "© " + q.holder) { web(c, q.url) } } } }
        itemsIndexed(body, key = { i, _ -> "line-$i" }, contentType = { _, _ -> "line" }) { _, x -> Text(x, Modifier.widthIn(max = 720.dp).fillMaxWidth().padding(horizontal = 8.dp).padding(bottom = 12.dp), s.onSurfaceVariantSummary, style = MiuixTheme.textStyles.footnote1) } } } } }
