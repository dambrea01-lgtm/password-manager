import 'dart:io';

import 'package:file_selector/file_selector.dart';
import 'package:flutter/foundation.dart';

/// Abstraction over platform file dialogs for vault backup export and import.
///
/// Allows injecting deterministic fakes in widget tests while using native
/// OS file dialogs at runtime via [FileSelectorBackupFilePicker].
abstract interface class BackupFilePicker {
  /// Opens a native "Save As" dialog and returns the selected file path,
  /// or `null` if the user cancelled.
  Future<String?> pickExportPath({
    required String suggestedFileName,
    String? initialDirectory,
  });

  /// Opens a native "Open File" dialog and returns the selected file path,
  /// or `null` if the user cancelled.
  Future<String?> pickImportPath({
    String? initialDirectory,
  });
}

/// Default [BackupFilePicker] backed by Flutter's official `file_selector`.
class FileSelectorBackupFilePicker implements BackupFilePicker {
  /// Creates a [FileSelectorBackupFilePicker].
  const FileSelectorBackupFilePicker();

  static const XTypeGroup _backupTypeGroup = XTypeGroup(
    label: 'Password Manager Backup (*.pmvault.json)',
    extensions: <String>['json'],
  );

  @override
  Future<String?> pickExportPath({
    required String suggestedFileName,
    String? initialDirectory,
  }) async {
    final String? safeInitialDir =
        initialDirectory != null && Directory(initialDirectory).existsSync()
            ? initialDirectory
            : null;

    try {
      if (!kIsWeb && (Platform.isAndroid || Platform.isIOS)) {
        final String? directoryPath = await getDirectoryPath(
          initialDirectory: safeInitialDir,
        );
        if (directoryPath == null ||
            directoryPath.trim().isEmpty ||
            directoryPath.startsWith('content://')) {
          return null;
        }
        return '${directoryPath.trim()}${Platform.pathSeparator}$suggestedFileName';
      }

      final FileSaveLocation? location = await getSaveLocation(
        acceptedTypeGroups: const <XTypeGroup>[_backupTypeGroup],
        suggestedName: suggestedFileName,
        initialDirectory: safeInitialDir,
      );

      if (location == null || location.path.trim().isEmpty) {
        return null;
      }

      final String chosenPath = location.path.trim();
      if (chosenPath.toLowerCase().endsWith('.pmvault.json')) {
        return chosenPath;
      }
      if (chosenPath.toLowerCase().endsWith('.json')) {
        return chosenPath;
      }
      return '$chosenPath.pmvault.json';
    } catch (_) {
      return null;
    }
  }

  @override
  Future<String?> pickImportPath({
    String? initialDirectory,
  }) async {
    final String? safeInitialDir =
        initialDirectory != null && Directory(initialDirectory).existsSync()
            ? initialDirectory
            : null;

    try {
      final XFile? file = await openFile(
        acceptedTypeGroups: const <XTypeGroup>[_backupTypeGroup],
        initialDirectory: safeInitialDir,
      );

      if (file == null || file.path.trim().isEmpty) {
        return null;
      }

      return file.path.trim();
    } catch (_) {
      return null;
    }
  }
}
