package io.github.catalindp.dailytask.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowLeft
import androidx.compose.material.icons.automirrored.outlined.ArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.catalindp.dailytask.R
import io.github.catalindp.dailytask.model.Day
import io.github.catalindp.dailytask.ui.labelRes

@Composable
fun DaySelector(
    day: Day,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .heightIn(min = 48.dp)
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        IconButton(onClick = onPrevious) {
            Icon(
                Icons.AutoMirrored.Outlined.ArrowLeft,
                contentDescription = stringResource(R.string.day_previous),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            text = stringResource(day.labelRes()),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            // Announced when it changes, so TalkBack users hear which day the arrows moved to
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
        IconButton(onClick = onNext) {
            Icon(
                Icons.AutoMirrored.Outlined.ArrowRight,
                contentDescription = stringResource(R.string.day_next),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
