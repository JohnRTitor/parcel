import 'package:flutter/material.dart';

class SettingsPage extends StatelessWidget {
  const SettingsPage({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Settings')),
      body: ListView(
        children: [
          SwitchListTile(
            title: const Text('Use Shizuku API (if available)'),
            subtitle: const Text(
              'Allows background installation without prompts',
            ),
            value: true,
            onChanged: (val) {
              // TODO: save setting
            },
          ),
          ListTile(
            title: const Text('About Parcel'),
            subtitle: const Text('Version 1.0.0+1'),
            leading: const Icon(Icons.info_outline),
          ),
        ],
      ),
    );
  }
}
