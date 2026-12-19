package com.asharabbas.vfitra.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asharabbas.vfitra.data.Language
import com.asharabbas.vfitra.ui.theme.LocalLanguage
import com.asharabbas.vfitra.ui.theme.LocalVColors

val cardShape = RoundedCornerShape(20.dp)
val buttonShape = RoundedCornerShape(16.dp)

@Composable
fun isUrdu(): Boolean = LocalLanguage.current == Language.UR

@Composable
fun appTextFieldColors(): TextFieldColors {
    val v = LocalVColors.current
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = v.textPrimary, unfocusedTextColor = v.textPrimary,
        focusedContainerColor = v.surface, unfocusedContainerColor = v.surface,
        disabledContainerColor = v.surfaceAlt, cursorColor = v.primary,
        focusedBorderColor = v.primary, unfocusedBorderColor = v.border,
        focusedLabelColor = v.primary, unfocusedLabelColor = v.textSecondary,
        focusedPlaceholderColor = v.textSecondary.copy(alpha = 0.75f), unfocusedPlaceholderColor = v.textSecondary.copy(alpha = 0.75f),
        focusedLeadingIconColor = v.textSecondary, unfocusedLeadingIconColor = v.textSecondary,
        focusedTrailingIconColor = v.textSecondary, unfocusedTrailingIconColor = v.textSecondary,
    )
}

@Composable
fun CardSurface(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: PaddingValues = PaddingValues(18.dp),
    color: Color = LocalVColors.current.surface,
    borderColor: Color = LocalVColors.current.border,
    shape: RoundedCornerShape = cardShape,
    content: @Composable ColumnScope.() -> Unit,
) {
    val v = LocalVColors.current
    val base = modifier.clip(shape).background(color, shape).border(1.dp, borderColor, shape)
    Column(
        modifier = if (onClick != null) base.clickable(onClick = onClick) else base,
        content = { Column(Modifier.padding(padding), content = content) }
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    color: Color = LocalVColors.current.primary,
    contentColor: Color = LocalVColors.current.onPrimary,
) {
    Button(
        onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 54.dp),
        shape = buttonShape,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = contentColor, disabledContainerColor = color.copy(alpha = 0.35f), disabledContentColor = contentColor.copy(alpha = 0.8f)),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp, disabledElevation = 0.dp),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, maxLines = 2)
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val v = LocalVColors.current
    OutlinedButton(
        onClick = onClick, enabled = enabled, modifier = modifier.heightIn(min = 50.dp),
        shape = buttonShape, border = BorderStroke(1.dp, if (enabled) v.borderStrong else v.border),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = v.textPrimary, containerColor = Color.Transparent),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, maxLines = 2)
    }
}

@Composable
fun SoftIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalVColors.current.textPrimary,
    background: Color = LocalVColors.current.surfaceAlt,
    size: Dp = 44.dp,
    iconSize: Dp = 21.dp,
    bordered: Boolean = true,
    enabled: Boolean = true,
) {
    val v = LocalVColors.current
    Surface(
        onClick = onClick, enabled = enabled, modifier = modifier.size(size), shape = CircleShape,
        color = background, contentColor = tint,
        border = if (bordered) BorderStroke(1.dp, v.border) else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
fun Pill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val v = LocalVColors.current
    Surface(
        onClick = onClick, enabled = enabled, modifier = modifier.animateContentSize(), shape = CircleShape,
        color = if (selected) v.primary else v.surface,
        contentColor = if (selected) v.onPrimary else v.textPrimary,
        border = BorderStroke(1.dp, if (selected) v.primary else v.border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leadingIcon != null) Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(text, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@Composable
fun PageHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val v = LocalVColors.current
    Row(modifier = modifier.fillMaxWidth().padding(top = 10.dp, bottom = 12.dp), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = v.textPrimary)
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = v.textSecondary)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val v = LocalVColors.current
    Row(modifier = modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = if (isUrdu()) 0.sp else 1.5.sp),
            color = v.textSecondary, modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            Text(
                actionLabel, style = MaterialTheme.typography.labelMedium, color = v.primary,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onAction).padding(horizontal = 6.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun SmallTag(text: String, background: Color = LocalVColors.current.surfaceAlt, foreground: Color = LocalVColors.current.textSecondary, modifier: Modifier = Modifier) {
    Box(modifier = modifier.clip(CircleShape).background(background).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = foreground, maxLines = 1)
    }
}

@Composable
fun IconBadge(icon: ImageVector, tint: Color, background: Color, modifier: Modifier = Modifier, size: Dp = 42.dp, iconSize: Dp = 21.dp) {
    Box(modifier = modifier.size(size).clip(RoundedCornerShape(14.dp)).background(background), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

@Composable
fun StatTile(value: String, label: String, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val v = LocalVColors.current
    CardSurface(modifier = modifier, padding = PaddingValues(14.dp)) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = v.primary, modifier = Modifier.size(19.dp))
            Spacer(Modifier.height(8.dp))
        }
        Text(value, style = MaterialTheme.typography.headlineSmall, color = v.textPrimary, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = v.textSecondary, maxLines = 2)
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    stroke: Dp = 8.dp,
    color: Color = LocalVColors.current.primary,
    trackColor: Color = LocalVColors.current.surfaceAlt,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val animated by animateFloatAsState(targetValue = progress.coerceIn(0f, 1f), animationSpec = tween(550), label = "ring")
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val strokePx = stroke.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            drawArc(trackColor, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(strokePx, cap = StrokeCap.Round))
            if (animated > 0f) {
                drawArc(color, -90f, 360f * animated, false, Offset(inset, inset), arcSize, style = Stroke(strokePx, cap = StrokeCap.Round))
            }
        }
        content()
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier, trailing: (@Composable RowScope.() -> Unit)? = null) {
    val v = LocalVColors.current
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SoftIconButton(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", onClick = onBack)
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = v.textPrimary, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (trailing != null) trailing()
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    body: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false,
) {
    val v = LocalVColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = v.surface, shape = RoundedCornerShape(24.dp),
        title = { Text(title, style = MaterialTheme.typography.titleLarge, color = v.textPrimary) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium, color = v.textSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = if (danger) v.error else v.primary, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(dismissText, color = v.textSecondary, style = MaterialTheme.typography.labelLarge) }
        },
    )
}

@Composable
fun ChoiceRow(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val v = LocalVColors.current
    Row(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = if (selected) v.primary else v.textSecondary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
        }
        Text(text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal), color = if (selected) v.primary else v.textPrimary, modifier = Modifier.weight(1f))
        if (selected) {
            Canvas(Modifier.size(18.dp)) {
                drawCircle(v.primary)
                drawCircle(v.surface, radius = size.minDimension * 0.18f)
            }
        }
    }
}

@Composable
fun AppHorizontalDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, color = LocalVColors.current.border, thickness = 1.dp)
}

@Composable
fun ScreenScaffoldColumn(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = modifier, content = content)
}
