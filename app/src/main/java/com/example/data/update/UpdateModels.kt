package com.example.data.update

import java.util.Locale

/**
 * Official SHIFTLOG GitHub Release version metadata schema (hosted as version.json
 * alongside the signed release APK on GitHub Releases).
 */
data class ReleaseMetadata(
    val versionCode: Int,
    val versionName: String,
    val minimumSupportedVersionCode: Int,
    val releaseNotes: String,
    val apkDownloadUrl: String,
    val apkSize: Long,
    val sha256: String,
    val forceUpdate: Boolean,
)

sealed class UpdateError(val userMessage: String) {
    data object NoInternet : UpdateError(
        "No internet connection. Connect to Wi-Fi or mobile data and try again."
    )

    data object RepositoryNotConfigured : UpdateError(
        "Update source is not configured yet. Enter your official GitHub repository (owner/repo) in Update Settings."
    )

    data class GitHubUnavailable(val details: String? = null) : UpdateError(
        if (!details.isNullOrBlank()) {
            "GitHub Releases is currently unavailable ($details). Please try again later."
        } else {
            "GitHub Releases is currently unavailable. Please try again later."
        }
    )

    data class InvalidMetadata(val details: String) : UpdateError(
        "Update metadata is invalid: $details"
    )

    data class DownloadInterrupted(val details: String? = null) : UpdateError(
        if (!details.isNullOrBlank()) {
            "Download interrupted: $details"
        } else {
            "Download was interrupted. Check your connection and tap Retry."
        }
    )

    data class ChecksumMismatch(val expected: String, val actual: String) : UpdateError(
        "Security verification failed: SHA-256 checksum mismatch. The unverified file was deleted."
    )

    data object InstallPermissionDenied : UpdateError(
        "Install permission required. Enable 'Allow from this source' for SHIFTLOG in Android Settings, then tap Install Update again."
    )

    data class IncompatibleApk(val reason: String) : UpdateError(
        "Downloaded update is incompatible with this SHIFTLOG installation: $reason"
    )

    data class InsufficientStorage(
        val requiredBytes: Long,
        val availableBytes: Long,
    ) : UpdateError(
        "Not enough storage space to download this update. Requires at least ${VersionComparator.formatByteSize(requiredBytes)} free."
    )
}

class UpdateException(val error: UpdateError, cause: Throwable? = null) :
    Exception(error.userMessage, cause)

sealed class UpdateUiState {
    data object Idle : UpdateUiState()
    data object Checking : UpdateUiState()
    data class UpToDate(val checkedAtMillis: Long) : UpdateUiState()
    data class UpdateAvailable(
        val metadata: ReleaseMetadata,
        val isMandatory: Boolean,
    ) : UpdateUiState()

    data class Downloading(
        val metadata: ReleaseMetadata,
        val isMandatory: Boolean,
        val bytesDownloaded: Long,
        val totalBytes: Long,
    ) : UpdateUiState() {
        val progress: Float
            get() = if (totalBytes > 0L) {
                (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
    }

    data class Verifying(
        val metadata: ReleaseMetadata,
        val isMandatory: Boolean,
    ) : UpdateUiState()

    data class ReadyToInstall(
        val metadata: ReleaseMetadata,
        val isMandatory: Boolean,
        val apkFilePath: String,
    ) : UpdateUiState()

    data class Error(
        val error: UpdateError,
        val metadata: ReleaseMetadata? = null,
        val isMandatory: Boolean = false,
    ) : UpdateUiState()
}

object VersionComparator {

    /**
     * Compares remote release version against the currently installed version.
     * - Primary authority is Android [versionCode]: strictly greater means update available;
     *   strictly smaller is never offered (no downgrades).
     * - If [versionCode] is equal, falls back to numeric semantic comparison of [versionName]
     *   (e.g., "4.1.1" > "4.1.0").
     */
    fun isNewerVersion(
        remoteVersionCode: Int,
        remoteVersionName: String,
        currentVersionCode: Int,
        currentVersionName: String,
    ): Boolean {
        if (remoteVersionCode > currentVersionCode) return true
        if (remoteVersionCode < currentVersionCode) return false
        return compareVersionNames(remoteVersionName, currentVersionName) > 0
    }

    fun compareVersionNames(remote: String, current: String): Int {
        val remoteParts = parseSemanticParts(remote)
        val currentParts = parseSemanticParts(current)
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r.compareTo(c)
        }
        return 0
    }

    private fun parseSemanticParts(raw: String): List<Int> {
        val core = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
        if (core.isBlank()) return listOf(0)
        return core.split('.').map { part ->
            part.trim().toIntOrNull() ?: 0
        }
    }

    fun isMandatoryUpdate(
        metadata: ReleaseMetadata,
        currentVersionCode: Int,
    ): Boolean {
        return metadata.forceUpdate ||
            (metadata.minimumSupportedVersionCode > 0 && currentVersionCode < metadata.minimumSupportedVersionCode)
    }

    fun formatByteSize(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }
}
