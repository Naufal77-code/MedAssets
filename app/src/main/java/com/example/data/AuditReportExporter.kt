package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object AuditReportExporter {

    fun exportPdf(
        context: Context,
        period: String,
        assets: List<MedicalAssetEntity>,
        title: String = "Laporan Audit Kepatuhan Kalibrasi KARS/JCI",
        scopes: Set<String> = setOf("kalibrasi", "spk", "inventaris")
    ): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeName = period.replace(Regex("[^A-Za-z0-9]"), "_").lowercase()
        val file = File(dir, "audit_medasset_$safeName.pdf")

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val navyPaint = Paint().apply {
            color = Color.parseColor("#173B57")
            style = Paint.Style.FILL
        }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subPaint = Paint().apply {
            color = Color.parseColor("#D9F5F2")
            textSize = 11f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.parseColor("#173B57")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#14181D")
            textSize = 10f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = Color.parseColor("#42474D")
            textSize = 9f
            isAntiAlias = true
        }
        val boxPaint = Paint().apply {
            color = Color.parseColor("#EDF1F8")
            style = Paint.Style.FILL
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#DFE3EA")
            strokeWidth = 1f
        }

        // Header Banner
        canvas.drawRect(0f, 0f, 595f, 88f, navyPaint)
        canvas.drawText("MedAsset-CMMS • RS Medika Sejahtera", 32f, 36f, titlePaint)
        canvas.drawText("$title • Periode: $period", 32f, 58f, subPaint)
        canvas.drawText("Instalasi Pemeliharaan Sarana Rumah Sakit (IPSRS)", 32f, 74f, subPaint)

        var y = 116f

        // Summary Box
        val total = assets.size
        val calibratedCount = assets.count { it.statusEnum != AssetStatus.KALIBRASI }
        val compliancePct = if (total == 0) 0 else (calibratedCount * 100) / total
        val criticalCount = assets.count { it.riskLevel == RiskLevel.KRITIS }
        val needCalCount = assets.count { it.statusEnum == AssetStatus.KALIBRASI }

        canvas.drawRoundRect(32f, y, 563f, y + 66f, 8f, 8f, boxPaint)
        canvas.drawText("Total Aset Medis", 48f, y + 24f, mutedPaint)
        canvas.drawText("$total unit", 48f, y + 46f, sectionPaint)

        canvas.drawText("Kepatuhan Kalibrasi", 180f, y + 24f, mutedPaint)
        canvas.drawText("$compliancePct%", 180f, y + 46f, sectionPaint)

        canvas.drawText("Risiko Kritis (EM ≥ 15)", 315f, y + 24f, mutedPaint)
        canvas.drawText("$criticalCount unit", 315f, y + 46f, sectionPaint)

        canvas.drawText("Perlu Kalibrasi", 455f, y + 24f, mutedPaint)
        canvas.drawText("$needCalCount unit", 455f, y + 46f, sectionPaint)
        y += 92f

        // Table Header
        canvas.drawText("Daftar Inventaris & Skor SPK (EM = F + R + M)", 32f, y, sectionPaint)
        y += 16f
        canvas.drawLine(32f, y, 563f, y, linePaint)
        y += 16f

        val boldSmall = Paint(bodyPaint).apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        canvas.drawText("Kode", 32f, y, boldSmall)
        canvas.drawText("Nama Alat", 95f, y, boldSmall)
        canvas.drawText("Ruangan", 225f, y, boldSmall)
        canvas.drawText("EM", 315f, y, boldSmall)
        canvas.drawText("Risiko", 350f, y, boldSmall)
        canvas.drawText("Status", 435f, y, boldSmall)
        canvas.drawText("BPFK", 510f, y, boldSmall)
        y += 8f
        canvas.drawLine(32f, y, 563f, y, linePaint)
        y += 16f

        val rows = assets.take(24)
        for (asset in rows) {
            if (y > 760f) break
            canvas.drawText(asset.code, 32f, y, bodyPaint)
            canvas.drawText(asset.name.take(20), 95f, y, bodyPaint)
            canvas.drawText(asset.room.take(14), 225f, y, bodyPaint)
            canvas.drawText(asset.emScore.toString(), 315f, y, bodyPaint)
            canvas.drawText(asset.riskLevel.label.removePrefix("Risiko "), 350f, y, bodyPaint)
            canvas.drawText(asset.statusEnum.label.take(13), 435f, y, bodyPaint)
            canvas.drawText(asset.certificateNumber.takeLast(8), 510f, y, mutedPaint)
            y += 18f
            canvas.drawLine(32f, y - 6f, 563f, y - 6f, linePaint)
        }

        // Footer Signature
        y = maxOf(y + 24f, 780f)
        canvas.drawText("Cakupan: ${scopes.joinToString(", ").uppercase()} • Dicetak secara offline dari MedAsset-CMMS", 32f, y, mutedPaint)
        canvas.drawText("Ditandatangani digital oleh Kepala IPSRS — RS Medika Sejahtera", 32f, y + 16f, boldSmall)

        doc.finishPage(page)
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        return file
    }

    fun exportCsv(
        context: Context,
        period: String,
        assets: List<MedicalAssetEntity>
    ): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeName = period.replace(Regex("[^A-Za-z0-9]"), "_").lowercase()
        val file = File(dir, "audit_medasset_$safeName.csv")
        val sb = StringBuilder()
        sb.appendLine("Kode Aset,Nama Alat,Merek,Nomor Seri,Ruangan,Tahun,Status,Skor F,Skor R,Skor M,Skor EM,Risiko SPK,Kalibrasi Terakhir,Jatuh Tempo,Sertifikat BPFK")
        for (a in assets) {
            sb.appendLine(
                listOf(
                    a.code, a.name, a.brand, a.serialNumber, a.room,
                    a.procurementYear, a.statusEnum.label, a.fScore, a.rScore, a.mScore,
                    a.emScore, a.riskLevel.label, a.lastCalibration, a.nextCalibration, a.certificateNumber
                ).joinToString(",") { value ->
                    "\"${value.toString().replace("\"", "\"\"")}\""
                }
            )
        }
        file.writeText(sb.toString())
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan Laporan Audit"))
    }
}
