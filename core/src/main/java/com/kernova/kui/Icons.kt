package com.kernova.kui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp

enum class Glyph(val path: String) {
    Video("M5 5H14Q16 5 16 7V17Q16 19 14 19H5Q3 19 3 17V7Q3 5 5 5ZM16 10L22 6V18L16 14"),
    Audio("M3 10V14M7.5 6V18M12 2V22M16.5 7V17M21 9V15"),
    Play("M6 3L21 12L6 21Z"),
    Pause("M7 4V20M17 4V20"),
    Pages(
        "M9 3H19Q21 3 21 5V15Q21 17 19 17H9Q7 17 7 15V5Q7 3 9 3ZM3 7V19Q3 21 5 21H16M11 8H17M11 12H15"
    ),
    Crop("M6 2V16Q6 18 8 18H22M2 6H16Q18 6 18 8V22M10 14L22 2"),
    Undo("M10 4L3 11L10 18M4 11H13Q21 11 21 20"),
    Redo("M14 4L21 11L14 18M20 11H11Q3 11 3 20"),
    Scissors(
        "M8 7A3 3 0 1 1 2 7A3 3 0 1 1 8 7M8 17A3 3 0 1 1 2 17A3 3 0 1 1 8 17M7.5 8L21 20M7.5 16L21 4"
    ),
    Paper("M3 3H21V21H3ZM8 8H16V16H8Z"),
    Zip(
        "M6 2H16L20 6V20Q20 22 18 22H6Q4 22 4 20V4Q4 2 6 2ZM10 3H12M12 6H14M10 9H12M12 12H14M10 15H14V19H10Z"
    ),
    Pen("M4 16L16 4Q18 2 20 4Q22 6 20 8L8 20L3 21ZM14 6L18 10M13 21H21"),
    Text("M4 8V4H20V8M12 5V20M8 20H16"),
    Flip("M12 2V22M8 6L2 18H8ZM16 6L22 18H16Z"),
    Eye("M2 12Q12 -3 22 12Q12 27 2 12ZM15 12A3 3 0 1 1 9 12A3 3 0 1 1 15 12Z"),
    Tools(
        "M4 3H9Q10 3 10 4V9Q10 10 9 10H4Q3 10 3 9V4Q3 3 4 3ZM15 3H20Q21 3 21 4V9Q21 10 20 10H15Q14 10 14 9V4Q14 3 15 3ZM4 14H9Q10 14 10 15V20Q10 21 9 21H4Q3 21 3 20V15Q3 14 4 14ZM14 17.5H21M17.5 14V21"
    ),
    Tasks("M4 5L5.5 6.5L8 3.6M11 5H21M4 12L5.5 13.5L8 10.6M11 12H21M4 19L5.5 20.5L8 17.6M11 19H21"),
    History("M3 10A9 9 0 1 1 4 17M3 4V10H8M12 7V12L15 14"),
    Settings(
        "M10 2H14L14.8 4.6L17 5.8L19.6 5.3L21.6 8.8L19.8 11V13L21.6 15.2L19.6 18.7L17 18.2L14.8 19.4L14 22H10L9.2 19.4L7 18.2L4.4 18.7L2.4 15.2L4.2 13V11L2.4 8.8L4.4 5.3L7 5.8L9.2 4.6ZM15.5 12A3.5 3.5 0 1 1 8.5 12A3.5 3.5 0 1 1 15.5 12Z"
    ),
    Right("M9 5.5L15.5 12L9 18.5"),
    Arrow("M4 12H20M14 6L20 12L14 18"),
    Back("M20 12H4M11 5L4 12L11 19"),
    UpRight("M6 18L18 6M7 6H18V17"),
    Swap("M3 8H20L15 3M21 16H4L9 21"),
    Image(
        "M5 3H19Q21 3 21 5V19Q21 21 19 21H5Q3 21 3 19V5Q3 3 5 3ZM3 17L8 12L12 16L16 11L21 16M13 8A1.4 1.4 0 1 1 10.2 8A1.4 1.4 0 1 1 13 8Z"
    ),
    File("M6 2H14L20 8V20Q20 22 18 22H6Q4 22 4 20V4Q4 2 6 2ZM14 2V8H20M8 13H16M8 17H13"),
    Folder("M2 7V6Q2 4 4 4H9L12 7H20Q22 7 22 9V18Q22 20 20 20H4Q2 20 2 18ZM2 10H22"),
    Compress("M4 3V9H10M4 9L10 3M20 21V15H14M20 15L14 21M4 15V20H9M15 4H20V9"),
    Resize("M4 10V4H10M14 4H20V10M4 14V20H10M14 20H20V14M8 16L16 8M10 8H16V14"),
    Shield("M12 2L21 5V11Q21 18 12 22Q3 18 3 11V5ZM8 12L11 15L16 9"),
    Plus("M5 12H19M12 5V19"),
    Minus("M5 12H19"),
    Close("M5 5L19 19M5 19L19 5"),
    Done("M4 12L10 18L20 6"),
    More("M5 12h.2M12 12h.2M19 12h.2"),
    Rotate("M4 10A8 8 0 1 1 5 17M4 4V10H10M9 10H15V16H9Z"),
    Grip("M9 5h.1M15 5h.1M9 12h.1M15 12h.1M9 19h.1M15 19h.1"),
    Sliders(
        "M3 7H7M12 7H21M7 5Q7 4 8 4H11Q12 4 12 5V9Q12 10 11 10H8Q7 10 7 9ZM3 17H12M17 17H21M12 15Q12 14 13 14H16Q17 14 17 15V19Q17 20 16 20H13Q12 20 12 19Z"
    ),
    Sort("M4 6H14M4 12H11M4 18H8M18 4V20M14 16L18 20L22 16"),
    Save("M12 3V15M6 9L12 15L18 9M3 15V19Q3 21 5 21H19Q21 21 21 19V15"),
    Share(
        "M8 11L16 6M8 13L16 18M8 12A3 3 0 1 1 2 12A3 3 0 1 1 8 12ZM22 5A3 3 0 1 1 16 5A3 3 0 1 1 22 5ZM22 19A3 3 0 1 1 16 19A3 3 0 1 1 22 19Z"
    ),
    Delete("M3 6H21M9 6V3H15V6M5 6L6 21H18L19 6M10 10V17M14 10V17"),
    Warning("M12 2L23 21H1ZM12 9V13M12 17h.1"),
}

@Composable
fun KIcon(
    glyph: Glyph,
    label: String? = null,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    val path = remember(glyph) { PathParser().parsePathString(glyph.path).toPath() }
    Canvas(modifier.size(24.dp).semantics { if (label != null) contentDescription = label }) {
        scale(size.minDimension / 24f, pivot = Offset.Zero) {
            drawPath(
                path,
                tint,
                style =
                    Stroke(
                        if (glyph == Glyph.Grip || glyph == Glyph.More) 3f else 1.85f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
            )
        }
    }
}

@Composable
fun KLogo(modifier: Modifier = Modifier) {
    val dark = remember { PathParser().parsePathString("M5 6L10 2V12L5 17Z").toPath() }
    val light = remember {
        PathParser().parsePathString("M5 19L19 4H25L16 13L24 21H17.5L13 16L8.5 21H5Z").toPath()
    }
    Canvas(
        modifier
            .size(34.dp)
            .background(
                Brush.linearGradient(listOf(Color(0xff307bfb), Color(0xff1147ae))),
                RoundedCornerShape(28),
            )
    ) {
        scale(size.minDimension / 28f, pivot = Offset.Zero) {
            translate(-1f, 2f) {
                drawPath(dark, Color(0xff94d8ff))
                drawPath(light, Color.White)
            }
        }
    }
}
