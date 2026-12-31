package com.kernova.gallery

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import com.kernova.kui.*
import kotlin.math.*

@Composable
fun EditingSamples() {
    var tab by remember { mutableIntStateOf(0) }
    var crop by remember { mutableStateOf(Rect(.1f, .1f, .9f, .9f)) }
    var a by remember { mutableFloatStateOf(.12f) }
    var b by remember { mutableFloatStateOf(.82f) }
    var play by remember { mutableFloatStateOf(.4f) }
    val strokes = remember { mutableStateListOf<KStroke>() }
    Text("画布与编辑工具", style = type.titleLarge)
    Column(Modifier.fillMaxWidth().background(Color(0xff191f2b), tokens.control)) {
        Box(Modifier.padding(24.dp).fillMaxWidth().aspectRatio(1.35f)) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Brush.verticalGradient(listOf(Color(0xff2559d1), Color(0xff8dc8ff))))
                drawCircle(
                    Color(0xffffda76),
                    size.width * .105f,
                    Offset(size.width * .35f, size.height * .4f),
                )
                drawPath(
                    Path().apply {
                        moveTo(0f, size.height)
                        lineTo(size.width * .6f, size.height * .35f)
                        lineTo(size.width, size.height * .8f)
                        lineTo(size.width, size.height)
                        close()
                    },
                    Color(0xffdef1ff),
                )
            }
            if (tab == 0) KCropOverlay(crop, Modifier.fillMaxSize()) { crop = it }
            if (tab == 1)
                KInkLayer(strokes, Color(0xffed353d), .009f, true) {
                    strokes.add(KStroke(it, Color(0xffed353d), .009f))
                }
        }
        KInspector(tab.toString()) { m ->
            when (m) {
                "0" ->
                    KChoiceStrip(listOf("原始", "方形", "宽幅"), -1) {
                        crop =
                            when (it) {
                                0 -> Rect(0f, 0f, 1f, 1f)
                                1 -> Rect(.13f, 0f, .87f, 1f)
                                else -> Rect(0f, .2f, 1f, .8f)
                            }
                    }
                "1" ->
                    KChoiceStrip(listOf("撤销", "清空"), -1) {
                        if (it == 1) strokes.clear()
                        else if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex)
                    }
                else ->
                    KTrimTimeline(
                        a,
                        b,
                        play,
                        .04f,
                        { play = it },
                        { l, r ->
                            a = l
                            b = r
                        },
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            repeat(94) { i ->
                                val x = size.width * (i + .5f) / 94f
                                val y =
                                    (.25f + .13f * sin(i * .21f) + .1f * cos(i * .8f)) * size.height
                                drawLine(
                                    Color(0xff97c8ff),
                                    Offset(x, center.y - y),
                                    Offset(x, center.y + y),
                                    1.5.dp.toPx(),
                                    StrokeCap.Round,
                                )
                            }
                        }
                    }
            }
        }
        KSpringDock(
            listOf(
                KDestination("裁剪", Glyph.Crop),
                KDestination("标注", Glyph.Pen),
                KDestination("截取", Glyph.Scissors),
            ),
            tab,
            { tab = it },
            true,
        )
    }
    Text("拖动边角、直接书写，或调整时间轴两端。", style = type.bodyMedium)
}
