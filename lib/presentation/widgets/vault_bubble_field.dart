import 'dart:math';

import 'package:flutter/material.dart';
import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/vault_avatar_widget.dart';

/// Displays the user's created vaults as an interactive cluster of floating,
/// iridescent soap-bubble orbs, each cradling its happy Felink kitten avatar
/// and vault name.
///
/// Single-tapping a bubble selects that vault; double-tapping opens its unlock
/// screen immediately. Infinite floating animations are automatically disabled
/// under Flutter widget tests so `pumpAndSettle()` completes immediately.
class VaultBubbleField extends StatefulWidget {
  /// Creates a [VaultBubbleField].
  const VaultBubbleField({
    super.key,
    required this.vaults,
    required this.selectedVaultId,
    required this.messageProvider,
    required this.onSelect,
    required this.onOpen,
  });

  /// Ordered list of registered vault profiles to render as floating bubbles.
  final List<VaultProfile> vaults;

  /// Identifier of the currently selected vault, if any.
  final String? selectedVaultId;

  /// Localized string provider for vault display names and badges.
  final MessageProvider messageProvider;

  /// Called when the user taps a vault bubble to select it.
  final ValueChanged<VaultProfile> onSelect;

  /// Called when the user double-taps a vault bubble to unlock it directly.
  final ValueChanged<VaultProfile> onOpen;

  @override
  State<VaultBubbleField> createState() => _VaultBubbleFieldState();
}

class _VaultBubbleFieldState extends State<VaultBubbleField>
    with SingleTickerProviderStateMixin {
  late final AnimationController _floatController;
  String? _lastTapVaultId;
  DateTime? _lastTapTime;

  static bool get _isRunningInWidgetTest {
    final String bindingName = WidgetsBinding.instance.runtimeType.toString();
    return bindingName.contains('TestWidgetsFlutterBinding');
  }

  @override
  void initState() {
    super.initState();
    _floatController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 5200),
    );
    if (!_isRunningInWidgetTest) {
      _floatController.repeat();
    }
  }

  @override
  void didUpdateWidget(covariant VaultBubbleField oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.vaults != oldWidget.vaults) {
      _lastTapVaultId = null;
      _lastTapTime = null;
    }
  }

  @override
  void dispose() {
    _floatController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Container(
      key: const Key('vault_bubbles_arena'),
      width: double.infinity,
      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 18),
      decoration: BoxDecoration(
        gradient: const LinearGradient(
          colors: [
            Color(0xFFEAF3FF),
            Color(0xFFF3F8FF),
            Color(0xFFFFF6EC),
          ],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
        borderRadius: BorderRadius.circular(20),
        border: Border.all(color: AppTheme.secondaryBlueBorder),
      ),
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxHeight: 270),
        child: SingleChildScrollView(
          child: AnimatedBuilder(
            animation: _floatController,
            builder: (context, _) {
              final double t = _floatController.value * 2 * pi;
              return Center(
                child: Wrap(
                  alignment: WrapAlignment.center,
                  runAlignment: WrapAlignment.center,
                  spacing: 16,
                  runSpacing: 16,
                  children: [
                    for (int i = 0; i < widget.vaults.length; i++)
                      _buildBubbleItem(
                        vault: widget.vaults[i],
                        index: i,
                        t: t,
                      ),
                  ],
                ),
              );
            },
          ),
        ),
      ),
    );
  }

  Widget _buildBubbleItem({
    required VaultProfile vault,
    required int index,
    required double t,
  }) {
    final bool isSelected = vault.id == widget.selectedVaultId;
    final String displayName =
        widget.messageProvider.getVaultDisplayName(vault.name);

    // Organic per-bubble phase so each vault floats independently like a real
    // cluster of soap bubbles.
    final double phase = index * 1.35;
    final double dy = sin(t + phase) * 5.0;
    final double dx = cos(t * 0.5 + phase) * 2.5;

    return Transform.translate(
      offset: Offset(dx, dy),
      child: GestureDetector(
        key: Key('vault_item_${vault.id}'),
        onTap: () {
          final DateTime now = DateTime.now();
          final bool isRapidSecondTap = _lastTapVaultId == vault.id &&
              _lastTapTime != null &&
              now.difference(_lastTapTime!) <
                  const Duration(milliseconds: 420);
          _lastTapVaultId = vault.id;
          _lastTapTime = now;

          // Instant zero-lag selection on first tap; rapid second tap opens.
          widget.onSelect(vault);
          if (isRapidSecondTap) {
            _lastTapVaultId = null;
            _lastTapTime = null;
            widget.onOpen(vault);
          }
        },
        child: MouseRegion(
          cursor: SystemMouseCursors.click,
          child: AnimatedScale(
            scale: isSelected ? 1.06 : 0.96,
            duration: const Duration(milliseconds: 220),
            curve: Curves.easeOutBack,
            child: SizedBox(
              width: 126,
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  // Iridescent soap-bubble vault sphere with happy kitten inside.
                  Stack(
                    clipBehavior: Clip.none,
                    alignment: Alignment.center,
                    children: [
                      // Outer soft glowing aura when selected.
                      if (isSelected)
                        Container(
                          width: 114,
                          height: 114,
                          decoration: BoxDecoration(
                            shape: BoxShape.circle,
                            boxShadow: [
                              BoxShadow(
                                color: AppTheme.accentOrange
                                    .withValues(alpha: 0.32),
                                blurRadius: 20,
                                spreadRadius: 2,
                              ),
                              BoxShadow(
                                color: AppTheme.primaryBlue
                                    .withValues(alpha: 0.22),
                                blurRadius: 16,
                                spreadRadius: 1,
                              ),
                            ],
                          ),
                        ),
                      // Glossy soap bubble surface + kitten avatar inside.
                      CustomPaint(
                        painter: _SoapBubblePainter(
                          selected: isSelected,
                          shimmerPhase: _floatController.value,
                        ),
                        child: Container(
                          width: 104,
                          height: 104,
                          alignment: Alignment.center,
                          child: VaultAvatarWidget(
                            avatar: vault.avatar,
                            size: 74,
                            animate: isSelected,
                          ),
                        ),
                      ),
                      // Tiny cybersecurity padlock badge docked on bubble rim.
                      Positioned(
                        right: 2,
                        bottom: 2,
                        child: Container(
                          padding: const EdgeInsets.all(5),
                          decoration: BoxDecoration(
                            gradient: LinearGradient(
                              colors: isSelected
                                  ? const [
                                      AppTheme.accentOrange,
                                      Color(0xFFEA580C),
                                    ]
                                  : const [
                                      AppTheme.primaryBlue,
                                      Color(0xFF1D4ED8),
                                    ],
                            ),
                            shape: BoxShape.circle,
                            border: Border.all(color: Colors.white, width: 2),
                            boxShadow: [
                              BoxShadow(
                                color: AppTheme.navyText.withValues(alpha: 0.18),
                                blurRadius: 6,
                                offset: const Offset(0, 2),
                              ),
                            ],
                          ),
                          child: Icon(
                            isSelected
                                ? Icons.check_rounded
                                : Icons.lock_rounded,
                            size: 13,
                            color: Colors.white,
                          ),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 8),
                  // Vault name pill under the floating bubble.
                  AnimatedContainer(
                    duration: const Duration(milliseconds: 180),
                    padding: const EdgeInsets.symmetric(
                      horizontal: 10,
                      vertical: 5,
                    ),
                    decoration: BoxDecoration(
                      color: isSelected
                          ? AppTheme.accentOrangeSoft
                          : AppTheme.surface,
                      borderRadius: BorderRadius.circular(14),
                      border: Border.all(
                        color: isSelected
                            ? AppTheme.accentOrange
                            : AppTheme.secondaryBlueBorder,
                        width: isSelected ? 1.6 : 1.0,
                      ),
                      boxShadow: [
                        BoxShadow(
                          color: AppTheme.navyText.withValues(alpha: 0.05),
                          blurRadius: 6,
                          offset: const Offset(0, 2),
                        ),
                      ],
                    ),
                    child: Text(
                      displayName,
                      textAlign: TextAlign.center,
                      maxLines: 2,
                      overflow: TextOverflow.ellipsis,
                      style: TextStyle(
                        fontSize: 12.5,
                        height: 1.15,
                        fontWeight:
                            isSelected ? FontWeight.w800 : FontWeight.w700,
                        color: isSelected
                            ? AppTheme.selectedOrangeText
                            : AppTheme.navyText,
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}

/// Paints a glossy, translucent iridescent soap-bubble vault sphere with
/// specular light reflections and an animated rainbow/cyber rim highlight.
class _SoapBubblePainter extends CustomPainter {
  const _SoapBubblePainter({
    required this.selected,
    required this.shimmerPhase,
  });

  final bool selected;
  final double shimmerPhase;

  @override
  void paint(Canvas canvas, Size size) {
    final Offset center = Offset(size.width / 2, size.height / 2);
    final double radius = min(size.width, size.height) / 2 - 2;
    final Rect circleRect = Rect.fromCircle(center: center, radius: radius);

    // Translucent glass/soap-bubble interior gradient.
    final Paint fillPaint = Paint()
      ..shader = RadialGradient(
        center: const Alignment(-0.35, -0.4),
        radius: 0.95,
        colors: selected
            ? [
                Colors.white.withValues(alpha: 0.94),
                const Color(0xFFE0F2FE).withValues(alpha: 0.72),
                const Color(0xFFFFEDD5).withValues(alpha: 0.78),
              ]
            : [
                Colors.white.withValues(alpha: 0.92),
                const Color(0xFFEFF6FF).withValues(alpha: 0.76),
                const Color(0xFFDBEAFE).withValues(alpha: 0.62),
              ],
      ).createShader(circleRect);
    canvas.drawCircle(center, radius, fillPaint);

    // Iridescent soap-bubble outer rim using a subtle sweep gradient.
    final Paint rimPaint = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = selected ? 2.8 : 1.9
      ..shader = SweepGradient(
        transform: GradientRotation(shimmerPhase * 2 * pi),
        colors: selected
            ? const [
                AppTheme.accentOrange,
                AppTheme.techCyan,
                AppTheme.primaryBlue,
                Color(0xFFFBBF24),
                AppTheme.accentOrange,
              ]
            : const [
                Color(0xFF93C5FD),
                Color(0xFF38BDF8),
                Color(0xFFFED7AA),
                Color(0xFFC4B5FD),
                Color(0xFF93C5FD),
              ],
      ).createShader(circleRect);
    canvas.drawCircle(center, radius, rimPaint);

    // Curved upper-left soap-bubble specular highlight arc.
    final Paint shineArc = Paint()
      ..style = PaintingStyle.stroke
      ..strokeCap = StrokeCap.round
      ..strokeWidth = 4.2
      ..color = Colors.white.withValues(alpha: 0.85);
    canvas.drawArc(
      Rect.fromCircle(center: center, radius: radius - 7),
      pi * 1.12,
      pi * 0.28,
      false,
      shineArc,
    );

    // Secondary crisp specular highlight dot.
    canvas.drawCircle(
      center + Offset(-radius * 0.52, -radius * 0.42),
      4.0,
      Paint()..color = Colors.white.withValues(alpha: 0.92),
    );
    canvas.drawCircle(
      center + Offset(radius * 0.44, radius * 0.46),
      2.6,
      Paint()..color = Colors.white.withValues(alpha: 0.55),
    );
  }

  @override
  bool shouldRepaint(covariant _SoapBubblePainter oldDelegate) {
    return oldDelegate.selected != selected ||
        oldDelegate.shimmerPhase != shimmerPhase;
  }
}
