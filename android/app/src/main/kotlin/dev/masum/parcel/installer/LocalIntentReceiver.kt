package dev.masum.parcel.installer

import android.content.IIntentReceiver
import android.content.IIntentSender
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageInstaller
import android.os.Bundle
import android.os.IBinder

class LocalIntentReceiver(private val observer: (Int, String?, Intent) -> Unit) {
    private val localSender = object : IIntentSender.Stub() {
        override fun send(
            code: Int,
            intent: Intent,
            resolvedType: String?,
            whitelistToken: IBinder?,
            finishedReceiver: IIntentReceiver?,
            requiredPermission: String?,
            options: Bundle?
        ) {
            val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
            val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
            observer(status, message, intent)
        }
    }

    val intentSender: IntentSender
        get() {
            val constructor = IntentSender::class.java.getDeclaredConstructor(IIntentSender::class.java)
            constructor.isAccessible = true
            return constructor.newInstance(localSender)
        }
}
