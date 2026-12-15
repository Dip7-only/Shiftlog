package com.example.data.update

import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

data class ChecksumVerificationResult(
    val matches: Boolean,
    val expectedSha256: String,
    val actualSha256: String,
)

/**
 * Computes and verifies SHA-256 checksums for downloaded update APKs in constant time.
 */
object ApkChecksumVerifier {
    private const val BUFFER_SIZE = 32 * 1024

    fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(BUFFER_SIZE)
        FileInputStream(file).use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().toHexLower()
    }

    fun computeSha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(bytes).toHexLower()
    }

    fun verifyFileSha256(file: File, expectedSha256: String): ChecksumVerificationResult {
        val normalizedExpected = expectedSha256.trim().lowercase()
        if (!GitHubReleaseConfig.isValidSha256(normalizedExpected) || !file.exists() || !file.isFile) {
            return ChecksumVerificationResult(
                matches = false,
                expectedSha256 = normalizedExpected,
                actualSha256 = "",
            )
        }
        val actual = computeSha256(file)
        val matches = MessageDigest.isEqual(
            normalizedExpected.toByteArray(Charsets.US_ASCII),
            actual.toByteArray(Charsets.US_ASCII),
        )
        return ChecksumVerificationResult(
            matches = matches,
            expectedSha256 = normalizedExpected,
            actualSha256 = actual,
        )
    }

    private fun ByteArray.toHexLower(): String {
        val chars = CharArray(size * 2)
        val hex = "0123456789abcdef"
        for (i in indices) {
            val v = this[i].toInt() and 0xFF
            chars[i * 2] = hex[v ushr 4]
            chars[i * 2 + 1] = hex[v and 0x0F]
        }
        return String(chars)
    }
}
