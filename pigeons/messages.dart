import 'package:pigeon/pigeon.dart';

@ConfigurePigeon(PigeonOptions(
  dartOut: 'lib/core/pigeon/messages.g.dart',
  kotlinOut: 'android/app/src/main/kotlin/dev/masum/parcel/pigeon/Messages.g.kt',
  kotlinOptions: KotlinOptions(package: 'dev.masum.parcel.pigeon'),
))

// ── Installer API ──────────────────────────────────────
@HostApi()
abstract class InstallerApi {
  @async String detectAvailableBackends();       // Returns JSON of backends
  @async String parseArchive(String uri);         // Returns ArchiveInfo JSON
  @async String getArchiveManifest(String uri);   // Returns ManifestData JSON
  @async String startInstall(String uri, String backend, List<String> selectedSplits);
  @async String getInstallProgress(String sessionId);
  @async void cancelInstall(String sessionId);
  
  bool canRequestPackageInstalls();
  void requestPackageInstallsPermission();
}

// ── App Manager API ────────────────────────────────────
@HostApi()
abstract class AppManagerApi {
  @async String getInstalledApps(String filter);  // filter: all/user/system/disabled
  @async String getAppDetails(String packageName);
  @async String getAppPermissions(String packageName);
  @async String getAppComponents(String packageName);
  @async String getAppSignatures(String packageName);
  @async Uint8List getAppIcon(String packageName);
}

// ── Backup API ─────────────────────────────────────────
@HostApi()
abstract class BackupApi {
  @async String backupApp(String packageName, String format, String outputDir);
  @async String batchBackup(List<String> packageNames, String format, String outputDir);
  @async String restoreBackup(String uri);
}

// ── Shizuku API ────────────────────────────────────────
@HostApi()
abstract class ShizukuApi {
  bool isShizukuInstalled();
  bool isShizukuRunning();
  bool hasShizukuPermission();
  @async bool requestShizukuPermission();
}

// ── Signature API ──────────────────────────────────────
@HostApi()
abstract class SignatureApi {
  @async String verifySignature(String uri);
  @async String getCertificateChain(String uri);
  @async String getSignatureHashes(String uri);   // SHA256, SHA1, MD5
}

// ── Event Channels (Flutter ← Kotlin) ──────────────────
@FlutterApi()
abstract class InstallerEventApi {
  void onInstallProgress(String sessionId, double progress, String status);
  void onInstallComplete(String sessionId, bool success, String? error);
  void onLogMessage(String level, String tag, String message);
}
