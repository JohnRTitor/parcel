package dev.masum.parcel.api

import android.content.Context
import android.net.Uri
import dev.masum.parcel.archive.ApkReader
import dev.masum.parcel.archive.ApksReader
import dev.masum.parcel.archive.ArchiveReader
import dev.masum.parcel.pigeon.InstallerApi
import org.json.JSONArray
import org.json.JSONObject

class InstallerApiImpl(private val context: Context) : InstallerApi {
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
        callback(Result.success("not_implemented"))
    }

    override fun getInstallProgress(sessionId: String, callback: (Result<String>) -> Unit) {
        callback(Result.success("{}"))
    }

    override fun cancelInstall(sessionId: String, callback: (Result<Unit>) -> Unit) {
        callback(Result.success(Unit))
    }
}
