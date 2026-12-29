import 'dart:io';

/// Utility for applying restrictive owner-only file permissions on POSIX platforms.
///
/// On Linux and macOS, sensitive vault files are restricted to mode `600`
/// (owner read/write only). On Windows, files stored inside `%LOCALAPPDATA%`
/// inherit the user's profile ACLs and no POSIX `chmod` call is performed.
abstract final class FilePermissions {
  /// Restricts [file] to owner read/write (`chmod 600`) on Linux and macOS.
  ///
  /// Does nothing on Windows or other non-POSIX desktop platforms.
  static Future<void> restrictToOwner(File file) async {
    if (!Platform.isLinux && !Platform.isMacOS) {
      return;
    }

    try {
      await Process.run('chmod', ['600', file.path]);
    } catch (_) {
      // Best-effort hardening: do not fail persistence if chmod is unavailable
      // on the underlying filesystem.
    }
  }
}
