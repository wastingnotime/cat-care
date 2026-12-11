package org.wastingnotime.catcare

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import java.time.*
import kotlin.concurrent.thread

/** One durable alarm for the next event; timestamps, not app lifetime, drive delivery. */
@Composable
internal fun ReminderSettings() {
    val context = LocalContext.current
    val prefs = remember { CareReminders.preferences(context) }
    var enabled by remember { mutableStateOf(prefs.getBoolean("enabled", true)) }
    var minutes by remember { mutableStateOf(prefs.getLong("minutes", 60).toString()) }
    var allowed by remember { mutableStateOf(CareReminders.allowed(context)) }
    val permission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            allowed = CareReminders.allowed(context)
            thread { CareReminders.sync(context.applicationContext) }
        }
    Text(tr(R.string.reminders), style = MaterialTheme.typography.titleMedium)
    androidx.compose.foundation.layout.Row(
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Text(tr(R.string.reminder_enable), androidx.compose.ui.Modifier.weight(1f))
        Switch(
            enabled,
            {
                enabled = it
                prefs.edit { putBoolean("enabled", it) }
                thread { CareReminders.sync(context.applicationContext) }
            },
            modifier =
                androidx.compose.ui.Modifier.semantics {
                    contentDescription = context.getString(R.string.reminder_enable)
                },
        )
    }
    if (enabled) {
        Choice(
            tr(R.string.reminder_before),
            linkedMapOf(
                "0" to tr(R.string.reminder_only_due),
                "15" to tr(R.string.reminder_15m),
                "60" to tr(R.string.reminder_1h),
                "1440" to tr(R.string.reminder_1d),
            ),
            minutes,
        ) {
            minutes = it
            prefs.edit { putLong("minutes", it.toLong()) }
            thread { CareReminders.sync(context.applicationContext) }
        }
        Text(tr(R.string.reminder_timing), color = Muted)
        if (!allowed)
            OutlinedButton(
                onClick = {
                    if (
                        Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS,
                            ) != PackageManager.PERMISSION_GRANTED
                    )
                        permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        )
                }
            ) {
                Text(tr(R.string.reminder_permission))
            }
    }
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        allowed = CareReminders.allowed(context)
        thread { CareReminders.sync(context.applicationContext) }
        onPauseOrDispose {}
    }
}
