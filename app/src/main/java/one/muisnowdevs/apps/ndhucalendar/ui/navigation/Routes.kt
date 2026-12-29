package one.muisnowdevs.apps.ndhucalendar.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
enum class TopLevelRoute : NavKey { Now, Month, Favorites }

/** An event's page. [origin] is the tab whose card it grew out of, and shrinks back into. */
@Serializable
data class EventRoute(val origin: TopLevelRoute, val eventKey: String) : NavKey
