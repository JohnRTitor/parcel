package dev.masum.parcel.archive

import android.content.Context
import android.net.Uri
import dev.masum.parcel.util.FileUtils
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

class ApksReader : ArchiveReader {
    override fun canHandle(context: Context, uri: Uri): Boolean {
        val name = FileUtils.getFileName(context, uri)
        return name?.endsWith(".apks", ignoreCase = true) == true
    }

    override fun parse(context: Context, uri: Uri): ArchiveInfo {
        val splits = mutableListOf<SplitApkInfo>()
        var totalSize = 0L

        context.contentResolver.openInputStream(uri)?.use { input ->
            val zis = ZipInputStream(input)
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && entry.name.endsWith(".apk", ignoreCase = true)) {
                    val size = if (entry.size > 0) entry.size else 0L
                    splits.add(SplitApkInfo(entry.name, size))
                    totalSize += size
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        return ArchiveInfo(
            type = "APKS",
            splits = splits,
            sizeBytes = totalSize
        )
    }

    override fun extractSplits(context: Context, uri: Uri, selectedSplits: List<String>, outputDir: File): List<File> {
        val extractedFiles = mutableListOf<File>()
        
        context.contentResolver.openInputStream(uri)?.use { input ->
            val zis = ZipInputStream(input)
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && selectedSplits.contains(entry.name)) {
                    val outFile = File(outputDir, entry.name)
                    FileOutputStream(outFile).use { output ->
                        zis.copyTo(output)
                    }
                    extractedFiles.add(outFile)
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        
        return extractedFiles
    }
}
