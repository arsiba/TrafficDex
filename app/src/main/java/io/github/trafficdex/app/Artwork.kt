package io.github.trafficdex.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*

private val ink = Color(0xff142a2a)
private val glass = Color(0xff294759)
private val cream = Color(0xfffffae9)

@Composable
fun Artwork(profile: Profile, model: String?, modifier: Modifier) {
    Canvas(modifier.aspectRatio(2.6f)) {
        val factor = size.width / 260f
        scale(factor, factor, Offset.Zero) {
            fun panel(x: Int, y: Int, w: Int, h: Int, c: Color, r: Float = 3f) =
                drawRoundRect(
                    c,
                    Offset(x.toFloat(), y.toFloat()),
                    Size(w.toFloat(), h.toFloat()),
                    CornerRadius(r),
                )
            fun line(x: Int, y: Int, u: Int, v: Int, c: Color = ink, t: Float = 3f) =
                drawLine(
                    c,
                    Offset(x.toFloat(), y.toFloat()),
                    Offset(u.toFloat(), v.toFloat()),
                    t,
                    StrokeCap.Round,
                )
            fun wheel(x: Int, y: Int = 77, rad: Float = 14f) {
                val p = Offset(x.toFloat(), y.toFloat())
                drawCircle(ink, rad, p)
                drawCircle(cream, rad * .58f, p)
                drawCircle(glass, rad * .32f, p)
            }
            fun shape(c: Color, vararg xy: Int) {
                val path = Path()
                path.moveTo(xy[0].toFloat(), xy[1].toFloat())
                for (i in 2 until xy.size step 2) path.lineTo(xy[i].toFloat(), xy[i + 1].toFloat())
                path.close()
                drawPath(path, c)
            }
            drawOval(ink.copy(alpha = .22f), Offset(12f, 85f), Size(236f, 9f))
            when (profile.type) {
                11 -> {
                    // Two articulated rail cars and an overhead current collector.
                    line(18, 6, 242, 6, cream, 2f)
                    line(105, 27, 83, 15)
                    line(83, 15, 113, 7)
                    line(99, 7, 130, 7)
                    panel(54, 24, 57, 7, glass)
                    line(6, 87, 254, 87, glass)
                    line(2, 94, 258, 94, glass)
                    for (x in listOf(44, 94, 166, 216)) wheel(x, 79, 8f)
                    for (x in 119..141 step 4) panel(x, 36, 3, 41, glass)
                    for (x in listOf(14, 142)) {
                        panel(x, 30, 104, 50, Color(0xffff796f), 10f)
                        panel(x, 34, 104, 25, ink, 6f)
                        for (i in 0..4) panel(x + 4 + i * 20, 37, 16, 19, Color(0xff608493))
                        panel(x, 60, 104, 6, cream)
                        panel(x + 42, 35, 20, 43, glass)
                        line(x + 52, 36, x + 52, 77, cream, 1f)
                    }
                    panel(234, 69, 10, 5, cream)
                }
                15 -> {
                    line(130, 68, 130, 91)
                    line(99, 91, 161, 91)
                    panel(108, 3, 44, 80, ink, 10f)
                    listOf(0xffff7869, 0xffffc654, 0xff51df94).forEachIndexed { i, v ->
                        drawCircle(Color(v), 9f, Offset(130f, 18f + i * 25f))
                    }
                    for (i in 0..1) for (angle in listOf(145f, -35f)) {
                        val r = 42f + i * 13f
                        drawArc(
                            glass,
                            angle,
                            70f,
                            false,
                            Offset(130 - r, 43 - r),
                            Size(r * 2, r * 2),
                            style = Stroke(3f),
                        )
                    }
                }
                6,
                7,
                8,
                9,
                10 -> {
                    val bus = profile.type == 6
                    panel(14, 16, 232, 64, if (bus) Color(0xff6aaff6) else Color(0xffffb365), 9f)
                    panel(15, 54, 230, 8, cream)
                    if (bus)
                        for (i in 0..7) panel(
                            20 + i * 28,
                            22,
                            23,
                            if (i == 2 || i == 6) 53 else 26,
                            glass,
                        )
                    else {
                        panel(17, 19, 155, 57, cream)
                        panel(197, 22, 43, 28, glass)
                    }
                    wheel(51)
                    wheel(206)
                }
                3,
                4 -> {
                    wheel(62, 68, 22f)
                    wheel(196, 68, 22f)
                    line(62, 68, 119, 68)
                    line(119, 68, 162, 36)
                    line(196, 68, 162, 24)
                    line(143, 22, 164, 22)
                    panel(75, 35, 46, 9, ink)
                    shape(Color(0xffe99464), 72, 42, 119, 44, 146, 30, 168, 41, 121, 67)
                }
                else -> {
                    val van = profile.length == 47 || model == "VW T7 Multivan"
                    val paint =
                        when (model) {
                            "VW Golf 8" -> Color(0xffffd260)
                            "VW ID.3" -> Color(0xff79bffc)
                            "Cupra Born" -> Color(0xffed835f)
                            else -> if (van) Color(0xffffcc65) else cream
                        }
                    val roof = if (van) 12 else if (model == "Cupra Born") 35 else 27
                    val rear = if (van) 22 else if (model == "VW Golf 8") 35 else 68
                    shape(
                        paint,
                        18,
                        80,
                        18,
                        49,
                        rear,
                        roof,
                        145,
                        roof,
                        197,
                        52,
                        233,
                        59,
                        245,
                        78,
                        237,
                        81,
                    )
                    shape(glass, 42, 50, rear + 8, roof + 6, 143, roof + 6, 181, 52)
                    line(108, roof + 2, 112, 53, paint, 5f)
                    line(110, 57, 114, 76, glass, 1f)
                    panel(18, 54, 22, 6, Color(0xffdc5558))
                    panel(213, 62, 20, 5, Color.White)
                    wheel(58)
                    wheel(201)
                }
            }
        }
    }
}
