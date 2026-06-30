class ManifestData {
  final String packageName;
  final String? versionName;
  final int versionCode;
  final String appName;
  final List<String> permissions;
  final int minSdk;
  final int targetSdk;

  const ManifestData({
    required this.packageName,
    this.versionName,
    required this.versionCode,
    required this.appName,
    required this.permissions,
    required this.minSdk,
    required this.targetSdk,
  });

  factory ManifestData.fromJson(Map<String, dynamic> json) {
    return ManifestData(
      packageName: json['packageName'] as String,
      versionName: json['versionName'] as String?,
      versionCode: json['versionCode'] as int,
      appName: json['appName'] as String,
      permissions: (json['permissions'] as List<dynamic>).cast<String>(),
      minSdk: json['minSdk'] as int,
      targetSdk: json['targetSdk'] as int,
    );
  }
}
