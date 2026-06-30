package dev.masum.parcel.installer

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

class ShizukuInstaller : InstallerBackend {
    override val name: String = "Shizuku Shell"

    override fun isAvailable(context: Context): Boolean {
        return try {
            Shizuku.pingBinder() && Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun install(context: Context, uris: List<Uri>): Flow<InstallEvent> = callbackFlow {
        try {
            if (uris.size == 1) {
                // Single APK
                val uri = uris.first()
                if (uri.scheme == "file") {
                    val path = uri.path!!
                    trySend(InstallEvent.Log("INFO", "Shizuku", "Executing pm install on $path"))
                    trySend(InstallEvent.Progress(0.5, "Installing via Shizuku..."))
                    
                    val process = Shizuku.newProcess(arrayOf("pm", "install", "-r", "-d", path), null, null)
                    val reader = BufferedReader(InputStreamReader(process.inputStream))
                    val errorReader = BufferedReader(InputStreamReader(process.errorStream))
                    
                    var line: String?
                    val output = StringBuilder()
                    while (reader.readLine().also { line = it } != null) {
                        trySend(InstallEvent.Log("INFO", "Shizuku", line ?: ""))
                        output.append(line).append("\n")
                    }
                    while (errorReader.readLine().also { line = it } != null) {
                        trySend(InstallEvent.Log("ERROR", "Shizuku", line ?: ""))
                        output.append(line).append("\n")
                    }
                    
                    val exitCode = process.waitFor()
                    if (exitCode == 0 && output.toString().contains("Success", ignoreCase = true)) {
                        trySend(InstallEvent.Log("INFO", "Shizuku", "Install succeeded!"))
                        trySend(InstallEvent.Complete(true, null))
                    } else {
                        trySend(InstallEvent.Complete(false, "Shizuku install failed: $output"))
                    }
                } else {
                    // For content:// URIs, Shizuku shell cannot access them directly if they are restricted
                    // So we fallback or we can copy it to a temp dir and then install
                    trySend(InstallEvent.Complete(false, "Shizuku currently only supports file:// URIs in this simple implementation"))
                }
            } else {
                // APKS / Split APKs
                trySend(InstallEvent.Complete(false, "Shizuku split APK install not yet fully implemented via shell"))
            }
        } catch (e: Exception) {
            trySend(InstallEvent.Log("ERROR", "ShizukuInstaller", "Exception: ${e.message}"))
            trySend(InstallEvent.Complete(false, e.message))
        }
        
        close()
        awaitClose {}
    }
}
