package one.muisnowdevs.apps.ndhucalendar.ui.component

import androidx.activity.compose.LocalActivity
import androidx.compose.animation.EnterExitState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import one.muisnowdevs.apps.ndhucalendar.ui.navigation.LocalWindowLayout

/**
 * Keeps the status bar's icons readable over [background] until this screen starts to leave. In a
 * pane, the screen stays below the status bar.
 */
@Composable
fun StatusBarIconsOver(background: Color) {
    if (LocalWindowLayout.current.hasTwoPanes) return

    val window = LocalActivity.current?.window ?: return
    val isShown =
        LocalNavAnimatedContentScope.current.transition.targetState == EnterExitState.Visible
    if (!isShown) return

    val needsDarkIcons = background.luminance() > 0.5f
    DisposableEffect(window, needsDarkIcons) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        val hadDarkIcons = controller.isAppearanceLightStatusBars
        controller.isAppearanceLightStatusBars = needsDarkIcons
        onDispose { controller.isAppearanceLightStatusBars = hadDarkIcons }
    }
}
