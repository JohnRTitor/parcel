class SplitApkInfo {
  final String name;
  final int sizeBytes;

  const SplitApkInfo({
    required this.name,
    required this.sizeBytes,
  });

  factory SplitApkInfo.fromJson(Map<String, dynamic> json) {
    return SplitApkInfo(
      name: json['name'] as String,
      sizeBytes: json['sizeBytes'] as int,
    );
  }
}

class ArchiveInfo {
  final String type;
  final int sizeBytes;
  final List<SplitApkInfo> splits;

  const ArchiveInfo({
    required this.type,
    required this.sizeBytes,
    required this.splits,
  });

  factory ArchiveInfo.fromJson(Map<String, dynamic> json) {
    return ArchiveInfo(
      type: json['type'] as String,
      sizeBytes: json['sizeBytes'] as int,
      splits: (json['splits'] as List<dynamic>)
          .map((e) => SplitApkInfo.fromJson(e as Map<String, dynamic>))
          .toList(),
    );
  }
}
