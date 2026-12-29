package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.AssignmentFilter
import com.example.ui.theme.LocalDeadlineColors

@Composable
fun EmptyStateView(
    filter: AssignmentFilter,
    isDatabaseCompletelyEmpty: Boolean,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDeadlineColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (isDatabaseCompletelyEmpty) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_empty_notebook_1798528904201)
            } else {
                null
            }
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .widthIn(max = 290.dp),
            ) {
                AsyncImage(
                    model = R.drawable.img_empty_notebook_1798528904201,
                    contentDescription = stringResource(R.string.cd_empty_illustration),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(24.dp)),
                )
            }
        } else {
            val icon = when (filter) {
                AssignmentFilter.PENDING -> Icons.Rounded.TaskAlt
                AssignmentFilter.COMPLETED -> Icons.Rounded.Checklist
                AssignmentFilter.ALL -> Icons.Rounded.Checklist
            }
            val bg = when (filter) {
                AssignmentFilter.PENDING -> palette.safeContainer
                AssignmentFilter.COMPLETED -> MaterialTheme.colorScheme.surfaceVariant
                AssignmentFilter.ALL -> MaterialTheme.colorScheme.surfaceVariant
            }
            val tint = when (filter) {
                AssignmentFilter.PENDING -> palette.safeOnContainer
                AssignmentFilter.COMPLETED -> MaterialTheme.colorScheme.onSurfaceVariant
                AssignmentFilter.ALL -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Surface(
                shape = CircleShape,
                color = bg,
                modifier = Modifier.size(80.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        val titleRes = when {
            isDatabaseCompletelyEmpty -> R.string.empty_all_title
            filter == AssignmentFilter.PENDING -> R.string.empty_pending_title
            filter == AssignmentFilter.COMPLETED -> R.string.empty_completed_title
            else -> R.string.empty_all_title
        }
        val subtitleRes = when {
            isDatabaseCompletelyEmpty -> R.string.empty_all_subtitle
            filter == AssignmentFilter.PENDING -> R.string.empty_pending_subtitle
            filter == AssignmentFilter.COMPLETED -> R.string.empty_completed_subtitle
            else -> R.string.empty_all_subtitle
        }

        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(subtitleRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp),
        )

        if (isDatabaseCompletelyEmpty) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onAddClick,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_add_button"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = stringResource(R.string.action_add_first),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
