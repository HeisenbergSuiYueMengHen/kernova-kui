package com.kernova.kui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.math.*

/** One continuously tracked capsule, shared by navigation and editing modes. */
@Composable
fun KSpringDock(
    items: List<KDestination>,
    selected: Int,
    choose: (Int) -> Unit,
    editor: Boolean = false,
) {
    if (items.isEmpty()) return
    val target = selected.coerceIn(items.indices)
    val position by animateFloatAsState(target.toFloat(),
        spring(dampingRatio = .82f, stiffness = 490f, visibilityThreshold = .0015f),
        label = "KUI selection")
    val tint = if (editor) Color(0xffe0edff) else colors.onPrimaryContainer
    val fill = if (editor) Color(0xff304e78) else colors.primaryContainer
    val panel = if (editor) Color(0xff191f2b) else colors.surface
    val inactive = if (editor) Color(0xffbbc4d4) else colors.onSurfaceVariant
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth().background(panel).navigationBarsPadding()
        .padding(horizontal = 8.dp, vertical = 7.dp)) {
        val slot = maxWidth / items.size
        val labels = slot >= (36 * fontScale + 4).dp && maxHeight >= 56.dp
        val pill = minOf(slot - 6.dp, (82 + 14 * (fontScale - 1)).dp)
        Row(Modifier.fillMaxWidth().selectableGroup().drawBehind {
            val step = size.width / items.size
            val index = if (layoutDirection == LayoutDirection.Rtl) items.lastIndex - position else position
            val width = min(step - 4.dp.toPx(), pill.toPx() + min(5.dp.toPx(), abs(position - target) * 5.dp.toPx()))
            val left = ((index + .5f) * step - width / 2).coerceIn(0f, max(0f, size.width - width))
            val r = min(22.dp.toPx(), size.height / 2)
            drawRoundRect(fill, Offset(left, 0f), Size(width, size.height), CornerRadius(r))
        }) {
            items.forEachIndexed { i, v ->
                val active = i == target
                val source = remember { MutableInteractionSource() }
                val down by source.collectIsPressedAsState()
                val scale by animateFloatAsState(when {
                    down -> .88f
                    active -> 1.055f
                    else -> 1f
                }, if (down) tween(78) else spring(.78f, 650f), label = "dock icon")
                val c by animateColorAsState(if (active) tint else inactive, tween(130), label = "tone")
                Column(Modifier.weight(1f).heightIn(min=48.dp)
                    .selectable(active, interactionSource=source, indication=null, role=Role.Tab,
                        onClick={ if (!active) choose(i) })
                    .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    KIcon(v.icon, if (labels) null else v.label,
                        Modifier.size(24.dp).graphicsLayer { scaleX=scale; scaleY=scale }, c)
                    if (labels) Text(v.label, color=c, maxLines=1, fontSize=15.sp,
                        lineHeight=21.sp, fontWeight=if (active) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun KInspector(mode: String, content: @Composable (String) -> Unit) {
    AnimatedContent(
        mode,
        transitionSpec = {
            (fadeIn(tween(150)) + slideInVertically(spring(.81f, 530f)) { it / 4 }) togetherWith
                fadeOut(tween(90))
        },
        label = "contextual controls",
    ) {
        Box(if (it == mode) Modifier else Modifier.clearAndSetSemantics { }.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }) { content(it) }
    }
}

@Composable
fun KChoiceStrip(options: List<String>, selected: Int, change: (Int) -> Unit) {
    val scroll = rememberScrollState()
    Row(
        Modifier.fillMaxWidth()
            .horizontalScroll(scroll)
            .selectableGroup()
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { i, label ->
            val active = i == selected
            val fill by
                animateColorAsState(
                    if (active) Color(0xffb4d4ff) else Color(0xff323b4d),
                    label = "option",
                )
            Box(
                Modifier.heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .selectable(active, role = Role.RadioButton, onClick = { change(i) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (active) Color(0xff0c2b54) else Color(0xffe7edfb),
                    style = type.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    modifier =
                        Modifier.background(fill, CircleShape)
                            .padding(horizontal = 15.dp, vertical = 8.dp),
                )
            }
        }
    }
}

/**
 * Values are normalized to the visible image. Local drag state avoids encoding each pointer event.
 */
@Composable
fun KCropOverlay(crop: Rect, modifier: Modifier = Modifier, change: (Rect) -> Unit) {
    var current by remember(crop) { mutableStateOf(crop) }
    val finish by rememberUpdatedState(change)
    Canvas(
        modifier
            .systemGestureExclusion()
            .semantics { contentDescription = "裁剪框，拖动边角或移动选区" }
            .pointerInput(crop) {
                var horizontal = 0
                var vertical = 0
                var moving = false
                detectDragGestures(
                    onDragStart = { pos ->
                        val r = current
                        val x = pos.x / size.width
                        val y = pos.y / size.height
                        fun hit(v: Float, start: Float, end: Float, dim: Int): Int {
                            val distance = min(28.dp.toPx() / dim, (end - start) * .36f)
                            return if (v < start + distance) -1
                            else if (v > end - distance) 1 else 0
                        }
                        horizontal = hit(x, r.left, r.right, size.width)
                        vertical = hit(y, r.top, r.bottom, size.height)
                        moving = horizontal == 0 && vertical == 0
                    },
                    onDragCancel = { current = crop },
                    onDragEnd = { finish(current) },
                    onDrag = { event, offset ->
                        event.consume()
                        val r = current
                        val dx = offset.x / size.width
                        val dy = offset.y / size.height
                        val minW = min(.09f, r.width)
                        val minH = min(.09f, r.height)
                        current =
                            if (moving)
                                r.translate(
                                    Offset(
                                        dx.coerceIn(-r.left, 1 - r.right),
                                        dy.coerceIn(-r.top, 1 - r.bottom),
                                    )
                                )
                            else
                                Rect(
                                    if (horizontal < 0)
                                        (r.left + dx).coerceIn(0f, max(0f, r.right - minW))
                                    else r.left,
                                    if (vertical < 0)
                                        (r.top + dy).coerceIn(0f, max(0f, r.bottom - minH))
                                    else r.top,
                                    if (horizontal > 0)
                                        (r.right + dx).coerceIn(min(1f, r.left + minW), 1f)
                                    else r.right,
                                    if (vertical > 0)
                                        (r.bottom + dy).coerceIn(min(1f, r.top + minH), 1f)
                                    else r.bottom,
                                )
                    },
                )
            }
    ) {
        val w = size.width
        val h = size.height
        val r = Rect(current.left * w, current.top * h, current.right * w, current.bottom * h)
        clipRect(r.left, r.top, r.right, r.bottom, ClipOp.Difference) {
            drawRect(Color.Black.copy(.56f))
        }
        drawRect(Color(0xff1675f3), r.topLeft, r.size, style = Stroke(2.dp.toPx()))
        for (n in 1..2) {
            val x = r.left + n * r.width / 3
            val y = r.top + n * r.height / 3
            drawLine(Color.Black.copy(.25f), Offset(x, r.top), Offset(x, r.bottom), 1.dp.toPx())
            drawLine(Color.Black.copy(.25f), Offset(r.left, y), Offset(r.right, y), 1.dp.toPx())
            drawLine(Color.White.copy(.82f), Offset(x, r.top), Offset(x, r.bottom), .5.dp.toPx())
            drawLine(Color.White.copy(.82f), Offset(r.left, y), Offset(r.right, y), .5.dp.toPx())
        }
        for (p in listOf(r.topLeft, r.topRight, r.bottomLeft, r.bottomRight)) {
            val dx = if (p.x == r.left) 1 else -1
            val dy = if (p.y == r.top) 1 else -1
            val len = min(18.dp.toPx(), min(r.width, r.height) / 3)
            for ((width, c) in listOf(6.dp to Color(0xff176dff), 3.dp to Color.White)) {
                drawLine(c, p, p + Offset(dx * len, 0f), width.toPx(), StrokeCap.Round)
                drawLine(c, p, p + Offset(0f, dy * len), width.toPx(), StrokeCap.Round)
            }
        }
    }
}

@Composable
fun KTrimTimeline(
    start: Float,
    end: Float,
    head: Float,
    minimum: Float,
    seek: (Float) -> Unit,
    commit: (Float, Float) -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    var a by remember(start, end) { mutableFloatStateOf(start) }
    var b by remember(start, end) { mutableFloatStateOf(end) }
    val onSeek by rememberUpdatedState(seek)
    val onCommit by rememberUpdatedState(commit)
    Box(
        Modifier.fillMaxWidth().systemGestureExclusion().padding(horizontal = 24.dp).height(64.dp)
    ) {
        Box(
            Modifier.fillMaxSize()
                .padding(vertical = 5.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xff32394a)),
            content = content,
        )
        Canvas(
            Modifier.fillMaxSize()
                .semantics { contentDescription = "片段范围，拖动左右手柄截取" }
                .pointerInput(start, end) {
                    awaitEachGesture {
                        val first = awaitFirstDown()
                        val pos = first.position.x / size.width
                        val threshold = 24.dp.toPx() / size.width
                        val side =
                            when {
                                abs(pos - a) < threshold && abs(pos - a) <= abs(pos - b) -> -1
                                abs(pos - b) < threshold -> 1
                                else -> 0
                            }
                        if (side == 0) onSeek(pos.coerceIn(0f, 1f))
                        val finished = drag(first.id) { event ->
                            val x = (event.position.x / size.width).coerceIn(0f, 1f)
                            if (side < 0) a = x.coerceIn(0f, max(0f, b - minimum))
                            if (side > 0) b = x.coerceIn(min(1f, a + minimum), 1f)
                            onSeek(
                                when (side) {
                                    -1 -> a
                                    1 -> b
                                    else -> x
                                }
                            )
                            event.consume()
                        }
                        if (!finished) { a = start; b = end }
                        else if (side != 0 && (a != start || b != end)) onCommit(a, b)
                    }
                }
        ) {
            val l = a * size.width
            val r = b * size.width
            val h = size.height
            val pad = 5.dp.toPx()
            val blue = Color(0xff83b4ff)
            drawRect(Color.Black.copy(.65f), Offset(0f, pad), Size(l, h - 2 * pad))
            drawRect(Color.Black.copy(.65f), Offset(r, pad), Size(size.width - r, h - 2 * pad))
            drawRect(blue, Offset(l, pad), Size(r - l, h - pad * 2), style = Stroke(2.dp.toPx()))
            for (x in listOf(l, r)) {
                drawRoundRect(
                    blue,
                    Offset(x - 6.dp.toPx(), 0f),
                    Size(12.dp.toPx(), h),
                    CornerRadius(5.dp.toPx()),
                )
                drawLine(
                    Color(0xff101d34),
                    Offset(x, h * .36f),
                    Offset(x, h * .64f),
                    2.dp.toPx(),
                    StrokeCap.Round,
                )
            }
            val x = head * size.width
            drawLine(Color.White, Offset(x, 0f), Offset(x, h), 2.dp.toPx())
        }
    }
}

/** Displays normalized strokes, recording one undoable action per gesture. */
class KStroke(val points: List<Offset>, val color: Color, val width: Float)

@Composable
fun KInkLayer(
    lines: List<KStroke>,
    pen: Color,
    width: Float,
    enabled: Boolean,
    onDraw: (List<Offset>) -> Unit,
) {
    val current = remember { mutableStateListOf<Offset>() }
    val commit by rememberUpdatedState(onDraw)
    val input =
        if (!enabled) Modifier
        else
            Modifier.systemGestureExclusion()
                .semantics { contentDescription = "手绘标注区域" }
                .pointerInput(pen, width) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        fun normalized(point: Offset) =
                            Offset(
                                (point.x / size.width).coerceIn(0f, 1f),
                                (point.y / size.height).coerceIn(0f, 1f),
                            )
                        down.consume()
                        current.clear()
                        current.add(normalized(down.position))
                        val done =
                            drag(down.id) { event ->
                                val point = normalized(event.position)
                                event.consume()
                                if (
                                    (point - current.last()).getDistance() > .001f &&
                                        current.size < 4096
                                )
                                    current.add(point)
                            }
                        if (done && current.size > 1) commit(current.toList())
                        current.clear()
                    }
                }
    Canvas(Modifier.fillMaxSize().clipToBounds().then(input)) {
        fun trace(points: List<Offset>, color: Color, w: Float) {
            val path = Path()
            points.forEachIndexed { i, p ->
                val x = p.x * size.width
                val y = p.y * size.height
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path,
                color,
                style =
                    Stroke(
                        width = size.minDimension * w,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
            )
        }
        lines.forEach { trace(it.points, it.color, it.width) }
        if (enabled) trace(current, pen, width)
    }
}
