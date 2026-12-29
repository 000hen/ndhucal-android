package one.muisnowdevs.apps.ndhucalendar.ui.component

import android.os.Build
import android.view.RoundedCorner
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SharedTransitionScope.ResizeMode
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.EventRoute

/** Lets an event's card grow into its page: both sides share bounds, corners and the shape. */
class EventTransitions(scope: SharedTransitionScope) : SharedTransitionScope by scope {
    internal val cards = mutableStateMapOf<EventRoute, CardLook>()
}

val LocalEventTransitions = staticCompositionLocalOf<EventTransitions> {
    error("No EventTransitions provided")
}

/** Whether cards grow into their pages here; next to its own page, a card has to stay put. */
val LocalCardsGrow = compositionLocalOf { true }

/** The corners a page has once it is fully open. */
val LocalPageCorners = compositionLocalOf { RoundedCornerShape(0.dp) }

internal data class CardLook(val corners: RoundedCornerShape, val color: Color)

private data class ShapeKey(val route: EventRoute)

private const val CardFadeMillis = 100
private const val PageFadeMillis = 200
private const val ShapeFadeMillis = 50

/** Marks the card an event's page grows out of. [corners] and [color] must match the card's own. */
@Composable
fun Modifier.eventCardBounds(
    route: EventRoute,
    corners: RoundedCornerShape,
    color: Color
): Modifier {
    if (!LocalCardsGrow.current) return this

    val transitions = LocalEventTransitions.current
    SideEffect { transitions.cards[route] = CardLook(corners, color) }

    // The page underneath is opaque throughout, so only the card fades and nothing shows through.
    return eventBounds(
        route = route,
        whenVisible = 0f,
        enter = fadeIn(tween(CardFadeMillis, delayMillis = CardFadeMillis)),
        exit = fadeOut(tween(CardFadeMillis)),
        zIndex = 1f
    )
}

@Composable
fun Modifier.eventPageBounds(route: EventRoute): Modifier = eventBounds(
    route = route,
    whenVisible = 1f,
    enter = EnterTransition.None,
    exit = ExitTransition.None,
    zIndex = 0f
)

@Composable
private fun Modifier.eventBounds(
    route: EventRoute,
    whenVisible: Float,
    enter: EnterTransition,
    exit: ExitTransition,
    zIndex: Float
): Modifier {
    val transitions = LocalEventTransitions.current
    val visibility = LocalNavAnimatedContentScope.current
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val openness = visibility.transition.animateFloat(
        transitionSpec = { spatialSpec },
        label = "event openness"
    ) { if (it == EnterExitState.Visible) whenVisible else 1f - whenVisible }
    val pageCorners = LocalPageCorners.current
    val shape = remember(transitions, route, openness, pageCorners) {
        MorphingCorners({ transitions.cards[route]?.corners }, pageCorners, openness)
    }

    return with(transitions) {
        sharedBounds(
            sharedContentState = rememberSharedContentState(route),
            animatedVisibilityScope = visibility,
            enter = enter,
            exit = exit,
            boundsTransform = spatialBounds(),
            resizeMode = ResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.TopCenter),
            zIndexInOverlay = zIndex,
            clipInOverlayDuringTransition = OverlayClip(shape)
        ).drawWithContent {
            // The overlay can draw a page nested in other layers before it has the page's clip.
            val isUnopenedPage = whenVisible == 1f && openness.value == 0f
            if (!isUnopenedPage) drawContent()
        }
    }
}

/** The page's own colour once open, and its card's while it is still the size of one. */
@Composable
fun eventPageColor(route: EventRoute, pageColor: Color): Color {
    val cardColor = LocalEventTransitions.current.cards[route]?.color ?: pageColor
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val color by LocalNavAnimatedContentScope.current.transition.animateColor(
        transitionSpec = { effectsSpec },
        label = "event page colour"
    ) { if (it == EnterExitState.Visible) pageColor else cardColor }
    return color
}

/** Clears the page's content out of the way before the page gets as small as its card. */
@Composable
fun Modifier.eventPageFade(): Modifier {
    val alpha = LocalNavAnimatedContentScope.current.transition.animateFloat(
        transitionSpec = { tween(PageFadeMillis) },
        label = "event page fade"
    ) { if (it == EnterExitState.Visible) 1f else 0f }
    return graphicsLayer { this.alpha = alpha.value }
}

/** Carries an event's shape between its card and its page. */
@Composable
fun Modifier.eventShapeBounds(route: EventRoute): Modifier {
    if (!LocalCardsGrow.current) return this

    val visibility = LocalNavAnimatedContentScope.current
    return with(LocalEventTransitions.current) {
        sharedBounds(
            sharedContentState = rememberSharedContentState(ShapeKey(route)),
            animatedVisibilityScope = visibility,
            enter = fadeIn(tween(ShapeFadeMillis)),
            exit = fadeOut(tween(ShapeFadeMillis, delayMillis = ShapeFadeMillis)),
            boundsTransform = spatialBounds(),
            resizeMode = ResizeMode.scaleToBounds(ContentScale.Fit, Alignment.Center),
            zIndexInOverlay = 2f
        )
    }
}

/** Degrees to turn a shape by, winding up as its screen arrives and on again as it leaves. */
@Composable
fun arrivalTurn(turn: Float): State<Float> {
    fun turnIn(state: EnterExitState) = when (state) {
        EnterExitState.PreEnter -> -turn
        EnterExitState.Visible -> 0f
        EnterExitState.PostExit -> turn
    }

    val spatialSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    val transition = LocalNavAnimatedContentScope.current.transition
    val target = turnIn(transition.targetState)
    // Within the transition, its long tail would have to rewind before a quick way back shows.
    val animation = remember { Animatable(turnIn(transition.currentState)) }
    LaunchedEffect(target) { animation.animateTo(target, spatialSpec) }
    return animation.asState()
}

/** Swaps one screen or page for another that it has no element in common with. */
@Composable
fun switchTransition(): ContentTransform {
    val scaleSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val fadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    return (fadeIn(fadeSpec) + scaleIn(scaleSpec, initialScale = 0.94f)) togetherWith
            fadeOut(MaterialTheme.motionScheme.fastEffectsSpec())
}

@Composable
private fun spatialBounds(): BoundsTransform {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    return BoundsTransform { _, _ -> spec }
}

@Composable
fun screenCornerRadius(): Dp {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return 0.dp

    val insets = LocalView.current.rootWindowInsets
    val radius = insets?.getRoundedCorner(RoundedCorner.POSITION_TOP_RIGHT)?.radius ?: 0
    return with(LocalDensity.current) { radius.toDp() }
}

/** The card's corners when closed, the page's own when open, and in between along the way. */
private class MorphingCorners(
    private val card: () -> RoundedCornerShape?,
    private val page: RoundedCornerShape,
    private val openness: State<Float>
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val corners = card()
        fun radius(corner: (RoundedCornerShape) -> CornerSize): CornerRadius {
            val open = corner(page).toPx(size, density)
            val closed = corners?.let { corner(it).toPx(size, density) } ?: open
            return CornerRadius(lerp(closed, open, openness.value).coerceAtLeast(0f))
        }
        return Outline.Rounded(
            RoundRect(
                rect = size.toRect(),
                topLeft = radius { it.topStart },
                topRight = radius { it.topEnd },
                bottomRight = radius { it.bottomEnd },
                bottomLeft = radius { it.bottomStart }
            )
        )
    }
}
