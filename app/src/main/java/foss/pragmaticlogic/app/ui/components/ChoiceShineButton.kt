package foss.pragmaticlogic.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

@Composable
fun ChoiceShineButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val shineFill = lerp(primary, Color.White, 0.24f)
    val bg by animateColorAsState(
        targetValue = if (selected) shineFill else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        animationSpec = tween(durationMillis = 160),
        label = "choiceShineBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = 160),
        label = "choiceShineFg",
    )
    val glowModifier = if (selected) {
        modifier.shadow(
            elevation = 14.dp,
            shape = ButtonDefaults.outlinedShape,
            ambientColor = shineFill,
            spotColor = primary,
        )
    } else {
        modifier
    }

    OutlinedButton(
        onClick = onClick,
        modifier = glowModifier,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = bg,
            contentColor = fg,
        ),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) lerp(primary, Color.White, 0.55f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        ),
    ) {
        Text(label)
    }
}
