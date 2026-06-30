package dev.masum.parcel.archive

import android.content.Context
import android.net.Uri
import dev.masum.parcel.util.FileUtils
import java.io.File
import java.io.FileOutputStream

class ApkReader : ArchiveReader {
    override fun canHandle(context: Context, uri: Uri): Boolean {
        val name = FileUtils.getFileName(context, uri)
        return name?.endsWith(".apk", ignoreCase = true) == true
    }

    override fun parse(context: Context, uri: Uri): ArchiveInfo {
        val size = FileUtils.getFileSize(context, uri)
        return ArchiveInfo(
            type = "APK",
            splits = listOf(SplitApkInfo("base.apk", size)),
            sizeBytes = size
        )
    }

    override fun extractSplits(context: Context, uri: Uri, selectedSplits: List<String>, outputDir: File): List<File> {
        if (selectedSplits.isEmpty() || !selectedSplits.contains("base.apk")) return emptyList()
        
        val outFile = File(outputDir, "base.apk")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        }
        return listOf(outFile)
    }
}
