package com.hehe.planduh.ui.screens.alarm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hehe.planduh.domain.reminder.alarm.AlarmService
import com.hehe.planduh.domain.reminder.model.ReminderRequest
import com.hehe.planduh.domain.reminder.scheduler.ReminderIntents
import com.hehe.planduh.domain.reminder.service.alarmSettings
import com.hehe.planduh.ui.theme.PlanduhColors
import com.hehe.planduh.ui.theme.PlanduhTheme

/** Full-screen alarm screen, shown over the lock screen while [AlarmService] rings. */
class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        val request = ReminderIntents.read(intent) ?: run {
            finish()
            return
        }
        val snoozeMinutes = alarmSettings().snoozeMinutes
        setContent {
            PlanduhTheme {
                AlarmScreen(
                    request = request,
                    snoozeMinutes = snoozeMinutes,
                    onSnooze = {
                        startService(AlarmService.snoozeIntent(this, request))
                        finish()
                    },
                    onStop = {
                        startService(AlarmService.stopIntent(this, request))
                        finish()
                    },
                )
            }
        }
    }
}

@Composable
private fun AlarmScreen(request: ReminderRequest, snoozeMinutes: Int, onSnooze: () -> Unit, onStop: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            request.title,
            style = MaterialTheme.typography.headlineMedium,
            color = PlanduhColors.TextPrimary,
            textAlign = TextAlign.Center,
        )
        if (request.text.isNotBlank()) {
            Text(
                request.text,
                style = MaterialTheme.typography.bodyLarge,
                color = PlanduhColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
        Button(onClick = onStop, modifier = Modifier.fillMaxWidth()) { Text("Matikan") }
        OutlinedButton(onClick = onSnooze, modifier = Modifier.fillMaxWidth()) {
            Text("Tunda $snoozeMinutes menit")
        }
    }
}
