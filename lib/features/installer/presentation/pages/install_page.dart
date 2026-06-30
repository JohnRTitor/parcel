import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:file_picker/file_picker.dart';
import 'package:go_router/go_router.dart';

import 'package:flutter/services.dart';
import '../../../../core/pigeon/messages.g.dart';

class InstallPage extends ConsumerStatefulWidget {
  const InstallPage({super.key});

  @override
  ConsumerState<InstallPage> createState() => _InstallPageState();
}

class _InstallPageState extends ConsumerState<InstallPage>
    with WidgetsBindingObserver
    implements InstallerEventApi {
  String? selectedFile;
  final InstallerApi _api = InstallerApi();
  bool _isWaitingForPermission = false;

  @override
  void onInstallProgress(String sessionId, double progress, String status) {
    debugPrint('InstallProgress: $progress - $status');
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Progress: ${(progress * 100).toStringAsFixed(1)}% - $status')),
      );
    }
  }

  @override
  void onInstallComplete(String sessionId, bool success, String? error) {
    debugPrint('InstallComplete: $success - $error');
    if (mounted) {
      showDialog(
        context: context,
        builder: (context) => AlertDialog(
          title: Text(success ? 'Install Success' : 'Install Failed'),
          content: Text(error ?? 'Installation completed successfully.'),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('OK'),
            ),
          ],
        ),
      );
    }
  }

  @override
  void onLogMessage(String level, String tag, String message) {
    debugPrint('[$level] $tag: $message');
  }

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    InstallerEventApi.setUp(this);
    _checkInitialIntent();
  }

  Future<void> _checkInitialIntent() async {
    const channel = MethodChannel('dev.masum.parcel/intent');
    
    channel.setMethodCallHandler((call) async {
      if (call.method == 'onNewUri') {
        final String? uri = call.arguments;
        if (uri != null) {
          setState(() {
            selectedFile = uri;
          });
          _checkPermissionAndInstall();
        }
      }
    });

    final String? initialUri = await channel.invokeMethod('getInitialUri');
    if (initialUri != null) {
      setState(() {
        selectedFile = initialUri;
      });
      _checkPermissionAndInstall();
    }
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed && _isWaitingForPermission) {
      _isWaitingForPermission = false;
      _checkPermissionAndInstall();
    }
  }

  Future<void> _checkPermissionAndInstall() async {
    final canRequest = await _api.canRequestPackageInstalls();
    if (!canRequest) {
      if (!mounted) return;
      showDialog(
        context: context,
        builder: (context) => AlertDialog(
          title: const Text('Permission Required'),
          content: const Text(
            'Parcel needs permission to install unknown apps. You will be redirected to settings to grant this permission.',
          ),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('Cancel'),
            ),
            FilledButton(
              onPressed: () {
                Navigator.pop(context);
                _isWaitingForPermission = true;
                _api.requestPackageInstallsPermission();
              },
              child: const Text('Grant Permission'),
            ),
          ],
        ),
      );
      return;
    }

    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('Permission granted. Preparing installation...'),
      ),
    );

    try {
      await _api.startInstall(selectedFile!, 'session', []);
    } catch (e) {
      if (!mounted) return;
      showDialog(
        context: context,
        builder: (context) => AlertDialog(
          title: const Text('Installation Failed'),
          content: Text(e.toString()),
          actions: [
            TextButton(
              onPressed: () => Navigator.pop(context),
              child: const Text('OK'),
            ),
          ],
        ),
      );
    }
  }

  Future<void> _pickFile() async {
    final result = await FilePicker.pickFiles(
      type: FileType.custom,
      allowedExtensions: ['apk', 'apks', 'xapk', 'apkm', 'zip'],
    );
    if (result != null && result.files.single.path != null) {
      setState(() {
        selectedFile = result.files.single.path;
      });
      _checkPermissionAndInstall();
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
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            _buildSectionHeader(context, 'Quick Actions'),
            const SizedBox(height: 16),
            _buildActionCard(
              context,
              icon: Icons.folder_open,
              title: 'Browse Files',
              subtitle: 'Select an APK, APKS, or ZIP file',
              onTap: _pickFile,
            ),
            const SizedBox(height: 12),
            _buildActionCard(
              context,
              icon: Icons.history,
              title: 'Recent Files',
              subtitle: 'Coming Soon',
              onTap: null,
            ),
            const SizedBox(height: 32),
            _buildSectionHeader(context, 'Install Modes'),
            const SizedBox(height: 16),
            _buildActionCard(
              context,
              icon: Icons.android,
              title: 'Install APK / APKS',
              subtitle: 'Standard Android packages',
              onTap: _pickFile,
            ),
            const SizedBox(height: 12),
            _buildActionCard(
              context,
              icon: Icons.extension,
              title: 'Install APKM / XAPK',
              subtitle: 'Coming Soon',
              onTap: null,
            ),
            const SizedBox(height: 12),
            _buildActionCard(
              context,
              icon: Icons.apps,
              title: 'App Manager',
              subtitle: 'Coming Soon',
              onTap: null,
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildSectionHeader(BuildContext context, String title) {
    return Text(
      title,
      style: Theme.of(context).textTheme.titleMedium?.copyWith(
        fontWeight: FontWeight.bold,
        color: Theme.of(context).colorScheme.primary,
      ),
    );
  }

  Widget _buildActionCard(
    BuildContext context, {
    required IconData icon,
    required String title,
    required String subtitle,
    required VoidCallback? onTap,
  }) {
    final isDisabled = onTap == null;
    return Card(
      elevation: isDisabled ? 0 : 2,
      color: isDisabled
          ? Theme.of(
              context,
            ).colorScheme.surfaceContainerHighest.withOpacity(0.5)
          : null,
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(16.0),
          child: Row(
            children: [
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: isDisabled
                      ? Theme.of(context).colorScheme.surfaceContainerHighest
                      : Theme.of(context).colorScheme.primaryContainer,
                  borderRadius: BorderRadius.circular(12),
                ),
                child: Icon(
                  icon,
                  color: isDisabled
                      ? Theme.of(context).colorScheme.onSurfaceVariant
                      : Theme.of(context).colorScheme.onPrimaryContainer,
                ),
              ),
              const SizedBox(width: 16),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      title,
                      style: Theme.of(context).textTheme.titleMedium?.copyWith(
                        color: isDisabled
                            ? Theme.of(context).colorScheme.onSurfaceVariant
                            : null,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      subtitle,
                      style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                        color: Theme.of(context).colorScheme.onSurfaceVariant,
                      ),
                    ),
                  ],
                ),
              ),
              if (!isDisabled)
                Icon(
                  Icons.chevron_right,
                  color: Theme.of(context).colorScheme.onSurfaceVariant,
                ),
            ],
          ),
        ),
      ),
    );
  }
}
