package one.muisnowdevs.apps.ndhucalendar.ui.theme

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Corners {
    private val PanelRadius = 32.dp

    val Tile = RoundedCornerShape(36.dp)
    val Panel = RoundedCornerShape(PanelRadius)
    val Header = RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp)

    /** Corners for a panel [margin] in from an [outer] corner, so that both curve about one centre unless that is too sharp. */
    fun inside(outer: Dp, margin: Dp): RoundedCornerShape =
        RoundedCornerShape(maxOf(outer - margin, PanelRadius))

    private val GroupOuter = CornerSize(24.dp)
    private val GroupInner = CornerSize(6.dp)

    /** One row of a segmented group: full corners only where the row meets the group's edge. */
    fun segment(index: Int, count: Int): RoundedCornerShape {
        val top = if (index == 0) GroupOuter else GroupInner
        val bottom = if (index == count - 1) GroupOuter else GroupInner
        return RoundedCornerShape(top, top, bottom, bottom)
    }
}
