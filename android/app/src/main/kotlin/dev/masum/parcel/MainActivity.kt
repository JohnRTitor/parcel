package dev.masum.parcel

import android.content.Intent
import android.net.Uri
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import dev.masum.parcel.api.InstallerApiImpl
import dev.masum.parcel.pigeon.InstallerApi

class MainActivity : FlutterActivity() {
    private val INTENT_CHANNEL = "dev.masum.parcel/intent"
    private var initialUri: String? = null

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        val messenger = flutterEngine.dartExecutor.binaryMessenger
        
        handleIntent(intent)

        MethodChannel(messenger, INTENT_CHANNEL).setMethodCallHandler { call, result ->
            if (call.method == "getInitialUri") {
                result.success(initialUri)
                initialUri = null // clear after reading
            } else {
                result.notImplemented()
            }
        }

        InstallerApi.setUp(
            messenger,
            InstallerApiImpl(context, messenger)
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
        flutterEngine?.dartExecutor?.binaryMessenger?.let { messenger ->
            initialUri?.let { uri ->
                MethodChannel(messenger, INTENT_CHANNEL).invokeMethod("onNewUri", uri)
            }
        }
    }

    private fun handleIntent(intent: Intent) {
        if (intent.action == Intent.ACTION_VIEW) {
            initialUri = intent.dataString
        } else if (intent.action == Intent.ACTION_SEND) {
            val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
            initialUri = uri?.toString()
        }
    }
}
