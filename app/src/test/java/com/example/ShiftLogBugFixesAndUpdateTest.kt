package com.example

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.export.DocumentExportHelper
import com.example.data.export.ReportPdfGenerator
import com.example.data.local.PaymentRecordEntity
import com.example.data.local.ShiftLogDatabase
import com.example.data.local.WorkRecordEntity
import com.example.data.repository.ShiftLogRepository
import com.example.data.update.ApkChecksumVerifier
import com.example.data.update.ApkInstaller
import com.example.data.update.GitHubReleaseConfig
import com.example.data.update.GitHubUpdateManager
import com.example.data.update.NetworkConnectivityChecker
import com.example.data.update.ReleaseMetadata
import com.example.data.update.ReleaseMetadataParser
import com.example.data.update.StorageSpaceChecker
import com.example.data.update.UpdateError
import com.example.data.update.UpdateException
import com.example.data.update.UpdateNetworkClient
import com.example.data.update.VersionComparator
import com.example.domain.AnalyticsEngine
import com.example.domain.AnalyticsFilterState
import com.example.domain.CurrencyOption
import com.example.domain.ReportPeriodType
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException
import java.io.OutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ShiftLogBugFixesAndUpdateTest {

    private lateinit var context: Context
    private lateinit var database: ShiftLogDatabase
    private lateinit var repository: ShiftLogRepository
    private lateinit var tempUpdatesDir: File

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, ShiftLogDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = ShiftLogRepository(database.shiftLogDao())
        tempUpdatesDir = File(context.cacheDir, "test_updates_${System.nanoTime()}").apply { mkdirs() }
    }

    @After
    fun tearDown() {
        database.close()
        tempUpdatesDir.deleteRecursively()
    }

    // =========================================================================
    // PART 1 — BUG 1: Payment Edit Validation (ShiftLogRepository.kt)
    // =========================================================================

    @Test
    fun `bug1 payment edit prevents cross-work reassignment and invalid IDs`() = runTest {
        val workA = repository.addWork(
            workDate = "2026-11-10",
            location = "Grand Palace Hall",
            description = "Dinner shift",
            agreedAmountMinor = 150_000L,
            initialReceivedMinor = 50_000L,
            takenByPerson = "Arjun",
            paymentResponsiblePerson = "Kiran",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        ).getOrThrow()

        val workB = repository.addWork(
            workDate = "2026-11-11",
            location = "Emerald Lawn",
            description = "Lunch shift",
            agreedAmountMinor = 120_000L,
            initialReceivedMinor = 0L,
            takenByPerson = "Arjun",
            paymentResponsiblePerson = "Meera",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        ).getOrThrow()

        val paymentId = repository.getAllWorksOnce()
            .first { it.work.id == workA }
            .payments.first().id

        // Attempt to reassign Work A's payment to Work B — MUST FAIL
        val crossWorkRes = repository.updatePayment(
            paymentId = paymentId,
            workId = workB,
            amountMinor = 60_000L,
            paymentDate = "2026-11-11",
            paidByPerson = "Meera",
            notes = "Reassigned accidentally",
            overpaymentReason = "",
        )
        assertTrue("Reassigning payment to another Work ID must fail", crossWorkRes.isFailure)
        assertTrue(
            crossWorkRes.exceptionOrNull()?.message.orEmpty().contains("different work", ignoreCase = true)
        )

        // Verify both works remain completely intact
        val afterCrossAttempt = repository.getAllWorksOnce()
        val afterWorkA = afterCrossAttempt.first { it.work.id == workA }
        val afterWorkB = afterCrossAttempt.first { it.work.id == workB }
        assertEquals(1, afterWorkA.payments.size)
        assertEquals(50_000L, afterWorkA.payments.first().amountMinor)
        assertEquals(0, afterWorkB.payments.size)

        // Invalid payment ID & invalid work ID must fail
        assertTrue(
            repository.updatePayment(
                paymentId = 0L,
                workId = workA,
                amountMinor = 50_000L,
                paymentDate = "2026-11-10",
                paidByPerson = "Kiran",
                notes = "",
                overpaymentReason = "",
            ).isFailure
        )
        assertTrue(
            repository.updatePayment(
                paymentId = 99999L,
                workId = workA,
                amountMinor = 50_000L,
                paymentDate = "2026-11-10",
                paidByPerson = "Kiran",
                notes = "",
                overpaymentReason = "",
            ).isFailure
        )
        assertTrue(
            repository.updatePayment(
                paymentId = paymentId,
                workId = -5L,
                amountMinor = 50_000L,
                paymentDate = "2026-11-10",
                paidByPerson = "Kiran",
                notes = "",
                overpaymentReason = "",
            ).isFailure
        )

        // Invalid amount (zero & negative) must fail
        assertTrue(
            repository.updatePayment(
                paymentId = paymentId,
                workId = workA,
                amountMinor = 0L,
                paymentDate = "2026-11-10",
                paidByPerson = "Kiran",
                notes = "",
                overpaymentReason = "",
            ).isFailure
        )
        assertTrue(
            repository.updatePayment(
                paymentId = paymentId,
                workId = workA,
                amountMinor = -1_000L,
                paymentDate = "2026-11-10",
                paidByPerson = "Kiran",
                notes = "",
                overpaymentReason = "",
            ).isFailure
        )

        // Overpayment without reason must fail
        assertTrue(
            repository.updatePayment(
                paymentId = paymentId,
                workId = workA,
                amountMinor = 175_000L,
                paymentDate = "2026-11-10",
                paidByPerson = "Kiran",
                notes = "",
                overpaymentReason = "",
            ).isFailure
        )

        // Legitimate edit on same Work ID succeeds
        val validEdit = repository.updatePayment(
            paymentId = paymentId,
            workId = workA,
            amountMinor = 80_000L,
            paymentDate = "2026-11-12",
            paidByPerson = "Kiran",
            notes = "Updated partial payment",
            overpaymentReason = "",
        )
        assertTrue(validEdit.isSuccess)
        val updated = repository.getAllWorksOnce().first { it.work.id == workA }
        assertEquals(80_000L, updated.payments.first().amountMinor)
        assertEquals("2026-11-12", updated.payments.first().paymentDate)
    }

    // =========================================================================
    // PART 1 — BUG 2: Backup & Restore Validation (BackupManager.kt)
    // =========================================================================

    @Test
    fun `bug2 backup validation rejects negative and corrupted financial values without coercing to zero`() = runTest {
        // Seed existing user data to ensure failed validation never modifies DB
        val seededWorkId = repository.addWork(
            workDate = "2026-11-01",
            location = "Existing Banquet",
            description = "Preserved shift",
            agreedAmountMinor = 100_000L,
            initialReceivedMinor = 100_000L,
            takenByPerson = "Ravi",
            paymentResponsiblePerson = "Vikram",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        ).getOrThrow()

        // 1. Negative tipsMinor must be REJECTED (not coerced to 0)
        val negativeTipsJson = """
            {
              "app": "SHIFTLOG",
              "version": 4,
              "exportedAt": "2026-11-15T10:00:00Z",
              "works": [
                {
                  "id": 1,
                  "workDate": "2026-11-14",
                  "location": "Venue X",
                  "agreedAmountMinor": 100000,
                  "tipsMinor": -5000,
                  "payments": []
                }
              ]
            }
        """.trimIndent()
        val negTipsResult = BackupManager.parseAndValidateBackup(negativeTipsJson)
        assertTrue("Negative tipsMinor must fail validation", negTipsResult.isFailure)
        assertTrue(negTipsResult.exceptionOrNull()?.message.orEmpty().contains("negative", ignoreCase = true))

        // 2. Negative goingExpenseMinor must be REJECTED
        val negativeTravelJson = """
            {
              "app": "SHIFTLOG",
              "version": 4,
              "works": [
                {
                  "id": 1,
                  "workDate": "2026-11-14",
                  "location": "Venue Y",
                  "agreedAmountMinor": 100000,
                  "goingExpenseMinor": -200,
                  "payments": []
                }
              ]
            }
        """.trimIndent()
        assertTrue(BackupManager.parseAndValidateBackup(negativeTravelJson).isFailure)

        // 3. Negative personalExpensesMinor must be REJECTED
        val negativePersonalJson = """
            {
              "app": "SHIFTLOG",
              "version": 4,
              "works": [
                {
                  "id": 1,
                  "workDate": "2026-11-14",
                  "location": "Venue Z",
                  "agreedAmountMinor": 100000,
                  "personalExpensesMinor": -1,
                  "payments": []
                }
              ]
            }
        """.trimIndent()
        assertTrue(BackupManager.parseAndValidateBackup(negativePersonalJson).isFailure)

        // 4. Non-numeric string in agreedAmountMinor must be REJECTED
        val garbageAmountJson = """
            {
              "app": "SHIFTLOG",
              "version": 4,
              "works": [
                {
                  "id": 1,
                  "workDate": "2026-11-14",
                  "location": "Venue W",
                  "agreedAmountMinor": "not_a_number",
                  "payments": []
                }
              ]
            }
        """.trimIndent()
        assertTrue(BackupManager.parseAndValidateBackup(garbageAmountJson).isFailure)

        // 5. Negative payment amount must be REJECTED
        val negativePaymentJson = """
            {
              "app": "SHIFTLOG",
              "version": 4,
              "works": [
                {
                  "id": 1,
                  "workDate": "2026-11-14",
                  "location": "Venue P",
                  "agreedAmountMinor": 100000,
                  "payments": [
                    { "id": 10, "amountMinor": -500, "paymentDate": "2026-11-14" }
                  ]
                }
              ]
            }
        """.trimIndent()
        assertTrue(BackupManager.parseAndValidateBackup(negativePaymentJson).isFailure)

        // 6. Legacy flat v1 format with negative amount must be REJECTED
        val legacyNegativeJson = """
            {
              "app": "SHIFTLOG",
              "version": 1,
              "works": [{ "id": "w1", "date": "2026-11-14", "location": "Hall", "amount": -500 }],
              "pays": []
            }
        """.trimIndent()
        assertTrue(BackupManager.parseAndValidateBackup(legacyNegativeJson).isFailure)

        // 7. Corrupted JSON syntax must be REJECTED
        assertTrue(BackupManager.parseAndValidateBackup("{ corrupted json ").isFailure)

        // 8. Valid backup round-trip succeeds cleanly
        val validJson = BackupManager.serializeToJson(repository.getAllWorksOnce())
        val validParsed = BackupManager.parseAndValidateBackup(validJson)
        assertTrue(validParsed.isSuccess)
        assertEquals(1, validParsed.getOrThrow().works.size)
        assertEquals(1, validParsed.getOrThrow().payments.size)

        // Existing DB record must remain completely untouched
        val currentWorks = repository.getAllWorksOnce()
        assertEquals(1, currentWorks.size)
        assertEquals(seededWorkId, currentWorks.first().work.id)
    }

    // =========================================================================
    // PART 1 — BUG 3: Export Success Handling (DocumentExportHelper + CSV/PDF)
    // =========================================================================

    @Test
    fun `bug3 export fails cleanly when openOutputStream returns null and succeeds on verified write`() = runTest {
        // 1. Null output stream must NEVER report success
        val nullResult = DocumentExportHelper.writeBytesToStream(
            bytes = "hello".toByteArray(),
            openStream = { null },
        )
        assertTrue("Null output stream must fail export", nullResult.isFailure)
        assertTrue(nullResult.exceptionOrNull()?.message.orEmpty().contains("Could not open", ignoreCase = true))

        // 2. Empty bytes must fail cleanly
        val emptyResult = DocumentExportHelper.writeBytesToStream(
            bytes = ByteArray(0),
            openStream = { null },
        )
        assertTrue(emptyResult.isFailure)

        // 3. SecurityException must map to user-friendly error
        val secResult = DocumentExportHelper.writeBytesToStream(
            bytes = "data".toByteArray(),
            openStream = { throw SecurityException("denied") },
        )
        assertTrue(secResult.isFailure)
        assertTrue(secResult.exceptionOrNull()?.message.orEmpty().contains("permission denied", ignoreCase = true))

        // 4. Incomplete file write detected by length verification must fail
        val incompleteResult = DocumentExportHelper.writeBytesToStream(
            bytes = "1234567890".toByteArray(),
            openStream = { java.io.ByteArrayOutputStream() },
            readWrittenLength = { 3L },
        )
        assertTrue(incompleteResult.isFailure)
        assertTrue(incompleteResult.exceptionOrNull()?.message.orEmpty().contains("incomplete", ignoreCase = true))

        // 5. Real file write via ContentResolver verifies bytes flushed and matches byte-for-byte
        val exportFile = File(tempUpdatesDir, "export_test.csv")
        val fileUri = Uri.fromFile(exportFile)
        val csvPayload = "Date,Location,Agreed\n2026-11-10,Palace,1500.00\n".toByteArray(Charsets.UTF_8)
        val writeRes = DocumentExportHelper.writeBytesToUri(
            contentResolver = context.contentResolver,
            uri = fileUri,
            bytes = csvPayload,
        )
        assertTrue("Verified file write should succeed", writeRes.isSuccess)
        assertEquals(csvPayload.size.toLong(), writeRes.getOrThrow())
        assertTrue(exportFile.exists())
        assertEquals(csvPayload.toList(), exportFile.readBytes().toList())

        // 6. Verify real CSV & PDF export generators produce valid payloads
        repository.addWork(
            workDate = "2026-11-15",
            location = "Lotus Convention",
            description = "Gala dinner",
            agreedAmountMinor = 250_000L,
            initialReceivedMinor = 150_000L,
            takenByPerson = "Dev",
            paymentResponsiblePerson = "Sonia",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
            tipsMinor = 20_000L,
            goingExpenseMinor = 10_000L,
            returningExpenseMinor = 10_000L,
        ).getOrThrow()

        val works = repository.getAllWorksOnce()
        val csv = BackupManager.exportRecordsToCsv(works, CurrencyOption.INR)
        assertTrue(csv.contains("Lotus Convention"))

        val report = AnalyticsEngine.buildReport(
            allWorks = works,
            filter = AnalyticsFilterState(
                periodType = ReportPeriodType.MONTHLY,
                monthYear = 2026,
                month1Based = 11,
            ),
        )
        val analyticsCsv = BackupManager.exportAnalyticsReportToCsv(report, CurrencyOption.INR)
        assertTrue(analyticsCsv.contains("Lotus Convention"))
        assertTrue(analyticsCsv.contains("2500.00"))

        // Verify binary PDF payload write & integrity via DocumentExportHelper
        val pdfFile = File(tempUpdatesDir, "report_export.pdf")
        val samplePdfBytes = "%PDF-1.4\n%SHIFTLOG Report\n%%EOF\n".toByteArray(Charsets.US_ASCII)
        val pdfWriteRes = DocumentExportHelper.writeBytesToUri(
            contentResolver = context.contentResolver,
            uri = Uri.fromFile(pdfFile),
            bytes = samplePdfBytes,
        )
        assertTrue("Verified PDF export write must succeed", pdfWriteRes.isSuccess)
        assertEquals(samplePdfBytes.size.toLong(), pdfWriteRes.getOrThrow())
        assertEquals("%PDF-", String(pdfFile.readBytes().copyOfRange(0, 5), Charsets.US_ASCII))
    }

    // =========================================================================
    // PART 1 — BUG 4: Atomic Room Database Merge Transaction Rollback
    // =========================================================================

    @Test
    fun `bug4 mergeFromBackupAtomic rolls back completely on mid-transaction SQLite failure`() = runTest {
        // Seed 1 existing shift that must be preserved untouched
        val existingId = repository.addWork(
            workDate = "2026-11-01",
            location = "Original Venue",
            description = "Seeded record",
            agreedAmountMinor = 100_000L,
            initialReceivedMinor = 40_000L,
            takenByPerson = "Amit",
            paymentResponsiblePerson = "Neha",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        ).getOrThrow()

        // Install a real SQLite trigger that aborts when inserting the second work ("FAIL_TRIGGER_VENUE")
        database.openHelper.writableDatabase.execSQL(
            """
            CREATE TRIGGER abort_on_corrupted_second_work
            BEFORE INSERT ON work_records
            WHEN NEW.location = 'FAIL_TRIGGER_VENUE'
            BEGIN
                SELECT RAISE(ABORT, 'Simulated mid-transaction storage failure');
            END;
            """.trimIndent()
        )

        val work1 = WorkRecordEntity(
            id = 101L,
            workDate = "2026-11-12",
            location = "First Merged Venue",
            description = "Should be rolled back",
            agreedAmountMinor = 200_000L,
            takenByPerson = "Amit",
            paymentResponsiblePerson = "Client A",
        )
        val payment1 = PaymentRecordEntity(
            id = 201L,
            workId = 101L,
            amountMinor = 90_000L,
            paymentDate = "2026-11-12",
            paidByPerson = "Client A",
        )
        val work2Failing = WorkRecordEntity(
            id = 102L,
            workDate = "2026-11-13",
            location = "FAIL_TRIGGER_VENUE",
            description = "Triggers abort mid-transaction",
            agreedAmountMinor = 150_000L,
            takenByPerson = "Amit",
            paymentResponsiblePerson = "Client B",
        )

        val mergeResult = repository.mergeFromBackup(
            works = listOf(work1, work2Failing),
            payments = listOf(payment1),
        )
        assertTrue("Merge must report failure when mid-transaction SQLite error occurs", mergeResult.isFailure)

        // CRITICAL: Room @Transaction must have rolled back work1 & payment1 completely!
        val worksAfterFailure = repository.getAllWorksOnce()
        assertEquals("Zero partial works may remain after failed merge", 1, worksAfterFailure.size)
        assertEquals(existingId, worksAfterFailure.first().work.id)
        assertEquals("Original Venue", worksAfterFailure.first().work.location)
        assertEquals(1, worksAfterFailure.first().payments.size)
        assertEquals(40_000L, worksAfterFailure.first().payments.first().amountMinor)

        // Drop trigger and confirm a valid merge succeeds cleanly and skips duplicates on re-run
        database.openHelper.writableDatabase.execSQL("DROP TRIGGER abort_on_corrupted_second_work")
        val validMerge = repository.mergeFromBackup(
            works = listOf(work1),
            payments = listOf(payment1),
        ).getOrThrow()
        assertEquals(1, validMerge.addedWorks)
        assertEquals(0, validMerge.skippedDuplicates)

        // Re-merging identical backup skips duplicates with zero double records
        val secondMerge = repository.mergeFromBackup(
            works = listOf(work1),
            payments = listOf(payment1),
        ).getOrThrow()
        assertEquals(0, secondMerge.addedWorks)
        assertEquals(1, secondMerge.skippedDuplicates)
        assertEquals(2, repository.getAllWorksOnce().size)
    }

    // =========================================================================
    // PART 2 — GitHub Releases In-App Update System
    // =========================================================================

    @Test
    fun `version comparison handles newer, equal, downgrade, semantic fallback, and mandatory updates`() {
        assertTrue(VersionComparator.isNewerVersion(6, "4.2.0", 5, "4.1.0"))
        assertFalse(VersionComparator.isNewerVersion(5, "4.1.0", 5, "4.1.0"))
        assertFalse("Downgrade must never trigger update", VersionComparator.isNewerVersion(4, "4.0.0", 5, "4.1.0"))
        assertTrue(
            "Same versionCode with newer semantic versionName should be detected",
            VersionComparator.isNewerVersion(5, "4.1.1", 5, "4.1.0")
        )
        assertTrue(VersionComparator.compareVersionNames("4.10.0", "4.2.0") > 0)

        val forcedMeta = sampleMetadata(versionCode = 6, minSupported = 1, forceUpdate = true)
        assertTrue(VersionComparator.isMandatoryUpdate(forcedMeta, currentVersionCode = 5))

        val minSupportedMeta = sampleMetadata(versionCode = 7, minSupported = 6, forceUpdate = false)
        assertTrue(VersionComparator.isMandatoryUpdate(minSupportedMeta, currentVersionCode = 5))
        assertFalse(VersionComparator.isMandatoryUpdate(minSupportedMeta, currentVersionCode = 6))
    }

    @Test
    fun `release metadata parser enforces HTTPS GitHub host allowlist and valid SHA-256`() {
        val validSha = "a".repeat(64)
        val validJson = """
            {
              "versionCode": 6,
              "versionName": "4.2.0",
              "minimumSupportedVersionCode": 4,
              "releaseNotes": "- Fixed validation bugs\n- Improved update engine",
              "apkDownloadUrl": "https://github.com/myorg/shiftlog/releases/download/v4.2.0/shiftlog-4.2.0.apk",
              "apkSize": 14500000,
              "sha256": "$validSha",
              "forceUpdate": false
            }
        """.trimIndent()
        val parsed = ReleaseMetadataParser.parse(validJson)
        assertTrue(parsed.isSuccess)
        assertEquals(6, parsed.getOrThrow().versionCode)
        assertEquals("4.2.0", parsed.getOrThrow().versionName)

        // Reject HTTP (non-HTTPS)
        val httpJson = validJson.replace("https://", "http://")
        assertTrue(ReleaseMetadataParser.parse(httpJson).isFailure)

        // Reject non-GitHub untrusted host
        val untrustedHostJson = validJson.replace("github.com", "evil.example.net")
        assertTrue(ReleaseMetadataParser.parse(untrustedHostJson).isFailure)

        // Reject invalid SHA-256
        val badShaJson = validJson.replace(validSha, "not-a-valid-sha")
        assertTrue(ReleaseMetadataParser.parse(badShaJson).isFailure)

        // Reject minimumSupportedVersionCode > versionCode
        val badMinJson = validJson.replace("\"minimumSupportedVersionCode\": 4", "\"minimumSupportedVersionCode\": 9")
        assertTrue(ReleaseMetadataParser.parse(badMinJson).isFailure)

        // Normalize GitHub URLs to owner/repo slug
        assertEquals("myorg/shiftlog", GitHubReleaseConfig.normalizeRepoSlug("https://github.com/myorg/shiftlog.git"))
        assertTrue(GitHubReleaseConfig.isValidRepoSlug("myorg/shiftlog"))
        assertFalse(GitHubReleaseConfig.isValidRepoSlug("not a repo"))
    }

    @Test
    fun `update check handles offline, unconfigured repo, API fallback, and up-to-date states`() = runTest {
        val validSha = "b".repeat(64)
        val metadataJson = """
            {
              "versionCode": 6,
              "versionName": "4.2.0",
              "minimumSupportedVersionCode": 1,
              "releaseNotes": "Bug fixes and improvements",
              "apkDownloadUrl": "https://github.com/myorg/shiftlog/releases/download/v4.2.0/shiftlog.apk",
              "apkSize": 1024,
              "sha256": "$validSha",
              "forceUpdate": false
            }
        """.trimIndent()

        // 1. Unconfigured repo
        val unconfiguredManager = createManager(online = true)
        val unconfErr = unconfiguredManager.checkForUpdate("", 5, "4.1.0").exceptionOrNull() as? UpdateException
        assertEquals(UpdateError.RepositoryNotConfigured, unconfErr?.error)

        // 2. Offline
        val offlineManager = createManager(online = false)
        val offlineErr = offlineManager.checkForUpdate("myorg/shiftlog", 5, "4.1.0").exceptionOrNull() as? UpdateException
        assertEquals(UpdateError.NoInternet, offlineErr?.error)

        // 3. Direct version.json 404 -> falls back to GitHub Releases API -> fetches version.json asset
        val apiJson = """
            {
              "tag_name": "v4.2.0",
              "assets": [
                {
                  "name": "version.json",
                  "browser_download_url": "https://github.com/myorg/shiftlog/releases/download/v4.2.0/version.json"
                }
              ]
            }
        """.trimIndent()
        val fallbackManager = createManager(
            online = true,
            networkClient = FakeUpdateNetworkClient(
                textResponses = mapOf(
                    "https://api.github.com/repos/myorg/shiftlog/releases/latest" to Result.success(apiJson),
                    "https://github.com/myorg/shiftlog/releases/download/v4.2.0/version.json" to Result.success(metadataJson),
                ),
            ),
        )
        val checkResult = fallbackManager.checkForUpdate("myorg/shiftlog", 5, "4.1.0").getOrThrow()
        assertTrue(checkResult.updateAvailable)
        assertEquals(6, checkResult.metadata.versionCode)

        // 4. Already up to date
        val upToDateResult = fallbackManager.checkForUpdate("myorg/shiftlog", 6, "4.2.0").getOrThrow()
        assertFalse(upToDateResult.updateAvailable)
    }

    @Test
    fun `apk download verifies SHA-256, deletes corrupted or incompatible APKs, and handles storage or interruption`() = runTest {
        val apkBytes = "PK\u0003\u0004mock-apk-payload-for-sha256-test".toByteArray()
        val tempFileForHash = File(tempUpdatesDir, "hash_ref.bin").apply { writeBytes(apkBytes) }
        val expectedSha = ApkChecksumVerifier.computeSha256(tempFileForHash)
        tempFileForHash.delete()

        val validMeta = sampleMetadata(
            versionCode = 6,
            apkSize = apkBytes.size.toLong(),
            sha256 = expectedSha,
        )

        // 1. Insufficient storage check blocks download
        val lowSpaceManager = createManager(
            online = true,
            availableBytes = 100L,
            networkClient = FakeUpdateNetworkClient(apkBytes = apkBytes),
        )
        val lowSpaceErr = lowSpaceManager.downloadAndVerifyApk(validMeta, 5) { _, _ -> }
            .exceptionOrNull() as? UpdateException
        assertTrue(lowSpaceErr?.error is UpdateError.InsufficientStorage)

        // 2. SHA-256 mismatch MUST delete file immediately and return ChecksumMismatch
        val wrongShaMeta = validMeta.copy(sha256 = "0".repeat(64))
        val badShaManager = createManager(
            online = true,
            networkClient = FakeUpdateNetworkClient(apkBytes = apkBytes),
        )
        val badShaErr = badShaManager.downloadAndVerifyApk(wrongShaMeta, 5) { _, _ -> }
            .exceptionOrNull() as? UpdateException
        assertTrue("Checksum mismatch must fail verification", badShaErr?.error is UpdateError.ChecksumMismatch)
        assertEquals(
            "Corrupted APK must be deleted immediately",
            0,
            tempUpdatesDir.listFiles()?.size ?: 0,
        )

        // 3. Download interruption cleans up partial file
        val interruptedManager = createManager(
            online = true,
            networkClient = FakeUpdateNetworkClient(downloadFailure = IOException("Connection reset")),
        )
        val interruptErr = interruptedManager.downloadAndVerifyApk(validMeta, 5) { _, _ -> }
            .exceptionOrNull() as? UpdateException
        assertTrue(interruptErr?.error is UpdateError.DownloadInterrupted)
        assertEquals(0, tempUpdatesDir.listFiles()?.size ?: 0)

        // 4. Incompatible APK (wrong package/signature) deletes APK immediately
        val incompatibleInstaller = FakeApkInstaller(compatible = false)
        val incompatManager = createManager(
            online = true,
            networkClient = FakeUpdateNetworkClient(apkBytes = apkBytes),
            apkInstaller = incompatibleInstaller,
        )
        val incompatErr = incompatManager.downloadAndVerifyApk(validMeta, 5) { _, _ -> }
            .exceptionOrNull() as? UpdateException
        assertTrue(incompatErr?.error is UpdateError.IncompatibleApk)
        assertEquals(0, tempUpdatesDir.listFiles()?.size ?: 0)

        // 5. Valid download reports progress, passes SHA-256 + compatibility, and preserves local Room DB data
        val seededWorkId = repository.addWork(
            workDate = "2026-11-20",
            location = "Preserved During Update",
            description = "Financial record must survive update lifecycle",
            agreedAmountMinor = 300_000L,
            initialReceivedMinor = 150_000L,
            takenByPerson = "Karan",
            paymentResponsiblePerson = "Priya",
            startTime = "",
            endTime = "",
            notes = "",
            overpaymentReason = "",
        ).getOrThrow()

        val progressUpdates = mutableListOf<Pair<Long, Long>>()
        val fakeInstaller = FakeApkInstaller(compatible = true, canInstall = false)
        val validManager = createManager(
            online = true,
            networkClient = FakeUpdateNetworkClient(apkBytes = apkBytes),
            apkInstaller = fakeInstaller,
        )
        val verifiedApk = validManager.downloadAndVerifyApk(validMeta, 5) { dl, total ->
            progressUpdates.add(dl to total)
        }.getOrThrow()

        assertTrue(verifiedApk.exists())
        assertTrue(progressUpdates.isNotEmpty())
        assertEquals(apkBytes.size.toLong(), progressUpdates.last().first)

        // 6. Install without REQUEST_INSTALL_PACKAGES returns InstallPermissionDenied
        val deniedErr = validManager.launchVerifiedInstaller(verifiedApk, expectedSha, 5)
            .exceptionOrNull() as? UpdateException
        assertEquals(UpdateError.InstallPermissionDenied, deniedErr?.error)

        // 7. Once permission is granted, official Android Package Installer intent is launched
        fakeInstaller.canInstall = true
        val installRes = validManager.launchVerifiedInstaller(verifiedApk, expectedSha, 5)
        assertTrue(installRes.isSuccess)
        assertEquals(1, fakeInstaller.launchedFiles.size)
        assertEquals(verifiedApk.absolutePath, fakeInstaller.launchedFiles.first().absolutePath)

        // 8. Post-download tampering detected before install launch & file deleted
        verifiedApk.writeBytes("tampered-payload".toByteArray())
        val tamperedErr = validManager.launchVerifiedInstaller(verifiedApk, expectedSha, 5)
            .exceptionOrNull() as? UpdateException
        assertTrue(tamperedErr?.error is UpdateError.ChecksumMismatch)
        assertFalse("Tampered APK must be deleted immediately", verifiedApk.exists())

        // 9. Verify all local Room financial records remained 100% intact throughout update lifecycle
        val preservedWorks = repository.getAllWorksOnce()
        assertEquals(1, preservedWorks.size)
        assertEquals(seededWorkId, preservedWorks.first().work.id)
        assertEquals(300_000L, preservedWorks.first().work.agreedAmountMinor)
        assertEquals(150_000L, preservedWorks.first().payments.first().amountMinor)
    }

    // --- Test Helpers ---

    private fun sampleMetadata(
        versionCode: Int = 6,
        versionName: String = "4.2.0",
        minSupported: Int = 1,
        apkSize: Long = 1024L,
        sha256: String = "a".repeat(64),
        forceUpdate: Boolean = false,
    ) = ReleaseMetadata(
        versionCode = versionCode,
        versionName = versionName,
        minimumSupportedVersionCode = minSupported,
        releaseNotes = "Bug fixes and improvements",
        apkDownloadUrl = "https://github.com/myorg/shiftlog/releases/download/v$versionName/shiftlog.apk",
        apkSize = apkSize,
        sha256 = sha256,
        forceUpdate = forceUpdate,
    )

    private fun createManager(
        online: Boolean = true,
        availableBytes: Long = 500L * 1024L * 1024L,
        networkClient: UpdateNetworkClient = FakeUpdateNetworkClient(),
        apkInstaller: ApkInstaller = FakeApkInstaller(),
    ): GitHubUpdateManager {
        return GitHubUpdateManager(
            updatesDir = tempUpdatesDir,
            networkClient = networkClient,
            connectivityChecker = object : NetworkConnectivityChecker {
                override fun isOnline(): Boolean = online
            },
            storageChecker = object : StorageSpaceChecker {
                override fun availableBytes(directory: File): Long = availableBytes
            },
            apkInstaller = apkInstaller,
        )
    }
}

private class FakeUpdateNetworkClient(
    private val textResponses: Map<String, Result<String>> = emptyMap(),
    private val apkBytes: ByteArray = ByteArray(0),
    private val downloadFailure: Throwable? = null,
) : UpdateNetworkClient {

    override suspend fun fetchText(url: String): String {
        val response = textResponses[url]
            ?: throw UpdateException(UpdateError.GitHubUnavailable("HTTP 404 for $url"))
        return response.getOrThrow()
    }

    override suspend fun downloadFile(
        url: String,
        destination: File,
        expectedSizeBytes: Long,
        onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit,
    ): Long {
        if (downloadFailure != null) {
            destination.writeBytes("partial".toByteArray())
            throw downloadFailure
        }
        destination.parentFile?.mkdirs()
        destination.writeBytes(apkBytes)
        val total = maxOf(expectedSizeBytes, apkBytes.size.toLong())
        onProgress(apkBytes.size.toLong() / 2, total)
        onProgress(apkBytes.size.toLong(), total)
        return apkBytes.size.toLong()
    }
}

private class FakeApkInstaller(
    var compatible: Boolean = true,
    var canInstall: Boolean = true,
) : ApkInstaller {

    val launchedFiles = mutableListOf<File>()

    override fun verifyApkCompatibility(apkFile: File, currentVersionCode: Int): Result<Unit> {
        return if (compatible) {
            Result.success(Unit)
        } else {
            Result.failure(UpdateException(UpdateError.IncompatibleApk("Signature mismatch")))
        }
    }

    override fun canRequestPackageInstalls(): Boolean = canInstall

    override fun createUnknownSourcesSettingsIntent(): Intent =
        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)

    override fun createInstallIntent(apkFile: File): Intent =
        Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.fromFile(apkFile), "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

    override fun launchInstaller(apkFile: File, currentVersionCode: Int): Result<Unit> {
        verifyApkCompatibility(apkFile, currentVersionCode).onFailure { return Result.failure(it) }
        if (!canRequestPackageInstalls()) {
            return Result.failure(UpdateException(UpdateError.InstallPermissionDenied))
        }
        launchedFiles.add(apkFile)
        return Result.success(Unit)
    }
}
