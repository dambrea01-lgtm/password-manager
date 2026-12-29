import 'package:flutter/material.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';

/// Password input field with integrated show/hide visibility toggle.
class PasswordTextField extends StatefulWidget {
  /// Creates a [PasswordTextField].
  const PasswordTextField({
    super.key,
    required this.controller,
    required this.toggleTooltip,
    this.labelText,
    this.hintText,
    this.enabled = true,
    this.onChanged,
    this.onSubmitted,
    this.initialObscured = true,
    this.textInputAction,
    this.extraAction,
  });

  final TextEditingController controller;
  final String? labelText;
  final String? hintText;
  final String toggleTooltip;
  final bool enabled;
  final ValueChanged<String>? onChanged;
  final ValueChanged<String>? onSubmitted;
  final bool initialObscured;
  final TextInputAction? textInputAction;
  final Widget? extraAction;

  @override
  State<PasswordTextField> createState() => _PasswordTextFieldState();
}

class _PasswordTextFieldState extends State<PasswordTextField> {
  late bool _obscured;

  @override
  void initState() {
    super.initState();
    _obscured = widget.initialObscured;
  }

  @override
  void didUpdateWidget(covariant PasswordTextField oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.initialObscured != widget.initialObscured) {
      _obscured = widget.initialObscured;
    }
  }

  @override
  Widget build(BuildContext context) {
    return TextField(
      controller: widget.controller,
      obscureText: _obscured,
      enabled: widget.enabled,
      onChanged: widget.onChanged,
      onSubmitted: widget.onSubmitted,
      textInputAction: widget.textInputAction,
      autocorrect: false,
      enableSuggestions: false,
      decoration: InputDecoration(
        fillColor: AppTheme.surface,
        labelText: (widget.labelText == null || widget.labelText!.isEmpty)
            ? null
            : widget.labelText,
        hintText: widget.hintText,
        suffixIcon: Row(
          mainAxisSize: MainAxisSize.min,
          children: [
            if (widget.extraAction != null) widget.extraAction!,
            IconButton(
              tooltip: widget.toggleTooltip,
              icon: Icon(
                _obscured
                    ? Icons.visibility_outlined
                    : Icons.visibility_off_outlined,
                color: AppTheme.secondaryText,
              ),
              onPressed: widget.enabled
                  ? () {
                      setState(() {
                        _obscured = !_obscured;
                      });
                    }
                  : null,
            ),
          ],
        ),
      ),
    );
  }
}
