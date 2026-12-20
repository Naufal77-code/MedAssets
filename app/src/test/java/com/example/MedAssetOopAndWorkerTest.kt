package com.example

import com.example.data.AssetStatus
import com.example.data.AuditReportExporter
import com.example.data.BaseReportExporter
import com.example.data.CalibrationAlert
import com.example.data.ChatMessageEntity
import com.example.data.ContactEntity
import com.example.data.CsvReportExporter
import com.example.data.FakeMedAssetRepository
import com.example.data.MedAssetRepository
import com.example.data.MedicalAssetEntity
import com.example.data.PdfReportExporter
import com.example.data.activeRepairQueue
import com.example.data.calibrationAlert
import com.example.data.generateContactInitials
import com.example.data.parseIndoDateOrNull
import com.example.worker.CalibrationAlertEvaluator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test yang memverifikasi kontrak OOP (Repository interface + Fake impl,
 * BaseReportExporter inheritance), extension functions, dan logika WorkManager
 * pengingat kalibrasi H-30 / H-7 / auto-status Perlu Kalibrasi.
 */
class MedAssetOopAndWorkerTest {

    private fun sampleAsset(
        code: String,
        name: String,
        status: AssetStatus = AssetStatus.LAYAK,
        f: Int = 10,
        r: Int = 5,
        m: Int = 5,
        nextCalibration: String = "12 Jan 2027",
        backupUnits: Int = 0,
        updatedAt: Long = 1000L
    ) = MedicalAssetEntity(
        code = code,
        name = name,
        categoryKey = "ventilator",
        serialNumber = "SN-$code",
        brand = "Dräger",
        procurementYear = "2025",
        room = "ICU",
        roomDetail = "ICU • Bed 1",
        assetValue = "Rp 420 Jt",
        status = status.name,
        fScore = f,
        rScore = r,
        mScore = m,
        lastCalibration = "12 Jan 2026",
        nextCalibration = nextCalibration,
        certificateNumber = "CAL-2026-$code",
        pmFrequencyMonths = 3,
        isBackupAvailable = backupUnits > 0,
        backupUnitsCount = backupUnits,
        backupLocation = "Gudang Alat IGD",
        updatedAt = updatedAt
    )

    @Test
    fun fakeRepository_handlesBorrowReturnAndMaintenanceLifecycle() = runTest {
        val backup = sampleAsset("AST-016", "Ventilator Cadangan", backupUnits = 2)
        val repo: MedAssetRepository = FakeMedAssetRepository(
            initialAssets = listOf(backup),
            initialNotifications = emptyList(),
            initialMaintenanceLogs = emptyList()
        )

        repo.borrowAssetUnit("AST-016", "Ns. Rina", "ICU Bed 1", "1 Shift", "Pengganti darurat")
        assertEquals(1, repo.observeAssetByCode("AST-016").first()?.backupUnitsCount)
        assertEquals(1, repo.borrowRequests.first().size)

        repo.returnAssetUnit("AST-016")
        assertEquals(2, repo.observeAssetByCode("AST-016").first()?.backupUnitsCount)
        assertTrue(repo.borrowRequests.first().isEmpty())

        repo.submitPhoneReport(backup, "ICU", "Selang Bocor", "Sudah pakai cadangan", "Budi", null)
        val broken = repo.observeAssetByCode("AST-016").first()
        assertEquals(AssetStatus.RUSAK, broken?.statusEnum)

        repo.recordMaintenance(
            asset = requireNotNull(broken),
            type = "Korektif",
            technicianName = "Budi Santoso, S.T.",
            dateLabel = "19 Des 2026",
            description = "Ganti selang sirkuit",
            partsReplaced = "Selang Sirkuit (1)",
            newStatus = AssetStatus.LAYAK,
            nextDate = "19 Mar 2027",
            frequencyMonths = 3,
            reminderEnabled = true,
            photoBeforeUri = null,
            photoAfterUri = null
        )
        assertEquals(AssetStatus.LAYAK, repo.observeAssetByCode("AST-016").first()?.statusEnum)
        assertEquals(1, repo.observeMaintenanceLogs("AST-016").first().size)
    }

    @Test
    fun exporterFactory_returnsPolymorphicSubclassesAndValidCsv() {
        val pdfExporter: BaseReportExporter = AuditReportExporter.forFormat("PDF")
        val csvExporter: BaseReportExporter = AuditReportExporter.forFormat("CSV")

        assertTrue(pdfExporter is PdfReportExporter)
        assertEquals("application/pdf", pdfExporter.mimeType)
        assertTrue(csvExporter is CsvReportExporter)
        assertEquals("text/csv", csvExporter.mimeType)

        val csv = (csvExporter as CsvReportExporter).buildCsvContent(listOf(sampleAsset("AST-001", "Ventilator")))
        assertTrue(csv.contains("Kode Aset,Nama Alat"))
        assertTrue(csv.contains("\"AST-001\",\"Ventilator\""))
        assertTrue(csv.contains("\"20\""))
    }

    @Test
    fun activeRepairQueueExtension_appliesThreeLevelSpkTieBreaker() {
        val layak = sampleAsset("AST-010", "Timbangan", status = AssetStatus.LAYAK, f = 2, r = 1, m = 1)
        val repairingHigh = sampleAsset("AST-002", "Anestesi", status = AssetStatus.PERBAIKAN, f = 10, r = 5, m = 5, updatedAt = 100L)
        val brokenLaterR5 = sampleAsset("AST-003", "Defibrillator", status = AssetStatus.RUSAK, f = 8, r = 5, m = 2, updatedAt = 500L)
        val brokenEarlierR4 = sampleAsset("AST-004", "Infusion Pump", status = AssetStatus.RUSAK, f = 9, r = 4, m = 2, updatedAt = 100L)
        val brokenTieEarlier = sampleAsset("AST-005", "Ventilator A", status = AssetStatus.RUSAK, f = 8, r = 5, m = 2, updatedAt = 200L)

        val queue = listOf(layak, repairingHigh, brokenLaterR5, brokenEarlierR4, brokenTieEarlier)
            .activeRepairQueue()

        assertEquals(listOf("AST-005", "AST-003", "AST-004", "AST-002"), queue.map { it.code })
    }

    @Test
    fun calibrationEvaluator_triggersH30H7AndAutoUpdatesOverdueAsset() = runTest {
        val nowMillis = requireNotNull("19 Des 2026".parseIndoDateOrNull())
        val overdue = sampleAsset("AST-003", "Defibrillator", status = AssetStatus.LAYAK, nextCalibration = "15 Des 2026")
        val dueIn5Days = sampleAsset("AST-009", "Tensimeter", status = AssetStatus.LAYAK, nextCalibration = "24 Des 2026")
        val dueIn20Days = sampleAsset("AST-001", "Ventilator", status = AssetStatus.LAYAK, nextCalibration = "08 Jan 2027")
        val farAway = sampleAsset("AST-002", "Mesin Anestesi", status = AssetStatus.LAYAK, nextCalibration = "10 Nov 2027")

        assertEquals(CalibrationAlert.OVERDUE, overdue.calibrationAlert(nowMillis))
        assertEquals(CalibrationAlert.H7, dueIn5Days.calibrationAlert(nowMillis))
        assertEquals(CalibrationAlert.H30, dueIn20Days.calibrationAlert(nowMillis))
        assertEquals(CalibrationAlert.NONE, farAway.calibrationAlert(nowMillis))

        val repo = FakeMedAssetRepository(
            initialAssets = listOf(overdue, dueIn5Days, dueIn20Days, farAway),
            initialNotifications = emptyList(),
            initialMaintenanceLogs = emptyList()
        )

        val firstRun = CalibrationAlertEvaluator.evaluate(
            repository = repo,
            h30Enabled = true,
            h7Enabled = true,
            nowMillis = nowMillis
        )
        assertEquals(3, firstRun.size)
        assertEquals(AssetStatus.KALIBRASI, repo.observeAssetByCode("AST-003").first()?.statusEnum)
        assertNotNull(repo.notifications.first().firstOrNull { it.targetAssetCode == "AST-009" })

        // Menjalankan ulang di hari yang sama tidak boleh menduplikasi notifikasi
        val secondRun = CalibrationAlertEvaluator.evaluate(
            repository = repo,
            h30Enabled = true,
            h7Enabled = true,
            nowMillis = nowMillis
        )
        assertTrue(secondRun.isEmpty())
    }

    @Test
    fun fakeRepository_supportsTwoWayNurseAndTechnicianChat() = runTest {
        val repo: MedAssetRepository = FakeMedAssetRepository(initialMessages = emptyList())
        repo.sendMessage(
            ChatMessageEntity(
                technicianId = "tech_budi",
                senderName = "Ns. Rina Kartika",
                isFromNurse = true,
                text = "Ventilator ICU alarm bocor",
                timeLabel = "09:00",
                assetTag = "AST-001"
            )
        )
        repo.sendMessage(
            ChatMessageEntity(
                technicianId = "tech_budi",
                senderName = "Budi Santoso, S.T.",
                isFromNurse = false,
                text = "Menuju ruangan sekarang",
                timeLabel = "09:02",
                assetTag = "AST-001"
            )
        )

        val thread = repo.observeMessagesForTechnician("tech_budi").first()
        assertEquals(2, thread.size)
        assertTrue(thread[0].isFromNurse)
        assertTrue(!thread[1].isFromNurse)
    }

    @Test
    fun fakeRepository_persistsCustomContactsAndGeneratesInitials() = runTest {
        assertEquals("DP", generateContactInitials("Dimas Pratama, S.T."))
        assertEquals("SR", generateContactInitials("Ns. Siti Rahmawati"))
        assertEquals("KT", generateContactInitials("   "))

        val repo: MedAssetRepository = FakeMedAssetRepository()
        val techContact = ContactEntity(
            id = "tech_custom_1",
            contactType = "TECHNICIAN",
            name = "Dimas Pratama, S.T.",
            initials = generateContactInitials("Dimas Pratama, S.T."),
            roleOrUnit = "Teknisi ATEM Senior",
            extension = "Ext. 210",
            phone = "0812-9999-0001",
            shift = "Shift Pagi",
            threadKey = "tech_custom_1",
            isOnline = true
        )
        val nurseContact = ContactEntity(
            id = "nurse_custom_1",
            contactType = "NURSE",
            name = "Ns. Siti Rahmawati",
            initials = generateContactInitials("Ns. Siti Rahmawati"),
            roleOrUnit = "Unit NICU",
            extension = "Ext. 115",
            phone = "0812-8888-0002",
            shift = "Shift Siang",
            threadKey = "nurse_custom_1",
            isOnline = false
        )

        repo.addContact(techContact)
        repo.addContact(nurseContact)

        val saved = repo.contacts.first()
        assertEquals(2, saved.size)
        val mappedTech = techContact.toHospitalTechnician()
        assertEquals("DP", mappedTech.initials)
        assertEquals("Teknisi ATEM Senior", mappedTech.roleLabel)
        val mappedNurse = nurseContact.toHospitalNurseContact()
        assertEquals("Unit NICU", mappedNurse.unit)
        assertEquals("nurse_custom_1", mappedNurse.threadKey)

        repo.deleteContact("tech_custom_1")
        assertEquals(1, repo.contacts.first().size)
    }
}
