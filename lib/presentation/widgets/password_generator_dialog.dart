import 'package:flutter/material.dart';
import 'package:password_manager/application/services/master_password_service.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/password_strength_indicator.dart';

/// Opens a configurable password generator dialog and returns the selected
/// generated password, or `null` if cancelled.
Future<String?> showPasswordGeneratorDialog({
  required BuildContext context,
  required MasterPasswordService masterPasswordService,
  required MessageProvider messageProvider,
}) {
  return showDialog<String>(
    context: context,
    builder: (_) => _PasswordGeneratorDialog(
      masterPasswordService: masterPasswordService,
      messageProvider: messageProvider,
    ),
  );
}

class _PasswordGeneratorDialog extends StatefulWidget {
  const _PasswordGeneratorDialog({
    required this.masterPasswordService,
    required this.messageProvider,
  });

  final MasterPasswordService masterPasswordService;
  final MessageProvider messageProvider;

  @override
  State<_PasswordGeneratorDialog> createState() =>
      _PasswordGeneratorDialogState();
}

class _PasswordGeneratorDialogState extends State<_PasswordGeneratorDialog> {
  int _length = 20;
  bool _includeUppercase = true;
  bool _includeLowercase = true;
  bool _includeDigits = true;
  bool _includeSymbols = true;
  String _generatedPassword = '';
  String? _errorMessage;

  @override
  void initState() {
    super.initState();
    _regenerate();
  }

  void _regenerate() {
    if (!_includeUppercase &&
        !_includeLowercase &&
        !_includeDigits &&
        !_includeSymbols) {
      setState(() {
        _generatedPassword = '';
        _errorMessage =
            widget.messageProvider.getMessage('no_character_categories');
      });
      return;
    }

    final String password = widget.masterPasswordService.generateMasterPassword(
      length: _length,
      includeUppercase: _includeUppercase,
      includeLowercase: _includeLowercase,
      includeDigits: _includeDigits,
      includeSymbols: _includeSymbols,
    );

    setState(() {
      _generatedPassword = password;
      _errorMessage = null;
    });
  }

  @override
  Widget build(BuildContext context) {
    final MessageProvider messages = widget.messageProvider;

    return AlertDialog(
      title: Text(
        messages.getMessage('generator.title'),
        style: const TextStyle(
          fontSize: 19,
          fontWeight: FontWeight.bold,
          color: AppTheme.navyText,
        ),
      ),
      content: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 420),
        child: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: AppTheme.background,
                  borderRadius: BorderRadius.circular(8),
                  border: Border.all(color: AppTheme.border),
                ),
                child: SelectableText(
                  _generatedPassword.isEmpty ? '—' : _generatedPassword,
                  key: const Key('generator_preview_text'),
                  style: const TextStyle(
                    fontSize: 14.5,
                    fontWeight: FontWeight.w600,
                    color: AppTheme.navyText,
                  ),
                ),
              ),
              PasswordStrengthIndicator(
                password: _generatedPassword,
                messageProvider: messages,
              ),
              const SizedBox(height: 16),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Text(
                    messages
                        .getMessage('generator.length')
                        .replaceAll('{length}', '$_length'),
                    style: const TextStyle(
                      fontSize: 13.5,
                      fontWeight: FontWeight.bold,
                      color: AppTheme.navyText,
                    ),
                  ),
                ],
              ),
              Slider(
                key: const Key('generator_length_slider'),
                value: _length.toDouble(),
                min: 16,
                max: 64,
                divisions: 48,
                activeColor: AppTheme.primaryBlue,
                onChanged: (double value) {
                  _length = value.round();
                  _regenerate();
                },
              ),
              CheckboxListTile(
                key: const Key('generator_uppercase_checkbox'),
                dense: true,
                contentPadding: EdgeInsets.zero,
                title: Text(messages.getMessage('generator.uppercase')),
                value: _includeUppercase,
                onChanged: (bool? v) {
                  _includeUppercase = v ?? false;
                  _regenerate();
                },
              ),
              CheckboxListTile(
                key: const Key('generator_lowercase_checkbox'),
                dense: true,
                contentPadding: EdgeInsets.zero,
                title: Text(messages.getMessage('generator.lowercase')),
                value: _includeLowercase,
                onChanged: (bool? v) {
                  _includeLowercase = v ?? false;
                  _regenerate();
                },
              ),
              CheckboxListTile(
                key: const Key('generator_digits_checkbox'),
                dense: true,
                contentPadding: EdgeInsets.zero,
                title: Text(messages.getMessage('generator.digits')),
                value: _includeDigits,
                onChanged: (bool? v) {
                  _includeDigits = v ?? false;
                  _regenerate();
                },
              ),
              CheckboxListTile(
                key: const Key('generator_symbols_checkbox'),
                dense: true,
                contentPadding: EdgeInsets.zero,
                title: Text(messages.getMessage('generator.symbols')),
                value: _includeSymbols,
                onChanged: (bool? v) {
                  _includeSymbols = v ?? false;
                  _regenerate();
                },
              ),
              if (_errorMessage != null) ...[
                const SizedBox(height: 6),
                Text(
                  _errorMessage!,
                  style: const TextStyle(
                    fontSize: 12.5,
                    color: AppTheme.dangerRed,
                  ),
                ),
              ],
            ],
          ),
        ),
      ),
      actions: [
        TextButton.icon(
          key: const Key('generator_regenerate_button'),
          onPressed: _regenerate,
          icon: const Icon(Icons.refresh, size: 17),
          label: Text(messages.getMessage('generator.regenerate')),
        ),
        OutlinedButton(
          onPressed: () => Navigator.of(context).pop(null),
          child: Text(messages.getMessage('common.cancel')),
        ),
        ElevatedButton(
          key: const Key('generator_use_button'),
          onPressed: _generatedPassword.isEmpty
              ? null
              : () => Navigator.of(context).pop(_generatedPassword),
          child: Text(messages.getMessage('generator.use_password')),
        ),
      ],
    );
  }
}
