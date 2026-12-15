package com.example.data.update

import org.json.JSONException
import org.json.JSONObject
import java.net.URI

/**
 * Constructs and validates official GitHub Releases HTTPS URLs and parses
 * SHIFTLOG version.json release metadata strictly without fake defaults.
 */
object GitHubReleaseConfig {
    private val REPO_SLUG_REGEX = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")
    private val SHA256_REGEX = Regex("^[a-fA-F0-9]{64}$")

    private val ALLOWED_GITHUB_HOSTS = setOf(
        "github.com",
        "api.github.com",
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "raw.githubusercontent.com",
        "uploads.github.com",
    )

    fun normalizeRepoSlug(raw: String): String {
        val trimmed = raw.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .trim('/')
        // Strip trailing /releases or .git if user pasted a full GitHub repo URL
        return trimmed
            .substringBefore("/releases")
            .removeSuffix(".git")
            .trim('/')
    }

    fun isValidRepoSlug(raw: String): Boolean {
        val normalized = normalizeRepoSlug(raw)
        if (!REPO_SLUG_REGEX.matches(normalized)) return false
        val parts = normalized.split('/')
        if (parts.size != 2) return false
        if (parts.any { it == "." || it == ".." || it.contains("..") }) return false
        return true
    }

    /**
     * Direct GitHub Releases download endpoint for the latest release's version.json asset.
     */
    fun latestMetadataUrl(repoSlug: String): String {
        val normalized = normalizeRepoSlug(repoSlug)
        require(isValidRepoSlug(normalized)) { "Invalid GitHub repository format. Expected 'owner/repo'." }
        return "https://github.com/$normalized/releases/latest/download/version.json"
    }

    /**
     * Official GitHub REST API v3 endpoint for the latest published release.
     */
    fun latestApiReleaseUrl(repoSlug: String): String {
        val normalized = normalizeRepoSlug(repoSlug)
        require(isValidRepoSlug(normalized)) { "Invalid GitHub repository format. Expected 'owner/repo'." }
        return "https://api.github.com/repos/$normalized/releases/latest"
    }

    /**
     * Enforces HTTPS-only connections restricted to official GitHub / GitHubusercontent hosts.
     */
    fun isTrustedGitHubHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return false
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        val host = uri.host?.lowercase() ?: return false
        if (host.isBlank()) return false
        return host in ALLOWED_GITHUB_HOSTS || host.endsWith(".githubusercontent.com")
    }

    fun isValidSha256(raw: String): Boolean = SHA256_REGEX.matches(raw.trim())
}

object ReleaseMetadataParser {
    private const val MAX_APK_SIZE_BYTES = 500L * 1024L * 1024L // 500 MB safety cap

    fun parse(jsonString: String): Result<ReleaseMetadata> = runCatching {
        if (jsonString.isBlank()) {
            throw UpdateException(UpdateError.InvalidMetadata("Empty version metadata response."))
        }
        val obj = try {
            JSONObject(jsonString)
        } catch (e: JSONException) {
            throw UpdateException(UpdateError.InvalidMetadata("Malformed JSON in version metadata."), e)
        }

        val versionCode = readStrictInt(obj, "versionCode", minValue = 1)
        val versionName = readStrictNonBlankString(obj, "versionName")
        val minSupported = readStrictInt(obj, "minimumSupportedVersionCode", minValue = 0)
        if (minSupported > versionCode) {
            throw UpdateException(
                UpdateError.InvalidMetadata("minimumSupportedVersionCode cannot exceed versionCode.")
            )
        }
        val releaseNotes = if (obj.has("releaseNotes") && !obj.isNull("releaseNotes")) {
            val raw = obj.get("releaseNotes")
            if (raw !is String) {
                throw UpdateException(UpdateError.InvalidMetadata("releaseNotes must be text."))
            }
            raw.trim()
        } else {
            ""
        }

        val apkDownloadUrl = readStrictNonBlankString(obj, "apkDownloadUrl")
        if (!GitHubReleaseConfig.isTrustedGitHubHttpsUrl(apkDownloadUrl)) {
            throw UpdateException(
                UpdateError.InvalidMetadata("apkDownloadUrl must be a valid HTTPS GitHub Releases URL.")
            )
        }
        val pathLower = runCatching { URI(apkDownloadUrl).path?.lowercase().orEmpty() }.getOrDefault("")
        if (!pathLower.endsWith(".apk") && !pathLower.contains("/releases/download/")) {
            throw UpdateException(
                UpdateError.InvalidMetadata("apkDownloadUrl must point to a GitHub Release APK asset.")
            )
        }

        val apkSize = readStrictLong(obj, "apkSize", minValue = 1L, maxValue = MAX_APK_SIZE_BYTES)
        val sha256 = readStrictNonBlankString(obj, "sha256").lowercase()
        if (!GitHubReleaseConfig.isValidSha256(sha256)) {
            throw UpdateException(
                UpdateError.InvalidMetadata("sha256 must be a valid 64-character hexadecimal SHA-256 digest.")
            )
        }

        val forceUpdate = readStrictBoolean(obj, "forceUpdate")

        ReleaseMetadata(
            versionCode = versionCode,
            versionName = versionName,
            minimumSupportedVersionCode = minSupported,
            releaseNotes = releaseNotes,
            apkDownloadUrl = apkDownloadUrl,
            apkSize = apkSize,
            sha256 = sha256,
            forceUpdate = forceUpdate,
        )
    }

    /**
     * Extracts the HTTPS browser_download_url for the `version.json` asset from a
     * GitHub Releases API `/releases/latest` JSON payload.
     */
    fun extractVersionMetadataAssetUrl(apiReleaseJson: String): Result<String> = runCatching {
        val root = try {
            JSONObject(apiReleaseJson)
        } catch (e: JSONException) {
            throw UpdateException(UpdateError.InvalidMetadata("Malformed GitHub Release API response."), e)
        }
        val assets = root.optJSONArray("assets")
            ?: throw UpdateException(UpdateError.InvalidMetadata("GitHub release has no attached assets."))
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "").trim()
            if (name.equals("version.json", ignoreCase = true)) {
                val downloadUrl = asset.optString("browser_download_url", "").trim()
                if (!GitHubReleaseConfig.isTrustedGitHubHttpsUrl(downloadUrl)) {
                    throw UpdateException(
                        UpdateError.InvalidMetadata("Release version.json asset URL is not a trusted GitHub HTTPS URL.")
                    )
                }
                return@runCatching downloadUrl
            }
        }
        throw UpdateException(
            UpdateError.InvalidMetadata("Latest GitHub Release does not contain a 'version.json' asset.")
        )
    }

    private fun readStrictInt(obj: JSONObject, key: String, minValue: Int): Int {
        if (!obj.has(key) || obj.isNull(key)) {
            throw UpdateException(UpdateError.InvalidMetadata("Missing '$key'."))
        }
        val raw = obj.get(key)
        if (raw is Boolean || raw !is Number) {
            throw UpdateException(UpdateError.InvalidMetadata("'$key' must be an integer."))
        }
        val asDouble = raw.toDouble()
        if (!asDouble.isFinite() || asDouble % 1.0 != 0.0) {
            throw UpdateException(UpdateError.InvalidMetadata("'$key' must be a whole integer."))
        }
        val value = raw.toInt()
        if (value < minValue) {
            throw UpdateException(UpdateError.InvalidMetadata("'$key' must be >= $minValue."))
        }
        return value
    }

    private fun readStrictLong(obj: JSONObject, key: String, minValue: Long, maxValue: Long): Long {
        if (!obj.has(key) || obj.isNull(key)) {
            throw UpdateException(UpdateError.InvalidMetadata("Missing '$key'."))
        }
        val raw = obj.get(key)
        if (raw is Boolean || raw !is Number) {
            throw UpdateException(UpdateError.InvalidMetadata("'$key' must be a number."))
        }
        val asDouble = raw.toDouble()
        if (!asDouble.isFinite() || asDouble % 1.0 != 0.0) {
            throw UpdateException(UpdateError.InvalidMetadata("'$key' must be a whole integer."))
        }
        val value = raw.toLong()
        if (value < minValue || value > maxValue) {
            throw UpdateException(UpdateError.InvalidMetadata("'$key' is out of supported range."))
        }
        return value
    }

    private fun readStrictNonBlankString(obj: JSONObject, key: String): String {
        if (!obj.has(key) || obj.isNull(key)) {
            throw UpdateException(UpdateError.InvalidMetadata("Missing '$key'."))
        }
        val raw = obj.get(key)
        if (raw !is String || raw.isBlank()) {
            throw UpdateException(UpdateError.InvalidMetadata("'$key' must be a non-empty string."))
        }
        return raw.trim()
    }

    private fun readStrictBoolean(obj: JSONObject, key: String): Boolean {
        if (!obj.has(key) || obj.isNull(key)) {
            throw UpdateException(UpdateError.InvalidMetadata("Missing '$key'."))
        }
        val raw = obj.get(key)
        if (raw !is Boolean) {
            throw UpdateException(UpdateError.InvalidMetadata("'$key' must be true or false."))
        }
        return raw
    }
}
