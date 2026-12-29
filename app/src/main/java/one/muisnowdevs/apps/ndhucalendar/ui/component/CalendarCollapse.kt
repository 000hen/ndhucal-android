package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private const val FlingVelocity = 400f

/**
 * How far the month has been scrolled away to leave only the picked day's week, its events as dots.
 * Scrolling down collapses it before the list underneath moves; scrolling up opens it once that
 * list is at its top.
 */
@Stable
class CalendarCollapse(
    private val months: PagerState,
    private val weekHeight: Int,
    private val settleSpec: AnimationSpec<Float>,
    isCollapsed: Boolean
) : NestedScrollConnection {
    var fraction by mutableFloatStateOf(if (isCollapsed) 1f else 0f)
        private set
    private var settling: Job? = null

    val isCollapsed by derivedStateOf { fraction == 1f }

    val monthHeights = mutableStateMapOf<Int, Int>()
    val pickedWeekTops = mutableStateMapOf<Int, Int>()

    fun scrolledOn(page: Int): Float = fraction * distanceOn(page)

    fun visibleHeightOn(page: Int): Int? = monthHeights[page]?.let { it - scrolledOn(page).toInt() }

    private fun distanceOn(page: Int): Int = monthHeights[page]?.let { it - weekHeight } ?: 0

    suspend fun expand() = settle(target = 0f, velocity = 0f)

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
        if (available.y < 0) Offset(0f, drag(available.y)) else Offset.Zero

    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource
    ): Offset = if (available.y > 0) Offset(0f, drag(available.y)) else Offset.Zero

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (fraction == 0f || fraction == 1f) return Velocity.Zero
        settleAfter(available.y)
        return available
    }

    override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
        if (fraction == 0f || fraction == 1f) return Velocity.Zero
        settleAfter(available.y)
        return available
    }

    private fun drag(delta: Float): Float {
        val distance = distanceOn(months.currentPage)
        if (distance == 0) return 0f

        settling?.cancel()
        val before = fraction
        fraction = (before - delta / distance).coerceIn(0f, 1f)
        return (before - fraction) * distance
    }

    private suspend fun settleAfter(velocity: Float) {
        val target = when {
            abs(velocity) > FlingVelocity -> if (velocity < 0) 1f else 0f
            fraction > 0.5f -> 1f
            else -> 0f
        }
        settle(target, velocity)
    }

    private suspend fun settle(target: Float, velocity: Float) = coroutineScope {
        val distance = distanceOn(months.currentPage).coerceAtLeast(1)
        settling?.cancel()
        settling = launch {
            animate(fraction, target, -velocity / distance, settleSpec) { value, _ ->
                fraction = value.coerceIn(0f, 1f)
            }
        }
    }
}

@Composable
fun rememberCalendarCollapse(months: PagerState): CalendarCollapse {
    val settleSpec = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
    val weekHeight = with(LocalDensity.current) { CollapsedWeekHeight.roundToPx() }
    return rememberSaveable(
        saver = Saver(
            save = { it.isCollapsed },
            restore = { CalendarCollapse(months, weekHeight, settleSpec, it) }
        )
    ) { CalendarCollapse(months, weekHeight, settleSpec, isCollapsed = false) }
}
