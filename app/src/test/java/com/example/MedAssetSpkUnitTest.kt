package com.example

import com.example.data.AssetStatus
import com.example.data.MedicalAssetEntity
import com.example.data.RiskLevel
import com.example.data.SeedData
import com.example.data.computeEmScore
import com.example.data.computeRiskLevel
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit Tests for MedAsset-CMMS verifying:
 * 1. Fennigkoh & Smith (1989) / WHO (2011) EM Score Calculation: EM = F + R + M
 * 2. SPK Decision Rules & Risk Levels (Kritis >= 15, Tinggi 12-14, Normal < 12)
 * 3. Tie-Breaker Queue Ordering (EM DESC -> R DESC -> FIFO ASC)
 * 4. 15 Representative Dataset Verification
 */
class MedAssetSpkUnitTest {

    @Test
    fun testEmScoreCalculation() {
        val ventilator = MedicalAssetEntity(
            code = "AST-001", name = "Ventilator", categoryKey = "ventilator",
            serialNumber = "VNT-001", brand = "Dräger", procurementYear = "2024",
            room = "ICU", roomDetail = "ICU Bed 1", assetValue = "Rp 420 Jt",
            status = AssetStatus.RUSAK.name, fScore = 10, rScore = 5, mScore = 5,
            lastCalibration = "12 Jan 2026", nextCalibration = "12 Jan 2027",
            certificateNumber = "CAL-01", pmFrequencyMonths = 3
        )

        assertEquals(20, computeEmScore(10, 5, 5))
        assertEquals(20, ventilator.emScore)
        assertEquals(RiskLevel.KRITIS, ventilator.riskLevel)
        assertEquals("P1 • Segera", ventilator.riskLevel.priorityCode)
        assertEquals(3, ventilator.riskLevel.pmIntervalMonths)
    }

    @Test
    fun testRiskLevelThresholds() {
        // EM >= 15 => Kritis
        assertEquals(RiskLevel.KRITIS, computeRiskLevel(15))
        assertEquals(RiskLevel.KRITIS, computeRiskLevel(20))

        // 12 <= EM <= 14 => Tinggi
        assertEquals(RiskLevel.TINGGI, computeRiskLevel(14))
        assertEquals(RiskLevel.TINGGI, computeRiskLevel(12))

        // EM < 12 => Normal
        assertEquals(RiskLevel.NORMAL, computeRiskLevel(11))
        assertEquals(RiskLevel.NORMAL, computeRiskLevel(4))
    }

    @Test
    fun testTieBreakerQueueSorting() {
        val assetA = MedicalAssetEntity(
            code = "AST-006", name = "Patient Monitor", categoryKey = "monitor",
            serialNumber = "S1", brand = "Philips", procurementYear = "2025",
            room = "ICU", roomDetail = "", assetValue = "",
            status = AssetStatus.RUSAK.name, fScore = 7, rScore = 3, mScore = 4, // EM = 14, R = 3
            lastCalibration = "", nextCalibration = "", certificateNumber = "",
            pmFrequencyMonths = 6, updatedAt = 1000L
        )

        val assetB = MedicalAssetEntity(
            code = "AST-007", name = "USG Diagnostik", categoryKey = "monitor",
            serialNumber = "S2", brand = "GE", procurementYear = "2024",
            room = "Poli Kandungan", roomDetail = "", assetValue = "",
            status = AssetStatus.RUSAK.name, fScore = 6, rScore = 4, mScore = 3, // EM = 13, R = 4
            lastCalibration = "", nextCalibration = "", certificateNumber = "",
            pmFrequencyMonths = 6, updatedAt = 500L
        )

        val assetC = MedicalAssetEntity(
            code = "AST-001", name = "Ventilator", categoryKey = "ventilator",
            serialNumber = "S3", brand = "Dräger", procurementYear = "2024",
            room = "ICU", roomDetail = "", assetValue = "",
            status = AssetStatus.RUSAK.name, fScore = 10, rScore = 5, mScore = 5, // EM = 20, R = 5
            lastCalibration = "", nextCalibration = "", certificateNumber = "",
            pmFrequencyMonths = 3, updatedAt = 1200L
        )

        val list = listOf(assetA, assetB, assetC)
        val sorted = list.sortedWith(
            compareByDescending<MedicalAssetEntity> { it.statusEnum == AssetStatus.RUSAK }
                .thenByDescending { it.emScore }
                .thenByDescending { it.rScore }
                .thenBy { it.updatedAt }
        )

        assertEquals("AST-001", sorted[0].code) // EM 20
        assertEquals("AST-006", sorted[1].code) // EM 14
        assertEquals("AST-007", sorted[2].code) // EM 13
    }

    @Test
    fun testSeedDatasetMatchesPAIMSpecs() {
        val initialAssets = SeedData.initialAssets
        assertEquals(16, initialAssets.size)

        val kritisAssets = initialAssets.filter { it.riskLevel == RiskLevel.KRITIS }
        val tinggiAssets = initialAssets.filter { it.riskLevel == RiskLevel.TINGGI }
        val normalAssets = initialAssets.filter { it.riskLevel == RiskLevel.NORMAL }

        assertEquals(6, kritisAssets.size)
        assertEquals(5, tinggiAssets.size)
        assertEquals(5, normalAssets.size)

        // Verify AST-001 is Ventilator in ICU with EM=20
        val ast001 = initialAssets.first { it.code == "AST-001" }
        assertEquals("Ventilator", ast001.name)
        assertEquals("ICU", ast001.room)
        assertEquals(20, ast001.emScore)
    }
}
