package com.kernova.kui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import kotlin.math.*

/** One owner for the whole list, including expanded batches. No data is changed on release. */
@Stable
class KRevealState {
    var opened by mutableStateOf<String?>(null)
        private set
    var direction by mutableIntStateOf(-1)
        private set
    internal var bounds: Rect? = null
    internal fun show(id: String, side: Int, rect: Rect?) {
        direction = side
        bounds = rect
        opened = id
    }
    fun close() { opened = null; bounds = null }
}

@Composable
fun rememberRevealState(): KRevealState {
    val state = remember { KRevealState() }
    BackHandler(state.opened != null) { state.close() }
    return state
}

/** The first outside tap closes the action without activating another file. */
fun Modifier.revealHost(state: KRevealState): Modifier = composed {
    var layout by remember { mutableStateOf<LayoutCoordinates?>(null) }
    onGloballyPositioned { layout = it }.pointerInput(state) {
        awaitEachGesture {
            val start = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val root = layout?.localToRoot(start.position)
            if (state.opened != null && (root == null || state.bounds?.contains(root) != true)) {
                start.consume()
                state.close()
                do {
                    val e = awaitPointerEvent(PointerEventPass.Initial)
                    e.changes.forEach { it.consume() }
                } while (e.changes.any { it.pressed })
            }
        }
    }
}

@Composable
fun KRevealRow(
    id: String,
    title: String,
    state: KRevealState,
    removeLabel: String,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable RowScope.() -> Unit,
) {
    val span = with(LocalDensity.current) { 68.dp.toPx() }
    var rect by remember(id) { mutableStateOf<Rect?>(null) }
    val revealed = state.opened == id
    var finger by remember(id) { mutableFloatStateOf(0f) }
    var dragging by remember(id) { mutableStateOf(false) }
    val travel = if (dragging) finger else if (revealed) state.direction * span else 0f
    val settled by animateFloatAsState(travel, if (dragging) snap() else spring(.94f, 680f), label="file actions")
    val offset = if (dragging) finger else settled.coerceIn(-span, span)
    val press = remember { MutableInteractionSource() }
    val down by press.collectIsPressedAsState()
    val bg by animateColorAsState(if (down) colors.surfaceContainerHigh else colors.surface,
        tween(if (down) 70 else 120), label="file press")
    val expose = { state.show(id, -1, rect) }
    val remove = { state.close(); onRemove() }
    DisposableEffect(state, id) {
        onDispose { if (state.opened == id) state.close() }
    }
    Box(modifier.fillMaxWidth().clip(tokens.panel).onGloballyPositioned {
        rect = it.boundsInRoot()
        if (state.opened == id) state.bounds = rect
    }) {
        if (abs(offset) > .1f) {
            Box(Modifier.matchParentSize().background(colors.errorContainer)) {
                Box(Modifier.align(if (offset > 0) AbsoluteAlignment.CenterLeft else AbsoluteAlignment.CenterRight)
                    .width(68.dp).fillMaxHeight()
                    .clickable(enabled = revealed && !dragging, role = Role.Button, onClick = remove),
                    contentAlignment = Alignment.Center) {
                    KIcon(Glyph.Delete, "$removeLabel $title", tint = colors.onErrorContainer)
                }
            }
        }
        val inset = with(LocalDensity.current) { abs(offset).toDp() }
        Row(Modifier.absolutePadding(left=if (offset>0) inset else 0.dp, right=if (offset<0) inset else 0.dp)
            .fillMaxWidth().background(bg, tokens.panel).heightIn(min = 76.dp)
            .draggable(rememberDraggableState { finger = (finger + it).coerceIn(-span,span) },
                Orientation.Horizontal, onDragStarted = {
                    finger = offset
                    dragging = true
                }, onDragStopped = {
                    if (abs(finger) >= span / 2) state.show(id, if (finger > 0) 1 else -1, rect)
                    else state.close()
                    dragging = false
                })
            .combinedClickable(interactionSource = press, indication = null,
                role = Role.Button, onLongClickLabel = "显示$removeLabel", onLongClick = expose,
                onClickLabel = if (revealed) "收起" else "打开",
                onClick = { if (revealed) state.close() else onOpen() })
            .semantics {
                customActions = listOf(CustomAccessibilityAction("$removeLabel $title") { remove(); true })
            }
            .padding(start=14.dp, end=4.dp, top=6.dp, bottom=6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            content()
            if (!revealed) actions()
            KButtonIcon(if (revealed) Glyph.Close else Glyph.More,
                if (revealed) "收起 $title" else "更多操作 $title") {
                if (revealed) state.close() else expose()
            }
        }
    }
}

@Composable
fun KFoldRow(
    glyph: Glyph, title: String, expanded: Boolean, onChange: (Boolean) -> Unit,
    value: String = "", content: @Composable ColumnScope.() -> Unit,
) {
    val angle by animateFloatAsState(if (expanded) 90f else 0f, tween(195), label = "expand")
    Column {
        Row(Modifier.fillMaxWidth().heightIn(min=66.dp).clickable(role=Role.Button) { onChange(!expanded) }
            .semantics { stateDescription = if (expanded) "已展开" else "已收起" }
            .padding(horizontal=16.dp, vertical=10.dp),
            verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            KIcon(glyph, tint=colors.primary)
            Column(Modifier.weight(1f)) {
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(title, Modifier.padding(end=8.dp), style=type.titleMedium)
                    if (value.isNotBlank()) Text(value, color=colors.primary, style=type.bodyLarge)
                }
            }
            KIcon(Glyph.Right, modifier=Modifier.size(20.dp).rotate(angle), tint=colors.onSurfaceVariant)
        }
        AnimatedVisibility(expanded, enter=expandVertically(tween(200), expandFrom=Alignment.Top)+fadeIn(),
            exit=shrinkVertically(tween(180), shrinkTowards=Alignment.Top)+fadeOut(tween(100))) {
            Column(content=content)
        }
    }
}

@Composable
fun KSwitchRow(glyph: Glyph, title: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min=66.dp).toggleable(checked, role=Role.Switch, onValueChange=change)
        .padding(horizontal=16.dp, vertical=8.dp), verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        KIcon(glyph, tint=colors.primary)
        Text(title, Modifier.weight(1f), style=type.titleMedium)
        Switch(checked, onCheckedChange=null)
    }
}

/** Local press response without shrinking the actual touch target. */
fun Modifier.kPress(onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) .965f else 1f,
        if (pressed) tween(80) else spring(.78f,640f), label="press")
    clickable(source, indication=null, role=Role.Button, onClick=onClick)
        .graphicsLayer { scaleX=s; scaleY=s }
}
