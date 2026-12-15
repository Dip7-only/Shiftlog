package com.example.data.export

import android.content.ContentResolver
import android.net.Uri
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException

import java.io.OutputStream

/**
 * Safely writes exported files (JSON backups, CSV ledgers, PDF reports) to a SAF Uri,
 * verifying that the OutputStream is non-null, bytes are flushed, and written content
 * is confirmed before reporting success.
 */
object DocumentExportHelper {

    fun writeBytesToUri(
        contentResolver: ContentResolver,
        uri: Uri,
        bytes: ByteArray,
    ): Result<Long> {
        return writeBytesToStream(
            bytes = bytes,
            openStream = {
                contentResolver.openOutputStream(uri, "wt")
                    ?: contentResolver.openOutputStream(uri)
            },
            readWrittenLength = {
                runCatching {
                    contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd -> afd.length }
                }.getOrNull()
            },
        )
    }

    internal fun writeBytesToStream(
        bytes: ByteArray,
        openStream: () -> OutputStream?,
        readWrittenLength: () -> Long? = { null },
    ): Result<Long> {
        if (bytes.isEmpty()) {
            return Result.failure(IllegalStateException("Nothing to export — generated file was empty."))
        }

        return try {
            val stream = openStream()
                ?: return Result.failure(
                    IOException("Could not open the selected file for writing. Please check storage permissions or choose another location.")
                )

            stream.use { output ->
                output.write(bytes)
                output.flush()
                if (output is FileOutputStream) {
                    runCatching { output.fd.sync() }
                }
            }

            // Best-effort verification when the document provider exposes a readable file length
            val length = readWrittenLength()
            // AssetFileDescriptor.UNKNOWN_LENGTH is -1L; only enforce when provider reports an exact length
            if (length != null && length >= 0L && length < bytes.size.toLong()) {
                throw IOException("File write verification failed — saved file appears incomplete.")
            }

            Result.success(bytes.size.toLong())
        } catch (se: SecurityException) {
            Result.failure(
                SecurityException("Storage permission denied. Please choose a writable folder.", se)
            )
        } catch (fnf: FileNotFoundException) {
            Result.failure(
                FileNotFoundException("Destination file could not be accessed. Please choose another location.")
            )
        } catch (ioe: IOException) {
            val rawMsg = ioe.message.orEmpty()
            val friendly = when {
                rawMsg.contains("ENOSPC", ignoreCase = true) ||
                    rawMsg.contains("No space", ignoreCase = true) ->
                    "Not enough storage space to save the exported file."
                rawMsg.isNotBlank() -> rawMsg
                else -> "Failed to write exported file. Please try again."
            }
            Result.failure(IOException(friendly, ioe))
        } catch (t: Throwable) {
            Result.failure(IOException(t.message ?: "Export failed unexpectedly.", t))
        }
    }
}
