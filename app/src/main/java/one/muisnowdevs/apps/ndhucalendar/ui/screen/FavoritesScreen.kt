package one.muisnowdevs.apps.ndhucalendar.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.Flow
import one.muisnowdevs.apps.ndhucalendar.R
import one.muisnowdevs.apps.ndhucalendar.model.CalendarEntry
import one.muisnowdevs.apps.ndhucalendar.model.favoritesByDistance
import one.muisnowdevs.apps.ndhucalendar.ui.component.EmptyState
import one.muisnowdevs.apps.ndhucalendar.ui.component.FavoriteTile
import one.muisnowdevs.apps.ndhucalendar.ui.component.RefreshButton
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventRoute
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.TopLevelRoute

/** The starred events as tiles, nearest first. */
@Composable
fun FavoritesScreen(
    state: CalendarState,
    reselections: Flow<Unit>,
    onReload: () -> Unit,
    onOpenEvent: (CalendarEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites = remember(state) {
        favoritesByDistance(state.entries, state.favoriteKeys, state.today)
    }
    val gridState = rememberLazyGridState()
    val columns by remember { derivedStateOf { gridState.layoutInfo.maxSpan.coerceAtLeast(1) } }
    val tileHeights = remember { mutableStateMapOf<Int, Int>() }
    LaunchedEffect(reselections) { reselections.collect { gridState.animateScrollToItem(0) } }

    Box(modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            modifier = Modifier.fillMaxSize(),
            state = gridState,
            contentPadding = tabContentPadding(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "title", span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.tab_favorites),
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() },
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black
                    )
                    RefreshButton(state.isLoading, state.error, onReload)
                }
            }
            itemsIndexed(favorites, key = { _, entry -> entry.key }) { index, entry ->
                val rowStart = index - index % columns
                val row = rowStart until minOf(rowStart + columns, favorites.size)
                FavoriteTile(
                    entry = entry,
                    today = state.today,
                    route = EventRoute(TopLevelRoute.Favorites, entry.key),
                    onClick = { onOpenEvent(entry) },
                    modifier = Modifier
                        .animateItem()
                        .matchTallest(index, row, tileHeights)
                )
            }
        }
        if (favorites.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Star,
                text = stringResource(R.string.no_favorites),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(tabContentPadding())
            )
        }
    }
}

/** Makes a tile as tall as the one in its [row] whose text needs the most room. */
private fun Modifier.matchTallest(
    index: Int,
    row: IntRange,
    heights: MutableMap<Int, Int>
): Modifier = layout { measurable, constraints ->
    val needed = measurable.minIntrinsicHeight(constraints.maxWidth)
    if (heights[index] != needed) heights[index] = needed

    val height = row.maxOf { heights[it] ?: 0 }
    val placeable = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}
