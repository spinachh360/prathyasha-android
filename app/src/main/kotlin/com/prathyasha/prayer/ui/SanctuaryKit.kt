package com.prathyasha.prayer.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared component kit (Batch 2 item 12). Extracted from the patterns
 * screens already used — same emerald/cream identity, same compact
 * pill look, same radii — so adoption changes no visuals. New UI
 * should use these instead of hand-rolling headers/cards/pills.
 */

/** Spacing scale. Screen horizontal padding is [screen]. */
object SanctuarySpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val screen = 16.dp
}

/** Three radii only, plus the pill. Do not introduce new corner sizes. */
/** Elevation scale: flat cards rest at [card], raised sheets/dialogs
 *  at [raised]. Shadows stay soft in both modes; dark mode relies on
 *  tonal surface steps more than shadow. */
object SanctuaryElevation {
    val flat = 0.dp
    val card = 1.dp
    val cardRaised = 2.dp
    val raised = 8.dp
}

object SanctuaryShapes {
    val small = RoundedCornerShape(12.dp)
    val medium = RoundedCornerShape(16.dp)
    val large = RoundedCornerShape(20.dp)
    val pill = CircleShape
}

/**
 * Compact selectable pill: 40 dp visual height (the locked look) inside
 * a 48 dp touch target, with tab semantics when [isSelectable].
 */
@Composable
fun CompactPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelectable: Boolean = true,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
    selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    maxWidth: Dp = Dp.Unspecified,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val container = if (selected) selectedColor else MaterialTheme.colorScheme.surfaceContainerLowest
    val content = if (selected) selectedContentColor else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (maxWidth != Dp.Unspecified) Modifier.widthIn(max = maxWidth) else Modifier)
            .clip(SanctuaryShapes.pill)
            .then(
                if (isSelectable) {
                    Modifier.selectable(selected = selected, role = Role.Tab) { onClick() }
                } else {
                    Modifier.clickable(role = Role.Button) { onClick() }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.heightIn(min = 40.dp),
            shape = SanctuaryShapes.pill,
            color = container,
            contentColor = content,
            border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 40.dp)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (leadingIcon != null) leadingIcon()
                Text(
                    text = text,
                    fontSize = 13.5.sp,
                    lineHeight = 21.sp, // 1.56x at 13.5sp: pill Malayalam never clips
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Standard card: large radius, lowest surface, outline-variant border. */
@Composable
fun SanctuaryCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    contentPadding: PaddingValues = PaddingValues(SanctuarySpacing.md),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(SanctuaryShapes.large)
                        .clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = SanctuaryShapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/**
 * Standard screen header: 48 dp leading icon button, heading title,
 * optional trailing content (e.g. the language pill).
 */
@Composable
fun SanctuaryHeader(
    title: String,
    leadingIcon: ImageVector,
    leadingContentDescription: String,
    onLeadingClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = MaterialTheme.colorScheme.onBackground,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(start = 4.dp, end = SanctuarySpacing.screen, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onLeadingClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = leadingContentDescription,
                tint = titleColor
            )
        }
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        if (trailing != null) trailing()
    }
}

/** Section heading above a list/row of content. */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .padding(horizontal = SanctuarySpacing.screen)
            .semantics { heading() }
    )
}

/** Honest empty state: plain message, optional recovery action. */
@Composable
fun SanctuaryEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier.padding(SanctuarySpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(SanctuarySpacing.md))
            action()
        }
    }
}

/** Labelled loading spinner (label is announced to screen readers). */
@Composable
fun SanctuaryLoadingState(
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.semantics { contentDescription = label }
        )
    }
}
