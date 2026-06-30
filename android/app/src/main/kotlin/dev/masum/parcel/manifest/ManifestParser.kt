package dev.masum.parcel.manifest

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.File

data class ManifestData(
    val packageName: String,
    val versionName: String?,
    val versionCode: Long,
    val appName: String,
    val permissions: List<String>,
    val minSdk: Int,
    val targetSdk: Int
)

class ManifestParser {
    fun parse(context: Context, apkFile: File): ManifestData? {
        val pm = context.packageManager
        val flags = PackageManager.GET_PERMISSIONS or PackageManager.GET_META_DATA
        val packageInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags) ?: return null
        
        val appInfo = packageInfo.applicationInfo ?: return null
        
        // Setup application info for label extraction
        appInfo.sourceDir = apkFile.absolutePath
        appInfo.publicSourceDir = apkFile.absolutePath
        
        val appName = appInfo.loadLabel(pm).toString()
        val permissions = packageInfo.requestedPermissions?.toList() ?: emptyList()
        val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            packageInfo.versionCode.toLong()
        }
        
        return ManifestData(
            packageName = packageInfo.packageName,
            versionName = packageInfo.versionName,
            versionCode = versionCode,
            appName = appName,
            permissions = permissions,
            minSdk = appInfo.minSdkVersion,
            targetSdk = appInfo.targetSdkVersion
        )
    }
}
