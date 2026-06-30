package dev.masum.parcel.archive

import android.content.Context
import android.net.Uri
import java.io.File

data class SplitApkInfo(
    val name: String,
    val sizeBytes: Long
)

data class ArchiveInfo(
    val type: String, // APK, APKS, XAPK, APKM, ZIP, etc.
    val splits: List<SplitApkInfo>,
    val sizeBytes: Long
)

interface ArchiveReader {
    /** Check if this reader can handle the given URI based on extension or content */
    fun canHandle(context: Context, uri: Uri): Boolean
    
    /** Parse the archive without extracting everything, returning metadata */
    fun parse(context: Context, uri: Uri): ArchiveInfo
    
    /** Extract selected splits to a temporary directory for installation */
    fun extractSplits(context: Context, uri: Uri, selectedSplits: List<String>, outputDir: File): List<File>
}
