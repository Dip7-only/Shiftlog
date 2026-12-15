package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.update.ReleaseMetadata
import com.example.data.update.UpdateError
import com.example.data.update.UpdateUiState
import com.example.data.update.VersionComparator
import com.example.ui.components.ErrorStateBanner
import com.example.ui.components.KeyValueDividerRow
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassPlumPanel
import com.example.ui.components.PrimaryMintButton
import com.example.ui.components.SecondaryGhostButton
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.ShiftLogIcons
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SurfaceWhite
import kotlin.math.roundToInt

/**
 * Clean SHIFTLOG Liquid Glass sheet presenting available GitHub Releases updates,
 * live HTTPS download progress, SHA-256 verification status, and Android Package Installer action.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateDialogSheet(
    state: UpdateUiState,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstallUpdate: () -> Unit,
    onSkipVersion: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val metadata: ReleaseMetadata = when (state) {
        is UpdateUiState.UpdateAvailable -> state.metadata
        is UpdateUiState.Downloading -> state.metadata
        is UpdateUiState.Verifying -> state.metadata
        is UpdateUiState.ReadyToInstall -> state.metadata
        is UpdateUiState.Error -> state.metadata ?: return
        else -> return
    }
    val isMandatory = when (state) {
        is UpdateUiState.UpdateAvailable -> state.isMandatory
        is UpdateUiState.Downloading -> state.isMandatory
        is UpdateUiState.Verifying -> state.isMandatory
        is UpdateUiState.ReadyToInstall -> state.isMandatory
        is UpdateUiState.Error -> state.isMandatory
        else -> false
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isMandatory) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (c.isDark) c.surface.copy(alpha = 0.96f) else c.background.copy(alpha = 0.97f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (c.isDark) SurfaceWhite.copy(alpha = 0.28f)
                            else c.inkMuted.copy(alpha = 0.28f)
                        ),
                )
            }
        },
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .testTag("update_dialog_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isMandatory) "Required Update" else "Update Available",
                        style = MaterialTheme.typography.titleLarge,
                        color = c.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Official SHIFTLOG GitHub Release • Data preserved",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!isMandatory) {
                    LiquidGlassIconButton(
                        icon = ShiftLogIcons.Close,
                        contentDescription = "Close update dialog",
                        onClick = onDismiss,
                        tint = c.inkMuted,
                    )
                }
            }

            // Midnight Plum Version Comparison Hero
            LiquidGlassPlumPanel(
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(18.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "NEW VERSION",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 1.2.sp,
                                ),
                                color = c.mint,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "v${metadata.versionName}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = SurfaceWhite,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = SurfaceWhite.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, SurfaceWhite.copy(alpha = 0.18f)),
                        ) {
                            Text(
                                text = VersionComparator.formatByteSize(metadata.apkSize),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = c.lavender,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Installed: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.72f),
                        )
                        Text(
                            text = "Build ${metadata.versionCode}",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.mint,
                        )
                    }
                }
            }

            // Release Notes & Metadata Summary
            ShiftLogCard(padding = PaddingValues(14.dp)) {
                Text(
                    text = "What's New",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.ink,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = metadata.releaseNotes.ifBlank { "Bug fixes, stability improvements, and performance enhancements." },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.inkSecondary,
                    modifier = Modifier.heightIn(max = 160.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                KeyValueDividerRow("APK Size", VersionComparator.formatByteSize(metadata.apkSize))
                KeyValueDividerRow(
                    label = "SHA-256 Verified",
                    value = "${metadata.sha256.take(12)}…${metadata.sha256.takeLast(8)}",
                    valueColor = c.mintText,
                    showDivider = false,
                )
            }

            // Download Progress / Verification / Ready / Error State
            when (state) {
                is UpdateUiState.Downloading -> {
                    val pct = (state.progress * 100f).roundToInt().coerceIn(0, 100)
                    ShiftLogCard(padding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Downloading APK…",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.ink,
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = c.mintText,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = c.mint,
                            trackColor = c.surfaceMuted,
                            strokeCap = StrokeCap.Round,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${VersionComparator.formatByteSize(state.bytesDownloaded)} of ${VersionComparator.formatByteSize(state.totalBytes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkMuted,
                        )
                    }
                }

                is UpdateUiState.Verifying -> {
                    ShiftLogCard(padding = PaddingValues(14.dp)) {
                        Text(
                            text = "Verifying SHA-256 checksum & signature…",
                            style = MaterialTheme.typography.titleSmall,
                            color = c.ink,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = c.mint,
                            trackColor = c.surfaceMuted,
                            strokeCap = StrokeCap.Round,
                        )
                    }
                }

                is UpdateUiState.ReadyToInstall -> {
                    ShiftLogCard(
                        padding = PaddingValues(14.dp),
                        borderColor = c.mint.copy(alpha = 0.45f),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = ShiftLogIcons.ShieldLock,
                                contentDescription = null,
                                tint = c.mintText,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "SHA-256 verified. Tap Install Update to open the official Android Package Installer. Your records remain safe.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.inkSecondary,
                            )
                        }
                    }
                }

                is UpdateUiState.Error -> {
                    ErrorStateBanner(message = state.error.userMessage)
                }

                else -> Unit
            }

            // Action Buttons
            when (state) {
                is UpdateUiState.Downloading -> {
                    SecondaryGhostButton(
                        text = "Cancel Download",
                        onClick = onCancelDownload,
                        contentColor = c.rose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("update_cancel_download_button"),
                    )
                }

                is UpdateUiState.Verifying -> {
                    // Wait cleanly for checksum verification to complete
                }

                is UpdateUiState.ReadyToInstall -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (!isMandatory) {
                            SecondaryGhostButton(
                                text = "Later",
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("update_later_button"),
                            )
                        }
                        PrimaryMintButton(
                            text = "Install Update",
                            icon = ShiftLogIcons.DownloadUpdate,
                            onClick = onInstallUpdate,
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("update_install_button"),
                        )
                    }
                }

                is UpdateUiState.Error -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (!isMandatory) {
                            SecondaryGhostButton(
                                text = "Later",
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("update_later_button"),
                            )
                        }
                        val actionLabel = if (state.error is UpdateError.InstallPermissionDenied) {
                            "Install Update"
                        } else {
                            "Retry Download"
                        }
                        PrimaryMintButton(
                            text = actionLabel,
                            icon = ShiftLogIcons.Refresh,
                            onClick = {
                                if (state.error is UpdateError.InstallPermissionDenied) {
                                    onInstallUpdate()
                                } else {
                                    onStartDownload()
                                }
                            },
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("update_retry_button"),
                        )
                    }
                }

                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (!isMandatory) {
                            SecondaryGhostButton(
                                text = "Later",
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("update_later_button"),
                            )
                        }
                        PrimaryMintButton(
                            text = "Update",
                            icon = ShiftLogIcons.DownloadUpdate,
                            onClick = onStartDownload,
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("update_download_button"),
                        )
                    }
                }
            }

            if (!isMandatory && state !is UpdateUiState.Downloading && state !is UpdateUiState.Verifying) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    TextButton(
                        onClick = onSkipVersion,
                        modifier = Modifier.testTag("update_skip_version_button"),
                    ) {
                        Text(
                            text = "Skip this version",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.inkMuted,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
