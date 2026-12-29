package one.muisnowdevs.apps.ndhucalendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import one.muisnowdevs.apps.ndhucalendar.ui.CalendarApp
import one.muisnowdevs.apps.ndhucalendar.ui.theme.NDHUCalendarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NDHUCalendarTheme { CalendarApp() }
        }
    }
}
