package org.sysreplace.manager

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.sysreplace.common.PrefSwitch
import org.sysreplace.common.CHECK_UPDATES
import org.sysreplace.common.ActionSetting
import org.sysreplace.common.Release
import org.sysreplace.common.SRActivity
import org.sysreplace.common.SRAppTheme
import org.sysreplace.common.SRSettings
import org.sysreplace.common.SettingsScreen
import org.sysreplace.common.SettingsSection
import org.sysreplace.common.Updates
import org.sysreplace.common.Updates.Status

class MainActivity : SRActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // On a fresh start nothing of ours is installing, so any open session is a leftover.
        if (!cleaned) { cleaned = true; val c = applicationContext; Thread { Updates.abandonSessions(c) }.start() }
        setContent { SRAppTheme { App() } }
    }
    // "Check for updates" in another app's settings brings this one to the front: look again.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(CHECK_UPDATES, false)) checkRequests++
    }
    companion object { @Volatile private var cleaned = false }
}

/** Empty until the first public release; entries start from then on. */
private val CHANGELOG = emptyList<Release>()

/** Our apps, in list order, so the list shows even before GitHub answers. */
private data class Known(val pkg: String, val name: String, val what: String)

private val APPS = listOf(
    Known("org.sysreplace.calculator", "Calculator", "Calculator with history"),
    Known("org.sysreplace.compass", "Compass", "Compass"),
    Known("org.sysreplace.notes", "Notes", "Simple notes"),
    Known("org.sysreplace.recorder", "Recorder", "Voice recorder"),
    Known("org.sysreplace.appmanager", "App manager", "Uninstall, disable, permissions, privacy check"),
    Known("org.sysreplace.cleaner", "Cleaner", "Cache, leftovers and junk files"),
    Known("org.sysreplace.viewer", "Viewer", "Photos, videos and documents"),
    Known("org.sysreplace.files", "Files", "File manager"),
    Known("org.sysreplace.camera", "Camera", "Photos and videos"),
    Known("org.sysreplace.keyboard", "Keyboard", "Typing, suggestions, emoji, clipboard"),
    Known("org.sysreplace.phone", "Phone", "Calls, contacts and messages"),
    Known("org.sysreplace.manager", "System Replacements", "This app"),
)

@Composable
private fun App() {
    var settings by rememberSaveable { mutableStateOf(false) }
    if (settings) {
        SettingsScreen("System Replacements", CHANGELOG, onBack = { settings = false }) {
            SettingsSection("Updates") {
                ActionSetting("Check for updates", "Looks on GitHub for new versions of all apps") { settings = false; checkRequests++ }
                PrefSwitch("mgr_update_on_open", false, "Update everything when opened",
                    "Starts installing all updates as soon as the list loads")
            }
        }
    } else Home { settings = true }
}

/** Bumped to make the list look for updates again. */
private var checkRequests by mutableIntStateOf(0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Home(openSettings: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var index by remember { mutableStateOf<List<Updates.RemoteApp>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var tick by remember { mutableIntStateOf(0) }
    val busy = remember { mutableStateMapOf<String, String>() }

    // Refresh statuses when coming back (e.g. from Android's install screen) and when a package changes.
    @Suppress("DEPRECATION") val owner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_RESUME) tick++ }
        owner.lifecycle.addObserver(obs)
        val rx = object : BroadcastReceiver() { override fun onReceive(c: Context, i: Intent) { tick++ } }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED); addAction(Intent.ACTION_PACKAGE_REPLACED); addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }
        androidx.core.content.ContextCompat.registerReceiver(ctx, rx, filter, androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { owner.lifecycle.removeObserver(obs); ctx.unregisterReceiver(rx) }
    }

    val statuses by produceState(emptyMap<String, Status>(), index, tick) {
        value = withContext(Dispatchers.IO) {
            APPS.associate { k ->
                val remote = index?.firstOrNull { it.pkg == k.pkg }
                k.pkg to when {
                    remote != null -> Updates.status(ctx, remote)
                    Updates.installedSha(ctx, k.pkg) != null -> Status.UpToDate
                    else -> Status.NotInstalled
                }
            }
        }
    }

    fun install(app: Updates.RemoteApp) {
        if (busy.containsKey(app.pkg)) return
        busy[app.pkg] = "Downloading…"
        scope.launch {
            val err = Updates.install(ctx, app) { busy[app.pkg] = it }
            busy.remove(app.pkg)
            if (err != null) Toast.makeText(ctx, "${app.name}: $err", Toast.LENGTH_LONG).show()
            tick++
        }
    }
    fun updateAll() = index.orEmpty().filter { statuses[it.pkg] == Status.Update }.forEach(::install)

    fun load() {
        loading = true; error = null
        scope.launch {
            runCatching { Updates.fetchAll() }.onSuccess { index = it }.onFailure { error = it.message ?: it.toString() }
            loading = false; tick++
        }
    }
    LaunchedEffect(checkRequests) { load() }
    // Once per opening: statuses change on every return to the app, and an update the user
    // cancelled at Android's confirmation must not start again each time.
    var autoUpdated by remember { mutableStateOf(false) }
    LaunchedEffect(index, statuses) {
        if (!autoUpdated && index != null && statuses.isNotEmpty() && SRSettings.bool("mgr_update_on_open", false)) {
            autoUpdated = true; updateAll()
        }
    }

    val updates = statuses.count { it.value == Status.Update && index?.any { r -> r.pkg == it.key } == true }

    Scaffold(topBar = {
        TopAppBar(title = { Text("System Replacements") }, actions = {
            IconButton(onClick = ::load, enabled = !loading) { Icon(Icons.Default.Refresh, "Check for updates") }
            IconButton(onClick = openSettings) { Icon(Icons.Outlined.Settings, "Settings") }
        })
    }) { pad ->
        LazyColumn(Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            if (loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            error?.let { e ->
                item {
                    Card(Modifier.fillMaxWidth().padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Text("Couldn't reach GitHub: $e", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
            if (updates > 0) item {
                Button(onClick = ::updateAll, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(if (updates == 1) "Update 1 app" else "Update all $updates apps")
                }
            }
            items(APPS, key = { it.pkg }) { k ->
                val remote = index?.firstOrNull { it.pkg == k.pkg }
                val status = statuses[k.pkg]
                AppRow(k, status, remote, busy[k.pkg], onInstall = { remote?.let(::install) }, onOpen = {
                    ctx.packageManager.getLaunchIntentForPackage(k.pkg)?.let { ctx.startActivity(it) }
                })
            }
        }
    }
}

@Composable
private fun AppRow(k: Known, status: Status?, remote: Updates.RemoteApp?, busy: String?, onInstall: () -> Unit, onOpen: () -> Unit) {
    val ctx = LocalContext.current
    val icon = remember(status) {
        runCatching { ctx.packageManager.getApplicationIcon(k.pkg).toBitmap(96, 96).asImageBitmap() }.getOrNull()
    }
    ListItem(
        leadingContent = {
            if (icon != null) Image(icon, null, Modifier.size(44.dp))
            else Box(Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center) {
                Text(k.name.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        },
        headlineContent = { Text(k.name) },
        supportingContent = {
            Text(busy ?: when (status) {
                Status.Update -> "Update available"
                Status.UpToDate -> if (remote == null) "Installed" else "Up to date"
                Status.NotInstalled -> if (remote == null) "Not installed · not on GitHub yet" else "Not installed"
                null -> k.what
            }, color = if (status == Status.Update && busy == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        },
        trailingContent = {
            when {
                busy != null -> {}
                status == Status.Update -> FilledTonalButton(onClick = onInstall) { Text("Update") }
                status == Status.NotInstalled && remote != null -> Button(onClick = onInstall) { Text("Install") }
                status == Status.UpToDate && k.pkg != ctx.packageName -> OutlinedButton(onClick = onOpen) { Text("Open") }
            }
        },
    )
}
