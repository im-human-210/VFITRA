package com.asharabbas.vfitra.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import com.asharabbas.vfitra.data.ExerciseArt
import com.asharabbas.vfitra.data.MealArt
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Original vector-style exercise demonstrations. Each pose is drawn from real
// joint positions so the figure shows the movement, not a generic symbol.
// ---------------------------------------------------------------------------

private val Fig = Color(0xFFF0F3EC)
private val FigDim = Color(0xFF9FADA4)
private val ArtLime = Color(0xFFB8DE66)
private val ArtLimeCore = Color(0xFF9BD45A)
private val BgTop = Color(0xFF1E3025)
private val BgBottom = Color(0xFF0D1511)
private const val AW = 300f
private const val AH = 220f
private const val FLOOR = 181f

private data class P(val x: Float, val y: Float)
private fun p(x: Number, y: Number) = P(x.toFloat(), y.toFloat())
private fun P.lerp(q: P, t: Float) = P(x + (q.x - x) * t, y + (q.y - y) * t)
private fun P.off() = Offset(x, y)

private fun DrawScope.bone(points: List<P>, width: Float = 15f, color: Color = Fig) {
    if (points.size < 2) return
    val path = Path()
    path.moveTo(points[0].x, points[0].y)
    for (i in 1 until points.size) path.lineTo(points[i].x, points[i].y)
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.boneCurve(a: P, c: P, b: P, width: Float = 15f, color: Color = Fig) {
    val path = Path()
    path.moveTo(a.x, a.y)
    path.quadraticBezierTo(c.x, c.y, b.x, b.y)
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.head(at: P, r: Float = 14f, color: Color = Fig) {
    drawCircle(color, r, at.off())
}

private fun DrawScope.glow(at: P, accent: Color, radius: Float = 30f) {
    drawCircle(accent.copy(alpha = 0.16f), radius, at.off())
    drawCircle(accent.copy(alpha = 0.34f), radius * 0.62f, at.off(), style = Stroke(2.5f))
}

private fun DrawScope.arrow(from: P, to: P, color: Color, width: Float = 4.5f) {
    drawLine(color, from.off(), to.off(), strokeWidth = width, cap = StrokeCap.Round)
    val ang = atan2((to.y - from.y).toDouble(), (to.x - from.x).toDouble())
    val len = 10f
    for (d in listOf(2.55, -2.55)) {
        val a = ang + d
        drawLine(color, to.off(), Offset((to.x + len * cos(a)).toFloat(), (to.y + len * sin(a)).toFloat()), strokeWidth = width, cap = StrokeCap.Round)
    }
}

@Composable
fun ExerciseArtwork(
    art: ExerciseArt,
    modifier: Modifier = Modifier,
    animate: Boolean = false,
    accent: Color = ArtLime,
) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(BgTop, BgBottom)))
    ) {
        if (animate) {
            val transition = rememberInfiniteTransition(label = "exercise_demo")
            val phase by transition.animateFloat(
                initialValue = 0f, targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(1150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "phase",
            )
            ArtCanvas(art, phase, accent, Modifier.matchParentSize())
        } else {
            ArtCanvas(art, 0.4f, accent, Modifier.matchParentSize())
        }
    }
}

@Composable
private fun ArtCanvas(art: ExerciseArt, phase: Float, accent: Color, modifier: Modifier) {
    Canvas(modifier) {
        // Soft studio backdrop.
        drawCircle(accent.copy(alpha = 0.07f), radius = size.minDimension * 0.62f, center = Offset(size.width * 0.93f, size.height * 0.06f))
        drawCircle(Color.White.copy(alpha = 0.035f), radius = size.minDimension * 0.42f, center = Offset(size.width * 0.08f, size.height * 0.94f))
        drawLine(Color.White.copy(alpha = 0.05f), Offset(size.width * 0.62f, 0f), Offset(size.width * 0.92f, size.height * 0.5f), strokeWidth = 2f)
        drawLine(Color.White.copy(alpha = 0.05f), Offset(size.width * 0.72f, 0f), Offset(size.width, size.height * 0.48f), strokeWidth = 2f)

        val k = minOf(size.width / AW, size.height / AH)
        val ox = (size.width - AW * k) / 2f
        val oy = (size.height - AH * k) / 2f
        withTransform({
            translate(ox, oy)
            scale(k, k, Offset.Zero)
        }) {
            // Ground shadow and line.
            drawOval(Color.Black.copy(alpha = 0.24f), topLeft = Offset(48f, FLOOR - 2f), size = Size(204f, 11f))
            drawLine(Color.White.copy(alpha = 0.16f), Offset(26f, FLOOR + 4f), Offset(274f, FLOOR + 4f), strokeWidth = 2f, cap = StrokeCap.Round)
            drawPose(art, phase.coerceIn(0f, 1f), accent)
        }
    }
}

@Suppress("LongMethod", "CyclomaticComplexMethod")
private fun DrawScope.drawPose(art: ExerciseArt, t: Float, accent: Color) {
    when (art) {
        ExerciseArt.PUSHUP, ExerciseArt.WIDE_PUSHUP -> {
            val drop = t * 11f
            val foot = p(40, 174)
            val hip = p(104, 118 + drop)
            val shoulder = p(190, 102 + drop)
            val headP = p(215, 84 + drop)
            bone(listOf(foot, hip, shoulder), 16f)
            bone(listOf(hip, p(128, 143 + drop * 0.5f), p(190, 173)), 11f, FigDim)
            bone(listOf(shoulder, p(203, 138 + drop * 0.45f), p(211, 174)), 11f)
            head(headP)
            glow(p(176, 112 + drop), accent)
            arrow(p(56, 74), p(56 + 20f * t, 54), accent.copy(alpha = 0.8f))
            arrow(p(78, 90), p(78 + 20f * t, 70), accent.copy(alpha = 0.45f))
        }
        ExerciseArt.INCLINE_PUSHUP -> {
            val drop = t * 9f
            // Sturdy table / bed edge.
            bone(listOf(p(168, 140), p(270, 140)), 9f, FigDim)
            bone(listOf(p(182, 142), p(182, 179)), 6f, FigDim.copy(alpha = 0.8f))
            bone(listOf(p(256, 142), p(256, 179)), 6f, FigDim.copy(alpha = 0.8f))
            val foot = p(38, 176)
            val hip = p(92, 124)
            val shoulder = p(160, 98 + drop)
            bone(listOf(foot, hip, shoulder), 15f)
            bone(listOf(hip, p(112, 146), p(94, 176)), 10f, FigDim)
            bone(listOf(shoulder, p(176, 120 + drop * 0.4f), p(184, 139)), 11f)
            head(p(186, 87 + drop))
            glow(p(150, 104 + drop), accent)
        }
        ExerciseArt.KNEE_PUSHUP -> {
            val drop = t * 9f
            val knee = p(112, 175)
            val hip = p(118, 122 + drop)
            val shoulder = p(184, 104 + drop)
            bone(listOf(knee, hip, shoulder), 15f)
            bone(listOf(knee, p(78, 152), p(48, 142)), 10f, FigDim)
            bone(listOf(shoulder, p(194, 138 + drop * 0.45f), p(197, 175)), 11f)
            head(p(207, 94 + drop))
            glow(p(170, 112 + drop), accent)
        }
        ExerciseArt.PIKE_PUSHUP -> {
            val drop = t * 12f
            val foot = p(66, 175)
            val hip = p(142, 76 + drop * 0.35f)
            val shoulder = p(190, 108 + drop)
            bone(listOf(foot, hip, shoulder), 15f)
            bone(listOf(shoulder, p(207, 142), p(193, 175)), 11f)
            head(p(174, 134 + drop))
            glow(p(184, 104 + drop), accent, 26f)
            arrow(p(90, 104), p(108, 84), accent.copy(alpha = 0.7f))
        }
        ExerciseArt.SQUAT -> {
            val hip = p(150 + 24 * t, 106 + 34 * t)
            val knee = p(174 + 14 * t, 138 + 8 * t)
            val ankle = p(146, 174)
            val shoulder = p(148 + 8 * t, 72 + 20 * t)
            val headP = p(146 + 8 * t, 49 + 20 * t)
            bone(listOf(ankle, knee, hip, shoulder), 16f)
            bone(listOf(hip, p(168, 150 + 6 * t), p(179, 173)), 14f, FigDim)
            bone(listOf(shoulder, p(158 + 28 * t, 88 + 14 * t), p(166 + 42 * t, 94 + 4 * t)), 10f)
            bone(listOf(shoulder, p(174 + 26 * t, 91 + 10 * t), p(188 + 34 * t, 98 + 2 * t)), 9f, FigDim)
            head(headP)
            glow(p(142 + 14 * t, 112 + 26 * t), accent)
        }
        ExerciseArt.LUNGE -> {
            val drop = t * 15f
            val hip = p(148, 98 + drop)
            val shoulder = p(146, 68 + drop)
            val backToe = p(70, 174)
            val backKnee = p(106, 146 + drop * 0.35f)
            val frontKnee = p(190, 128 + drop * 0.72f)
            val frontAnkle = p(195, 174)
            bone(listOf(backToe, backKnee, hip, shoulder), 15f)
            bone(listOf(hip, frontKnee, frontAnkle), 16f)
            bone(listOf(shoulder, p(162, 92 + drop), p(172, 98 + drop)), 10f)
            bone(listOf(shoulder, p(130, 92 + drop), p(120, 98 + drop)), 9f, FigDim)
            head(p(145, 46 + drop))
            glow(p(168, 124 + drop * 0.72f), accent)
        }
        ExerciseArt.GLUTE_BRIDGE -> {
            val hip = p(138, 166 - 36 * t)
            val knee = p(184, 144 - 22 * t)
            val ankle = p(203, 174)
            bone(listOf(p(86, 164), hip, knee, ankle), 16f)
            bone(listOf(p(86, 164), p(116, 174)), 9f, FigDim)
            head(p(60, 154))
            glow(p(138, 142 - 24 * t), accent)
            arrow(p(140, 104), p(140, 82), accent.copy(alpha = 0.8f))
        }
        ExerciseArt.GLUTE_BRIDGE_MARCH -> {
            val hip = p(138, 132)
            val supportKnee = p(186, 130)
            val supportAnkle = p(204, 174)
            val liftKnee = p(184 - 8 * t, 130 - 38 * t)
            val liftAnkle = p(160 - 8 * t, 170 - 56 * t)
            bone(listOf(p(86, 164), hip), 16f)
            bone(listOf(hip, supportKnee, supportAnkle), 15f, FigDim)
            bone(listOf(hip, liftKnee, liftAnkle), 15f)
            bone(listOf(p(86, 164), p(116, 174)), 9f, FigDim)
            head(p(60, 154))
            glow(p(138, 128), accent)
        }
        ExerciseArt.PLANK -> {
            val lift = t * 2.5f
            val foot = p(42, 175)
            val hip = p(104, 128 - lift)
            val shoulder = p(184, 111 - lift)
            bone(listOf(foot, hip, shoulder), 16f)
            bone(listOf(shoulder, p(186, 160)), 11f)
            bone(listOf(p(186, 162), p(214, 174)), 11f)
            bone(listOf(hip, p(126, 152 - lift), p(104, 174)), 9f, FigDim)
            head(p(207, 102 - lift))
            glow(p(140, 128 - lift), accent)
        }
        ExerciseArt.SIDE_PLANK -> {
            val hipLift = 5f * t
            val foot = p(48, 175)
            val hip = p(104, 137 - hipLift)
            val shoulder = p(174, 110 - hipLift)
            val handTop = p(188 + 6 * t, 78 - 28 * t)
            bone(listOf(foot, hip, shoulder), 16f)
            bone(listOf(shoulder, p(172, 166), p(202, 176)), 11f)
            bone(listOf(shoulder, handTop), 10f, FigDim)
            head(p(198, 99 - hipLift))
            glow(p(128, 136 - hipLift), accent)
            arrow(p(210, 146), p(210, 122), accent.copy(alpha = 0.75f))
        }
        ExerciseArt.DEAD_BUG -> {
            val shoulder = p(84, 164)
            val hip = p(158, 166)
            val liftArm = p(84 - 40 * t, 116 + 26 * t)
            val liftKnee = p(178, 126).lerp(p(198, 150), t)
            val liftFoot = p(206, 114).lerp(p(236, 160), t)
            bone(listOf(shoulder, hip), 16f)
            bone(listOf(shoulder, liftArm), 10f)
            bone(listOf(hip, liftKnee, liftFoot), 13f)
            // Supporting bent leg.
            bone(listOf(hip, p(176, 130), p(184, 106)), 10f, FigDim)
            bone(listOf(shoulder, p(82, 130), p(64, 126)), 9f, FigDim)
            head(p(60, 158))
            glow(p(128, 154), accent)
        }
        ExerciseArt.BIRD_DOG -> {
            val hand = p(190, 175)
            val shoulder = p(174, 122)
            val hip = p(102, 124)
            val knee = p(100, 175)
            bone(listOf(hand, shoulder, hip), 16f)
            bone(listOf(hip, knee, p(70, 173)), 13f)
            bone(listOf(shoulder, p(172 + 66 * t, 122 - 6 * t)), 10f)
            bone(listOf(hip, p(102 - 62 * t, 124 - 6 * t)), 13f)
            head(p(195, 109))
            glow(p(140, 116), accent)
        }
        ExerciseArt.SUPERMAN -> {
            val lift = 14f * t
            val shoulder = p(92, 156 - lift * 0.55f)
            val hip = p(168, 156 - lift * 0.3f)
            bone(listOf(p(30, 142 - lift * 1.15f), p(62, 148 - lift * 0.85f), shoulder, hip), 15f)
            bone(listOf(hip, p(208, 154 - lift * 0.5f), p(250, 144 - lift * 1.1f)), 15f)
            bone(listOf(shoulder, p(84, 128 - lift * 0.8f), p(60, 120 - lift)), 9f, FigDim)
            head(p(68, 142 - lift))
            glow(p(132, 146 - lift * 0.4f), accent)
        }
        ExerciseArt.MOUNTAIN_CLIMBER -> {
            val hand = p(202, 175)
            val shoulder = p(178, 122)
            val hip = p(102, 128)
            val backKnee = p(72, 148)
            val backFoot = p(42, 174)
            val frontKnee = p(148 + 14 * t, 144 - 10 * t)
            val frontFoot = p(164 - 22 * t, 175)
            bone(listOf(hand, shoulder, hip, backKnee, backFoot), 15f)
            bone(listOf(shoulder, p(192, 150), hand), 11f)
            bone(listOf(hip, frontKnee, frontFoot), 13f, FigLimeTint)
            head(p(201, 108))
            glow(p(130, 132), accent)
        }
        ExerciseArt.CALF_RAISE -> {
            val heel = p(154, 165 - 11 * t)
            val toe = p(180, 176)
            bone(listOf(p(148, 58), p(144, 110), p(150, 144), heel), 16f)
            bone(listOf(heel, toe), 10f)
            head(p(148, 45))
            bone(listOf(p(164, 78), p(170, 104), p(174, 125)), 9f, FigDim)
            arrow(p(202, 158), p(202, 122), accent)
            arrow(p(220, 158), p(220, 134), accent.copy(alpha = 0.65f))
            glow(p(154, 146), accent, 22f)
        }
        ExerciseArt.WALL_SIT -> {
            // Wall
            drawLine(FigDim.copy(alpha = 0.55f), Offset(60f, 54f), Offset(60f, FLOOR), strokeWidth = 9f, cap = StrokeCap.Round)
            drawLine(FigDim.copy(alpha = 0.25f), Offset(48f, 54f), Offset(60f, 54f), strokeWidth = 3f)
            drawLine(FigDim.copy(alpha = 0.25f), Offset(36f, 64f), Offset(60f, 64f), strokeWidth = 3f)
            val shoulder = p(94, 100)
            val hip = p(98, 128)
            bone(listOf(shoulder, hip, p(158, 128), p(160, 176)), 17f)
            bone(listOf(p(160, 177), p(180, 177)), 10f)
            bone(listOf(shoulder, p(120, 112), p(148, 100)), 10f)
            head(p(96, 78))
            glow(p(130, 128), accent)
            arrow(p(208, 108), p(208, 146), accent.copy(alpha = 0.7f))
        }
        ExerciseArt.SCAPULAR -> {
            val drop = t * 8f
            val foot = p(40, 174)
            val hip = p(98, 128)
            val shoulder = p(178, 114 + drop * 0.7f)
            bone(listOf(foot, hip, shoulder), 16f)
            bone(listOf(shoulder, p(188, 146), p(192, 174)), 12f)
            bone(listOf(hip, p(122, 150), p(104, 174)), 9f, FigDim)
            head(p(204, 105 + drop * 0.7f))
            glow(p(160, 112 + drop * 0.4f), accent, 25f)
            arrow(p(152, 142), p(152, 126 + 4 * t), accent.copy(alpha = 0.8f))
        }
        ExerciseArt.JUMPING_JACK -> {
            val handL = p(122, 134).lerp(p(86, 28), t)
            val elbowL = p(130, 102).lerp(p(112, 68), t)
            val handR = p(178, 134).lerp(p(214, 28), t)
            val elbowR = p(170, 102).lerp(p(188, 68), t)
            val kneeL = p(143, 144).lerp(p(124, 146), t)
            val footL = p(145, 175).lerp(p(104, 175), t)
            val kneeR = p(157, 144).lerp(p(176, 146), t)
            val footR = p(165, 175).lerp(p(196, 175), t)
            glow(p(150, 112), accent, 44f)
            bone(listOf(p(150, 74), p(150, 112)), 17f)
            bone(listOf(p(150, 112), kneeL, footL), 14f)
            bone(listOf(p(150, 112), kneeR, footR), 14f)
            bone(listOf(p(134, 80), elbowL, handL), 10f)
            bone(listOf(p(166, 80), elbowR, handR), 10f)
            head(p(150, 52))
        }
        ExerciseArt.HIGH_KNEES -> {
            val kneeLift = p(178, 130).lerp(p(180, 102), t)
            val footLift = p(164, 166).lerp(p(158, 122), t)
            bone(listOf(p(150, 74), p(150, 112)), 17f)
            bone(listOf(p(150, 112), p(158, 144), p(162, 175)), 14f)
            bone(listOf(p(150, 112), kneeLift, footLift), 14f, FigLimeTint)
            bone(listOf(p(134, 80), p(124, 98), p(132, 78 + 22 * t)), 10f)
            bone(listOf(p(166, 80), p(178, 98), p(170, 120 - 22 * t)), 10f, FigDim)
            head(p(150, 52))
            glow(p(158, 112), accent, 28f)
            arrow(p(220, 152), p(220, 122), accent.copy(alpha = 0.7f))
        }
        ExerciseArt.CHAIR_DIP -> {
            // Sturdy chair
            drawRoundRect(FigDim, topLeft = Offset(132f, 130f), size = Size(108f, 12f), cornerRadius = CornerRadius(5f))
            drawLine(FigDim.copy(alpha = 0.85f), Offset(226f, 140f), Offset(226f, 178f), strokeWidth = 8f, cap = StrokeCap.Round)
            drawLine(FigDim.copy(alpha = 0.85f), Offset(146f, 140f), Offset(146f, 178f), strokeWidth = 8f, cap = StrokeCap.Round)
            val drop = t * 13f
            val shoulder = p(108, 86 + drop)
            val hip = p(122, 122 + drop)
            val knee = p(176, 124 + drop * 0.35f)
            bone(listOf(shoulder, hip, knee, p(186, 176)), 16f)
            bone(listOf(shoulder, p(146, 104 + drop * 0.8f), p(169, 132)), 11f)
            head(p(101, 70 + drop))
            glow(p(146, 102 + drop * 0.8f), accent, 24f)
        }
        ExerciseArt.CAT_COW -> {
            val hip = p(102, 126)
            val shoulder = p(172, 126)
            val control = p(137, 148 - 52 * t)
            boneCurve(hip, control, shoulder, 16f)
            bone(listOf(p(194, 175), p(184, 150), shoulder), 12f)
            bone(listOf(hip, p(100, 175), p(68, 174)), 13f)
            head(p(196, 110 - 5 * t))
            glow(p(137, 130 - 18 * t), accent, 25f)
            arrow(p(64, 96), p(84, 96 + 24 * (t - 0.5f)), accent.copy(alpha = 0.7f))
        }
        ExerciseArt.HIP_STRETCH -> {
            val shift = t * 7f
            val hip = p(112 + shift, 128)
            val shoulder = p(120 + shift, 86)
            bone(listOf(p(64, 176), p(92, 175), p(112 + shift, 128), shoulder), 16f)
            bone(listOf(p(112 + shift, 128), p(184, 128), p(190, 175)), 16f)
            bone(listOf(p(190, 176), p(208, 176)), 10f)
            bone(listOf(shoulder, p(140 + shift, 104), p(144 + shift, 122)), 10f)
            head(p(124 + shift, 64))
            glow(p(140, 128), accent, 26f)
            arrow(p(150, 82), p(168, 82), accent.copy(alpha = 0.8f))
        }
        ExerciseArt.HAMSTRING_STRETCH -> {
            val hip = p(156, 112)
            val shoulder = p(162, 86).lerp(p(194, 74), t)
            val armHand = p(176, 116).lerp(p(222, 120), t)
            bone(listOf(p(164, 176), p(162, 146), hip), 15f, FigDim)
            bone(listOf(hip, p(186, 140), p(214, 175)), 16f)
            bone(listOf(p(214, 175), p(230, 164)), 10f)
            bone(listOf(hip, shoulder, p(166, 66).lerp(p(198, 54), t)), 15f)
            bone(listOf(shoulder, armHand), 10f)
            head(p(170, 64).lerp(p(202, 52), t))
            glow(p(184, 136), accent, 24f)
            arrow(p(236, 150), p(244, 128), accent.copy(alpha = 0.7f))
        }
        ExerciseArt.SHOULDER_ROLL -> {
            bone(listOf(p(128, 100), p(130, 148), p(170, 148), p(172, 100)), 18f)
            bone(listOf(p(118, 96), p(184, 96)), 16f)
            bone(listOf(p(116, 98), p(110, 128), p(108, 154)), 10f)
            bone(listOf(p(186, 98), p(192, 128), p(194, 154)), 10f)
            bone(listOf(p(150, 92), p(150, 78)), 12f)
            head(p(150, 62))
            for (cx in listOf(108f, 192f)) {
                drawArc(
                    accent.copy(alpha = 0.85f), startAngle = -70f + t * 160f, sweepAngle = 210f, useCenter = false,
                    topLeft = Offset(cx - 22f, 98f - 22f), size = Size(44f, 44f),
                    style = Stroke(4.5f, cap = StrokeCap.Round),
                )
            }
            glow(p(150, 98), accent, 26f)
        }
        ExerciseArt.BEAR_CRAWL -> {
            val hand = p(200 + 10 * t, 175)
            val shoulder = p(176, 122 - 2 * t)
            val hip = p(104, 122 - 2 * t)
            val knee = p(126, 158 - 2 * t)
            val foot = p(88 - 10 * t, 170)
            bone(listOf(hand, shoulder, hip), 16f)
            bone(listOf(hip, knee, foot), 13f)
            bone(listOf(shoulder, p(192, 150), hand), 11f)
            bone(listOf(hip, p(114, 148), p(106, 174)), 10f, FigDim)
            head(p(200, 108 - 2 * t))
            glow(p(138, 122), accent)
            arrow(p(62, 142), p(46, 142), accent.copy(alpha = 0.7f))
        }
        ExerciseArt.BURPEE -> {
            val lift = t * 7f
            val hand = p(194, 175)
            val shoulder = p(172, 122 - lift)
            val hip = p(102, 130 - lift)
            bone(listOf(hand, shoulder, hip), 16f)
            bone(listOf(hip, p(92, 162 - lift * 0.5f), p(46, 175)), 14f)
            bone(listOf(shoulder, p(188, 148 - lift * 0.5f), hand), 11f)
            bone(listOf(hip, p(122, 152 - lift * 0.6f), p(112, 174)), 10f, FigDim)
            head(p(198, 110 - lift))
            glow(p(144, 124 - lift), accent)
            arrow(p(246, 146), p(246, 104), accent.copy(alpha = 0.8f))
            arrow(p(262, 146), p(262, 118), accent.copy(alpha = 0.5f))
        }
    }
}

private val FigLimeTint = Color(0xFFE4F3C8)

// ---------------------------------------------------------------------------
// Meal illustrations: warm top-down plates with recognizable home foods.
// ---------------------------------------------------------------------------

private val Plate = Color(0xFFFCF8F0)
private val PlateRim = Color(0xFFE8DDCB)
private val RiceC = Color(0xFFF3EEE1)
private val DalC = Color(0xFFD99A3E)
private val CurryC = Color(0xFFC36A33)
private val RotiC = Color(0xFFD9AE72)
private val Greens = Color(0xFF6F9A4C)
private val TomatoC = Color(0xFFD8573F)
private val YellowC = Color(0xFFF0C14B)
private val BrownC = Color(0xFF8B5E3C)
private val BerryC = Color(0xFFB0415A)

@Composable
fun MealArtwork(art: MealArt, modifier: Modifier = Modifier) {
    Box(modifier = modifier.clip(RoundedCornerShape(20.dp))) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.linearGradient(listOf(Color(0xFFF7EFE1), Color(0xFFEADBC4))))
            drawCircle(Color.White.copy(alpha = 0.28f), radius = size.minDimension * 0.46f, center = Offset(size.width * 0.9f, size.height * 0.08f))
            drawCircle(Color(0xFFB88A5A).copy(alpha = 0.08f), radius = size.minDimension * 0.34f, center = Offset(size.width * 0.06f, size.height * 0.96f))
            val k = minOf(size.width / AW, size.height / AH)
            withTransform({
                translate((size.width - AW * k) / 2f, (size.height - AH * k) / 2f)
                scale(k, k, Offset.Zero)
            }) {
                // Plate shadow and ceramic plate.
                drawCircle(Color(0xFF5A3C22).copy(alpha = 0.13f), 82f, Offset(154f, 116f))
                drawCircle(Plate, 80f, Offset(150f, 111f))
                drawCircle(PlateRim, 67f, Offset(150f, 111f), style = Stroke(2.5f))
                drawMeal(art)
            }
        }
    }
}

private fun DrawScope.dotC(x: Float, y: Float, r: Float, c: Color) = drawCircle(c, r, Offset(x, y))
private fun DrawScope.ringC(x: Float, y: Float, r: Float, c: Color, w: Float = 3f) = drawCircle(c, r, Offset(x, y), style = Stroke(w))
private fun DrawScope.leaf(x: Float, y: Float, c: Color = Greens, s: Float = 1f) {
    drawOval(c, topLeft = Offset(x - 9 * s, y - 4 * s), size = Size(18 * s, 8 * s))
}

private fun DrawScope.drawMeal(art: MealArt) {
    when (art) {
        MealArt.DAL_RICE -> {
            dotC(126f, 108f, 39f, RiceC)
            ringC(126f, 108f, 39f, Color(0xFFE3DBCB), 2f)
            dotC(189f, 119f, 33f, Color(0xFFB77A2E))
            dotC(189f, 117f, 28f, DalC)
            dotC(182f, 112f, 3.5f, Color(0xFFF4D87A)); dotC(195f, 124f, 3.5f, Color(0xFFF4D87A)); dotC(188f, 126f, 3f, Greens)
            leaf(84f, 86f, Greens, 0.9f); leaf(204f, 82f, Greens, 0.8f)
            for ((i, c) in listOf(TomatoC, YellowC, Greens).withIndex()) dotC(90f + i * 12f, 142f, 6f, c)
        }
        MealArt.RICE_BOWL -> {
            dotC(150f, 112f, 54f, RiceC)
            ringC(150f, 112f, 54f, Color(0xFFE3DBCB), 2.5f)
            for ((x, y, c) in listOf(Triple(128f, 96f, Greens), Triple(160f, 100f, YellowC), Triple(146f, 126f, TomatoC), Triple(172f, 126f, Greens), Triple(118f, 124f, Color(0xFFE0A04B)))) dotC(x, y, 7f, c)
            leaf(200f, 146f, Greens, 1f); dotC(96f, 82f, 5f, TomatoC)
        }
        MealArt.CHICKEN_ROTI -> {
            dotC(124f, 108f, 43f, Color(0xFFC89B60))
            dotC(124f, 108f, 39f, RotiC)
            for ((x, y) in listOf(112f to 98f, 134f to 112f, 122f to 126f, 140f to 94f, 104f to 118f)) dotC(x, y, 2.3f, Color(0xFFB98A52))
            dotC(193f, 121f, 35f, Color(0xFF9E5426))
            dotC(193f, 118f, 30f, CurryC)
            dotC(186f, 112f, 7f, Color(0xFFE2A16B)); dotC(200f, 122f, 6f, Color(0xFFE2A16B)); dotC(188f, 126f, 4f, Greens); dotC(202f, 108f, 3f, TomatoC)
            leaf(82f, 146f, Greens, 1f)
        }
        MealArt.OMELETTE -> {
            drawOval(YellowC, topLeft = Offset(98f, 80f), size = Size(112f, 72f))
            drawOval(Color(0xFFF6D06B), topLeft = Offset(110f, 88f), size = Size(86f, 52f))
            for ((x, y) in listOf(122f to 102f, 142f to 116f, 168f to 100f, 180f to 120f, 138f to 94f, 154f to 128f)) dotC(x, y, 3.2f, Greens)
            dotC(128f, 122f, 4f, TomatoC); dotC(166f, 88f, 4f, TomatoC); dotC(186f, 108f, 3.5f, TomatoC)
            dotC(214f, 126f, 21f, Color(0xFFC89B60)); dotC(214f, 126f, 18f, RotiC)
            leaf(88f, 84f, Greens, 0.9f)
        }
        MealArt.EGG_TOAST -> {
            drawRoundRect(Color(0xFFB98652), topLeft = Offset(96f, 80f), size = Size(98f, 76f), cornerRadius = CornerRadius(12f))
            drawRoundRect(Color(0xFFF1E2C4), topLeft = Offset(103f, 87f), size = Size(84f, 62f), cornerRadius = CornerRadius(8f))
            drawOval(Plate, topLeft = Offset(112f, 92f), size = Size(66f, 52f))
            dotC(145f, 118f, 15f, Color(0xFFF2B93E))
            dotC(141f, 114f, 3f, Color(0xFFFFD978))
            leaf(204f, 94f, Greens, 0.9f); leaf(208f, 136f, Greens, 0.8f); dotC(88f, 138f, 6f, TomatoC)
        }
        MealArt.OATS -> {
            dotC(150f, 120f, 52f, Color(0xFFB98E5F))
            dotC(150f, 115f, 47f, Color(0xFFE6CFA6))
            ringC(150f, 115f, 47f, Color(0xFFD4B584), 2.5f)
            for ((x, y, c) in listOf(Triple(130f, 104f, Color(0xFFF4E6A4)), Triple(164f, 100f, Color(0xFFF4E6A4)), Triple(150f, 124f, BrownC), Triple(134f, 126f, BrownC), Triple(176f, 122f, BerryC), Triple(112f, 118f, BerryC))) dotC(x, y, 8f, c)
            leaf(190f, 80f, Greens, 0.9f)
        }
        MealArt.YOGURT_BOWL -> {
            dotC(150f, 114f, 53f, Color(0xFFE9E0D0))
            dotC(150f, 110f, 49f, Color(0xFFFFFBF1))
            ringC(150f, 110f, 49f, Color(0xFFEFE8DA), 2f)
            for ((x, y, c) in listOf(Triple(128f, 100f, BerryC), Triple(146f, 92f, Color(0xFF7A4A93)), Triple(168f, 106f, BerryC), Triple(154f, 122f, Color(0xFFE0A04B)), Triple(130f, 124f, Color(0xFF7A4A93)), Triple(178f, 128f, Color(0xFFF3C557)))) dotC(x, y, 8f, c)
            leaf(158f, 90f, Greens, 0.8f)
        }
        MealArt.FRUIT -> {
            dotC(128f, 102f, 28f, Color(0xFFD9483F)); dotC(121f, 94f, 9f, Color(0xFFE97566).copy(alpha = 0.75f))
            drawArc(YellowC, startAngle = 200f, sweepAngle = 150f, useCenter = false, topLeft = Offset(152f, 80f), size = Size(52f, 70f), style = Stroke(12f, cap = StrokeCap.Round))
            for ((x, y) in listOf(176f to 132f, 190f to 128f, 168f to 144f, 184f to 146f, 198f to 140f)) dotC(x, y, 7f, Color(0xFF8DB255))
            drawArc(Color(0xFFF2A03D), startAngle = 120f, sweepAngle = 120f, useCenter = true, topLeft = Offset(102f, 126f), size = Size(30f, 30f))
            leaf(134f, 72f, Greens, 1f)
        }
        MealArt.FISH_RICE -> {
            dotC(120f, 116f, 38f, RiceC); ringC(120f, 116f, 38f, Color(0xFFE3DBCB), 2f)
            drawOval(Color(0xFFB85E34), topLeft = Offset(160f, 82f), size = Size(68f, 42f))
            drawOval(Color(0xFFE68D5C), topLeft = Offset(164f, 86f), size = Size(58f, 33f))
            for (i in 0..2) drawLine(Color(0xFFFFC79B), Offset(180f + i * 11f, 88f), Offset(176f + i * 11f, 116f), strokeWidth = 2.5f, cap = StrokeCap.Round)
            drawArc(YellowC, startAngle = 160f, sweepAngle = 120f, useCenter = true, topLeft = Offset(192f, 126f), size = Size(34f, 34f))
            leaf(90f, 82f, Greens, 0.9f); leaf(206f, 78f, Greens, 0.8f)
        }
        MealArt.VEG_CURRY -> {
            dotC(142f, 116f, 46f, Color(0xFF9F5228)); dotC(142f, 111f, 41f, Color(0xFFCB7B38))
            for ((x, y, c) in listOf(Triple(126f, 98f, Greens), Triple(152f, 102f, YellowC), Triple(136f, 122f, Color(0xFFE7A35B)), Triple(162f, 126f, Greens), Triple(118f, 122f, TomatoC))) dotC(x, y, 8f, c)
            ringC(142f, 111f, 41f, Color(0xFFB06A31), 2.5f)
            dotC(214f, 126f, 24f, Color(0xFFC89B60)); dotC(214f, 126f, 21f, RotiC); dotC(210f, 122f, 2.2f, Color(0xFFB98A52))
            leaf(96f, 76f, Greens, 0.8f)
        }
        MealArt.VEGETABLE -> {
            dotC(128f, 104f, 24f, Color(0xFF4F7E3C)); dotC(128f, 104f, 16f, Color(0xFF79A85D))
            for ((x, y, c) in listOf(Triple(174f, 98f, TomatoC), Triple(186f, 116f, Color(0xFFE7A33E)), Triple(162f, 128f, YellowC), Triple(180f, 138f, Greens), Triple(114f, 136f, Color(0xFFE7A33E)), Triple(146f, 92f, TomatoC))) dotC(x, y, 11f, c)
            dotC(202f, 88f, 4f, Greens); dotC(96f, 92f, 4f, Greens)
        }
        MealArt.CHANA, MealArt.ROASTED_CHANA -> {
            dotC(150f, 120f, 52f, Color(0xFFB98A54)); dotC(150f, 116f, 47f, Color(0xFFE3BE7D))
            ringC(150f, 116f, 47f, Color(0xFFC99B61), 2.5f)
            for ((x, y) in listOf(134f to 102f, 150f to 98f, 166f to 104f, 128f to 118f, 146f to 116f, 164f to 120f, 180f to 112f, 138f to 132f, 156f to 134f, 172f to 132f, 148f to 148f)) {
                dotC(x, y, 7.5f, Color(0xFFF0D293)); dotC(x - 2f, y - 2f, 2.5f, Color(0xFFFBEDC8))
            }
            drawArc(YellowC, startAngle = 160f, sweepAngle = 120f, useCenter = true, topLeft = Offset(86f, 132f), size = Size(28f, 28f))
            leaf(204f, 82f, Greens, 1f); leaf(190f, 158f, Greens, 0.9f)
        }
        MealArt.NUTS -> {
            dotC(150f, 122f, 45f, Color(0xFFB98A54)); dotC(150f, 118f, 40f, Color(0xFFD8B083))
            for ((x, y, r) in listOf(Triple(132f, 108f, -25f), Triple(156f, 102f, 20f), Triple(172f, 118f, 60f), Triple(142f, 126f, 15f), Triple(162f, 132f, -30f), Triple(124f, 124f, 70f))) {
                rotate(r, Offset(x, y)) { drawOval(BrownC, topLeft = Offset(x - 11f, y - 6f), size = Size(22f, 12f)) }
            }
            leaf(200f, 86f, Greens, 0.9f); dotC(100f, 94f, 5f, BerryC)
        }
        MealArt.ROTI -> {
            dotC(118f, 108f, 44f, Color(0xFFC89B60)); dotC(118f, 108f, 40f, RotiC)
            for ((x, y) in listOf(104f to 96f, 128f to 112f, 116f to 128f, 134f to 94f)) dotC(x, y, 2.4f, Color(0xFFB98A52))
            dotC(190f, 122f, 34f, Color(0xFFB77A2E)); dotC(190f, 119f, 29f, DalC)
            dotC(184f, 114f, 3.5f, Color(0xFFF4D87A)); dotC(196f, 124f, 3.5f, Color(0xFFF4D87A)); dotC(190f, 128f, 3f, Greens)
            leaf(90f, 148f, Greens, 0.9f); leaf(204f, 80f, Greens, 0.8f)
        }
        MealArt.MILK -> {
            drawRoundRect(Color(0xFFDDE8EC), topLeft = Offset(118f, 56f), size = Size(64f, 110f), cornerRadius = CornerRadius(12f))
            drawRoundRect(Color(0xFFFFFCF4), topLeft = Offset(123f, 68f), size = Size(54f, 92f), cornerRadius = CornerRadius(8f))
            drawLine(Color(0xFFF4EFE4), Offset(128f, 82f), Offset(128f, 146f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawArc(Greens, startAngle = 250f, sweepAngle = 55f, useCenter = false, topLeft = Offset(156f, 28f), size = Size(40f, 64f), style = Stroke(7f, cap = StrokeCap.Round))
            for ((x, y) in listOf(206f to 142f, 218f to 134f, 226f to 146f)) dotC(x, y, 7f, BrownC)
            leaf(98f, 84f, Greens, 0.9f)
        }
    }
}
