package com.prathyasha.prayer.ui

import android.Manifest
import android.app.Activity
import android.provider.Settings
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.prathyasha.prayer.BuildConfig
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.AppPreferences
import com.prathyasha.prayer.data.PrathyashaContent
import com.prathyasha.prayer.data.ThemeMode
import com.prathyasha.prayer.notifications.ReminderScheduler
import com.prathyasha.prayer.data.LocalizedText
import com.prathyasha.prayer.data.NotificationEnableAction
import com.prathyasha.prayer.data.isNotificationPermanentlyDenied
import com.prathyasha.prayer.data.notificationEnableAction
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

@Composable
fun SettingsScreen(
    language: AppLanguage,
    themeMode: ThemeMode,
    fontScale: Float,
    splashEnabled: Boolean = true,
    prefs: AppPreferences,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onChangeFontScale: (Float) -> Unit,
    onToggleSplashEnabled: (Boolean) -> Unit = {},
    onOpenArtCredits: () -> Unit = {},
    onShowTourAgain: () -> Unit = {},
    onOpenDrawer: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    var remindersEnabled by remember {
        mutableStateOf(
            prefs.hasRemindersOptedIn() &&
                (hasNotificationPermission || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU)
        )
    }

    // Permanent-denial detection: requested before + no rationale means
    // "don't ask again" — re-launching the dialog would silently fail,
    // so the toggle explains and routes to app settings instead.
    var permissionRequested by remember {
        mutableStateOf(prefs.hasRequestedNotificationPermission())
    }
    val activity = context as? Activity
    fun shouldShowRationale(): Boolean =
        activity?.shouldShowRequestPermissionRationale(
            Manifest.permission.POST_NOTIFICATIONS
        ) ?: false
    var permanentlyDenied by remember {
        mutableStateOf(
            isNotificationPermanentlyDenied(
                permissionGranted = hasNotificationPermission,
                permissionRequired = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                hasRequestedBefore = permissionRequested,
                shouldShowRationale = shouldShowRationale()
            )
        )
    }
    // Re-check on return (e.g. after enabling in system settings).
    // lifecycle-runtime-compose is not a dependency; the host activity
    // is the LifecycleOwner.
    val lifecycleOwner = context as? androidx.activity.ComponentActivity
    DisposableEffect(lifecycleOwner) {
        if (lifecycleOwner == null) return@DisposableEffect onDispose {}
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                } else {
                    true
                }
                hasNotificationPermission = granted
                permanentlyDenied = isNotificationPermanentlyDenied(
                    permissionGranted = granted,
                    permissionRequired = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                    hasRequestedBefore = permissionRequested,
                    shouldShowRationale = shouldShowRationale()
                )
                if (granted && prefs.hasRemindersOptedIn()) {
                    remindersEnabled = true
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
        if (granted) {
            ReminderScheduler.optInAndEnableDefaults(context)
            remindersEnabled = true
            Toast.makeText(
                context,
                if (language == AppLanguage.ML) "എല്ലാ പ്രാർത്ഥനാ ഓർമ്മപ്പെടുത്തലുകളും സജീവമാക്കി"
                else "All daily reminders enabled",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            prefs.setRemindersOptedIn(false)
            ReminderScheduler.cancelAll(context)
            remindersEnabled = false
            permanentlyDenied = isNotificationPermanentlyDenied(
                permissionGranted = false,
                permissionRequired = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                hasRequestedBefore = true,
                shouldShowRationale = shouldShowRationale()
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = contentPadding.calculateTopPadding())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material3.IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Rounded.Menu,
                    contentDescription = LocalizedText("മെനു", "Menu").get(language)
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (language == AppLanguage.ML) "ക്രമീകരണങ്ങൾ" else "Settings",
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    text = if (language == AppLanguage.ML) "ഭാഷ, അക്ഷര വലിപ്പം, ഓർമ്മപ്പെടുത്തലുകൾ" else "Language, text size & reminders",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

        // Language & Reading Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = if (language == AppLanguage.ML) "ഭാഷ (Language)" else "Language",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppLanguage.entries.forEach { langOption ->
                            FilterChip(
                                selected = language == langOption,
                                onClick = { onSelectLanguage(langOption) },
                                label = { Text(langOption.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (language == AppLanguage.ML) "ദൃശ്യരൂപം" else "Appearance",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(
                            ThemeMode.LIGHT to LocalizedText("ലൈറ്റ്", "Light").get(language),
                            ThemeMode.DARK to LocalizedText("ഡാർക്ക്", "Dark").get(language)
                        ).forEach { (mode, label) ->
                            FilterChip(
                                selected = themeMode == mode,
                                onClick = { onSelectThemeMode(mode) },
                                label = { Text(label) },
                                modifier = Modifier.heightIn(min = 48.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == AppLanguage.ML) "അക്ഷര വലിപ്പം" else "Prayer Text Size",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${(fontScale * 100).toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = fontScale,
                        onValueChange = onChangeFontScale,
                        valueRange = com.prathyasha.prayer.data.AppPreferences.FONT_SCALE_MIN..
                            com.prathyasha.prayer.data.AppPreferences.FONT_SCALE_MAX,
                        steps = 10
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .toggleable(
                                value = splashEnabled,
                                role = Role.Switch
                            ) { onToggleSplashEnabled(it) },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = if (language == AppLanguage.ML) "ആരംഭ വചനം (Splash Quote)" else "Daily Quote on Launch",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "ആപ്പ് തുറക്കുമ്പോൾ തിരുക്കുടുംബ ചിത്രവും വചനവും"
                                } else {
                                    "Show Holy Family art & random quote on open"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = splashEnabled,
                            onCheckedChange = null
                        )
                    }
                }
            }
        }

        // Daily Prayer Reminders Card (single toggle activates all reminders)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (language == AppLanguage.ML) "ദൈനംദിന പ്രാർത്ഥനാ ഓർമ്മപ്പെടുത്തൽ" else "Daily Prayer Reminders",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val onToggleReminders: (Boolean) -> Unit = { checked ->
                                if (checked) {
                                    val enableAction = notificationEnableAction(
                                        permissionGranted = hasNotificationPermission,
                                        permissionRequired = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
                                        hasRequestedBefore = permissionRequested,
                                        shouldShowRationale = shouldShowRationale()
                                    )
                                    if (enableAction == NotificationEnableAction.OPEN_APP_SETTINGS) {
                                        // Permanently denied: never re-ask;
                                        // the explanation + settings button
                                        // below is the one clear action.
                                        permanentlyDenied = true
                                    } else if (enableAction == NotificationEnableAction.REQUEST_PERMISSION) {
                                        prefs.setNotificationPermissionRequested()
                                        permissionRequested = true
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        ReminderScheduler.optInAndEnableDefaults(context)
                                        remindersEnabled = true
                                        Toast.makeText(
                                            context,
                                            if (language == AppLanguage.ML) "എല്ലാ പ്രാർത്ഥനാ ഓർമ്മപ്പെടുത്തലുകളും സജീവമാക്കി"
                                            else "All daily reminders enabled",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } else {
                                    prefs.setRemindersOptedIn(false)
                                    ReminderScheduler.cancelAll(context)
                                    remindersEnabled = false
                                }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .toggleable(value = remindersEnabled, role = Role.Switch) {
                                onToggleReminders(it)
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "നോട്ടിഫിക്കേഷൻ അനുവദിക്കുക"
                            } else {
                                "Enable Notifications"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f).padding(end = 12.dp)
                        )
                        Switch(
                            checked = remindersEnabled,
                            onCheckedChange = null
                        )
                    }
                    if (permanentlyDenied && !hasNotificationPermission) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "ഈ ഫോണിൽ പ്രത്യാശയ്ക്കുള്ള നോട്ടിഫിക്കേഷനുകൾ ഓഫ് ചെയ്തിരിക്കുന്നു. ഓർമ്മപ്പെടുത്തലുകൾ ലഭിക്കാൻ ഫോൺ ക്രമീകരണങ്ങളിൽ നോട്ടിഫിക്കേഷൻ അനുവദിക്കുക."
                            } else {
                                "Notifications for Prathyasha are turned off on this phone. Allow them in phone settings to receive reminders."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                try {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.fromParts("package", context.packageName, null)
                                        )
                                    )
                                } catch (_: Exception) {
                                    try {
                                        context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                    } catch (_: Exception) {
                                        // No settings activity on this device.
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = if (language == AppLanguage.ML) {
                                    "ഫോൺ ക്രമീകരണം തുറക്കുക"
                                } else {
                                    "Open phone settings"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Show tour again
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .smoothClickable(pressedScale = 0.98f, onClick = onShowTourAgain)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (language == AppLanguage.ML) "പരിചയപ്പെടുത്തൽ വീണ്ടും കാണുക" else "Show tour again",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (language == AppLanguage.ML) "കാണുക →" else "View →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Art Credits & Licences Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .smoothClickable(pressedScale = 0.98f, onClick = onOpenArtCredits)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "ബൈബിളും ചിത്രങ്ങളുടെ കടപ്പാടും"
                            } else {
                                "Bible & Art Credits"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "മലയാളം IRV ബൈബിൾ, തിരുച്ചിത്രങ്ങളുടെ ഉറവിടങ്ങളും ലൈസൻസുകളും"
                            } else {
                                "Malayalam IRV Bible & artwork Creative Commons licences"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (language == AppLanguage.ML) "കാണുക →" else "View →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Check for Updates Card (zero-permission direct APK download link)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .smoothClickable(pressedScale = 0.98f) {
                        val releasesUrl = "https://github.com/spinachh360/prathyasha-android/releases/latest/download/prathyasha-release.apk"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(releasesUrl))
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                if (language == AppLanguage.ML) "ബ്രൗസർ തുറക്കാനായില്ല" else "Could not open browser",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "അപ്ഡേറ്റുകൾ പരിശോധിക്കുക"
                            } else {
                                "Check for Updates"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "ഏറ്റവും പുതിയ APK നേരിട്ട് ഡൗൺലോഡ് ചെയ്യുക"
                            } else {
                                "Download the latest APK directly"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (language == AppLanguage.ML) "ഡൗൺലോഡ് →" else "Download →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // About Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Spa,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = if (language == AppLanguage.ML) "പ്രത്യാശ (Prathyasha) v${BuildConfig.VERSION_NAME}" else "Prathyasha (പ്രത്യാശ) v${BuildConfig.VERSION_NAME}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (language == AppLanguage.ML) {
                                "കേരളത്തിലെ കത്തോലിക്കാ വിശ്വാസികൾക്കായി ഒരുക്കിയ സമാധാന പ്രാർത്ഥനാ ആപ്പ് — ഓഫ്‌ലൈനായി ഉപയോഗിക്കാം. പരമ്പരാഗത പ്രാർത്ഥനകളുടെ ഔദ്യോഗിക ഇടവക രൂപം സഭാ അധികാരികളുമായി പരിശോധിച്ച് ഉറപ്പാക്കുന്ന പ്രവർത്തനം പുരോഗമിക്കുന്നു."
                            } else {
                                "A peaceful bilingual Catholic prayer companion crafted for Kerala — core features work offline; links open your browser only when tapped. Standard prayer texts are being verified with Church authorities for the official parish form."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
        }
    }
}
