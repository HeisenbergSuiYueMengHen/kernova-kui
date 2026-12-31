package com.kernova.kui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp

@Composable
fun KButtonIcon(icon: Glyph, label: String, enabled: Boolean = true, action: () -> Unit) {
    IconButton(onClick = action, enabled = enabled) { KIcon(icon, label) }
}

@Composable
fun KBadge(icon: Glyph, tint: Color = colors.primary, side: Int = 44) {
    Box(
        Modifier.size(side.dp)
            .background(tint.copy(alpha = if (tokens.dark) .20f else .10f), tokens.control),
        contentAlignment = Alignment.Center,
    ) {
        KIcon(icon, tint = tint)
    }
}

@Composable
fun KPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = tokens.panel, color = colors.surface) {
        Column(content = content)
    }
}

@Composable
fun KToolEntry(
    icon: Glyph,
    title: String,
    detail: String = "",
    tint: Color = colors.primary,
    modifier: Modifier = Modifier,
    action: () -> Unit,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clickable(onClick = action)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        KBadge(icon, tint, 42)
        Column(Modifier.weight(1f)) {
            Text(title, style = type.titleMedium)
            if (detail.isNotBlank())
                Text(detail, style = type.bodySmall, color = colors.onSurfaceVariant)
        }
        KIcon(Glyph.Right, modifier = Modifier.size(18.dp), tint = colors.outline)
    }
}

@Composable
fun KActionBar(
    label: String,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    action: () -> Unit,
) {
    Surface(color = colors.surface, shadowElevation = 1.dp) {
        Row(
            Modifier.fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            leading?.invoke()
            Button(
                onClick = action,
                enabled = enabled,
                shape = tokens.control,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
            ) {
                Text(label)
            }
        }
    }
}

@Composable
fun KStatePanel(
    icon: Glyph,
    title: String,
    body: String,
    button: String? = null,
    action: () -> Unit = {},
) {
    Column(
        Modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KBadge(icon, side = 58)
        Text(title, style = type.titleMedium)
        Text(
            body,
            color = colors.onSurfaceVariant,
            style = type.bodyMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        if (button != null) FilledTonalButton(onClick = action) { Text(button) }
    }
}

@Composable
fun KTaskRow(
    title: String,
    detail: String,
    done: Int,
    total: Int,
    stopping: Boolean = false,
    cancel: (() -> Unit)? = null,
) {
    KPanel {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, style = type.titleMedium)
            if (total > 0)
                LinearProgressIndicator(
                    progress = { (done.toFloat() / total).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
            else LinearProgressIndicator(Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (stopping) "正在停止…" else detail + if (total > 0) "  $done / $total" else "",
                    modifier = Modifier.weight(1f),
                    style = type.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                if (cancel != null) TextButton(onClick = cancel, enabled = !stopping) { Text("取消") }
            }
        }
    }
}

@Composable
fun KResultPanel(
    title: String,
    description: String,
    success: Boolean,
    actions: @Composable () -> Unit,
) {
    val tone = if (success) tokens.success else tokens.warning
    KPanel {
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier.size(48.dp).background(tone.copy(.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                KIcon(if (success) Glyph.Done else Glyph.Warning, tint = tone)
            }
            Text(title, style = type.titleLarge)
            Text(description, style = type.bodyMedium, color = colors.onSurfaceVariant)
            actions()
        }
    }
}

data class KDestination(val label: String, val icon: Glyph)

@Composable
fun KAppScaffold(
    destinations: List<KDestination>,
    selected: Int,
    onChange: (Int) -> Unit,
    header: @Composable () -> Unit,
    bottom: @Composable () -> Unit = {},
    snackbar: @Composable () -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    BoxWithConstraints(
        Modifier.fillMaxSize().background(colors.background).displayCutoutPadding()
    ) {
        val rail = maxWidth >= 600.dp && maxHeight >= 420.dp && destinations.isNotEmpty()
        Row {
            if (rail)
                NavigationRail(containerColor = colors.surface) {
                    Spacer(Modifier.height(20.dp))
                    destinations.forEachIndexed { i, d ->
                        NavigationRailItem(
                            selected == i,
                            { onChange(i) },
                            { KIcon(d.icon) },
                            label = { Text(d.label) },
                        )
                    }
                }
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                topBar = { Box(Modifier.statusBarsPadding()) { header() } },
                bottomBar = {
                    if (destinations.isNotEmpty() && !rail) {
                        Column {
                            HorizontalDivider(color = colors.outlineVariant)
                            KSpringDock(destinations, selected, onChange)
                        }
                    } else if (destinations.isEmpty()) bottom()
                },
                snackbarHost = snackbar,
            ) { padding ->
                Box(
                    Modifier.fillMaxSize()
                        .padding(padding)
                        .consumeWindowInsets(padding)
                        .then(if (rail) Modifier.navigationBarsPadding() else Modifier),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(Modifier.widthIn(max = 1160.dp).fillMaxSize(), content = content)
                }
            }
        }
    }
}
