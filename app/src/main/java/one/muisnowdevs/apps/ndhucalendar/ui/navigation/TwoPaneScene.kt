package one.muisnowdevs.apps.ndhucalendar.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope

private const val EventPageKey = "eventPage"

/** Marks an entry as a page that can sit beside its tab. */
val EventPageMetadata: Map<String, Any> = mapOf(EventPageKey to true)

/** The page open beside the current tab, for the tab to place in its pane. */
val LocalOpenPage = compositionLocalOf<NavEntry<NavKey>?> { null }

/** A tab together with its open page. Opening another page leaves the scene, and so the tab, be. */
private data class TwoPaneScene(
    private val tab: NavEntry<NavKey>,
    private val page: NavEntry<NavKey>?,
    override val previousEntries: List<NavEntry<NavKey>>
) : Scene<NavKey> {
    override val key: Any = tab.contentKey
    override val entries = listOfNotNull(tab, page)
    override val metadata: Map<String, Any> = emptyMap()
    override val content: @Composable () -> Unit = {
        CompositionLocalProvider(LocalOpenPage provides page) { tab.Content() }
    }
}

object TwoPaneSceneStrategy : SceneStrategy<NavKey> {
    override fun SceneStrategyScope<NavKey>.calculateScene(
        entries: List<NavEntry<NavKey>>
    ): Scene<NavKey> {
        val page = entries.last().takeIf { EventPageKey in it.metadata }
        val tab = if (page == null) entries.last() else entries[entries.lastIndex - 1]
        return TwoPaneScene(tab, page, previousEntries = entries.dropLast(1))
    }
}
