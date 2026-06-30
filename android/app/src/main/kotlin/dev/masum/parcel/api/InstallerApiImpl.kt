package dev.masum.parcel.api

import android.content.Context
import android.net.Uri
import dev.masum.parcel.archive.ApkReader
import dev.masum.parcel.archive.ApksReader
import dev.masum.parcel.archive.ArchiveReader
import dev.masum.parcel.pigeon.InstallerApi
import org.json.JSONArray
import org.json.JSONObject
import android.content.Intent
import android.provider.Settings
import android.os.Build
import io.flutter.plugin.common.BinaryMessenger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import dev.masum.parcel.installer.SessionInstaller
import dev.masum.parcel.installer.InstallEvent

class InstallerApiImpl(private val context: Context, private val messenger: BinaryMessenger) : InstallerApi {
    private val readers: List<ArchiveReader> = listOf(ApkReader(), ApksReader())
    
    override fun detectAvailableBackends(callback: (Result<String>) -> Unit) {
        val backends = JSONArray()
        backends.put(JSONObject().put("id", "session").put("name", "Session API"))
        callback(Result.success(backends.toString()))
    }

    override fun parseArchive(uri: String, callback: (Result<String>) -> Unit) {
        try {
            val parsedUri = Uri.parse(uri)
            val reader = readers.find { it.canHandle(context, parsedUri) }
            if (reader != null) {
                val info = reader.parse(context, parsedUri)
                
                val splitsArray = JSONArray()
                info.splits.forEach { split ->
                    splitsArray.put(JSONObject()
                        .put("name", split.name)
                        .put("sizeBytes", split.sizeBytes))
                }
                
                val result = JSONObject()
                    .put("type", info.type)
                    .put("sizeBytes", info.sizeBytes)
                    .put("splits", splitsArray)
                    
                callback(Result.success(result.toString()))
            } else {
                callback(Result.failure(Exception("Unsupported archive format")))
            }
        } catch (e: Exception) {
            callback(Result.failure(e))
        }
    }

    override fun getArchiveManifest(uri: String, callback: (Result<String>) -> Unit) {
        callback(Result.success("{}"))
    }

    override fun startInstall(
        uri: String,
        backend: String,
        selectedSplits: List<String>,
        callback: (Result<String>) -> Unit
    ) {
        val eventApi = dev.masum.parcel.pigeon.InstallerEventApi(messenger)
        val sessionId = java.util.UUID.randomUUID().toString()
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val parsedUri = if (uri.startsWith("/")) Uri.fromFile(java.io.File(uri)) else Uri.parse(uri)
                val urisToInstall = listOf(parsedUri)
                
                val hasInstallPackages = context.checkSelfPermission(android.Manifest.permission.INSTALL_PACKAGES) == android.content.pm.PackageManager.PERMISSION_GRANTED
                val installer = if (hasInstallPackages) {
                    dev.masum.parcel.installer.SessionInstaller()
                } else if (dev.masum.parcel.installer.ShizukuInstaller().isAvailable(context)) {
                    dev.masum.parcel.installer.ShizukuInstaller()
                } else {
                    dev.masum.parcel.installer.SessionInstaller()
                }
                
                installer.install(context, urisToInstall).collect { event ->
                    withContext(Dispatchers.Main) {
                        when (event) {
                            is InstallEvent.Progress -> {
                                eventApi.onInstallProgress(sessionId, event.progress, event.status) {}
                            }
                            is InstallEvent.Log -> {
                                eventApi.onLogMessage(event.level, event.tag, event.message) {}
                            }
                            is InstallEvent.Complete -> {
                                eventApi.onInstallComplete(sessionId, event.success, event.error) {}
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    eventApi.onInstallComplete(sessionId, false, e.message) {}
                }
            }
        }
        callback(Result.success(sessionId))
    }

    override fun getInstallProgress(sessionId: String, callback: (Result<String>) -> Unit) {
        callback(Result.success("{}"))
    }

    override fun cancelInstall(sessionId: String, callback: (Result<Unit>) -> Unit) {
        callback(Result.success(Unit))
    }

    override fun canRequestPackageInstalls(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true // Below Android 8, it's a manifest permission, granted on install
        }
    }

    override fun requestPackageInstallsPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
