package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ToyBlue
import com.example.ui.theme.ToyGreen
import com.example.ui.theme.ToyOrange
import com.example.ui.theme.ToyPurple
import com.example.ui.theme.ToyRed
import com.example.ui.theme.ToyYellow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ToyShapeType(val labelTr: String, val genitiveTr: String) {
    CUBE("Küp", "küpü"),
    SPHERE("Küre", "küreyi"),
    PYRAMID("Piramit", "piramidi"),
    CYLINDER("Silindir", "silindiri"),
    STAR("Yıldız", "yıldızı"),
    HEART("Kalp", "kalbi")
}

enum class ToyColorType(val labelTr: String, val color: Color) {
    RED("Kırmızı", ToyRed),
    BLUE("Mavi", ToyBlue),
    YELLOW("Sarı", ToyYellow),
    GREEN("Yeşil", ToyGreen),
    ORANGE("Turuncu", ToyOrange),
    PURPLE("Mor", ToyPurple)
}

private fun Color.lighten(amount: Float): Color = Color(
    red = (red + (1f - red) * amount).coerceIn(0f, 1f),
    green = (green + (1f - green) * amount).coerceIn(0f, 1f),
    blue = (blue + (1f - blue) * amount).coerceIn(0f, 1f),
    alpha = alpha
)

private fun Color.darken(amount: Float): Color = Color(
    red = (red * (1f - amount)).coerceIn(0f, 1f),
    green = (green * (1f - amount)).coerceIn(0f, 1f),
    blue = (blue * (1f - amount)).coerceIn(0f, 1f),
    alpha = alpha
)

@Composable
fun ToyShape3D(
    shapeType: ToyShapeType,
    baseColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 110.dp,
    showFace: Boolean = true,
    isSilhouette: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        val effectiveColor = if (isSilhouette) Color(0xFFD9D1C5) else baseColor

        // Ground contact shadow
        drawOval(
            color = Color.Black.copy(alpha = if (isSilhouette) 0.08f else 0.16f),
            topLeft = Offset(w * 0.18f, h * 0.80f),
            size = Size(w * 0.64f, h * 0.12f)
        )

        when (shapeType) {
            ToyShapeType.CUBE -> draw3DCube(cx, cy, w * 0.68f, effectiveColor)
            ToyShapeType.SPHERE -> draw3DSphere(cx, cy, w * 0.36f, effectiveColor)
            ToyShapeType.PYRAMID -> draw3DPyramid(cx, cy, w * 0.72f, effectiveColor)
            ToyShapeType.CYLINDER -> draw3DCylinder(cx, cy, w * 0.56f, h * 0.58f, effectiveColor)
            ToyShapeType.STAR -> draw3DStar(cx, cy, w * 0.40f, effectiveColor)
            ToyShapeType.HEART -> draw3DHeart(cx, cy, w * 0.74f, effectiveColor)
        }

        if (showFace && !isSilhouette) {
            val faceY = when (shapeType) {
                ToyShapeType.CUBE -> cy + h * 0.05f
                ToyShapeType.PYRAMID -> cy + h * 0.10f
                ToyShapeType.CYLINDER -> cy + h * 0.03f
                ToyShapeType.HEART -> cy - h * 0.02f
                else -> cy
            }
            val faceX = if (shapeType == ToyShapeType.CUBE) cx - w * 0.06f else cx
            drawKawaiiFace(center = Offset(faceX, faceY), scale = w / 120f)
        }
    }
}

private fun DrawScope.draw3DCube(cx: Float, cy: Float, s: Float, base: Color) {
    val half = s / 2f
    val dx = s * 0.28f
    val dy = s * 0.22f

    // Top face
    val top = Path().apply {
        moveTo(cx - half + dx * 0.2f, cy - half + dy * 0.45f)
        lineTo(cx + half * 0.15f + dx, cy - half - dy * 0.35f)
        lineTo(cx + half + dx * 0.1f, cy - half + dy * 0.4f)
        lineTo(cx + half * 0.1f, cy - half + dy * 1.25f)
        close()
    }
    drawPath(top, color = base.lighten(0.28f))

    // Left front face
    val left = Path().apply {
        moveTo(cx - half + dx * 0.2f, cy - half + dy * 0.45f)
        lineTo(cx + half * 0.1f, cy - half + dy * 1.25f)
        lineTo(cx + half * 0.1f, cy + half * 0.92f)
        lineTo(cx - half + dx * 0.2f, cy + half * 0.55f)
        close()
    }
    drawPath(left, color = base)

    // Right shaded face
    val right = Path().apply {
        moveTo(cx + half * 0.1f, cy - half + dy * 1.25f)
        lineTo(cx + half + dx * 0.1f, cy - half + dy * 0.4f)
        lineTo(cx + half + dx * 0.1f, cy + half * 0.50f)
        lineTo(cx + half * 0.1f, cy + half * 0.92f)
        close()
    }
    drawPath(right, color = base.darken(0.22f))

    // Soft glossy bevel highlight
    drawPath(
        top,
        color = Color.White.copy(alpha = 0.28f),
        style = Stroke(width = 3f, join = StrokeJoin.Round, cap = StrokeCap.Round)
    )
    drawLine(
        color = Color.White.copy(alpha = 0.45f),
        start = Offset(cx - half * 0.65f, cy - half * 0.35f),
        end = Offset(cx - half * 0.2f, cy - half * 0.05f),
        strokeWidth = 6f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.draw3DSphere(cx: Float, cy: Float, radius: Float, base: Color) {
    val brush = Brush.radialGradient(
        colors = listOf(base.lighten(0.45f), base, base.darken(0.28f)),
        center = Offset(cx - radius * 0.35f, cy - radius * 0.38f),
        radius = radius * 1.65f
    )
    drawCircle(brush = brush, radius = radius, center = Offset(cx, cy - radius * 0.08f))
    // Specular highlight
    drawOval(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(cx - radius * 0.52f, cy - radius * 0.68f),
        size = Size(radius * 0.42f, radius * 0.26f)
    )
}

private fun DrawScope.draw3DPyramid(cx: Float, cy: Float, s: Float, base: Color) {
    val apex = Offset(cx, cy - s * 0.48f)
    val leftBase = Offset(cx - s * 0.48f, cy + s * 0.24f)
    val frontBase = Offset(cx + s * 0.04f, cy + s * 0.44f)
    val rightBase = Offset(cx + s * 0.48f, cy + s * 0.20f)

    // Left sunlit face
    val left = Path().apply {
        moveTo(apex.x, apex.y)
        lineTo(frontBase.x, frontBase.y)
        lineTo(leftBase.x, leftBase.y)
        close()
    }
    drawPath(left, color = base.lighten(0.10f))

    // Right shaded face
    val right = Path().apply {
        moveTo(apex.x, apex.y)
        lineTo(rightBase.x, rightBase.y)
        lineTo(frontBase.x, frontBase.y)
        close()
    }
    drawPath(right, color = base.darken(0.22f))

    // Specular ridge
    drawLine(
        color = Color.White.copy(alpha = 0.45f),
        start = Offset(apex.x, apex.y + 8f),
        end = Offset(frontBase.x, frontBase.y - 10f),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.draw3DCylinder(cx: Float, cy: Float, w: Float, h: Float, base: Color) {
    val left = cx - w / 2f
    val top = cy - h * 0.44f
    val ovalH = w * 0.34f

    val bodyBrush = Brush.horizontalGradient(
        colors = listOf(base.darken(0.12f), base.lighten(0.18f), base, base.darken(0.26f)),
        startX = left,
        endX = left + w
    )
    // Body
    drawRoundRect(
        brush = bodyBrush,
        topLeft = Offset(left, top + ovalH / 2f),
        size = Size(w, h - ovalH),
        cornerRadius = CornerRadius(w * 0.1f, w * 0.1f)
    )
    // Bottom cap
    drawOval(
        brush = bodyBrush,
        topLeft = Offset(left, top + h - ovalH),
        size = Size(w, ovalH)
    )
    // Top cap
    drawOval(
        color = base.lighten(0.32f),
        topLeft = Offset(left, top),
        size = Size(w, ovalH)
    )
    // Glossy stripe
    drawOval(
        color = Color.White.copy(alpha = 0.42f),
        topLeft = Offset(left + w * 0.18f, top + ovalH * 0.25f),
        size = Size(w * 0.38f, ovalH * 0.32f)
    )
}

private fun DrawScope.draw3DStar(cx: Float, cy: Float, outerR: Float, base: Color) {
    val innerR = outerR * 0.50f
    val depth = outerR * 0.18f

    fun buildStar(offsetY: Float): Path {
        val path = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = (i * PI / 5.0) - PI / 2.0
            val x = cx + (cos(angle) * r).toFloat()
            val y = cy + offsetY + (sin(angle) * r).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }

    // Extruded back depth
    drawPath(buildStar(depth), color = base.darken(0.28f))
    // Rounded stroke border for chunky clay feel
    val front = buildStar(-depth * 0.25f)
    drawPath(
        front,
        brush = Brush.verticalGradient(
            colors = listOf(base.lighten(0.3f), base, base.darken(0.08f))
        )
    )
    drawPath(
        front,
        color = base.lighten(0.18f),
        style = Stroke(width = outerR * 0.14f, join = StrokeJoin.Round, cap = StrokeCap.Round)
    )
}

private fun DrawScope.draw3DHeart(cx: Float, cy: Float, s: Float, base: Color) {
    fun buildHeart(offsetY: Float): Path {
        return Path().apply {
            val topY = cy + offsetY - s * 0.12f
            val bottomY = cy + offsetY + s * 0.42f
            moveTo(cx, bottomY)
            cubicTo(
                cx - s * 0.56f, cy + offsetY + s * 0.12f,
                cx - s * 0.52f, cy + offsetY - s * 0.44f,
                cx, topY
            )
            cubicTo(
                cx + s * 0.52f, cy + offsetY - s * 0.44f,
                cx + s * 0.56f, cy + offsetY + s * 0.12f,
                cx, bottomY
            )
            close()
        }
    }

    drawPath(buildHeart(s * 0.10f), color = base.darken(0.28f))
    drawPath(
        buildHeart(-s * 0.02f),
        brush = Brush.radialGradient(
            colors = listOf(base.lighten(0.38f), base, base.darken(0.14f)),
            center = Offset(cx - s * 0.18f, cy - s * 0.20f),
            radius = s * 0.72f
        )
    )
    drawOval(
        color = Color.White.copy(alpha = 0.45f),
        topLeft = Offset(cx - s * 0.26f, cy - s * 0.26f),
        size = Size(s * 0.16f, s * 0.10f)
    )
}

private fun DrawScope.drawKawaiiFace(center: Offset, scale: Float) {
    val eyeOffsetX = 11f * scale
    val eyeOffsetY = -4f * scale
    val eyeRadius = 3.8f * scale
    val dark = Color(0xFF2D2540)

    // Rosy cheeks
    drawCircle(
        color = Color(0xFFFF8FA3).copy(alpha = 0.55f),
        radius = 4.6f * scale,
        center = Offset(center.x - eyeOffsetX * 1.35f, center.y + 4f * scale)
    )
    drawCircle(
        color = Color(0xFFFF8FA3).copy(alpha = 0.55f),
        radius = 4.6f * scale,
        center = Offset(center.x + eyeOffsetX * 1.35f, center.y + 4f * scale)
    )

    // Eyes
    drawCircle(color = dark, radius = eyeRadius, center = Offset(center.x - eyeOffsetX, center.y + eyeOffsetY))
    drawCircle(color = dark, radius = eyeRadius, center = Offset(center.x + eyeOffsetX, center.y + eyeOffsetY))
    // Eye sparkle
    drawCircle(color = Color.White, radius = eyeRadius * 0.38f, center = Offset(center.x - eyeOffsetX - 1f * scale, center.y + eyeOffsetY - 1.2f * scale))
    drawCircle(color = Color.White, radius = eyeRadius * 0.38f, center = Offset(center.x + eyeOffsetX - 1f * scale, center.y + eyeOffsetY - 1.2f * scale))

    // Happy smile
    val smile = Path().apply {
        moveTo(center.x - 6f * scale, center.y + 3f * scale)
        quadraticTo(center.x, center.y + 10f * scale, center.x + 6f * scale, center.y + 3f * scale)
    }
    drawPath(
        path = smile,
        color = dark,
        style = Stroke(width = 2.8f * scale, cap = StrokeCap.Round)
    )
}
