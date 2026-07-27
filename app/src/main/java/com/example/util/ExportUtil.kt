package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.local.CardEntity
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

fun exportAllData(context: Context, cards: List<CardEntity>) {
    try {
        val exportDir = File(context.cacheDir, "export")
        if (!exportDir.exists()) {
            exportDir.mkdirs()
        }

        val zipFile = File(exportDir, "kartvizitler_export.zip")
        val zipOut = ZipOutputStream(FileOutputStream(zipFile))

        // Create CSV
        val csvEntry = ZipEntry("kartvizitler.csv")
        zipOut.putNextEntry(csvEntry)
        
        // Add UTF-8 BOM for Excel
        val bom = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())
        zipOut.write(bom)
        
        val header = "Ad Soyad;Ünvan;Firma;Departman;Telefon;Cep Telefonu;E-posta;Web Sitesi;Adres;Notlar;Etiketler;Görsel Dosyası\n"
        zipOut.write(header.toByteArray(Charsets.UTF_8))

        for (card in cards) {
            val imageFileName = if (card.gorselUrl.startsWith("file://")) {
                val imgFile = File(card.gorselUrl.substring(7))
                if (imgFile.exists()) imgFile.name else ""
            } else ""

            val line = listOf(
                card.adSoyad, card.unvan, card.firma, card.departman,
                card.telefon, card.cepTelefonu, card.eposta, card.webSitesi,
                card.adres, card.notlar, card.etiketler, imageFileName
            ).joinToString(";") { "\"${it.replace("\"", "\"\"")}\"" } + "\n"
            
            zipOut.write(line.toByteArray(Charsets.UTF_8))

            // Add image to zip
            if (card.gorselUrl.startsWith("file://")) {
                val imgFile = File(card.gorselUrl.substring(7))
                if (imgFile.exists()) {
                    try {
                        val imgEntry = ZipEntry("images/${imgFile.name}")
                        zipOut.putNextEntry(imgEntry)
                        val fis = FileInputStream(imgFile)
                        fis.copyTo(zipOut)
                        fis.close()
                        zipOut.closeEntry()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
        zipOut.closeEntry()
        zipOut.close()

        val uri = FileProvider.getUriForFile(
            context,
            context.packageName + ".fileprovider",
            zipFile
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        context.startActivity(Intent.createChooser(shareIntent, "Verileri Dışa Aktar"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
