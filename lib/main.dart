import 'dart:io';

import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:path_provider/path_provider.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/config/application_factory.dart';

import 'app.dart';

/// Application entry point.
///
/// Initializes the Flutter framework, resolves a persistent platform-specific
/// storage directory (using `path_provider` on mobile platforms and OS user
/// directories on desktop), and launches the Password Manager application.
Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();

  Directory? dataDirectory;
  Directory? backupDirectory;

  if (!kIsWeb && (Platform.isAndroid || Platform.isIOS)) {
    final Directory supportDir = await getApplicationSupportDirectory();
    dataDirectory = Directory(
      '${supportDir.path}${Platform.pathSeparator}${ApplicationFactory.applicationDirectoryName}',
    );

    if (Platform.isAndroid) {
      final Directory? externalDir = await getExternalStorageDirectory();
      if (externalDir != null) {
        backupDirectory = Directory(
          '${externalDir.path}${Platform.pathSeparator}backups',
        );
      }
    }
  }

  final ApplicationDependencies dependencies =
      ApplicationFactory.createApplicationDependencies(
    dataDirectory: dataDirectory,
    backupDirectory: backupDirectory,
  );

  runApp(PasswordManagerApp(dependencies: dependencies));
}
