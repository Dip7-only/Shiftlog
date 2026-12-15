package com.example.data.update

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.StatFs
import com.example.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.HttpsURLConnection
import kotlin.coroutines.coroutineContext

interface NetworkConnectivityChecker {
    fun isOnline(): Boolean
}

interface StorageSpaceChecker {
    fun availableBytes(directory: File): Long
}

interface UpdateNetworkClient {
    suspend fun fetchText(url: String): String
    suspend fun downloadFile(
        url: String,
        destination: File,
        expectedSizeBytes: Long,
        onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit,
    ): Long
}

data class UpdateCheckResult(
    val updateAvailable: Boolean,
    val metadata: ReleaseMetadata,
    val isMandatory: Boolean,
)

class AndroidNetworkConnectivityChecker(
    private val context: Context,
) : NetworkConnectivityChecker {
    override fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

class AndroidStorageSpaceChecker : StorageSpaceChecker {
    override fun availableBytes(directory: File): Long {
        if (!directory.exists()) directory.mkdirs()
        return runCatching { StatFs(directory.absolutePath).availableBytes }.getOrDefault(Long.MAX_VALUE)
    }
}

/**
 * HTTPS-only network client for GitHub Releases metadata and APK downloads.
 * Validates every redirect hop remains HTTPS on trusted GitHub hosts.
 */
class HttpsUpdateNetworkClient(
    private val userAgent: String = "SHIFTLOG-Android/${BuildConfig.VERSION_NAME}",
) : UpdateNetworkClient {

    companion object {
        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 30_000
        private const val MAX_REDIRECTS = 6
        private const val BUFFER_SIZE = 32 * 1024
    }

    override suspend fun fetchText(url: String): String = withContext(Dispatchers.IO) {
        val conn = openValidatedHttpsConnection(url, acceptHeader = "application/vnd.github+json, application/json")
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw mapHttpStatus(code)
            }
            conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    override suspend fun downloadFile(
        url: String,
        destination: File,
        expectedSizeBytes: Long,
        onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit,
    ): Long = withContext(Dispatchers.IO) {
        val conn = openValidatedHttpsConnection(url, acceptHeader = "application/octet-stream")
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw mapHttpStatus(code)
            }
            val serverLength = conn.contentLengthLong.takeIf { it > 0L } ?: expectedSizeBytes
            var downloaded = 0L
            val buffer = ByteArray(BUFFER_SIZE)
            destination.parentFile?.mkdirs()

            conn.inputStream.use { input ->
                FileOutputStream(destination).use { output ->
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read.toLong()
                        onProgress(downloaded, maxOf(serverLength, downloaded))
                    }
                    output.flush()
                }
            }
            downloaded
        } finally {
            conn.disconnect()
        }
    }

    private fun openValidatedHttpsConnection(
        initialUrl: String,
        acceptHeader: String,
    ): HttpsURLConnection {
        var currentUrl = initialUrl
        for (hop in 0..MAX_REDIRECTS) {
            if (!GitHubReleaseConfig.isTrustedGitHubHttpsUrl(currentUrl)) {
                throw UpdateException(
                    UpdateError.InvalidMetadata("Untrusted or non-HTTPS redirect target blocked.")
                )
            }
            val conn = (URL(currentUrl).openConnection() as? HttpsURLConnection)
                ?: throw UpdateException(UpdateError.InvalidMetadata("HTTPS connection required."))
            conn.instanceFollowRedirects = false
            conn.connectTimeout = CONNECT_TIMEOUT_MS
            conn.readTimeout = READ_TIMEOUT_MS
            conn.requestMethod = "GET"
            conn.setRequestProperty("User-Agent", userAgent)
            conn.setRequestProperty("Accept", acceptHeader)

            val status = conn.responseCode
            if (status in listOf(
                    HttpURLConnection.HTTP_MOVED_PERM,
                    HttpURLConnection.HTTP_MOVED_TEMP,
                    HttpURLConnection.HTTP_SEE_OTHER,
                    307,
                    308,
                )
            ) {
                val location = conn.getHeaderField("Location")?.trim()
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw UpdateException(UpdateError.GitHubUnavailable("Empty redirect location"))
                }
                currentUrl = URL(URL(currentUrl), location).toString()
                continue
            }
            return conn
        }
        throw UpdateException(UpdateError.GitHubUnavailable("Too many redirects"))
    }

    private fun mapHttpStatus(code: Int): UpdateException {
        return when (code) {
            404 -> UpdateException(UpdateError.GitHubUnavailable("No published release or version.json found (HTTP 404)"))
            403, 429 -> UpdateException(UpdateError.GitHubUnavailable("GitHub rate limit reached (HTTP $code)"))
            in 500..599 -> UpdateException(UpdateError.GitHubUnavailable("GitHub server error (HTTP $code)"))
            else -> UpdateException(UpdateError.GitHubUnavailable("HTTP $code"))
        }
    }
}

/**
 * Coordinates GitHub Releases update discovery, HTTPS APK download, SHA-256 checksum
 * verification, APK compatibility checks, and official Android Package Installer launch.
 */
class GitHubUpdateManager(
    private val updatesDir: File,
    private val networkClient: UpdateNetworkClient,
    private val connectivityChecker: NetworkConnectivityChecker,
    private val storageChecker: StorageSpaceChecker,
    private val apkInstaller: ApkInstaller,
) {
    companion object {
        const val UPDATES_DIR_NAME = "updates"
        private const val STORAGE_SAFETY_MARGIN_BYTES = 20L * 1024L * 1024L // 20 MB headroom

        fun createDefault(context: Context): GitHubUpdateManager {
            val appContext = context.applicationContext
            return GitHubUpdateManager(
                updatesDir = File(appContext.cacheDir, UPDATES_DIR_NAME),
                networkClient = HttpsUpdateNetworkClient(),
                connectivityChecker = AndroidNetworkConnectivityChecker(appContext),
                storageChecker = AndroidStorageSpaceChecker(),
                apkInstaller = AndroidApkInstaller(appContext),
            )
        }
    }

    /**
     * Checks GitHub Releases for a newer SHIFTLOG release.
     * Tries direct `releases/latest/download/version.json` first and falls back to
     * the GitHub REST API `/repos/{owner}/{repo}/releases/latest` if needed.
     */
    suspend fun checkForUpdate(
        repoSlug: String,
        currentVersionCode: Int,
        currentVersionName: String,
    ): Result<UpdateCheckResult> {
        val normalizedRepo = GitHubReleaseConfig.normalizeRepoSlug(repoSlug)
        if (normalizedRepo.isBlank()) {
            return Result.failure(UpdateException(UpdateError.RepositoryNotConfigured))
        }
        if (!GitHubReleaseConfig.isValidRepoSlug(normalizedRepo)) {
            return Result.failure(
                UpdateException(UpdateError.InvalidMetadata("Repository must be in 'owner/repo' format."))
            )
        }
        if (!connectivityChecker.isOnline()) {
            return Result.failure(UpdateException(UpdateError.NoInternet))
        }

        return try {
            val rawJson = fetchMetadataWithFallback(normalizedRepo)
            val metadata = ReleaseMetadataParser.parse(rawJson).getOrThrow()
            val isNewer = VersionComparator.isNewerVersion(
                remoteVersionCode = metadata.versionCode,
                remoteVersionName = metadata.versionName,
                currentVersionCode = currentVersionCode,
                currentVersionName = currentVersionName,
            )
            val isMandatory = isNewer && VersionComparator.isMandatoryUpdate(metadata, currentVersionCode)
            Result.success(
                UpdateCheckResult(
                    updateAvailable = isNewer,
                    metadata = metadata,
                    isMandatory = isMandatory,
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (ue: UpdateException) {
            Result.failure(ue)
        } catch (e: Throwable) {
            Result.failure(mapNetworkException(e, isDownload = false))
        }
    }

    /**
     * Downloads the release APK over HTTPS, checks available storage beforehand,
     * strictly verifies its SHA-256 checksum and Android package/signature compatibility,
     * and deletes any unverified or corrupted file immediately.
     */
    suspend fun downloadAndVerifyApk(
        metadata: ReleaseMetadata,
        currentVersionCode: Int,
        onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit,
    ): Result<File> {
        if (!GitHubReleaseConfig.isTrustedGitHubHttpsUrl(metadata.apkDownloadUrl)) {
            return Result.failure(
                UpdateException(UpdateError.InvalidMetadata("APK URL is not a trusted HTTPS GitHub URL."))
            )
        }
        if (!GitHubReleaseConfig.isValidSha256(metadata.sha256)) {
            return Result.failure(
                UpdateException(UpdateError.InvalidMetadata("Release metadata has an invalid SHA-256 checksum."))
            )
        }

        if (!updatesDir.exists()) {
            updatesDir.mkdirs()
        }

        val finalApkFile = File(updatesDir, "shiftlog_update_${metadata.versionCode}.apk")
        val partFile = File(updatesDir, "shiftlog_update_${metadata.versionCode}.apk.part")

        // Reuse existing verified APK if already cached and passes BOTH SHA-256 and package verification
        if (finalApkFile.exists() && finalApkFile.isFile) {
            val cachedVerify = ApkChecksumVerifier.verifyFileSha256(finalApkFile, metadata.sha256)
            if (cachedVerify.matches && apkInstaller.verifyApkCompatibility(finalApkFile, currentVersionCode).isSuccess) {
                onProgress(finalApkFile.length(), finalApkFile.length())
                return Result.success(finalApkFile)
            } else {
                finalApkFile.delete()
            }
        }

        if (!connectivityChecker.isOnline()) {
            return Result.failure(UpdateException(UpdateError.NoInternet))
        }

        val requiredBytes = metadata.apkSize + STORAGE_SAFETY_MARGIN_BYTES
        val availableBytes = storageChecker.availableBytes(updatesDir)
        if (availableBytes < requiredBytes) {
            return Result.failure(
                UpdateException(UpdateError.InsufficientStorage(requiredBytes, availableBytes))
            )
        }

        // Remove stale temp/old APK files before downloading
        cleanupOldUpdates(keepFileName = null)

        return try {
            val downloadedBytes = networkClient.downloadFile(
                url = metadata.apkDownloadUrl,
                destination = partFile,
                expectedSizeBytes = metadata.apkSize,
                onProgress = onProgress,
            )

            if (downloadedBytes <= 0L || !partFile.exists()) {
                partFile.delete()
                return Result.failure(
                    UpdateException(UpdateError.DownloadInterrupted("Downloaded file was empty."))
                )
            }

            if (metadata.apkSize > 0L && partFile.length() != metadata.apkSize) {
                partFile.delete()
                return Result.failure(
                    UpdateException(
                        UpdateError.DownloadInterrupted(
                            "Incomplete download (${partFile.length()} of ${metadata.apkSize} bytes)."
                        )
                    )
                )
            }

            // Mandatory SHA-256 verification BEFORE moving into final location or installing
            val checksum = ApkChecksumVerifier.verifyFileSha256(partFile, metadata.sha256)
            if (!checksum.matches) {
                partFile.delete()
                return Result.failure(
                    UpdateException(
                        UpdateError.ChecksumMismatch(
                            expected = checksum.expectedSha256,
                            actual = checksum.actualSha256,
                        )
                    )
                )
            }

            if (finalApkFile.exists()) finalApkFile.delete()
            if (!partFile.renameTo(finalApkFile)) {
                partFile.copyTo(finalApkFile, overwrite = true)
                partFile.delete()
            }

            // Mandatory package ID, versionCode, and signing certificate verification
            val compat = apkInstaller.verifyApkCompatibility(finalApkFile, currentVersionCode)
            if (compat.isFailure) {
                finalApkFile.delete()
                return Result.failure(
                    compat.exceptionOrNull()
                        ?: UpdateException(UpdateError.IncompatibleApk("APK verification failed."))
                )
            }

            Result.success(finalApkFile)
        } catch (ce: CancellationException) {
            partFile.delete()
            throw ce
        } catch (ue: UpdateException) {
            partFile.delete()
            Result.failure(ue)
        } catch (e: Throwable) {
            partFile.delete()
            Result.failure(mapNetworkException(e, isDownload = true))
        }
    }

    fun launchVerifiedInstaller(apkFile: File, expectedSha256: String, currentVersionCode: Int): Result<Unit> {
        if (!apkFile.exists()) {
            return Result.failure(UpdateException(UpdateError.DownloadInterrupted("Update file not found. Please download again.")))
        }
        // Re-verify SHA-256 immediately before handing off to Android Package Installer
        val checksum = ApkChecksumVerifier.verifyFileSha256(apkFile, expectedSha256)
        if (!checksum.matches) {
            apkFile.delete()
            return Result.failure(
                UpdateException(UpdateError.ChecksumMismatch(checksum.expectedSha256, checksum.actualSha256))
            )
        }
        return apkInstaller.launchInstaller(apkFile, currentVersionCode)
    }

    fun getUnknownSourcesSettingsIntent() = apkInstaller.createUnknownSourcesSettingsIntent()

    fun canRequestPackageInstalls(): Boolean = apkInstaller.canRequestPackageInstalls()

    private suspend fun fetchMetadataWithFallback(normalizedRepo: String): String {
        val directUrl = GitHubReleaseConfig.latestMetadataUrl(normalizedRepo)
        return try {
            networkClient.fetchText(directUrl)
        } catch (directErr: UpdateException) {
            if (directErr.error is UpdateError.GitHubUnavailable) {
                // Fallback to GitHub Releases API to locate the version.json asset dynamically
                val apiUrl = GitHubReleaseConfig.latestApiReleaseUrl(normalizedRepo)
                val apiJson = networkClient.fetchText(apiUrl)
                val assetUrl = ReleaseMetadataParser.extractVersionMetadataAssetUrl(apiJson).getOrThrow()
                networkClient.fetchText(assetUrl)
            } else {
                throw directErr
            }
        }
    }

    private fun cleanupOldUpdates(keepFileName: String?) {
        updatesDir.listFiles()?.forEach { file ->
            if (keepFileName == null || file.name != keepFileName) {
                runCatching { file.delete() }
            }
        }
    }

    private fun mapNetworkException(error: Throwable, isDownload: Boolean): UpdateException {
        if (error is UpdateException) return error
        val msg = error.message.orEmpty()
        return when {
            msg.contains("ENOSPC", ignoreCase = true) || msg.contains("No space", ignoreCase = true) ->
                UpdateException(UpdateError.InsufficientStorage(0L, 0L), error)
            error is UnknownHostException || error is ConnectException ->
                if (!connectivityChecker.isOnline()) {
                    UpdateException(UpdateError.NoInternet, error)
                } else {
                    UpdateException(
                        if (isDownload) UpdateError.DownloadInterrupted("Could not reach GitHub Releases.")
                        else UpdateError.GitHubUnavailable("Could not reach GitHub Releases"),
                        error,
                    )
                }
            error is SocketTimeoutException ->
                UpdateException(
                    if (isDownload) UpdateError.DownloadInterrupted("Connection timed out.")
                    else UpdateError.GitHubUnavailable("Connection timed out"),
                    error,
                )
            error is IOException ->
                UpdateException(
                    if (isDownload) UpdateError.DownloadInterrupted(error.message)
                    else UpdateError.GitHubUnavailable(error.message),
                    error,
                )
            else ->
                UpdateException(
                    if (isDownload) UpdateError.DownloadInterrupted(error.message)
                    else UpdateError.GitHubUnavailable(error.message),
                    error,
                )
        }
    }

}
