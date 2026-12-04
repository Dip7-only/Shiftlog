package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.domain.CurrencyOption
import com.example.ui.components.ConfirmDangerDialog
import com.example.ui.components.FilterPillChip
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShiftLogBrandMark
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.ShiftLogDimens
import com.example.ui.components.ShiftLogGlassIconBadge
import com.example.ui.components.ShiftLogIcons
import com.example.ui.components.ShiftLogTopAppBar
import com.example.ui.components.ShiftLogWordmark
import com.example.ui.components.shiftLogScrollContentPadding
import com.example.ui.theme.BrandDeepNavy
import com.example.ui.theme.BrandDeepNavyElevated
import com.example.ui.theme.BrandEmeraldGreen
import com.example.ui.theme.BrandSpotifyGreen
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SurfaceWhite

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    totalWorksCount: Int,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onCurrencyChange: (CurrencyOption) -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onExportAllRecordsCsv: () -> Unit,
    onExportAnalyticsPdf: () -> Unit,
    onUndoRestore: () -> Unit,
    onDeleteAllData: () -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("settings_screen"),
        contentPadding = shiftLogScrollContentPadding(hasFab = false),
        verticalArrangement = Arrangement.spacedBy(ShiftLogDimens.SectionGap),
    ) {
        // Unified Top App Bar
        item {
            ShiftLogTopAppBar(
                title = "Profile & Settings",
                subtitle = "Appearance, currency, backups & data",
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

        // SHIFTLOG Brand Identity Banner (Deep Navy + Spotify/Emerald Green)
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = BrandDeepNavy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .background(Brush.horizontalGradient(listOf(BrandDeepNavy, BrandDeepNavyElevated)))
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ShiftLogBrandMark(size = 52.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ShiftLogWordmark(
                                onDarkSurface = true,
                                logoHeight = 20.dp,
                            )
                            Surface(
                                shape = CircleShape,
                                color = BrandSpotifyGreen.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, BrandEmeraldGreen.copy(alpha = 0.35f)),
                            ) {
                                Text(
                                    text = "v4.0.0",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandEmeraldGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = "100% offline ledger • $totalWorksCount saved ${if (totalWorksCount == 1) "record" else "records"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.72f),
                        )
                    }
                }
            }
        }

        // Appearance
        item {
            ShiftLogCard {
                SectionHeader(
                    title = "Appearance",
                    subtitle = "Midnight Plum dark or Cloud White light",
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterPillChip(
                            label = when (mode) {
                                ThemeMode.LIGHT -> "Light"
                                ThemeMode.DARK -> "Dark"
                                ThemeMode.SYSTEM -> "System"
                            },
                            selected = preferences.themeMode == mode,
                            onClick = { onThemeChange(mode) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Currency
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

        // Backup & Exports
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
                    subtitle = "Full v4 backup including tips, expenses & payments",
                    onClick = onExportJsonBackup,
                    testTag = "settings_export_json",
                )
                HorizontalDivider(color = c.border.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 16.dp))
                SettingsActionRow(
                    icon = ShiftLogIcons.Restore,
                    iconBg = c.lavenderSoft,
                    iconTint = c.lavenderText,
                    title = "Restore JSON Backup",
                    subtitle = "Merge or replace from any SHIFTLOG v1–v4 backup",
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

        // Privacy & Offline Notice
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
                            text = "All work shifts, payments, tips, and personal expenses stay strictly on your device in an encrypted-capable local database. Export JSON backups periodically for peace of mind.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkMuted,
                        )
                    }
                }
            }
        }

        // Danger Zone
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
