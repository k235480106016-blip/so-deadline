package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AssignmentEntity
import com.example.ui.UrgencyLevel
import com.example.ui.computeUrgency
import com.example.ui.formatDeadlineDateTime
import com.example.ui.formatRemainingTime
import com.example.ui.theme.LocalDeadlineColors

data class UrgencyVisuals(
    val accent: Color,
    val container: Color,
    val onContainer: Color,
    val icon: ImageVector,
)

@Composable
fun urgencyVisualsFor(urgency: UrgencyLevel): UrgencyVisuals {
    val palette = LocalDeadlineColors.current
    return when (urgency) {
        UrgencyLevel.OVERDUE_OR_URGENT -> UrgencyVisuals(
            accent = palette.urgentAccent,
            container = palette.urgentContainer,
            onContainer = palette.urgentOnContainer,
            icon = Icons.Rounded.ErrorOutline,
        )
        UrgencyLevel.SOON -> UrgencyVisuals(
            accent = palette.soonAccent,
            container = palette.soonContainer,
            onContainer = palette.soonOnContainer,
            icon = Icons.Rounded.Schedule,
        )
        UrgencyLevel.SAFE -> UrgencyVisuals(
            accent = palette.safeAccent,
            container = palette.safeContainer,
            onContainer = palette.safeOnContainer,
            icon = Icons.Rounded.Verified,
        )
        UrgencyLevel.COMPLETED -> UrgencyVisuals(
            accent = palette.doneAccent,
            container = palette.doneContainer,
            onContainer = palette.doneOnContainer,
            icon = Icons.Rounded.CheckCircle,
        )
    }
}

@Composable
fun DeadlineCard(
    assignment: AssignmentEntity,
    nowMillis: Long,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val urgency = computeUrgency(assignment.dueAtMillis, nowMillis, assignment.isCompleted)
    val visuals = urgencyVisualsFor(urgency)
    val remainingText = formatRemainingTime(assignment.dueAtMillis, nowMillis, assignment.isCompleted)
    val dateTimeText = formatDeadlineDateTime(assignment.dueAtMillis)

    val animatedAccent by animateColorAsState(
        targetValue = visuals.accent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "accentColor",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (assignment.isCompleted) 0.68f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "contentAlpha",
    )
    val checkScale by animateFloatAsState(
        targetValue = if (assignment.isCompleted) 1f else 0.92f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "checkScale",
    )

    val toggleDescription = if (assignment.isCompleted) {
        stringResource(R.string.cd_toggle_incomplete, assignment.title)
    } else {
        stringResource(R.string.cd_toggle_complete, assignment.title)
    }

    val cardBorder = if (urgency == UrgencyLevel.OVERDUE_OR_URGENT && !assignment.isCompleted) {
        BorderStroke(1.dp, animatedAccent.copy(alpha = 0.28f))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("deadline_card_${assignment.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (assignment.isCompleted) 0.dp else 1.dp,
        shadowElevation = if (assignment.isCompleted) 0.dp else 1.dp,
        border = cardBorder,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left urgency stripe
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(animatedAccent),
            )

            // Accessible 48dp circular checkbox
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .padding(start = 6.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = false, radius = 24.dp),
                        role = Role.Checkbox,
                        onClick = onToggleComplete,
                    )
                    .semantics {
                        contentDescription = toggleDescription
                    }
                    .testTag("deadline_checkbox_${assignment.id}"),
                contentAlignment = Alignment.Center,
            ) {
                val fill = if (assignment.isCompleted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Transparent
                }
                val stroke = if (assignment.isCompleted) {
                    MaterialTheme.colorScheme.primary
                } else {
                    animatedAccent
                }
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .scale(checkScale)
                        .clip(CircleShape)
                        .background(fill)
                        .border(width = 2.dp, color = stroke, shape = CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (assignment.isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }

            // Main content column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .alpha(contentAlpha)
                    .padding(top = 14.dp, bottom = 14.dp, start = 4.dp, end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = assignment.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (assignment.isCompleted) FontWeight.Medium else FontWeight.SemiBold,
                        textDecoration = if (assignment.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (assignment.subject.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = assignment.subject,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Date/time line
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = dateTimeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(1.dp))

                // Urgency countdown badge
                UrgencyBadge(
                    text = remainingText,
                    urgency = urgency,
                )
            }

            // Delete button with full 48dp touch target
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .align(Alignment.Top)
                    .padding(top = 4.dp, end = 2.dp)
                    .testTag("deadline_delete_${assignment.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_assignment, assignment.title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun UrgencyBadge(
    text: String,
    urgency: UrgencyLevel,
    modifier: Modifier = Modifier,
) {
    val visuals = urgencyVisualsFor(urgency)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = visuals.container,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = visuals.icon,
                contentDescription = null,
                tint = visuals.onContainer,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = visuals.onContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
