package com.example.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import java.io.File

interface ApkInstaller {
    fun verifyApkCompatibility(apkFile: File, currentVersionCode: Int): Result<Unit>
    fun canRequestPackageInstalls(): Boolean
    fun createUnknownSourcesSettingsIntent(): Intent
    fun createInstallIntent(apkFile: File): Intent
    fun launchInstaller(apkFile: File, currentVersionCode: Int): Result<Unit>
}

/**
 * Official Android Package Installer handoff for verified SHIFTLOG update APKs.
 * - Verifies package ID, versionCode (no downgrade), and signing certificate compatibility.
 * - Uses FileProvider over app-private cache/updates/ so no broad storage permissions are needed.
 * - Requests REQUEST_INSTALL_PACKAGES via Android Settings when required.
 * - Always opens Android's official user-confirmed Package Installer (never silent install).
 */
class AndroidApkInstaller(
    private val context: Context,
) : ApkInstaller {

    private val updatesDir: File
        get() = File(context.cacheDir, GitHubUpdateManager.UPDATES_DIR_NAME)

    override fun verifyApkCompatibility(apkFile: File, currentVersionCode: Int): Result<Unit> {
        if (!apkFile.exists() || !apkFile.isFile || apkFile.length() <= 0L) {
            return Result.failure(UpdateException(UpdateError.IncompatibleApk("Update file is missing or empty.")))
        }

        // Enforce path containment strictly within app-private cache/updates/
        val baseCanonical = updatesDir.canonicalPath
        val fileCanonical = apkFile.canonicalPath
        if (!fileCanonical.startsWith(baseCanonical + File.separator)) {
            return Result.failure(UpdateException(UpdateError.IncompatibleApk("Update file is outside the verified updates directory.")))
        }

        val pm = context.packageManager
        val archiveInfo = getArchivePackageInfo(pm, apkFile.absolutePath)
            ?: return Result.failure(
                UpdateException(UpdateError.IncompatibleApk("File is not a valid Android APK package."))
            )

        if (archiveInfo.packageName != context.packageName) {
            return Result.failure(
                UpdateException(
                    UpdateError.IncompatibleApk(
                        "Package ID '${archiveInfo.packageName}' does not match installed SHIFTLOG package '${context.packageName}'."
                    )
                )
            )
        }

        val archiveVersionCode = PackageInfoCompat.getLongVersionCode(archiveInfo)
        if (archiveVersionCode < currentVersionCode.toLong()) {
            return Result.failure(
                UpdateException(
                    UpdateError.IncompatibleApk(
                        "APK version ($archiveVersionCode) is older than installed version ($currentVersionCode)."
                    )
                )
            )
        }

        // Verify signing certificate matches currently installed app so existing local DB & settings are preserved
        val installedDigests = getInstalledSigningDigests(pm, context.packageName)
        val archiveDigests = extractSigningDigests(archiveInfo)
        if (installedDigests.isNotEmpty() && archiveDigests.isNotEmpty()) {
            val sharesSigner = installedDigests.any { it in archiveDigests }
            if (!sharesSigner) {
                return Result.failure(
                    UpdateException(
                        UpdateError.IncompatibleApk(
                            "Signing certificate does not match the installed SHIFTLOG app."
                        )
                    )
                )
            }
        }

        return Result.success(Unit)
    }

    override fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    override fun createUnknownSourcesSettingsIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    override fun createInstallIntent(apkFile: File): Intent {
        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    override fun launchInstaller(apkFile: File, currentVersionCode: Int): Result<Unit> {
        val compat = verifyApkCompatibility(apkFile, currentVersionCode)
        if (compat.isFailure) return compat

        if (!canRequestPackageInstalls()) {
            return Result.failure(UpdateException(UpdateError.InstallPermissionDenied))
        }

        return runCatching {
            val installIntent = createInstallIntent(apkFile)
            context.startActivity(installIntent)
        }.recoverCatching { err ->
            throw UpdateException(
                UpdateError.IncompatibleApk(err.message ?: "Unable to launch Android Package Installer."),
                err,
            )
        }
    }

    @Suppress("DEPRECATION")
    private fun getArchivePackageInfo(pm: PackageManager, apkPath: String): PackageInfo? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(
                apkPath,
                PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong()),
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            pm.getPackageArchiveInfo(apkPath, PackageManager.GET_SIGNING_CERTIFICATES)
        } else {
            pm.getPackageArchiveInfo(apkPath, PackageManager.GET_SIGNATURES)
        }
    }

    @Suppress("DEPRECATION")
    private fun getInstalledSigningDigests(pm: PackageManager, packageName: String): Set<String> {
        val pkgInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong()),
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
            }
        }.getOrNull() ?: return emptySet()
        return extractSigningDigests(pkgInfo)
    }

    @Suppress("DEPRECATION")
    private fun extractSigningDigests(pkgInfo: PackageInfo): Set<String> {
        val sigs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = pkgInfo.signingInfo
            when {
                info == null -> pkgInfo.signatures?.toList().orEmpty()
                info.hasMultipleSigners() -> info.apkContentsSigners?.toList().orEmpty()
                else -> info.signingCertificateHistory?.toList().orEmpty()
            }
        } else {
            pkgInfo.signatures?.toList().orEmpty()
        }
        return sigs.map { sig -> ApkChecksumVerifier.computeSha256(sig.toByteArray()) }.toSet()
    }
}
