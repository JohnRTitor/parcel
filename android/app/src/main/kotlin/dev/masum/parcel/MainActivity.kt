package dev.masum.parcel

import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import dev.masum.parcel.api.InstallerApiImpl
import dev.masum.parcel.pigeon.InstallerApi

class MainActivity : FlutterActivity() {
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        InstallerApi.setUp(
            flutterEngine.dartExecutor.binaryMessenger,
            InstallerApiImpl(context)
        )
    }
}
