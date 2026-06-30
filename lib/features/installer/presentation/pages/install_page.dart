import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:file_picker/file_picker.dart';
import 'package:go_router/go_router.dart';

class InstallPage extends ConsumerStatefulWidget {
  const InstallPage({super.key});

  @override
  ConsumerState<InstallPage> createState() => _InstallPageState();
}

class _InstallPageState extends ConsumerState<InstallPage> {
  String? selectedFile;

  Future<void> _pickFile() async {
    final result = await FilePicker.pickFiles(
      type: FileType.custom,
      allowedExtensions: ['apk', 'apks', 'xapk', 'apkm', 'zip'],
    );
    if (result != null && result.files.single.path != null) {
      setState(() {
        selectedFile = result.files.single.path;
      });
      // TODO: Call Pigeon API to parse archive
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Parcel'),
        actions: [
          IconButton(
            icon: const Icon(Icons.settings),
            onPressed: () {
              context.go('/settings');
            },
          ),
        ],
      ),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            if (selectedFile != null) ...[
              Card(
                margin: const EdgeInsets.all(16),
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    children: [
                      const Icon(Icons.android, size: 48),
                      const SizedBox(height: 16),
                      Text(
                        'Selected File',
                        style: Theme.of(context).textTheme.titleLarge,
                      ),
                      const SizedBox(height: 8),
                      Text(
                        selectedFile!,
                        textAlign: TextAlign.center,
                        style: Theme.of(context).textTheme.bodyMedium,
                      ),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 16),
              FilledButton.icon(
                onPressed: () {
                  // TODO: Call Pigeon API to install
                },
                icon: const Icon(Icons.install_mobile),
                label: const Text('Install Package'),
              ),
            ] else ...[
              const Icon(Icons.inventory_2, size: 80, color: Colors.grey),
              const SizedBox(height: 24),
              Text(
                'Ready to Install',
                style: Theme.of(context).textTheme.headlineSmall,
              ),
              const SizedBox(height: 8),
              const Text('Select an APK, APKS, XAPK, or ZIP file to begin.'),
            ],
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _pickFile,
        icon: const Icon(Icons.folder_open),
        label: const Text('Select File'),
      ),
    );
  }
}
