package dev.masum.parcel.installer

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.os.Build
import android.net.Uri
import java.util.UUID
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class SessionInstaller : InstallerBackend {
    override val name: String = "Session API"

    override fun isAvailable(context: Context): Boolean = true

    override suspend fun install(context: Context, uris: List<Uri>): Flow<InstallEvent> = callbackFlow {
        val packageInstaller = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        
        var sessionId = -1
        var session: PackageInstaller.Session? = null
        
        val receiver = LocalIntentReceiver { status, message, intent ->
            when (status) {
                PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                    val confirmIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(Intent.EXTRA_INTENT)
                    }
                    if (confirmIntent != null) {
                        confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(confirmIntent)
                        trySend(InstallEvent.Log("INFO", "SessionInstaller", "Prompting user..."))
                        trySend(InstallEvent.Progress(1.0, "Waiting for confirmation"))
                    } else {
                        trySend(InstallEvent.Complete(false, "Missing confirmation intent"))
                        close()
                    }
                }
                PackageInstaller.STATUS_SUCCESS -> {
                    trySend(InstallEvent.Log("INFO", "SessionInstaller", "Install succeeded!"))
                    trySend(InstallEvent.Complete(true, null))
                    close()
                }
                else -> {
                    trySend(InstallEvent.Log("ERROR", "SessionInstaller", "Install failed: $message ($status)"))
                    trySend(InstallEvent.Complete(false, message ?: "Unknown error ($status)"))
                    close()
                }
            }
        }

        try {
            trySend(InstallEvent.Log("INFO", "SessionInstaller", "Creating session..."))
            sessionId = packageInstaller.createSession(params)
            session = packageInstaller.openSession(sessionId)
            
            uris.forEachIndexed { index, uri ->
                trySend(InstallEvent.Progress(index.toDouble() / uris.size, "Writing part ${index + 1}"))
                trySend(InstallEvent.Log("INFO", "SessionInstaller", "Writing ${uri}"))
                
                val input = if (uri.scheme == "file") {
                    java.io.FileInputStream(java.io.File(uri.path!!))
                } else {
                    context.contentResolver.openInputStream(uri)
                }

                input?.use { stream ->
                    session.openWrite("split_$index.apk", 0, -1).use { output ->
                        stream.copyTo(output)
                        session.fsync(output)
                    }
                } ?: run {
                    throw Exception("Could not open input stream for $uri")
                }
            }
            
            trySend(InstallEvent.Progress(1.0, "Committing session"))
            trySend(InstallEvent.Log("INFO", "SessionInstaller", "Committing session..."))
            
            session.commit(receiver.intentSender)
        } catch (e: Exception) {
            trySend(InstallEvent.Log("ERROR", "SessionInstaller", "Exception: ${e.message}"))
            trySend(InstallEvent.Complete(false, e.message))
            session?.abandon()
            close(e)
        } finally {
            session?.close()
        }
        
        awaitClose {
            // Nothing to unregister anymore
        }
    }
}
