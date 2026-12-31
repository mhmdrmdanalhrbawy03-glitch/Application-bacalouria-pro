package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ai.configureAppCheck
import com.example.prayer.AdhanAlarmScheduler
import com.example.prayer.NotificationDeepLinkBus
import com.example.ui.AcademyApp
import com.example.ui.theme.ManarAcademyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        // STEP 2: Prepare automatic Adhan, Pre-Adhan, Friday Kahf, and Adhkar notification channels & schedules
        runCatching { AdhanAlarmScheduler.ensureChannelsAndSchedule(this) }

        // STEP 3: Route any notification deep-link into the active Compose shell
        NotificationDeepLinkBus.emitFromIntent(intent)

        // STEP 4: Enable edge-to-edge and launch UI
        enableEdgeToEdge()
        setContent {
            ManarAcademyTheme {
                AcademyApp()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        NotificationDeepLinkBus.emitFromIntent(intent)
    }
}
