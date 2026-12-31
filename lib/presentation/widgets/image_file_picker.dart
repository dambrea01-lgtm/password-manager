import 'dart:io';

import 'package:file_selector/file_selector.dart';
import 'package:flutter/foundation.dart';

/// Selected file payload returned by [ImageFilePicker].
class PickedImageFile {
  /// Creates a [PickedImageFile].
  const PickedImageFile({
    required this.path,
    required this.fileName,
    required this.bytes,
  });

  /// Absolute or platform path of the selected file.
  final String path;

  /// Display file name including extension.
  final String fileName;

  /// Raw binary bytes loaded from the selected file.
  final Uint8List bytes;
}

/// Abstraction over platform file dialogs for opening and exporting images and
/// portable Felink encrypted files (`.flkimg`, `.flkmsg`).
abstract interface class ImageFilePicker {
  /// Opens a native file chooser for images (`png`, `jpg`, `jpeg`, `webp`).
  Future<PickedImageFile?> pickImageToOpen({bool pngOnly = false});

  /// Opens a native file chooser for a portable Felink encrypted file
  /// (for example `flkimg` or `flkmsg`).
  Future<PickedImageFile?> pickCustomFileToOpen({
    required String label,
    required List<String> extensions,
  });

  /// Opens a native save dialog for exporting an image or encrypted Felink file.
  Future<String?> pickImageSavePath({
    required String suggestedFileName,
    required String extension,
    String? initialDirectory,
  });
}

/// Default [ImageFilePicker] backed by Flutter's `file_selector`.
class FileSelectorImageFilePicker implements ImageFilePicker {
  /// Creates a [FileSelectorImageFilePicker].
  const FileSelectorImageFilePicker();

  static const XTypeGroup _allImagesGroup = XTypeGroup(
    label: 'Images (PNG, JPG, WebP)',
    extensions: <String>['png', 'jpg', 'jpeg', 'webp'],
  );

  static const XTypeGroup _pngOnlyGroup = XTypeGroup(
    label: 'PNG Image (*.png)',
    extensions: <String>['png'],
  );

  @override
  Future<PickedImageFile?> pickImageToOpen({bool pngOnly = false}) async {
    return _openWithGroup(pngOnly ? _pngOnlyGroup : _allImagesGroup);
  }

  @override
  Future<PickedImageFile?> pickCustomFileToOpen({
    required String label,
    required List<String> extensions,
  }) async {
    return _openWithGroup(
      XTypeGroup(label: label, extensions: extensions),
    );
  }

  Future<PickedImageFile?> _openWithGroup(XTypeGroup group) async {
    try {
      final XFile? file = await openFile(
        acceptedTypeGroups: <XTypeGroup>[group],
      );
      if (file == null) {
        return null;
      }
      final Uint8List bytes = await file.readAsBytes();
      final String name = file.name.trim().isNotEmpty
          ? file.name.trim()
          : _basename(file.path);
      return PickedImageFile(
        path: file.path,
        fileName: name,
        bytes: bytes,
      );
    } catch (_) {
      return null;
    }
  }

  @override
  Future<String?> pickImageSavePath({
    required String suggestedFileName,
    required String extension,
    String? initialDirectory,
  }) async {
    final String cleanExt =
        extension.startsWith('.') ? extension.substring(1) : extension;
    final String? safeInitialDir =
        initialDirectory != null && Directory(initialDirectory).existsSync()
            ? initialDirectory
            : null;

    try {
      if (!kIsWeb && (Platform.isAndroid || Platform.isIOS)) {
        final String? dir = await getDirectoryPath(
          initialDirectory: safeInitialDir,
        );
        if (dir == null ||
            dir.trim().isEmpty ||
            dir.startsWith('content://')) {
          return null;
        }
        return '${dir.trim()}${Platform.pathSeparator}$suggestedFileName';
      }

      final FileSaveLocation? location = await getSaveLocation(
        acceptedTypeGroups: <XTypeGroup>[
          XTypeGroup(
            label: '${cleanExt.toUpperCase()} File (*.$cleanExt)',
            extensions: <String>[cleanExt],
          ),
        ],
        suggestedName: suggestedFileName,
        initialDirectory: safeInitialDir,
      );

      if (location == null || location.path.trim().isEmpty) {
        return null;
      }

      final String path = location.path.trim();
      if (path.toLowerCase().endsWith('.$cleanExt')) {
        return path;
      }
      return '$path.$cleanExt';
    } catch (_) {
      return null;
    }
  }

  static String _basename(String path) {
    final List<String> parts = path.split(RegExp(r'[/\\]'));
    return parts.isEmpty ? 'file' : parts.last;
  }
}
