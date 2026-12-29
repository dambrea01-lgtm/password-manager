import 'package:flutter/material.dart';
import 'package:password_manager/infrastructure/security/password_strength_evaluator.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';

/// Displays a live visual bar and localized label representing the strength
/// of [password].
class PasswordStrengthIndicator extends StatelessWidget {
  /// Creates a [PasswordStrengthIndicator].
  const PasswordStrengthIndicator({
    super.key,
    required this.password,
    required this.messageProvider,
  });

  final String password;
  final MessageProvider messageProvider;

  @override
  Widget build(BuildContext context) {
    if (password.isEmpty) {
      return const SizedBox.shrink();
    }

    final PasswordStrength strength =
        PasswordStrengthEvaluator.evaluate(password);

    final double progress;
    final Color color;
    final String labelKey;

    switch (strength) {
      case PasswordStrength.weak:
        progress = 0.33;
        color = AppTheme.dangerRed;
        labelKey = 'password_strength.weak';
      case PasswordStrength.medium:
        progress = 0.66;
        color = AppTheme.accentOrange;
        labelKey = 'password_strength.medium';
      case PasswordStrength.strong:
        progress = 1.0;
        color = AppTheme.successGreen;
        labelKey = 'password_strength.strong';
    }

    return Padding(
      padding: const EdgeInsets.only(top: 8),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          ClipRRect(
            borderRadius: BorderRadius.circular(4),
            child: LinearProgressIndicator(
              key: const Key('password_strength_bar'),
              value: progress,
              minHeight: 6,
              backgroundColor: AppTheme.border,
              valueColor: AlwaysStoppedAnimation<Color>(color),
            ),
          ),
          const SizedBox(height: 4),
          Text(
            '${messageProvider.getMessage('password_strength.label')}: '
            '${messageProvider.getMessage(labelKey)}',
            key: const Key('password_strength_label'),
            style: TextStyle(
              fontSize: 12,
              fontWeight: FontWeight.w600,
              color: color,
            ),
          ),
        ],
      ),
    );
  }
}
