package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.data.update.UpdateUiState
import com.example.domain.CurrencyOption
import com.example.ui.components.ConfirmDangerDialog
import com.example.ui.components.FilterPillChip
import com.example.ui.components.KeyValueDividerRow
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassPlumPanel
import com.example.ui.components.PrimaryMintButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShiftLogBrandMark
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.ShiftLogDimens
import com.example.ui.components.ShiftLogGlassIconBadge
import com.example.ui.components.ShiftLogIcons
import com.example.ui.components.ShiftLogTopAppBar
import com.example.ui.components.ShiftLogWordmark
import com.example.ui.components.shiftLogScrollContentPadding
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SurfaceWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    totalWorksCount: Int,
    updateUiState: UpdateUiState,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onCurrencyChange: (CurrencyOption) -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onExportAllRecordsCsv: () -> Unit,
    onExportAnalyticsPdf: () -> Unit,
    onUndoRestore: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onAutoCheckUpdatesChange: (Boolean) -> Unit,
    onAutoDownloadUpdatesChange: (Boolean) -> Unit,
    onSaveGitHubRepo: (String, (String) -> Unit, () -> Unit) -> Unit,
    onDeleteAllData: () -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showRepoDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("settings_screen"),
        contentPadding = shiftLogScrollContentPadding(hasFab = false),
        verticalArrangement = Arrangement.spacedBy(ShiftLogDimens.SectionGap),
    ) {
        // 1. Unified Top App Bar
        item {
            ShiftLogTopAppBar(
                title = "Profile & Settings",
                subtitle = "Appearance, currency, backups & privacy",
                leading = {
                    LiquidGlassIconButton(
                        icon = ShiftLogIcons.ArrowBack,
                        contentDescription = "Back to Home",
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button"),
                    )
                },
            )
        }

        // 2. SHIFTLOG Brand Identity Card
        item {
            LiquidGlassPlumPanel(
                shape = RoundedCornerShape(ShiftLogDimens.HeroCorner),
                padding = PaddingValues(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ShiftLogBrandMark(size = 54.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        ShiftLogWordmark(
                            onDarkSurface = true,
                            logoHeight = 20.dp,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Your Work. Your Money. Your Records.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "$totalWorksCount saved ${if (totalWorksCount == 1) "record" else "records"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.mint,
                        )
                    }
                }
            }
        }

        // 3. Appearance (Light / Dark / System)
        item {
            ShiftLogCard {
                SectionHeader(
                    title = "Appearance",
                    subtitle = "Choose light mode, dark mode, or system default",
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterPillChip(
                            label = mode.label,
                            selected = preferences.themeMode == mode,
                            onClick = { onThemeChange(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_mode_${mode.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        // 4. Currency
        item {
            ShiftLogCard {
                SectionHeader(
                    title = "Currency",
                    subtitle = "Applied across all dashboards, charts, and exports",
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CurrencyOption.entries.forEach { opt ->
                        FilterPillChip(
                            label = "${opt.symbol.trim()} ${opt.code}",
                            selected = preferences.currency == opt,
                            onClick = { onCurrencyChange(opt) },
                        )
                    }
                }
            }
        }

        // 5. Backup & Exports
        item {
            ShiftLogCard(padding = PaddingValues(0.dp)) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp)) {
                    SectionHeader(
                        title = "Backup & Exports",
                        subtitle = "Save or restore your full history safely",
                    )
                }
                SettingsActionRow(
                    icon = ShiftLogIcons.Backup,
                    iconBg = c.mintSoft,
                    iconTint = c.mintText,
                    title = "Export JSON Backup",
                    subtitle = "Full backup including tips, expenses & payments",
                    onClick = onExportJsonBackup,
                    testTag = "settings_export_json",
                )
                HorizontalDivider(color = c.border.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingsActionRow(
                    icon = ShiftLogIcons.Restore,
                    iconBg = c.lavenderSoft,
                    iconTint = c.lavenderText,
                    title = "Restore JSON Backup",
                    subtitle = "Merge or replace from any SHIFTLOG backup",
                    onClick = onImportJsonBackup,
                    testTag = "settings_restore_json",
                )
                HorizontalDivider(color = c.border.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingsActionRow(
                    icon = ShiftLogIcons.ExportCsv,
                    iconBg = c.mintSoft,
                    iconTint = c.mintText,
                    title = "Export All Records (CSV)",
                    subtitle = "Spreadsheet-ready ledger of every shift",
                    onClick = onExportAllRecordsCsv,
                    testTag = "settings_export_csv",
                )
                HorizontalDivider(color = c.border.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingsActionRow(
                    icon = ShiftLogIcons.ExportPdf,
                    iconBg = c.lavenderSoft,
                    iconTint = c.lavenderText,
                    title = "Export Analytics Report (PDF)",
                    subtitle = "Branded summary with charts and shift table",
                    onClick = onExportAnalyticsPdf,
                    testTag = "settings_export_pdf",
                )
                if (preferences.hasUndoRestoreSnapshot) {
                    HorizontalDivider(color = c.border.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsActionRow(
                        icon = ShiftLogIcons.Undo,
                        iconBg = c.lavenderSoft,
                        iconTint = c.lavenderText,
                        title = "Undo Last Restore",
                        subtitle = "Revert database to the snapshot before restore",
                        onClick = onUndoRestore,
                        testTag = "settings_undo_restore",
                    )
                }
            }
        }

        // 5b. App Updates (GitHub Releases)
        item {
            AppUpdatesSettingsCard(
                preferences = preferences,
                updateUiState = updateUiState,
                onCheckForUpdates = onCheckForUpdates,
                onOpenUpdateDialog = onOpenUpdateDialog,
                onAutoCheckUpdatesChange = onAutoCheckUpdatesChange,
                onAutoDownloadUpdatesChange = onAutoDownloadUpdatesChange,
                onConfigureRepo = { showRepoDialog = true },
            )
        }

        // 6. Privacy & Offline Storage Notice
        item {
            ShiftLogCard {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ShiftLogGlassIconBadge(
                        icon = ShiftLogIcons.ShieldLock,
                        tint = c.mintText,
                        containerColor = c.mintSoft,
                        badgeSize = 40.dp,
                        iconSize = 20.dp,
                        cornerRadius = 12.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Private & Offline by Design",
                            style = MaterialTheme.typography.titleSmall,
                            color = c.ink,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "All work shifts, payments, tips, and personal expenses stay strictly on your device in an offline local ledger. Export JSON backups periodically for peace of mind.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkMuted,
                        )
                    }
                }
            }
        }

        // 7. Danger Zone
        item {
            ShiftLogCard(
                padding = PaddingValues(0.dp),
                borderColor = c.rose.copy(alpha = 0.35f),
            ) {
                SettingsActionRow(
                    icon = ShiftLogIcons.Delete,
                    iconBg = c.roseSoft,
                    iconTint = c.rose,
                    title = "Delete All Data",
                    subtitle = "Permanently wipe all saved shifts and payments",
                    titleColor = c.rose,
                    onClick = { showDeleteConfirm = true },
                    testTag = "settings_delete_all",
                )
            }
        }
    }

    if (showDeleteConfirm) {
        ConfirmDangerDialog(
            title = "Delete all records?",
            body = "This will permanently remove all $totalWorksCount work records and payment entries on this device. Export a JSON backup first if you want to keep a copy.",
            confirmLabel = "Delete Everything",
            onConfirm = {
                showDeleteConfirm = false
                onDeleteAllData()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }

    if (showRepoDialog) {
        GitHubRepoConfigDialog(
            initialRepo = preferences.githubUpdateRepo,
            onDismiss = { showRepoDialog = false },
            onSave = { value, onError ->
                onSaveGitHubRepo(value, onError) {
                    showRepoDialog = false
                }
            },
        )
    }
}

@Composable
private fun AppUpdatesSettingsCard(
    preferences: UserPreferences,
    updateUiState: UpdateUiState,
    onCheckForUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    onAutoCheckUpdatesChange: (Boolean) -> Unit,
    onAutoDownloadUpdatesChange: (Boolean) -> Unit,
    onConfigureRepo: () -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val lastCheckText = remember(preferences.lastUpdateCheckMillis) {
        if (preferences.lastUpdateCheckMillis <= 0L) {
            "Never"
        } else {
            SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                .format(Date(preferences.lastUpdateCheckMillis))
        }
    }
    val hasActionableUpdate = updateUiState is UpdateUiState.UpdateAvailable ||
        updateUiState is UpdateUiState.Downloading ||
        updateUiState is UpdateUiState.Verifying ||
        updateUiState is UpdateUiState.ReadyToInstall

    ShiftLogCard(padding = PaddingValues(0.dp)) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)) {
            SectionHeader(
                title = "App Updates",
                subtitle = "Verified APK updates from GitHub Releases",
            )
            Spacer(modifier = Modifier.height(10.dp))
            KeyValueDividerRow(
                label = "Current Version",
                value = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                valueColor = c.ink,
            )
            KeyValueDividerRow(
                label = "Last Update Check",
                value = lastCheckText,
                valueColor = c.inkSecondary,
                showDivider = false,
            )
        }

        HorizontalDivider(color = c.border.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 16.dp))

        SettingsActionRow(
            icon = ShiftLogIcons.DownloadUpdate,
            iconBg = c.mintSoft,
            iconTint = c.mintText,
            title = "GitHub Release Source",
            subtitle = preferences.githubUpdateRepo.ifBlank { "Not configured — tap to set owner/repo" },
            onClick = onConfigureRepo,
            testTag = "settings_github_repo",
        )

        HorizontalDivider(color = c.border.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 16.dp))

        SettingsToggleRow(
            title = "Automatic Update Check",
            subtitle = "Check once when SHIFTLOG opens",
            checked = preferences.autoCheckUpdates,
            onCheckedChange = onAutoCheckUpdatesChange,
            testTag = "settings_auto_check_updates",
        )

        HorizontalDivider(color = c.border.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 16.dp))

        SettingsToggleRow(
            title = "Auto Download Updates",
            subtitle = "Download & verify new releases automatically",
            checked = preferences.autoDownloadUpdates,
            onCheckedChange = onAutoDownloadUpdatesChange,
            testTag = "settings_auto_download_updates",
        )

        // Compact live status / progress indicator
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (updateUiState) {
                is UpdateUiState.Checking -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = c.mint,
                        )
                        Text(
                            text = "Checking GitHub Releases...",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkMuted,
                        )
                    }
                }
                is UpdateUiState.UpToDate -> {
                    Text(
                        text = "You are on the latest version of SHIFTLOG.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.mintText,
                    )
                }
                is UpdateUiState.UpdateAvailable -> {
                    Text(
                        text = "Update v${updateUiState.metadata.versionName} is available.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = c.mintText,
                    )
                }
                is UpdateUiState.Downloading -> {
                    val pct = (updateUiState.progress * 100f).toInt()
                    Text(
                        text = "Downloading v${updateUiState.metadata.versionName} • $pct%",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkSecondary,
                    )
                    LinearProgressIndicator(
                        progress = { updateUiState.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = c.mint,
                        trackColor = c.mintSoft,
                        strokeCap = StrokeCap.Round,
                    )
                }
                is UpdateUiState.Verifying -> {
                    Text(
                        text = "Verifying SHA-256 checksum & APK signature...",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.mintText,
                    )
                }
                is UpdateUiState.ReadyToInstall -> {
                    Text(
                        text = "v${updateUiState.metadata.versionName} verified & ready to install.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = c.mintText,
                    )
                }
                is UpdateUiState.Error -> {
                    Text(
                        text = updateUiState.error.userMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.rose,
                    )
                }
                is UpdateUiState.Idle -> Unit
            }

            PrimaryMintButton(
                text = when (updateUiState) {
                    is UpdateUiState.Checking -> "Checking..."
                    is UpdateUiState.UpdateAvailable -> "View Update v${updateUiState.metadata.versionName}"
                    is UpdateUiState.Downloading -> "View Download Progress"
                    is UpdateUiState.Verifying -> "Verifying Update..."
                    is UpdateUiState.ReadyToInstall -> "Install Update v${updateUiState.metadata.versionName}"
                    else -> "Check for Updates"
                },
                icon = if (hasActionableUpdate) ShiftLogIcons.DownloadUpdate else ShiftLogIcons.Refresh,
                enabled = updateUiState !is UpdateUiState.Checking && updateUiState !is UpdateUiState.Verifying,
                onClick = {
                    if (hasActionableUpdate) onOpenUpdateDialog() else onCheckForUpdates()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_check_updates"),
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val c = ShiftLogThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = c.ink,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.inkMuted,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MidnightPlum,
                checkedTrackColor = c.mint,
                uncheckedThumbColor = c.inkMuted,
                uncheckedTrackColor = c.surfaceMuted,
                uncheckedBorderColor = c.border,
            ),
        )
    }
}

@Composable
private fun GitHubRepoConfigDialog(
    initialRepo: String,
    onDismiss: () -> Unit,
    onSave: (String, (String) -> Unit) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    var input by remember(initialRepo) { mutableStateOf(initialRepo) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (c.isDark) c.surface else SurfaceWhite,
        title = {
            Text(
                text = "GitHub Release Source",
                style = MaterialTheme.typography.titleMedium,
                color = c.ink,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Enter your GitHub repository in owner/repo format. SHIFTLOG fetches version.json and verified APKs strictly over HTTPS from GitHub Releases.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkMuted,
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        input = it
                        errorMsg = null
                    },
                    label = { Text("Repository (owner/repo)") },
                    placeholder = { Text("your-username/shiftlog") },
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg ->
                        { Text(msg, color = c.rose) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("github_repo_input"),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(input) { err -> errorMsg = err } },
                modifier = Modifier.testTag("github_repo_save"),
            ) {
                Text("Save", color = c.mintText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = c.inkMuted)
            }
        },
    )
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    titleColor: Color? = null,
) {
    val c = ShiftLogThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ShiftLogGlassIconBadge(
            icon = icon,
            tint = iconTint,
            containerColor = iconBg,
            badgeSize = 40.dp,
            iconSize = 20.dp,
            cornerRadius = 12.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = titleColor ?: c.ink,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.inkMuted,
            )
        }
        Icon(
            imageVector = ShiftLogIcons.ChevronRight,
            contentDescription = null,
            tint = c.inkMuted,
            modifier = Modifier.size(18.dp),
        )
    }
}
