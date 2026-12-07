package com.charles.scamradar.app.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.School
import com.hartmann.crosspromo.ui.HartmannCrossPromoRow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.charles.scamradar.app.data.datastore.UserPrefs
import com.charles.scamradar.app.download.DownloadState
import com.charles.scamradar.app.download.ModelDownloadService
import com.charles.scamradar.app.download.ModelManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import com.charles.scamradar.app.data.datastore.UserPrefs.Companion.AUTO_SHARE_LIKELY_AND_SUSPICIOUS
import com.charles.scamradar.app.data.datastore.UserPrefs.Companion.AUTO_SHARE_LIKELY_ONLY
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onOpenFamily: () -> Unit = {},
    onOpenTrustScore: () -> Unit = {},
    onOpenHelp: () -> Unit = {},
    onReplayTutorial: () -> Unit = {},
    onOpenPremium: () -> Unit = {},
    onOpenAchievements: () -> Unit = {},
    onOpenMoreApps: () -> Unit = {},
    onOpenShieldSettings: () -> Unit = {},
    onOpenRecoveryHub: () -> Unit = {},
    onOpenRemoteSetup: () -> Unit = {},
    onOpenWeeklyDigest: () -> Unit = {},
    onOpenVerify: () -> Unit = {},
    onOpenSignIn: () -> Unit = {},
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val prefs = remember { UserPrefs(context) }
    val authRepo = remember { com.charles.scamradar.app.auth.AuthRepository(context) }
    val currentUser by authRepo.authState.collectAsState(initial = authRepo.currentUser)
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    val entitlementRepo = remember { com.charles.scamradar.app.premium.EntitlementRepository(context) }
    val entitlement by entitlementRepo.entitlement.collectAsState(initial = com.charles.scamradar.app.premium.EntitlementState.FREE)
    val wifiOnly by prefs.wifiOnlyDownload.collectAsState(initial = true)
    val careMode by prefs.careMode.collectAsState(initial = false)
    val careModeAutoShare by prefs.careModeAutoShare.collectAsState(initial = false)
    val careModeAutoShareThreshold by prefs.careModeAutoShareThreshold.collectAsState(initial = AUTO_SHARE_LIKELY_ONLY)
    val familyCode by prefs.familyCode.collectAsState(initial = "")
    val shieldEnabled by prefs.shieldEnabled.collectAsState(initial = false)
    val trendingAlerts by prefs.trendingAlertsEnabled.collectAsState(initial = true)
    val regionOverride by prefs.regionOverride.collectAsState(initial = "")
    val seniorEmergencyContact by prefs.seniorEmergencyContact.collectAsState(initial = "")

    var modelRefreshKey by remember { mutableIntStateOf(0) }
    var darkMode by remember { mutableStateOf(0) }
    val downloadProgress by ModelDownloadService.downloadProgress.collectAsState()
    val isDownloading = downloadProgress.state == DownloadState.DOWNLOADING ||
        downloadProgress.state == DownloadState.PAUSED
    val modelDownloaded = remember(modelRefreshKey, downloadProgress.state) {
        ModelManager.isModelDownloaded(context)
    }
    val partialModelPresent = remember(modelRefreshKey, downloadProgress.state) {
        ModelManager.isPartialModelPresent(context)
    }
    val modelSizeBytes = remember(modelRefreshKey, downloadProgress.state) {
        ModelManager.getModelFileSize(context)
    }

    LaunchedEffect(downloadProgress.state) {
        if (downloadProgress.state == DownloadState.COMPLETED) {
            modelRefreshKey++
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp, bottom = 16.dp)
        )

        com.charles.scamradar.app.premium.PremiumCard(
            entitlement = entitlement,
            onClick = onOpenPremium,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Account", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                if (currentUser != null) {
                    Text(
                        currentUser?.email ?: "Signed in",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { authRepo.signOut() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sign out")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showDeleteAccountDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Delete account")
                    }
                } else {
                    Text(
                        "Sign in to set up a family pod that survives reinstalls and device changes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenSignIn,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sign in")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        var requestShieldNotifPerm by remember { mutableStateOf(false) }
        com.charles.scamradar.app.shield.NotificationPermissionGate(
            triggerRequest = requestShieldNotifPerm,
            onConsumeTrigger = { requestShieldNotifPerm = false },
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Live Shield", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (shieldEnabled) "On — watching message notifications"
                            else "Off — turn on to scan inbound messages",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            "Ambient on-device scanning. Nothing is uploaded.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = shieldEnabled,
                        onCheckedChange = { v ->
                            coroutineScope.launch {
                                prefs.setShieldEnabled(v)
                                com.charles.scamradar.app.engagement.AchievementEngine.onShieldToggled(context, v)
                            }
                            if (v) requestShieldNotifPerm = true
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onOpenShieldSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("Live Shield settings")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SupportFeedbackSection()

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "AI Model",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (modelDownloaded) Icons.Default.CheckCircle else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (modelDownloaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            isDownloading -> "Downloading…"
                            modelDownloaded -> "Downloaded"
                            partialModelPresent -> "Incomplete download"
                            else -> "Not downloaded"
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                if ((modelDownloaded || partialModelPresent) && !isDownloading) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (partialModelPresent) {
                                "Downloaded ${formatModelSize(modelSizeBytes)} of ${formatModelSize(com.charles.scamradar.app.BuildConfig.MODEL_SIZE_BYTES)}. Re-download to use Gemma 4."
                            } else {
                                "Model size: ${formatModelSize(modelSizeBytes)}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (isDownloading) {
                    Spacer(modifier = Modifier.height(12.dp))
                    val total = downloadProgress.totalBytes
                    val downloaded = downloadProgress.bytesDownloaded
                    val fraction = if (total > 0L) {
                        (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val mbDone = (downloaded / (1024.0 * 1024.0)).toInt()
                    val mbTotal = if (total > 0L) (total / (1024.0 * 1024.0)).toInt() else 0
                    Text(
                        text = if (downloadProgress.state == DownloadState.PAUSED) {
                            "Paused • $mbDone / $mbTotal MB"
                        } else {
                            "${(fraction * 100).toInt()}% • $mbDone / $mbTotal MB"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if ((modelDownloaded || partialModelPresent) && !isDownloading) {
                    OutlinedButton(
                        onClick = {
                            ModelManager.deleteModel(context)
                            modelRefreshKey++
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text("Delete model")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        ModelDownloadService.startDownload(context)
                        modelRefreshKey++
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isDownloading
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDownload,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = when {
                            isDownloading -> "Downloading…"
                            modelDownloaded -> "Re-download model"
                            partialModelPresent -> "Re-download full Gemma 4 model"
                            else -> "Download model"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Wi-Fi only downloads",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Download model only on Wi-Fi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = wifiOnly,
                        onCheckedChange = { newValue ->
                            coroutineScope.launch { prefs.setWifiOnlyDownload(newValue) }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Help & tutorial",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                SettingsActionRow(
                    icon = Icons.AutoMirrored.Filled.Help,
                    title = "Help center",
                    subtitle = "Family, community reports, Care Mode, privacy, and scanning",
                    onClick = onOpenHelp
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsActionRow(
                    icon = Icons.Default.School,
                    title = "Replay onboarding tutorial",
                    subtitle = "Review the intro and model setup walkthrough anytime",
                    onClick = onReplayTutorial
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsActionRow(
                    icon = Icons.Default.Apps,
                    title = "More apps from this developer",
                    subtitle = "Check out our other privacy-first apps",
                    onClick = onOpenMoreApps
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        HartmannCrossPromoRow(
            placement = "settings",
            limit = 3,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Family",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenFamily)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (familyCode.isBlank()) "Set up a family pod" else "Family · $familyCode",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = if (familyCode.isBlank())
                                "Privately share scam alerts with up to 7 relatives"
                            else
                                "Tap to open family activity",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "→",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Care Mode",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Bigger text, simpler layout, spoken verdicts, no ads — for elderly relatives",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = careMode,
                        onCheckedChange = { newValue ->
                            coroutineScope.launch {
                                prefs.setCareMode(newValue)
                                prefs.setSeniorMode(newValue)
                            }
                        }
                    )
                }

                if (careMode) {
                    Spacer(modifier = Modifier.height(12.dp))
                    androidx.compose.material3.OutlinedTextField(
                        value = seniorEmergencyContact,
                        onValueChange = { v ->
                            coroutineScope.launch { prefs.setSeniorEmergencyContact(v) }
                        },
                        label = { Text("Emergency contact phone (\"Call my family\")") },
                        placeholder = { Text("+15551234567") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                }

                if (careMode && familyCode.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-share scams with family",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Choose which Care Mode scan results are shared automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = careModeAutoShare,
                            onCheckedChange = { newValue ->
                                coroutineScope.launch { prefs.setCareModeAutoShare(newValue) }
                            }
                        )
                    }
                    if (careModeAutoShare) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val thresholdOptions = listOf(
                            AUTO_SHARE_LIKELY_ONLY to "Likely scams only",
                            AUTO_SHARE_LIKELY_AND_SUSPICIOUS to "Likely + suspicious"
                        )
                        thresholdOptions.forEach { (value, label) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RadioButton(
                                    selected = careModeAutoShareThreshold == value,
                                    onClick = {
                                        coroutineScope.launch {
                                            prefs.setCareModeAutoShareThreshold(value)
                                        }
                                    },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenTrustScore)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your stats & Trust Score",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Streak, achievements, scans caught",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("→", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenAchievements)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Achievements", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "All badges and progress",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("→", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenRecoveryHub)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Recovery hub", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Resume any \"I've been scammed\" checklist",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("→", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                if (familyCode.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenWeeklyDigest)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Family weekly digest", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Monday summary for pod organizers",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("→", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenRemoteSetup)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Set up someone's phone", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "QR code to apply Senior Mode + pod join",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("→", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenVerify)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("\"It's really me\" verification", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "Send a signed link to prove a message is from you",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("→", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Trending alerts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Push when a scam trends in your area", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Max one alert per type per week. Region only — no PII.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = trendingAlerts,
                        onCheckedChange = { v ->
                            coroutineScope.launch { prefs.setTrendingAlertsEnabled(v) }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.OutlinedTextField(
                    value = regionOverride,
                    onValueChange = { v ->
                        coroutineScope.launch { prefs.setRegionOverride(v.take(2).uppercase()) }
                    },
                    label = { Text("Region override (2-letter, optional)") },
                    placeholder = { Text("e.g. US, GB, AU") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Dark mode",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(4.dp))

                val options = listOf("Follow system", "Light", "Dark")
                options.forEachIndexed { index, label ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = darkMode == index,
                            onClick = { darkMode = index },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Data",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Clear scan history")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "About",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "App version",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Version 1.0.0",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            openUrl(context, "https://chartmann1590.github.io/ScamRadar/privacy.html")
                        }
                        .padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Privacy Policy",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                SettingsLinkRow(
                    label = "Website",
                    url = "https://chartmann1590.github.io/ScamRadar/",
                    onClick = { openUrl(context, "https://chartmann1590.github.io/ScamRadar/") }
                )

                Spacer(modifier = Modifier.height(8.dp))

                SettingsLinkRow(
                    label = "Support development",
                    url = "buymeacoffee.com/charleshartmann",
                    onClick = { openUrl(context, "https://buymeacoffee.com/charleshartmann") }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "ScamRadar uses on-device AI to detect phishing, smishing, voice scams, and other fraudulent messages in real-time, keeping your data private and secure.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("Delete account?") },
            text = {
                Text(
                    "This permanently deletes your sign-in account and removes you from your family pod, including your member name. Any family pod you host will stop working for its members. Scan history stays only on this phone; clear it with Clear scan history. This can't be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        coroutineScope.launch {
                            val msg = when (val r = authRepo.deleteAccount()) {
                                com.charles.scamradar.app.auth.AuthRepository.DeleteOutcome.Deleted ->
                                    "Your account and family pod membership were deleted."
                                com.charles.scamradar.app.auth.AuthRepository.DeleteOutcome.NeedsRecentSignIn ->
                                    "For your security, sign out, sign in again, then tap Delete account once more."
                                is com.charles.scamradar.app.auth.AuthRepository.DeleteOutcome.Failed ->
                                    "Couldn't delete your account: ${r.reason}"
                            }
                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteAccountDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsLinkRow(
    label: String,
    url: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Language,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = url,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = ">",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private fun openUrl(context: android.content.Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
}

private fun formatModelSize(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val gb = bytes / (1000.0 * 1000.0 * 1000.0)
    return if (gb >= 1.0) {
        String.format("%.2f GB", gb)
    } else {
        String.format("%.0f MB", bytes / (1000.0 * 1000.0))
    }
}
