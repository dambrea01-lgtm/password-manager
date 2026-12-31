import 'dart:math';

import 'package:flutter/material.dart';
import 'package:password_manager/domain/entities/vault_avatar.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';

/// Animated Felink cybersecurity kitten avatar rendered for a user's vault.
///
/// Each [VaultAvatar] features our happy orange tabby kitten with subtle live
/// animations (ear wiggle, blinking eyes, cheerful smile, and floating
/// cybersecurity accessories) while automatically disabling infinite repeats
/// inside automated Flutter widget tests so `pumpAndSettle()` never hangs.
class VaultAvatarWidget extends StatefulWidget {
  /// Creates a [VaultAvatarWidget].
  const VaultAvatarWidget({
    super.key,
    required this.avatar,
    this.size = 72,
    this.animate = true,
  });

  /// Selected cybersecurity kitten avatar personality.
  final VaultAvatar avatar;

  /// Square visual dimension in logical pixels.
  final double size;

  /// Whether gentle idle animations (ear wiggle, blinking, sparkle) run.
  final bool animate;

  @override
  State<VaultAvatarWidget> createState() => _VaultAvatarWidgetState();
}

class _VaultAvatarWidgetState extends State<VaultAvatarWidget>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;

  static bool get _isRunningInWidgetTest {
    final String bindingName = WidgetsBinding.instance.runtimeType.toString();
    return bindingName.contains('TestWidgetsFlutterBinding');
  }

  @override
  void initState() {
    super.initState();
    _controller = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 3400),
    );
    if (widget.animate && !_isRunningInWidgetTest) {
      _controller.repeat();
    }
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: widget.size,
      height: widget.size,
      child: AnimatedBuilder(
        animation: _controller,
        builder: (context, _) {
          return CustomPaint(
            size: Size.square(widget.size),
            painter: _VaultAvatarPainter(
              avatar: widget.avatar,
              phase: _controller.value,
            ),
          );
        },
      ),
    );
  }
}

/// Interactive avatar selector grid displayed on [CreateVaultScreen] and
/// [EditVaultScreen] so users can personalize each vault with a happy kitten.
class VaultAvatarPicker extends StatelessWidget {
  /// Creates a [VaultAvatarPicker].
  const VaultAvatarPicker({
    super.key,
    required this.selectedAvatar,
    required this.messageProvider,
    required this.onChanged,
    this.enabled = true,
  });

  /// Currently selected [VaultAvatar].
  final VaultAvatar selectedAvatar;

  /// Localized string provider for avatar titles.
  final MessageProvider messageProvider;

  /// Callback invoked when the user taps another avatar.
  final ValueChanged<VaultAvatar> onChanged;

  /// Whether avatar selection is currently enabled.
  final bool enabled;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        Text(
          messageProvider.getMessage('avatar.picker_label'),
          style: const TextStyle(
            fontSize: 13.5,
            fontWeight: FontWeight.bold,
            color: AppTheme.navyText,
          ),
        ),
        const SizedBox(height: 8),
        Container(
          padding: const EdgeInsets.all(10),
          decoration: BoxDecoration(
            color: AppTheme.background,
            borderRadius: BorderRadius.circular(14),
            border: Border.all(color: AppTheme.border),
          ),
          child: Wrap(
            alignment: WrapAlignment.center,
            spacing: 8,
            runSpacing: 8,
            children: [
              for (final VaultAvatar avatar in VaultAvatar.values)
                _AvatarChoiceTile(
                  avatar: avatar,
                  label: messageProvider.getMessage(avatar.labelKey),
                  selected: avatar == selectedAvatar,
                  enabled: enabled,
                  onTap: () => onChanged(avatar),
                ),
            ],
          ),
        ),
      ],
    );
  }
}

class _AvatarChoiceTile extends StatelessWidget {
  const _AvatarChoiceTile({
    required this.avatar,
    required this.label,
    required this.selected,
    required this.enabled,
    required this.onTap,
  });

  final VaultAvatar avatar;
  final String label;
  final bool selected;
  final bool enabled;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: selected ? AppTheme.accentOrangeSoft : AppTheme.surface,
      borderRadius: BorderRadius.circular(14),
      child: InkWell(
        key: Key('vault_avatar_option_${avatar.id}'),
        borderRadius: BorderRadius.circular(14),
        onTap: enabled ? onTap : null,
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 160),
          width: 86,
          padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 8),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(14),
            border: Border.all(
              color: selected ? AppTheme.accentOrange : AppTheme.border,
              width: selected ? 2.0 : 1.0,
            ),
            boxShadow: selected
                ? [
                    BoxShadow(
                      color: AppTheme.accentOrange.withValues(alpha: 0.18),
                      blurRadius: 8,
                      offset: const Offset(0, 2),
                    ),
                  ]
                : null,
          ),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              VaultAvatarWidget(
                avatar: avatar,
                size: 52,
                animate: selected,
              ),
              const SizedBox(height: 4),
              Text(
                label,
                softWrap: true,
                textAlign: TextAlign.center,
                style: TextStyle(
                  fontSize: 11,
                  height: 1.15,
                  fontWeight: selected ? FontWeight.w800 : FontWeight.w600,
                  color: selected
                      ? AppTheme.selectedOrangeText
                      : AppTheme.navyText,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

/// Custom vector painter for all 8 Felink happy cybersecurity kitten avatars.
class _VaultAvatarPainter extends CustomPainter {
  const _VaultAvatarPainter({
    required this.avatar,
    required this.phase,
  });

  final VaultAvatar avatar;
  final double phase;

  @override
  void paint(Canvas canvas, Size size) {
    final double s = min(size.width, size.height);
    final double cx = size.width / 2;
    final double cy = size.height / 2;
    final double angle = phase * 2 * pi;
    final double bobY = sin(angle) * s * 0.018;
    final double earWiggle = sin(angle * 2) * 0.05;
    final bool isBlinking = phase > 0.88 && phase < 0.94;

    canvas.save();
    canvas.translate(cx, cy + bobY);

    // Subtle soft aura glow behind the kitten matching each avatar's personality.
    final Color auraColor = _auraColorFor(avatar);
    canvas.drawCircle(
      Offset.zero,
      s * 0.44,
      Paint()
        ..shader = RadialGradient(
          colors: [
            auraColor.withValues(alpha: 0.28),
            auraColor.withValues(alpha: 0.04),
          ],
        ).createShader(Rect.fromCircle(center: Offset.zero, radius: s * 0.44)),
    );

    // Cape backdrop for Super Felink hero avatar.
    if (avatar == VaultAvatar.hero) {
      final Path cape = Path()
        ..moveTo(-s * 0.26, s * 0.14)
        ..quadraticBezierTo(-s * 0.44, s * 0.28, -s * 0.36, s * 0.42)
        ..lineTo(s * 0.36, s * 0.42)
        ..quadraticBezierTo(s * 0.44, s * 0.28, s * 0.26, s * 0.14)
        ..close();
      canvas.drawPath(cape, Paint()..color = const Color(0xFF1D4ED8));
    }

    // Cloud cushion backdrop for Cloud Guard avatar.
    if (avatar == VaultAvatar.cloud) {
      final Paint cloudPaint = Paint()
        ..shader = const LinearGradient(
          colors: [Color(0xFFDBEAFE), Color(0xFF93C5FD)],
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
        ).createShader(Rect.fromLTWH(-s * 0.42, s * 0.16, s * 0.84, s * 0.30));
      canvas.drawCircle(Offset(-s * 0.20, s * 0.28), s * 0.14, cloudPaint);
      canvas.drawCircle(Offset(s * 0.20, s * 0.28), s * 0.14, cloudPaint);
      canvas.drawCircle(Offset(0, s * 0.24), s * 0.18, cloudPaint);
      canvas.drawRRect(
        RRect.fromRectAndRadius(
          Rect.fromCenter(
            center: Offset(0, s * 0.31),
            width: s * 0.62,
            height: s * 0.18,
          ),
          Radius.circular(s * 0.09),
        ),
        cloudPaint,
      );
    }

    // Draw ears (left & right) with warm tabby gradients + soft pink inner ear.
    _drawEar(canvas, s, isLeft: true, wiggle: -earWiggle);
    _drawEar(canvas, s, isLeft: false, wiggle: earWiggle);

    // Draw rounded kitten head.
    final Rect headRect = Rect.fromCenter(
      center: Offset(0, -s * 0.02),
      width: s * 0.64,
      height: s * 0.56,
    );
    final Paint headPaint = Paint()
      ..shader = const LinearGradient(
        colors: [Color(0xFFFFB347), Color(0xFFF97316), Color(0xFFEA580C)],
        begin: Alignment.topCenter,
        end: Alignment.bottomCenter,
      ).createShader(headRect);
    canvas.drawOval(headRect, headPaint);

    // Cream muzzle patch.
    canvas.drawOval(
      Rect.fromCenter(
        center: Offset(0, s * 0.08),
        width: s * 0.32,
        height: s * 0.22,
      ),
      Paint()..color = const Color(0xFFFFF4E0),
    );

    // Tabby forehead stripes (3 classic Felink stripes).
    final Paint stripePaint = Paint()
      ..color = const Color(0xFFC2410C).withValues(alpha: 0.72)
      ..strokeWidth = s * 0.032
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(
      Offset(0, -s * 0.29),
      Offset(0, -s * 0.17),
      stripePaint,
    );
    canvas.drawLine(
      Offset(-s * 0.08, -s * 0.27),
      Offset(-s * 0.055, -s * 0.18),
      stripePaint,
    );
    canvas.drawLine(
      Offset(s * 0.08, -s * 0.27),
      Offset(s * 0.055, -s * 0.18),
      stripePaint,
    );

    // Rosy happy cheeks.
    final Paint cheekPaint = Paint()
      ..color = const Color(0xFFFB7185).withValues(alpha: 0.42);
    canvas.drawOval(
      Rect.fromCenter(
        center: Offset(-s * 0.18, s * 0.06),
        width: s * 0.11,
        height: s * 0.07,
      ),
      cheekPaint,
    );
    canvas.drawOval(
      Rect.fromCenter(
        center: Offset(s * 0.18, s * 0.06),
        width: s * 0.11,
        height: s * 0.07,
      ),
      cheekPaint,
    );

    // Whiskers.
    final Paint whiskerPaint = Paint()
      ..color = const Color(0xFF7C2D12).withValues(alpha: 0.75)
      ..strokeWidth = s * 0.018
      ..strokeCap = StrokeCap.round;
    for (final int dir in [-1, 1]) {
      canvas.drawLine(
        Offset(dir * s * 0.24, s * 0.03),
        Offset(dir * s * 0.37, s * 0.00),
        whiskerPaint,
      );
      canvas.drawLine(
        Offset(dir * s * 0.24, s * 0.08),
        Offset(dir * s * 0.37, s * 0.09),
        whiskerPaint,
      );
    }

    // Superhero domino mask before eyes for Super Felink.
    if (avatar == VaultAvatar.hero) {
      final Paint maskPaint = Paint()..color = const Color(0xFF1E3A8A);
      final RRect maskRect = RRect.fromRectAndRadius(
        Rect.fromCenter(
          center: Offset(0, -s * 0.045),
          width: s * 0.56,
          height: s * 0.16,
        ),
        Radius.circular(s * 0.08),
      );
      canvas.drawRRect(maskRect, maskPaint);
    }

    // Eyes (happy winking on Key/Cloud, cool sunglasses on Cyber, sparkling otherwise).
    if (avatar == VaultAvatar.cyber) {
      _drawSunglasses(canvas, s);
    } else if (avatar == VaultAvatar.cloud || isBlinking) {
      _drawHappyClosedEyes(canvas, s);
    } else {
      _drawSparklingEye(canvas, s, Offset(-s * 0.13, -s * 0.045));
      if (avatar == VaultAvatar.key) {
        // Playful wink on right eye!
        final Paint winkPaint = Paint()
          ..color = const Color(0xFF102448)
          ..style = PaintingStyle.stroke
          ..strokeWidth = s * 0.028
          ..strokeCap = StrokeCap.round;
        final Path wink = Path()
          ..moveTo(s * 0.08, -s * 0.035)
          ..quadraticBezierTo(s * 0.13, -s * 0.085, s * 0.18, -s * 0.035);
        canvas.drawPath(wink, winkPaint);
      } else {
        _drawSparklingEye(canvas, s, Offset(s * 0.13, -s * 0.045));
      }
    }

    // Cute nose & happy cat smile.
    final Path nose = Path()
      ..moveTo(-s * 0.036, s * 0.025)
      ..lineTo(s * 0.036, s * 0.025)
      ..lineTo(0, s * 0.062)
      ..close();
    canvas.drawPath(nose, Paint()..color = const Color(0xFF102448));

    final Paint smilePaint = Paint()
      ..color = const Color(0xFF102448)
      ..style = PaintingStyle.stroke
      ..strokeWidth = s * 0.024
      ..strokeCap = StrokeCap.round;
    final Path smile = Path()
      ..moveTo(-s * 0.075, s * 0.085)
      ..quadraticBezierTo(-s * 0.035, s * 0.135, 0, s * 0.085)
      ..quadraticBezierTo(s * 0.035, s * 0.135, s * 0.075, s * 0.085);
    canvas.drawPath(smile, smilePaint);

    // Golden crown on Vault King.
    if (avatar == VaultAvatar.king) {
      _drawCrown(canvas, s);
    }

    // Foreground cybersecurity prop tailored to each avatar!
    switch (avatar) {
      case VaultAvatar.shield:
      case VaultAvatar.hero:
      case VaultAvatar.king:
        _drawMiniShield(canvas, s);
      case VaultAvatar.key:
        _drawGoldenKey(canvas, s, angle);
      case VaultAvatar.cyber:
        _drawMiniShield(canvas, s, accentCyan: true);
      case VaultAvatar.detective:
        _drawMagnifyingGlass(canvas, s, angle);
      case VaultAvatar.hacker:
        _drawMiniLaptop(canvas, s);
      case VaultAvatar.cloud:
        _drawCloudPadlock(canvas, s);
    }

    canvas.restore();
  }

  Color _auraColorFor(VaultAvatar a) {
    switch (a) {
      case VaultAvatar.shield:
        return AppTheme.primaryBlue;
      case VaultAvatar.key:
        return const Color(0xFFF59E0B);
      case VaultAvatar.cyber:
        return const Color(0xFF06B6D4);
      case VaultAvatar.hero:
        return const Color(0xFF4F46E5);
      case VaultAvatar.detective:
        return const Color(0xFF0EA5E9);
      case VaultAvatar.hacker:
        return const Color(0xFF10B981);
      case VaultAvatar.king:
        return const Color(0xFFEAB308);
      case VaultAvatar.cloud:
        return const Color(0xFF3B82F6);
    }
  }

  void _drawEar(
    Canvas canvas,
    double s, {
    required bool isLeft,
    required double wiggle,
  }) {
    final double dir = isLeft ? -1.0 : 1.0;
    canvas.save();
    canvas.translate(dir * s * 0.19, -s * 0.21);
    canvas.rotate(wiggle);

    final Path outer = Path()
      ..moveTo(-dir * s * 0.08, s * 0.06)
      ..lineTo(dir * s * 0.08, -s * 0.14)
      ..lineTo(dir * s * 0.12, s * 0.08)
      ..close();
    canvas.drawPath(outer, Paint()..color = const Color(0xFFF97316));

    final Path inner = Path()
      ..moveTo(-dir * s * 0.03, s * 0.04)
      ..lineTo(dir * s * 0.06, -s * 0.08)
      ..lineTo(dir * s * 0.08, s * 0.05)
      ..close();
    canvas.drawPath(inner, Paint()..color = const Color(0xFFFDA4AF));
    canvas.restore();
  }

  void _drawSparklingEye(Canvas canvas, double s, Offset center) {
    canvas.drawCircle(center, s * 0.055, Paint()..color = const Color(0xFF102448));
    canvas.drawCircle(
      center + Offset(-s * 0.018, -s * 0.018),
      s * 0.020,
      Paint()..color = Colors.white,
    );
    canvas.drawCircle(
      center + Offset(s * 0.016, s * 0.016),
      s * 0.009,
      Paint()..color = Colors.white.withValues(alpha: 0.75),
    );
  }

  void _drawHappyClosedEyes(Canvas canvas, double s) {
    final Paint paint = Paint()
      ..color = const Color(0xFF102448)
      ..style = PaintingStyle.stroke
      ..strokeWidth = s * 0.028
      ..strokeCap = StrokeCap.round;
    for (final double dir in [-1.0, 1.0]) {
      final Path arc = Path()
        ..moveTo(dir * s * 0.08, -s * 0.03)
        ..quadraticBezierTo(dir * s * 0.13, -s * 0.085, dir * s * 0.18, -s * 0.03);
      canvas.drawPath(arc, paint);
    }
  }

  void _drawSunglasses(Canvas canvas, double s) {
    final Paint lens = Paint()..color = const Color(0xFF0F172A);
    final Paint frame = Paint()
      ..color = const Color(0xFF38BDF8)
      ..style = PaintingStyle.stroke
      ..strokeWidth = s * 0.022;
    final RRect left = RRect.fromRectAndRadius(
      Rect.fromCenter(
        center: Offset(-s * 0.135, -s * 0.045),
        width: s * 0.19,
        height: s * 0.125,
      ),
      Radius.circular(s * 0.04),
    );
    final RRect right = RRect.fromRectAndRadius(
      Rect.fromCenter(
        center: Offset(s * 0.135, -s * 0.045),
        width: s * 0.19,
        height: s * 0.125,
      ),
      Radius.circular(s * 0.04),
    );
    canvas.drawRRect(left, lens);
    canvas.drawRRect(right, lens);
    canvas.drawRRect(left, frame);
    canvas.drawRRect(right, frame);
    canvas.drawLine(
      Offset(-s * 0.04, -s * 0.05),
      Offset(s * 0.04, -s * 0.05),
      frame,
    );
    // Cyan lens glint
    final Paint glint = Paint()
      ..color = const Color(0xFF7DD3FC).withValues(alpha: 0.7)
      ..strokeWidth = s * 0.018
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(
      Offset(-s * 0.18, -s * 0.075),
      Offset(-s * 0.11, -s * 0.025),
      glint,
    );
    canvas.drawLine(
      Offset(s * 0.09, -s * 0.075),
      Offset(s * 0.16, -s * 0.025),
      glint,
    );
  }

  void _drawCrown(Canvas canvas, double s) {
    final Path crown = Path()
      ..moveTo(-s * 0.15, -s * 0.25)
      ..lineTo(-s * 0.17, -s * 0.40)
      ..lineTo(-s * 0.07, -s * 0.32)
      ..lineTo(0, -s * 0.43)
      ..lineTo(s * 0.07, -s * 0.32)
      ..lineTo(s * 0.17, -s * 0.40)
      ..lineTo(s * 0.15, -s * 0.25)
      ..close();
    canvas.drawPath(
      crown,
      Paint()
        ..shader = const LinearGradient(
          colors: [Color(0xFFFDE047), Color(0xFFF59E0B)],
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
        ).createShader(Rect.fromLTWH(-s * 0.17, -s * 0.43, s * 0.34, s * 0.18)),
    );
    canvas.drawCircle(
      Offset(0, -s * 0.30),
      s * 0.03,
      Paint()..color = AppTheme.primaryBlue,
    );
  }

  void _drawMiniShield(Canvas canvas, double s, {bool accentCyan = false}) {
    final Path shield = Path()
      ..moveTo(0, s * 0.13)
      ..lineTo(s * 0.21, s * 0.19)
      ..quadraticBezierTo(s * 0.20, s * 0.37, 0, s * 0.45)
      ..quadraticBezierTo(-s * 0.20, s * 0.37, -s * 0.21, s * 0.19)
      ..close();
    canvas.drawPath(
      shield,
      Paint()
        ..shader = LinearGradient(
          colors: accentCyan
              ? const [Color(0xFF06B6D4), Color(0xFF2563EB)]
              : const [Color(0xFF3B82F6), Color(0xFF1D4ED8)],
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
        ).createShader(Rect.fromLTWH(-s * 0.22, s * 0.13, s * 0.44, s * 0.33)),
    );
    canvas.drawPath(
      shield,
      Paint()
        ..color = const Color(0xFF93C5FD)
        ..style = PaintingStyle.stroke
        ..strokeWidth = s * 0.02,
    );

    // White padlock inside shield
    canvas.drawArc(
      Rect.fromCenter(
        center: Offset(0, s * 0.255),
        width: s * 0.095,
        height: s * 0.095,
      ),
      pi,
      pi,
      false,
      Paint()
        ..color = Colors.white
        ..style = PaintingStyle.stroke
        ..strokeWidth = s * 0.024,
    );
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(
          center: Offset(0, s * 0.315),
          width: s * 0.15,
          height: s * 0.115,
        ),
        Radius.circular(s * 0.025),
      ),
      Paint()..color = Colors.white,
    );
    canvas.drawCircle(
      Offset(0, s * 0.312),
      s * 0.020,
      Paint()..color = const Color(0xFF1D4ED8),
    );

    // Cute paws resting on top of the shield
    final Paint pawPaint = Paint()..color = const Color(0xFFFFA94D);
    canvas.drawOval(
      Rect.fromCenter(
        center: Offset(-s * 0.16, s * 0.18),
        width: s * 0.12,
        height: s * 0.08,
      ),
      pawPaint,
    );
    canvas.drawOval(
      Rect.fromCenter(
        center: Offset(s * 0.16, s * 0.18),
        width: s * 0.12,
        height: s * 0.08,
      ),
      pawPaint,
    );
  }

  void _drawGoldenKey(Canvas canvas, double s, double angle) {
    canvas.save();
    canvas.translate(0, s * 0.28);
    canvas.rotate(sin(angle) * 0.12 - 0.2);

    final Paint gold = Paint()..color = const Color(0xFFFBBF24);
    final Paint goldStroke = Paint()
      ..color = const Color(0xFFD97706)
      ..style = PaintingStyle.stroke
      ..strokeWidth = s * 0.022;

    canvas.drawCircle(Offset(-s * 0.12, 0), s * 0.095, gold);
    canvas.drawCircle(Offset(-s * 0.12, 0), s * 0.095, goldStroke);
    canvas.drawCircle(
      Offset(-s * 0.12, 0),
      s * 0.036,
      Paint()..color = const Color(0xFFFFF7ED),
    );

    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromLTWH(-s * 0.03, -s * 0.028, s * 0.26, s * 0.056),
        Radius.circular(s * 0.02),
      ),
      gold,
    );
    canvas.drawRect(
      Rect.fromLTWH(s * 0.12, s * 0.024, s * 0.04, s * 0.065),
      gold,
    );
    canvas.drawRect(
      Rect.fromLTWH(s * 0.18, s * 0.024, s * 0.04, s * 0.05),
      gold,
    );
    canvas.restore();
  }

  void _drawMagnifyingGlass(Canvas canvas, double s, double angle) {
    canvas.save();
    canvas.translate(s * 0.14, s * 0.25);
    canvas.rotate(sin(angle) * 0.1);

    canvas.drawLine(
      Offset(s * 0.07, s * 0.07),
      Offset(s * 0.18, s * 0.18),
      Paint()
        ..color = const Color(0xFF1E3A8A)
        ..strokeWidth = s * 0.055
        ..strokeCap = StrokeCap.round,
    );
    canvas.drawCircle(
      Offset.zero,
      s * 0.125,
      Paint()..color = const Color(0xFFE0F2FE),
    );
    canvas.drawCircle(
      Offset.zero,
      s * 0.125,
      Paint()
        ..color = AppTheme.primaryBlue
        ..style = PaintingStyle.stroke
        ..strokeWidth = s * 0.036,
    );
    // Tiny paw print inside the lens
    final Paint paw = Paint()..color = AppTheme.primaryBlue;
    canvas.drawCircle(Offset(0, s * 0.02), s * 0.032, paw);
    canvas.drawCircle(Offset(-s * 0.04, -s * 0.03), s * 0.018, paw);
    canvas.drawCircle(Offset(0, -s * 0.045), s * 0.018, paw);
    canvas.drawCircle(Offset(s * 0.04, -s * 0.03), s * 0.018, paw);
    canvas.restore();
  }

  void _drawMiniLaptop(Canvas canvas, double s) {
    final RRect lid = RRect.fromRectAndRadius(
      Rect.fromCenter(
        center: Offset(0, s * 0.28),
        width: s * 0.44,
        height: s * 0.24,
      ),
      Radius.circular(s * 0.04),
    );
    canvas.drawRRect(
      lid,
      Paint()
        ..shader = const LinearGradient(
          colors: [Color(0xFF2563EB), Color(0xFF1E40AF)],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ).createShader(lid.outerRect),
    );
    canvas.drawRRect(
      lid,
      Paint()
        ..color = const Color(0xFF60A5FA)
        ..style = PaintingStyle.stroke
        ..strokeWidth = s * 0.018,
    );
    // Glowing white paw logo on the back of the laptop
    final Paint white = Paint()..color = Colors.white;
    canvas.drawCircle(Offset(0, s * 0.30), s * 0.04, white);
    canvas.drawCircle(Offset(-s * 0.045, s * 0.245), s * 0.02, white);
    canvas.drawCircle(Offset(0, s * 0.23), s * 0.02, white);
    canvas.drawCircle(Offset(s * 0.045, s * 0.245), s * 0.02, white);
  }

  void _drawCloudPadlock(Canvas canvas, double s) {
    canvas.drawArc(
      Rect.fromCenter(
        center: Offset(0, s * 0.255),
        width: s * 0.11,
        height: s * 0.11,
      ),
      pi,
      pi,
      false,
      Paint()
        ..color = AppTheme.primaryBlue
        ..style = PaintingStyle.stroke
        ..strokeWidth = s * 0.028,
    );
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(
          center: Offset(0, s * 0.33),
          width: s * 0.19,
          height: s * 0.14,
        ),
        Radius.circular(s * 0.035),
      ),
      Paint()..color = AppTheme.primaryBlue,
    );
    canvas.drawCircle(
      Offset(0, s * 0.325),
      s * 0.024,
      Paint()..color = Colors.white,
    );
  }

  @override
  bool shouldRepaint(covariant _VaultAvatarPainter oldDelegate) {
    return oldDelegate.avatar != avatar || oldDelegate.phase != phase;
  }
}
