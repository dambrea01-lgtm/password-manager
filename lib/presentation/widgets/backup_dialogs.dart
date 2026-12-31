import 'dart:async';
import 'dart:io';

import 'package:flutter/material.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/backup_file_picker.dart';
import 'package:password_manager/presentation/widgets/password_text_field.dart';

/// Opens a dialog that lets the user pick a destination file via the native
/// file explorer and exports an encrypted `.pmvault.json` backup of
/// [vaultProfile].
///
/// When [requireMasterPassword] is `true` (default, used when exporting from
/// the locked main menu), the user must first authenticate with the vault's
/// master password. When `false` (used inside an already unlocked vault
/// session), the password field is omitted and the encrypted backup is
/// exported directly.
///
/// Returns the saved file path on success, or `null` if cancelled.
Future<String?> showExportBackupDialog({
  required BuildContext context,
  required VaultProfile vaultProfile,
  required ApplicationDependencies dependencies,
  required MessageProvider messageProvider,
  BackupFilePicker? filePicker,
  bool requireMasterPassword = true,
}) {
  final String displayName =
      messageProvider.getVaultDisplayName(vaultProfile.name);
  final String suggestedFileName = dependencies.vaultManagerService
      .suggestedBackupFileName(displayName);
  final String initialPath =
      dependencies.vaultManagerService.suggestedBackupPath(displayName);

  return showDialog<String>(
    context: context,
    builder: (_) => _ExportBackupDialog(
      vaultProfile: vaultProfile,
      vaultDisplayName: displayName,
      suggestedFileName: suggestedFileName,
      initialPath: initialPath,
      dependencies: dependencies,
      messages: messageProvider,
      filePicker: filePicker ?? const FileSelectorBackupFilePicker(),
      requireMasterPassword: requireMasterPassword,
    ),
  );
}

/// Opens a dialog that lets the user browse for an encrypted `.pmvault.json`
/// backup file and import it as a new isolated vault.
///
/// Returns the imported [VaultProfile] on success, or `null` if cancelled.
Future<VaultProfile?> showImportBackupDialog({
  required BuildContext context,
  required ApplicationDependencies dependencies,
  required MessageProvider messageProvider,
  BackupFilePicker? filePicker,
}) {
  return showDialog<VaultProfile>(
    context: context,
    builder: (_) => _ImportBackupDialog(
      dependencies: dependencies,
      messages: messageProvider,
      filePicker: filePicker ?? const FileSelectorBackupFilePicker(),
    ),
  );
}

class _ExportBackupDialog extends StatefulWidget {
  const _ExportBackupDialog({
    required this.vaultProfile,
    required this.vaultDisplayName,
    required this.suggestedFileName,
    required this.initialPath,
    required this.dependencies,
    required this.messages,
    required this.filePicker,
    required this.requireMasterPassword,
  });

  final VaultProfile vaultProfile;
  final String vaultDisplayName;
  final String suggestedFileName;
  final String initialPath;
  final ApplicationDependencies dependencies;
  final MessageProvider messages;
  final BackupFilePicker filePicker;
  final bool requireMasterPassword;

  @override
  State<_ExportBackupDialog> createState() => _ExportBackupDialogState();
}

class _ExportBackupDialogState extends State<_ExportBackupDialog> {
  final TextEditingController _passwordController = TextEditingController();
  late final TextEditingController _pathController;

  Timer? _lockoutTimer;
  bool _isWorking = false;
  bool _isBrowsing = false;
  String? _error;

  @override
  void initState() {
    super.initState();
    _pathController = TextEditingController(text: widget.initialPath);
    if (widget.requireMasterPassword &&
        widget.dependencies.authenticationThrottler.isLockedOut) {
      _startLockoutCountdown();
    }
  }

  @override
  void dispose() {
    _lockoutTimer?.cancel();
    _passwordController.clear();
    _passwordController.dispose();
    _pathController.dispose();
    super.dispose();
  }

  bool get _isLockedOut =>
      widget.dependencies.authenticationThrottler.isLockedOut;

  int get _remainingLockoutSeconds {
    final Duration remaining =
        widget.dependencies.authenticationThrottler.remainingLockout;
    if (remaining <= Duration.zero) {
      return 0;
    }
    return (remaining.inMilliseconds / 1000).ceil();
  }

  void _startLockoutCountdown() {
    _lockoutTimer?.cancel();
    _lockoutTimer = Timer.periodic(const Duration(seconds: 1), (Timer timer) {
      if (!mounted) {
        timer.cancel();
        return;
      }

      if (!_isLockedOut) {
        timer.cancel();
        _lockoutTimer = null;
        setState(() {
          _error = null;
        });
      } else {
        setState(() {});
      }
    });
  }

  String _lockoutMessage(MessageProvider messages) {
    return messages
        .getMessage('security.too_many_attempts')
        .replaceAll('{seconds}', '$_remainingLockoutSeconds');
  }

  Future<void> _browseDestination() async {
    if (_isWorking || _isBrowsing) {
      return;
    }

    setState(() {
      _isBrowsing = true;
      _error = null;
    });

    try {
      final String? initialDir = _resolveInitialDirectory(_pathController.text);
      final String? chosen = await widget.filePicker.pickExportPath(
        suggestedFileName: widget.suggestedFileName,
        initialDirectory: initialDir,
      );

      if (chosen != null && mounted) {
        setState(() {
          _pathController.text = chosen;
        });
      }
    } finally {
      if (mounted) {
        setState(() {
          _isBrowsing = false;
        });
      }
    }
  }

  String? _resolveInitialDirectory(String currentPath) {
    final String trimmed = currentPath.trim();
    if (trimmed.isNotEmpty) {
      final Directory parent = File(trimmed).parent;
      if (parent.existsSync()) {
        return parent.path;
      }
    }
    return widget.dependencies.vaultManagerService.defaultBackupDirectoryPath;
  }

  Future<void> _submit() async {
    final MessageProvider messages = widget.messages;
    final String path = _pathController.text.trim();

    if (widget.requireMasterPassword) {
      if (_isLockedOut) {
        _startLockoutCountdown();
        setState(() {});
        return;
      }

      if (_passwordController.text.isEmpty) {
        setState(() {
          _error = messages.getMessage('backup.empty_password');
        });
        return;
      }
    }

    if (path.isEmpty) {
      setState(() {
        _error = messages.getMessage('backup.select_file_error');
      });
      return;
    }

    setState(() {
      _isWorking = true;
      _error = null;
    });

    try {
      final File savedFile;
      if (widget.requireMasterPassword) {
        savedFile = await widget.dependencies.vaultManagerService
            .exportAuthenticatedVaultBackupToFile(
          vaultId: widget.vaultProfile.id,
          masterPassword: _passwordController.text,
          destinationFile: File(path),
        );
        widget.dependencies.authenticationThrottler.recordSuccess();
        _passwordController.clear();
      } else {
        // Vault is already unlocked in memory; export encrypted files directly.
        savedFile = await widget.dependencies.vaultManagerService
            .exportVaultBackupToFile(
          vaultId: widget.vaultProfile.id,
          destinationFile: File(path),
        );
      }

      if (mounted) {
        Navigator.of(context).pop(savedFile.path);
      }
    } on StateError catch (error) {
      if (!mounted) {
        return;
      }
      if (error.message == 'Incorrect master password.') {
        final Duration cooldown =
            widget.dependencies.authenticationThrottler.recordFailure();
        if (cooldown > Duration.zero) {
          _startLockoutCountdown();
          setState(() {
            _isWorking = false;
            _error = null;
          });
        } else {
          setState(() {
            _isWorking = false;
            _error = messages.getMessage('backup.incorrect_password');
          });
        }
      } else {
        setState(() {
          _isWorking = false;
          _error = messages.getMessage('backup.export_error');
        });
      }
    } catch (_) {
      if (mounted) {
        setState(() {
          _isWorking = false;
          _error = messages.getMessage('backup.export_error');
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final MessageProvider messages = widget.messages;
    final bool lockedOut = widget.requireMasterPassword && _isLockedOut;
    final String? displayedError =
        lockedOut ? _lockoutMessage(messages) : _error;
    final String descriptionKey = widget.requireMasterPassword
        ? 'backup.export_description'
        : 'backup.export_description_unlocked';

    return AlertDialog(
      title: Text(
        messages.getMessage('backup.export_title'),
        style: const TextStyle(
          fontSize: 18,
          fontWeight: FontWeight.bold,
          color: AppTheme.navyText,
        ),
      ),
      content: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 500),
        child: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                messages
                    .getMessage(descriptionKey)
                    .replaceAll('{name}', widget.vaultDisplayName),
                style: const TextStyle(
                  fontSize: 13.5,
                  color: AppTheme.secondaryText,
                  height: 1.4,
                ),
              ),
              if (widget.requireMasterPassword) ...[
                const SizedBox(height: 16),
                Text(
                  messages.getMessage('backup.master_password_label'),
                  style: const TextStyle(
                    fontSize: 13,
                    fontWeight: FontWeight.bold,
                    color: AppTheme.navyText,
                  ),
                ),
                const SizedBox(height: 6),
                PasswordTextField(
                  key: const Key('export_backup_password_input'),
                  controller: _passwordController,
                  hintText:
                      messages.getMessage('backup.master_password_prompt'),
                  toggleTooltip: messages.getMessage(
                    'unlock_vault.password_tooltip',
                  ),
                  enabled: !_isWorking && !lockedOut,
                  textInputAction: TextInputAction.next,
                  onChanged: (_) {
                    if (_error != null) {
                      setState(() {
                        _error = null;
                      });
                    }
                  },
                ),
              ],
              const SizedBox(height: 14),
              Text(
                messages.getMessage('backup.file_path_label'),
                style: const TextStyle(
                  fontSize: 13,
                  fontWeight: FontWeight.bold,
                  color: AppTheme.navyText,
                ),
              ),
              const SizedBox(height: 6),
              Row(
                crossAxisAlignment: CrossAxisAlignment.center,
                children: [
                  Expanded(
                    child: TextField(
                      key: const Key('export_backup_path_input'),
                      controller: _pathController,
                      enabled: !_isWorking && !lockedOut,
                      decoration: InputDecoration(
                        fillColor: AppTheme.surface,
                        hintText: messages.getMessage('backup.file_path_hint'),
                      ),
                    ),
                  ),
                  const SizedBox(width: 8),
                  OutlinedButton.icon(
                    key: const Key('export_backup_browse_button'),
                    onPressed: (_isWorking || _isBrowsing || lockedOut)
                        ? null
                        : _browseDestination,
                    icon: const Icon(Icons.folder_open_outlined, size: 18),
                    label: Text(messages.getMessage('backup.browse_button')),
                  ),
                ],
              ),
              if (displayedError != null) ...[
                const SizedBox(height: 10),
                Text(
                  displayedError,
                  key: const Key('export_backup_error'),
                  style: const TextStyle(
                    fontSize: 12.5,
                    fontWeight: FontWeight.w500,
                    color: AppTheme.dangerRed,
                  ),
                ),
              ],
            ],
          ),
        ),
      ),
      actions: [
        OutlinedButton(
          onPressed: _isWorking ? null : () => Navigator.of(context).pop(null),
          child: Text(messages.getMessage('common.cancel')),
        ),
        ElevatedButton(
          key: const Key('export_backup_confirm_button'),
          onPressed: (_isWorking || _isBrowsing || lockedOut) ? null : _submit,
          child: _isWorking
              ? const SizedBox(
                  height: 18,
                  width: 18,
                  child: CircularProgressIndicator(
                    strokeWidth: 2,
                    color: Colors.white,
                  ),
                )
              : Text(messages.getMessage('backup.export_button')),
        ),
      ],
    );
  }
}

class _ImportBackupDialog extends StatefulWidget {
  const _ImportBackupDialog({
    required this.dependencies,
    required this.messages,
    required this.filePicker,
  });

  final ApplicationDependencies dependencies;
  final MessageProvider messages;
  final BackupFilePicker filePicker;

  @override
  State<_ImportBackupDialog> createState() => _ImportBackupDialogState();
}

class _ImportBackupDialogState extends State<_ImportBackupDialog> {
  final TextEditingController _pathController = TextEditingController();
  final TextEditingController _nameController = TextEditingController();
  bool _isWorking = false;
  bool _isBrowsing = false;
  String? _error;

  @override
  void dispose() {
    _pathController.dispose();
    _nameController.dispose();
    super.dispose();
  }

  Future<void> _browseSource() async {
    if (_isWorking || _isBrowsing) {
      return;
    }

    setState(() {
      _isBrowsing = true;
      _error = null;
    });

    try {
      final String? chosen = await widget.filePicker.pickImportPath(
        initialDirectory: widget
            .dependencies.vaultManagerService.defaultBackupDirectoryPath,
      );

      if (chosen != null && mounted) {
        setState(() {
          _pathController.text = chosen;
        });
      }
    } finally {
      if (mounted) {
        setState(() {
          _isBrowsing = false;
        });
      }
    }
  }

  Future<void> _submit() async {
    final String path = _pathController.text.trim();
    if (path.isEmpty) {
      setState(() {
        _error = widget.messages.getMessage('backup.select_import_file_error');
      });
      return;
    }

    setState(() {
      _isWorking = true;
      _error = null;
    });

    try {
      final String customName = _nameController.text.trim();
      final VaultProfile imported = await widget
          .dependencies.vaultManagerService
          .importVaultBackupFromFile(
        sourceFile: File(path),
        overrideName: customName.isEmpty ? null : customName,
      );
      if (mounted) {
        Navigator.of(context).pop(imported);
      }
    } on FileSystemException {
      if (mounted) {
        setState(() {
          _isWorking = false;
          _error = widget.messages.getMessage('backup.import_not_found');
        });
      }
    } on FormatException {
      if (mounted) {
        setState(() {
          _isWorking = false;
          _error = widget.messages.getMessage('backup.import_invalid');
        });
      }
    } on StateError catch (error) {
      if (mounted) {
        setState(() {
          _isWorking = false;
          if (error.message == 'A vault with this name already exists.') {
            _error = widget.messages.getMessage('create_vault.duplicate_name');
          } else {
            _error = widget.messages.getMessage('backup.import_error');
          }
        });
      }
    } catch (_) {
      if (mounted) {
        setState(() {
          _isWorking = false;
          _error = widget.messages.getMessage('backup.import_error');
        });
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    final MessageProvider messages = widget.messages;

    return AlertDialog(
      title: Text(
        messages.getMessage('backup.import_title'),
        style: const TextStyle(
          fontSize: 18,
          fontWeight: FontWeight.bold,
          color: AppTheme.navyText,
        ),
      ),
      content: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 500),
        child: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                messages.getMessage('backup.import_description'),
                style: const TextStyle(
                  fontSize: 13.5,
                  color: AppTheme.secondaryText,
                  height: 1.4,
                ),
              ),
              const SizedBox(height: 14),
              Text(
                messages.getMessage('backup.file_path_label'),
                style: const TextStyle(
                  fontSize: 13,
                  fontWeight: FontWeight.bold,
                  color: AppTheme.navyText,
                ),
              ),
              const SizedBox(height: 6),
              Row(
                crossAxisAlignment: CrossAxisAlignment.center,
                children: [
                  Expanded(
                    child: TextField(
                      key: const Key('import_backup_path_input'),
                      controller: _pathController,
                      enabled: !_isWorking,
                      decoration: InputDecoration(
                        fillColor: AppTheme.surface,
                        hintText:
                            messages.getMessage('backup.import_path_hint'),
                      ),
                    ),
                  ),
                  const SizedBox(width: 8),
                  OutlinedButton.icon(
                    key: const Key('import_backup_browse_button'),
                    onPressed: (_isWorking || _isBrowsing)
                        ? null
                        : _browseSource,
                    icon: const Icon(Icons.folder_open_outlined, size: 18),
                    label: Text(messages.getMessage('backup.browse_button')),
                  ),
                ],
              ),
              const SizedBox(height: 14),
              Text(
                messages.getMessage('backup.import_name_label'),
                style: const TextStyle(
                  fontSize: 13,
                  fontWeight: FontWeight.bold,
                  color: AppTheme.navyText,
                ),
              ),
              const SizedBox(height: 6),
              TextField(
                key: const Key('import_backup_name_input'),
                controller: _nameController,
                enabled: !_isWorking,
                maxLength: VaultProfile.maxNameLength,
                decoration: InputDecoration(
                  fillColor: AppTheme.surface,
                  counterText: '',
                  hintText: messages.getMessage('backup.import_name_hint'),
                ),
              ),
              if (_error != null) ...[
                const SizedBox(height: 10),
                Text(
                  _error!,
                  key: const Key('import_backup_error'),
                  style: const TextStyle(
                    fontSize: 12.5,
                    fontWeight: FontWeight.w500,
                    color: AppTheme.dangerRed,
                  ),
                ),
              ],
            ],
          ),
        ),
      ),
      actions: [
        OutlinedButton(
          onPressed: _isWorking ? null : () => Navigator.of(context).pop(null),
          child: Text(messages.getMessage('common.cancel')),
        ),
        ElevatedButton(
          key: const Key('import_backup_confirm_button'),
          onPressed: (_isWorking || _isBrowsing) ? null : _submit,
          child: _isWorking
              ? const SizedBox(
                  height: 18,
                  width: 18,
                  child: CircularProgressIndicator(
                    strokeWidth: 2,
                    color: Colors.white,
                  ),
                )
              : Text(messages.getMessage('backup.import_button')),
        ),
      ],
    );
  }
}
