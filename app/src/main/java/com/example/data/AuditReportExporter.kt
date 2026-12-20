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

// Base class abstrak untuk berbagi logika pembuatan file dan fitur share antar format laporan
abstract class BaseReportExporter {

    // Properti abstrak yang wajib diisi oleh setiap subclass (pdf/csv)
    abstract val fileExtension: String
    abstract val mimeType: String

    // Membuat file output di direktori cache/reports dengan nama yang sudah disanitasi
    protected fun createReportFile(context: Context, period: String): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val safeName = period.replace(Regex("[^A-Za-z0-9]"), "_").lowercase()
        return File(dir, "audit_medasset_${safeName}.$fileExtension")
    }

    // Memfilter aset sesuai cakupan ekspor yang dipilih (kalibrasi, spk, inventaris) tanpa fallback palsu
    protected fun filterAssetsByScopes(
        assets: List<MedicalAssetEntity>,
        scopes: Set<String>
    ): List<MedicalAssetEntity> {
        if (scopes.isEmpty() || "inventaris" in scopes) return assets
        return assets.filter { asset ->
            val matchCal = "kalibrasi" in scopes &&
                    (asset.statusEnum == AssetStatus.KALIBRASI || asset.calibrationAlert() != CalibrationAlert.NONE)
            val matchSpk = "spk" in scopes &&
                    (asset.riskLevel == RiskLevel.KRITIS || asset.statusEnum == AssetStatus.RUSAK || asset.statusEnum == AssetStatus.PERBAIKAN)
            matchCal || matchSpk
        }
    }

    // Kontrak fungsi ekspor yang diimplementasikan berbeda oleh PDF dan CSV
    abstract fun export(
        context: Context,
        period: String,
        assets: List<MedicalAssetEntity>,
        title: String = "Laporan Audit Kepatuhan Kalibrasi KARS/JCI",
        scopes: Set<String> = setOf("kalibrasi", "spk", "inventaris")
    ): File

    // Membagikan file laporan melalui FileProvider dan chooser Intent sistem Android
    fun share(context: Context, file: File) {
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

// Implementasi konkret #1: menghasilkan berkas laporan audit berformat PDF ukuran A4
class PdfReportExporter : BaseReportExporter() {

    override val fileExtension: String = "pdf"
    override val mimeType: String = "application/pdf"

    override fun export(
        context: Context,
        period: String,
        assets: List<MedicalAssetEntity>,
        title: String,
        scopes: Set<String>
    ): File {
        val file = createReportFile(context, period)
        val doc = PdfDocument()

        // Blok try-finally menjamin doc.close() selalu dipanggil meski terjadi error saat menggambar/menulis
        try {
            // Definisi seluruh objek Paint (warna, ukuran font, ketebalan garis) untuk Canvas PDF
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
            val boldSmall = Paint(bodyPaint).apply {
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            // Memfilter data dan membaginya per halaman (24 baris halaman pertama, 36 baris halaman berikutnya)
            val scopedAssets = filterAssetsByScopes(assets, scopes)
            val rowsPerFirstPage = 24
            val rowsPerNextPage = 36
            val pagesData = buildList {
                if (scopedAssets.isEmpty()) {
                    add(emptyList<MedicalAssetEntity>())
                } else {
                    add(scopedAssets.take(rowsPerFirstPage))
                    var index = rowsPerFirstPage
                    while (index < scopedAssets.size) {
                        add(scopedAssets.subList(index, minOf(index + rowsPerNextPage, scopedAssets.size)))
                        index += rowsPerNextPage
                    }
                }
            }

            // Menghitung angka ringkasan statistik untuk kotak header di halaman pertama
            val total = scopedAssets.size
            val calibratedCount = scopedAssets.count { it.statusEnum != AssetStatus.KALIBRASI }
            val compliancePct = if (total == 0) 0 else (calibratedCount * 100) / total
            val criticalCount = scopedAssets.count { it.riskLevel == RiskLevel.KRITIS }
            val needCalCount = scopedAssets.count { it.statusEnum == AssetStatus.KALIBRASI }

            // Melakukan iterasi untuk menggambar setiap halaman PDF
            pagesData.forEachIndexed { pageIndex, pageAssets ->
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageIndex + 1).create()
                val page = doc.startPage(pageInfo)
                val canvas: Canvas = page.canvas

                var y: Float
                if (pageIndex == 0) {
                    // Menggambar header judul biru navy di halaman pertama
                    canvas.drawRect(0f, 0f, 595f, 88f, navyPaint)
                    canvas.drawText("MedAsset-CMMS • RS Medika Sejahtera", 32f, 36f, titlePaint)
                    canvas.drawText("$title • Periode: $period", 32f, 58f, subPaint)
                    canvas.drawText("Instalasi Pemeliharaan Sarana Rumah Sakit (IPSRS)", 32f, 74f, subPaint)

                    // Menggambar kotak ringkasan metrik kepatuhan
                    y = 116f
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
                } else {
                    y = 44f
                }

                // Judul bagian tabel daftar inventaris
                canvas.drawText(
                    if (pageIndex == 0) "Daftar Inventaris & Skor SPK (EM = F + R + M)"
                    else "Lanjutan Daftar Inventaris (Hal. ${pageIndex + 1})",
                    32f, y, sectionPaint
                )
                y += 16f
                canvas.drawLine(32f, y, 563f, y, linePaint)
                y += 16f

                // Header kolom tabel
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

                // Menampilkan pesan kosong jika hasil filter tidak memiliki data
                if (pageAssets.isEmpty()) {
                    canvas.drawText("Tidak ada aset yang sesuai dengan cakupan ekspor.", 32f, y + 8f, mutedPaint)
                    y += 26f
                } else {
                    // Menggambar tiap baris data aset
                    for (asset in pageAssets) {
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
                }

                // Menggambar footer tanda tangan hanya di halaman terakhir
                if (pageIndex == pagesData.lastIndex) {
                    val footerY = maxOf(y + 24f, 780f)
                    canvas.drawText(
                        "Cakupan: ${scopes.joinToString(", ").uppercase()} • Dicetak secara offline dari MedAsset-CMMS",
                        32f, footerY, mutedPaint
                    )
                    canvas.drawText(
                        "Ditandatangani digital oleh Kepala IPSRS — RS Medika Sejahtera",
                        32f, footerY + 16f, boldSmall
                    )
                }

                doc.finishPage(page)
            }

            // Menulis hasil dokumen PDF ke file output menggunakan .use agar stream otomatis tertutup
            FileOutputStream(file).use { out -> doc.writeTo(out) }
        } finally {
            // Menutup objek PdfDocument untuk membebaskan memori native
            doc.close()
        }
        return file
    }
}

// Implementasi konkret #2: menghasilkan berkas CSV yang kompatibel dengan Excel/Sheets
class CsvReportExporter : BaseReportExporter() {

    override val fileExtension: String = "csv"
    override val mimeType: String = "text/csv"

    override fun export(
        context: Context,
        period: String,
        assets: List<MedicalAssetEntity>,
        title: String,
        scopes: Set<String>
    ): File {
        val file = createReportFile(context, period)
        // Menambahkan UTF-8 BOM (\uFEFF) agar Microsoft Excel membaca karakter khusus dengan benar
        file.writeText("\uFEFF" + buildCsvContent(filterAssetsByScopes(assets, scopes)), Charsets.UTF_8)
        return file
    }

    // Membangun string CSV dengan escaping tanda kutip ganda sesuai standar RFC 4180
    internal fun buildCsvContent(assets: List<MedicalAssetEntity>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "Kode Aset,Nama Alat,Merek,Nomor Seri,Ruangan,Tahun,Status,Skor F,Skor R,Skor M,Skor EM,Risiko SPK,Kalibrasi Terakhir,Jatuh Tempo,Sertifikat BPFK"
        )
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
        return sb.toString()
    }
}

// Factory object untuk memilih implementasi BaseReportExporter secara polimorfik
object AuditReportExporter {
    fun forFormat(format: String): BaseReportExporter =
        if (format.equals("PDF", ignoreCase = true)) PdfReportExporter() else CsvReportExporter()
}
