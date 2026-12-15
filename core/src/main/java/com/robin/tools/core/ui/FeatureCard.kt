package com.robin.tools.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Visual emphasis for a Material 3 feature entry card. */
enum class FeatureCardEmphasis {
    STANDARD,
    PRIMARY
}

@Composable
fun FeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContentDescription: String? = title,
    enabled: Boolean = true,
    accent: Color = MaterialTheme.colorScheme.primary,
    emphasis: FeatureCardEmphasis = FeatureCardEmphasis.STANDARD,
    eyebrow: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val colorScheme = MaterialTheme.colorScheme
    val isPrimary = emphasis == FeatureCardEmphasis.PRIMARY
    val containerColor = if (isPrimary) {
        colorScheme.primaryContainer
    } else {
        colorScheme.surfaceContainerLow
    }
    val contentColor = if (isPrimary) {
        colorScheme.onPrimaryContainer
    } else {
        colorScheme.onSurface
    }
    val secondaryTextColor = if (isPrimary) {
        colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
    } else {
        colorScheme.onSurfaceVariant
    }
    val iconContainerColor = if (isPrimary) {
        colorScheme.primary.copy(alpha = 0.16f)
    } else {
        accent.copy(alpha = 0.14f)
    }
    val iconTint = if (isPrimary) {
        colorScheme.onPrimaryContainer
    } else {
        accent
    }
    val border = if (isPrimary) {
        null
    } else {
        BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.55f))
    }

    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = if (isPrimary) 96.dp else 80.dp),
        shape = MaterialTheme.shapes.large,
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimension.lg, vertical = Dimension.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    modifier = Modifier.size(24.dp),
                    tint = iconTint
                )
            }
            Spacer(Modifier.width(Dimension.md))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Dimension.xxs)
            ) {
                if (eyebrow != null) {
                    Text(
                        text = eyebrow,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPrimary) colorScheme.onPrimaryContainer else accent
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryTextColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailing != null) {
                trailing()
            } else {
                Spacer(Modifier.width(Dimension.xs))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = secondaryTextColor
            )
        }
    }
}
