package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import one.muisnowdevs.apps.ndhucalendar.R

private enum class RefreshPhase { Idle, Refreshing, Failed }

private val FailureDuration = 3.seconds

/**
 * Reloads the calendar, its icon giving way to a loading indicator until that is done. If it ends
 * in an [error], the button turns into a warning for a moment before offering to refresh again.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RefreshButton(
    isRefreshing: Boolean,
    error: Throwable?,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isWarning = isWarningAfterFailure(isRefreshing, error)
    val phase = when {
        isRefreshing -> RefreshPhase.Refreshing
        isWarning -> RefreshPhase.Failed
        else -> RefreshPhase.Idle
    }

    val scheme = MaterialTheme.colorScheme
    val colorSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val containerColor by animateColorAsState(
        targetValue = if (isWarning) scheme.errorContainer else scheme.secondaryContainer,
        animationSpec = colorSpec,
        label = "refresh container"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isWarning) scheme.onErrorContainer else scheme.onSecondaryContainer,
        animationSpec = colorSpec,
        label = "refresh content"
    )
    val scaleSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    FilledTonalIconButton(
        onClick = { if (!isRefreshing) onRefresh() },
        shapes = IconButtonDefaults.shapes(),
        modifier = modifier,
        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor, contentColor)
    ) {
        AnimatedContent(
            targetState = phase,
            transitionSpec = {
                (scaleIn(scaleSpec, initialScale = 0.5f) + fadeIn(fadeSpec)) togetherWith
                        (scaleOut(scaleSpec, targetScale = 0.5f) + fadeOut(fadeSpec))
            },
            label = "refresh phase"
        ) { shownPhase ->
            Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                when (shownPhase) {
                    RefreshPhase.Idle ->
                        Icon(Icons.Rounded.Refresh, stringResource(R.string.refresh))

                    RefreshPhase.Refreshing ->
                        LoadingIndicator(color = LocalContentColor.current)

                    RefreshPhase.Failed -> Icon(
                        Icons.Rounded.Warning,
                        contentDescription = stringResource(R.string.refresh_failed),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
            }
        }
    }
}

/** True for a moment after a refresh fails, but not for a failure from before this was shown. */
@Composable
private fun isWarningAfterFailure(isRefreshing: Boolean, error: Throwable?): Boolean {
    val haptics = LocalHapticFeedback.current
    // Compared by instance: a refresh can fail too fast for the loading state to show in between.
    val failure by rememberUpdatedState(if (isRefreshing) null else error)
    var isWarning by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        snapshotFlow { failure }.drop(1).collectLatest { newFailure ->
            isWarning = newFailure != null
            if (newFailure == null) return@collectLatest

            haptics.performHapticFeedback(HapticFeedbackType.Reject)
            delay(FailureDuration)
            isWarning = false
        }
    }
    return isWarning
}
