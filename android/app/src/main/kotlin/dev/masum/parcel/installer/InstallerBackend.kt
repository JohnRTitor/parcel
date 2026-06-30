package dev.masum.parcel.installer

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.Flow

sealed class InstallEvent {
    data class Progress(val progress: Double, val status: String) : InstallEvent()
    data class Complete(val success: Boolean, val error: String?) : InstallEvent()
    data class Log(val level: String, val tag: String, val message: String) : InstallEvent()
}

interface InstallerBackend {
    val name: String
    fun isAvailable(context: Context): Boolean
    suspend fun install(context: Context, uris: List<Uri>): Flow<InstallEvent>
}
