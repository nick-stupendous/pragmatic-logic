package foss.pragmaticlogic.app.ui.components

import androidx.compose.ui.draw.clipToBounds

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import foss.pragmaticlogic.app.core.model.BoundaryArc3
import foss.pragmaticlogic.app.core.model.ExistentialMark2
import foss.pragmaticlogic.app.core.model.ExistentialMark3
import foss.pragmaticlogic.app.core.model.VennState2
import foss.pragmaticlogic.app.core.model.VennState3
import foss.pragmaticlogic.app.core.model.VennRegion2
import foss.pragmaticlogic.app.core.model.VennRegion3
import kotlin.math.hypot
import kotlin.math.min

private data class CircleSpec(val cx: Float, val cy: Float, val r: Float)

private fun circlePath(spec: CircleSpec, scale: Float): Path = Path().apply {
    addOval(
        Rect(
            left = (spec.cx - spec.r) * scale,
            top = (spec.cy - spec.r) * scale,
            right = (spec.cx + spec.r) * scale,
            bottom = (spec.cy + spec.r) * scale,
        )
    )
}

private fun CircleSpec.contains(px: Float, py: Float): Boolean =
    hypot(px - cx, py - cy) <= r

@Composable
fun Venn2DiagramCanvas(
    interactive: Boolean = true,
    state: VennState2,
    modifier: Modifier = Modifier,
    strokeColor: Color = MaterialTheme.colorScheme.onSurface,
    hatchColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
    markColor: Color = MaterialTheme.colorScheme.onSurface,
    onRegionTap: ((VennRegion2) -> Unit)? = null,
) {
    val sSpec = CircleSpec(265f, 336f, 155f)
    val pSpec = CircleSpec(435f, 336f, 155f)

    Canvas(
        modifier = modifier
            .clipToBounds()
            .fillMaxWidth()
            .aspectRatio(1.05f)
            .then(if (interactive) Modifier.pointerInput(onRegionTap) {
                if (onRegionTap == null) return@pointerInput
                detectTapGestures { tap ->
                    val scale = min(size.width, size.height) / 700f
                    if (scale <= 0f) return@detectTapGestures
                    val px = tap.x / scale
                    val py = tap.y / scale
                    val inS = sSpec.contains(px, py)
                    val inP = pSpec.contains(px, py)
                    when {
                        inS && inP -> onRegionTap(VennRegion2.S_AND_P)
                        inS -> onRegionTap(VennRegion2.S_ONLY)
                        inP -> onRegionTap(VennRegion2.P_ONLY)
                    }
                }
            }
            else Modifier)
    ) {
        val scale = min(size.width, size.height) / 700f
        val sPath = circlePath(sSpec, scale)
        val pPath = circlePath(pSpec, scale)

        state.shaded.forEach { region ->
            val target = when (region) {
                VennRegion2.S_ONLY -> Path.combine(PathOperation.Difference, sPath, pPath)
                VennRegion2.P_ONLY -> Path.combine(PathOperation.Difference, pPath, sPath)
                VennRegion2.S_AND_P -> Path.combine(PathOperation.Intersect, sPath, pPath)
                VennRegion2.OUTSIDE -> null
            }
            if (target != null) {
                clipPath(target) {
                    drawHatchLines(hatchColor, scale)
                }
            }
        }

        drawPath(sPath, color = strokeColor, style = Stroke(width = 5f * scale))
        drawPath(pPath, color = strokeColor, style = Stroke(width = 5f * scale))

        state.marks.forEach { mark ->
            if (mark is ExistentialMark2.InRegion) {
                val pt = when (mark.region) {
                    VennRegion2.S_ONLY -> Offset(185f, 336f)
                    VennRegion2.S_AND_P -> Offset(350f, 336f)
                    VennRegion2.P_ONLY -> Offset(515f, 336f)
                    VennRegion2.OUTSIDE -> null
                }
                if (pt != null) {
                    drawXMarker(pt.x * scale, pt.y * scale, 18f * scale, markColor, 5f * scale)
                }
            }
        }

        drawBottomVennLabels(listOf("S", "P"), strokeColor)
    }
}

@Composable
fun Venn3DiagramCanvas(
    interactive: Boolean = true,
    state: VennState3,
    modifier: Modifier = Modifier,
    strokeColor: Color = MaterialTheme.colorScheme.onSurface,
    hatchColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
    markColor: Color = MaterialTheme.colorScheme.onSurface,
    onRegionTap: ((VennRegion3) -> Unit)? = null,
) {
    val sSpec = CircleSpec(255f, 275f, 155f)
    val pSpec = CircleSpec(445f, 275f, 155f)
    val mSpec = CircleSpec(350f, 435f, 155f)

    Canvas(
        modifier = modifier
            .clipToBounds()
            .fillMaxWidth()
            .aspectRatio(1.0f)
            .then(if (interactive) Modifier.pointerInput(onRegionTap) {
                if (onRegionTap == null) return@pointerInput
                detectTapGestures { tap ->
                    val scale = min(size.width, size.height) / 700f
                    if (scale <= 0f) return@detectTapGestures
                    val px = tap.x / scale
                    val py = tap.y / scale
                    val inS = sSpec.contains(px, py)
                    val inP = pSpec.contains(px, py)
                    val inM = mSpec.contains(px, py)
                    when {
                        inS && inP && inM -> onRegionTap(VennRegion3.S_P_M)
                        inS && inP -> onRegionTap(VennRegion3.S_AND_P)
                        inS && inM -> onRegionTap(VennRegion3.S_AND_M)
                        inP && inM -> onRegionTap(VennRegion3.P_AND_M)
                        inS -> onRegionTap(VennRegion3.S_ONLY)
                        inP -> onRegionTap(VennRegion3.P_ONLY)
                        inM -> onRegionTap(VennRegion3.M_ONLY)
                    }
                }
            }
            else Modifier)
    ) {
        val scale = min(size.width, size.height) / 700f
        val sPath = circlePath(sSpec, scale)
        val pPath = circlePath(pSpec, scale)
        val mPath = circlePath(mSpec, scale)

        state.shaded.forEach { region ->
            val target = region3Path(region, sPath, pPath, mPath)
            if (target != null) {
                clipPath(target) {
                    drawHatchLines(hatchColor, scale)
                }
            }
        }

        drawPath(sPath, color = strokeColor, style = Stroke(width = 5f * scale))
        drawPath(pPath, color = strokeColor, style = Stroke(width = 5f * scale))
        drawPath(mPath, color = strokeColor, style = Stroke(width = 5f * scale))

        state.marks.forEach { mark ->
            val pt = when (mark) {
                is ExistentialMark3.InRegion -> when (mark.region) {
                    VennRegion3.S_ONLY -> Offset(170f, 250f)
                    VennRegion3.P_ONLY -> Offset(522f, 250f)
                    VennRegion3.M_ONLY -> Offset(345f, 532f)
                    VennRegion3.S_AND_P -> Offset(343f, 220f)
                    VennRegion3.S_AND_M -> Offset(230f, 409f)
                    VennRegion3.P_AND_M -> Offset(445f, 409f)
                    VennRegion3.S_P_M -> Offset(349f, 339f)
                    VennRegion3.OUTSIDE -> null
                }
                is ExistentialMark3.OnBoundary -> when (mark.arc) {
                    BoundaryArc3.S_M_ACROSS_P -> Offset(290f, 374f)
                    BoundaryArc3.P_M_ACROSS_S -> Offset(397f, 374f)
                    BoundaryArc3.S_P_ACROSS_M -> Offset(346f, 280f)
                    BoundaryArc3.P_ONLY_ACROSS_M -> Offset(484f, 330f)
                    BoundaryArc3.S_ONLY_ACROSS_M -> Offset(200f, 330f)
                }
            }
            if (pt != null) {
                drawXMarker(pt.x * scale, pt.y * scale, 18f * scale, markColor, 5f * scale)
            }
        }

        drawBottomVennLabels(listOf("S", "P", "M"), strokeColor)
    }
}

private fun region3Path(
    region: VennRegion3,
    sPath: Path,
    pPath: Path,
    mPath: Path,
): Path? {
    val sp = Path.combine(PathOperation.Intersect, sPath, pPath)
    val sm = Path.combine(PathOperation.Intersect, sPath, mPath)
    val pm = Path.combine(PathOperation.Intersect, pPath, mPath)
    return when (region) {
        VennRegion3.S_ONLY -> Path.combine(PathOperation.Difference, Path.combine(PathOperation.Difference, sPath, pPath), mPath)
        VennRegion3.P_ONLY -> Path.combine(PathOperation.Difference, Path.combine(PathOperation.Difference, pPath, sPath), mPath)
        VennRegion3.M_ONLY -> Path.combine(PathOperation.Difference, Path.combine(PathOperation.Difference, mPath, sPath), pPath)
        VennRegion3.S_AND_P -> Path.combine(PathOperation.Difference, sp, mPath)
        VennRegion3.S_AND_M -> Path.combine(PathOperation.Difference, sm, pPath)
        VennRegion3.P_AND_M -> Path.combine(PathOperation.Difference, pm, sPath)
        VennRegion3.S_P_M -> Path.combine(PathOperation.Intersect, sp, mPath)
        VennRegion3.OUTSIDE -> null
    }
}

private fun DrawScope.drawHatchLines(color: Color, scale: Float) {
    val step = 18f * scale
    val stroke = 3f * scale
    var x = -size.height
    while (x < size.width + size.height) {
        drawLine(
            color = color,
            start = Offset(x, 0f),
            end = Offset(x + size.height, size.height),
            strokeWidth = stroke,
        )
        x += step
    }
}

private fun DrawScope.drawXMarker(
    cx: Float,
    cy: Float,
    half: Float,
    color: Color,
    stroke: Float,
) {
    drawLine(color, Offset(cx - half, cy - half), Offset(cx + half, cy + half), strokeWidth = stroke)
    drawLine(color, Offset(cx - half, cy + half), Offset(cx + half, cy - half), strokeWidth = stroke)
}

private fun DrawScope.drawBottomVennLabels(labels: List<String>, labelColor: Color = Color.White) {
    val sx = size.width / 700f
    val sy = size.height / 700f
    val scale = minOf(sx, sy)
    val ox = (size.width - 700f * scale) / 2f
    val oy = (size.height - 700f * scale) / 2f
    val anchors = if (labels.size == 2) {
        listOf(
            (ox + 215f * scale) to (oy + 336f * scale),
            (ox + 485f * scale) to (oy + 336f * scale),
        )
    } else {
        listOf(
            (ox + 205f * scale) to (oy + 245f * scale),
            (ox + 495f * scale) to (oy + 245f * scale),
            (ox + 350f * scale) to (oy + 495f * scale),
        )
    }
    drawContext.canvas.nativeCanvas.apply {
        val paint = android.graphics.Paint().apply {
            color = labelColor.toArgb()
            textAlign = android.graphics.Paint.Align.CENTER
            textSize = 42f * scale
            isFakeBoldText = true
            isAntiAlias = true
        }
        val fm = paint.fontMetrics
        val dy = -(fm.ascent + fm.descent) / 2f
        labels.forEachIndexed { idx, label ->
            val (lx, ly) = anchors[idx]
            drawText(label, lx, ly + dy, paint)
        }
    }
}
