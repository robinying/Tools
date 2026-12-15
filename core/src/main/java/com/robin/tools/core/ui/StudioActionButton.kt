package com.robin.tools.core.ui

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** Action hierarchy used for selecting material, starting work, and destructive cancellation. */
enum class StudioActionStyle {
    PRIMARY,
    SECONDARY,
    DESTRUCTIVE
}

@Composable
fun StudioActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: StudioActionStyle = StudioActionStyle.PRIMARY,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
    iconContentDescription: String? = null
) {
    val buttonModifier = modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = Dimension.touchTarget)

    val content: @Composable RowScope.() -> Unit = {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = when (style) {
                    StudioActionStyle.PRIMARY -> MaterialTheme.colorScheme.onPrimary
                    StudioActionStyle.SECONDARY -> MaterialTheme.colorScheme.onSecondaryContainer
                    StudioActionStyle.DESTRUCTIVE -> MaterialTheme.colorScheme.onError
                }
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = iconContentDescription,
                modifier = Modifier.size(18.dp)
            )
        }
        if (loading || icon != null) {
            Spacer(Modifier.width(Dimension.sm))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )
    }

    when (style) {
        StudioActionStyle.SECONDARY -> {
            FilledTonalButton(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = enabled && !loading,
                shape = MaterialTheme.shapes.medium,
                content = content
            )
        }
        StudioActionStyle.PRIMARY -> {
            Button(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = enabled && !loading,
                shape = MaterialTheme.shapes.medium,
                content = content
            )
        }
        StudioActionStyle.DESTRUCTIVE -> {
            Button(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = enabled && !loading,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                content = content
            )
        }
    }
}
