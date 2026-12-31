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

    return Dialog(
      insetPadding: const EdgeInsets.symmetric(horizontal: 20, vertical: 24),
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 460),
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Row(
                children: [
                  Container(
                    padding: const EdgeInsets.all(8),
                    decoration: BoxDecoration(
                      color: AppTheme.secondaryBlueFill,
                      borderRadius: BorderRadius.circular(10),
                    ),
                    child: const Icon(
                      Icons.auto_fix_high_outlined,
                      color: AppTheme.primaryBlue,
                      size: 20,
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Text(
                      messages.getMessage('generator.title'),
                      style: const TextStyle(
                        fontSize: 19,
                        fontWeight: FontWeight.w800,
                        color: AppTheme.navyText,
                      ),
                    ),
                  ),
                  IconButton(
                    icon: const Icon(Icons.close, size: 20),
                    color: AppTheme.secondaryText,
                    onPressed: () => Navigator.of(context).pop(null),
                  ),
                ],
              ),
              const SizedBox(height: 16),
              Container(
                padding: const EdgeInsets.fromLTRB(14, 12, 8, 12),
                decoration: BoxDecoration(
                  color: AppTheme.background,
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(color: AppTheme.secondaryBlueBorder),
                ),
                child: Row(
                  children: [
                    Expanded(
                      child: SelectableText(
                        _generatedPassword.isEmpty ? '—' : _generatedPassword,
                        key: const Key('generator_preview_text'),
                        style: const TextStyle(
                          fontSize: 15,
                          fontWeight: FontWeight.w700,
                          letterSpacing: 0.4,
                          color: AppTheme.navyText,
                        ),
                      ),
                    ),
                    const SizedBox(width: 8),
                    Tooltip(
                      message: messages.getMessage('generator.regenerate'),
                      child: FilledButton.tonalIcon(
                        key: const Key('generator_regenerate_button'),
                        style: FilledButton.styleFrom(
                          backgroundColor: AppTheme.secondaryBlueFill,
                          foregroundColor: AppTheme.primaryBlue,
                          padding: const EdgeInsets.symmetric(
                            horizontal: 12,
                            vertical: 10,
                          ),
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(9),
                          ),
                        ),
                        onPressed: _regenerate,
                        icon: const Icon(Icons.refresh_rounded, size: 17),
                        label: Text(
                          messages.getMessage('generator.regenerate'),
                          style: const TextStyle(
                            fontSize: 12.5,
                            fontWeight: FontWeight.w700,
                          ),
                        ),
                      ),
                    ),
                  ],
                ),
              ),
              PasswordStrengthIndicator(
                password: _generatedPassword,
                messageProvider: messages,
              ),
              const SizedBox(height: 18),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Text(
                    messages
                        .getMessage('generator.length')
                        .replaceAll('{length}', '$_length'),
                    style: const TextStyle(
                      fontSize: 13.5,
                      fontWeight: FontWeight.w700,
                      color: AppTheme.navyText,
                    ),
                  ),
                  Container(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 10,
                      vertical: 3,
                    ),
                    decoration: BoxDecoration(
                      color: AppTheme.accentOrangeSoft,
                      borderRadius: BorderRadius.circular(10),
                      border: Border.all(color: AppTheme.accentOrangeBorder),
                    ),
                    child: Text(
                      '$_length',
                      style: const TextStyle(
                        fontSize: 12.5,
                        fontWeight: FontWeight.w800,
                        color: AppTheme.selectedOrangeText,
                      ),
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
              const SizedBox(height: 6),
              Container(
                padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
                decoration: BoxDecoration(
                  color: AppTheme.background,
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(color: AppTheme.border),
                ),
                child: Column(
                  children: [
                    CheckboxListTile(
                      key: const Key('generator_uppercase_checkbox'),
                      dense: true,
                      contentPadding: EdgeInsets.zero,
                      activeColor: AppTheme.primaryBlue,
                      title: Text(messages.getMessage('generator.uppercase')),
                      value: _includeUppercase,
                      onChanged: (bool? v) {
                        _includeUppercase = v ?? false;
                        _regenerate();
                      },
                    ),
                    const Divider(height: 1, color: AppTheme.border),
                    CheckboxListTile(
                      key: const Key('generator_lowercase_checkbox'),
                      dense: true,
                      contentPadding: EdgeInsets.zero,
                      activeColor: AppTheme.primaryBlue,
                      title: Text(messages.getMessage('generator.lowercase')),
                      value: _includeLowercase,
                      onChanged: (bool? v) {
                        _includeLowercase = v ?? false;
                        _regenerate();
                      },
                    ),
                    const Divider(height: 1, color: AppTheme.border),
                    CheckboxListTile(
                      key: const Key('generator_digits_checkbox'),
                      dense: true,
                      contentPadding: EdgeInsets.zero,
                      activeColor: AppTheme.primaryBlue,
                      title: Text(messages.getMessage('generator.digits')),
                      value: _includeDigits,
                      onChanged: (bool? v) {
                        _includeDigits = v ?? false;
                        _regenerate();
                      },
                    ),
                    const Divider(height: 1, color: AppTheme.border),
                    CheckboxListTile(
                      key: const Key('generator_symbols_checkbox'),
                      dense: true,
                      contentPadding: EdgeInsets.zero,
                      activeColor: AppTheme.primaryBlue,
                      title: Text(messages.getMessage('generator.symbols')),
                      value: _includeSymbols,
                      onChanged: (bool? v) {
                        _includeSymbols = v ?? false;
                        _regenerate();
                      },
                    ),
                  ],
                ),
              ),
              if (_errorMessage != null) ...[
                const SizedBox(height: 10),
                Text(
                  _errorMessage!,
                  style: const TextStyle(
                    fontSize: 12.5,
                    fontWeight: FontWeight.w500,
                    color: AppTheme.dangerRed,
                  ),
                ),
              ],
              const SizedBox(height: 22),
              Row(
                children: [
                  Expanded(
                    child: OutlinedButton(
                      style: OutlinedButton.styleFrom(
                        minimumSize: const Size(0, 46),
                      ),
                      onPressed: () => Navigator.of(context).pop(null),
                      child: Text(messages.getMessage('common.cancel')),
                    ),
                  ),
                  const SizedBox(width: 14),
                  Expanded(
                    child: ElevatedButton(
                      key: const Key('generator_use_button'),
                      style: ElevatedButton.styleFrom(
                        minimumSize: const Size(0, 46),
                      ),
                      onPressed: _generatedPassword.isEmpty
                          ? null
                          : () => Navigator.of(context).pop(_generatedPassword),
                      child: Text(messages.getMessage('generator.use_password')),
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}
