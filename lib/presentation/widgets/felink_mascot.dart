import 'dart:math' as math;

import 'package:flutter/material.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';

/// Visual poses of the Felink tabby kitten mascot for each section and state.
enum FelinkMascotPose {
  /// Welcome / main screen: kitten hugging a glowing tech-blue padlock shield.
  shield('assets/images/mascot/felink_shield.png', Icons.shield_outlined),

  /// Vault unlock / overview: kitten peeking over a rotating-dial vault safe.
  vault('assets/images/mascot/felink_vault.png', Icons.lock_outline),

  /// Credentials section: kitten peeking over an animated `**** ✓` bar.
  credentials(
    'assets/images/mascot/felink_credentials.png',
    Icons.password_outlined,
  ),

  /// Encrypted images section: kitten guarding a locked photo gallery frame.
  images(
    'assets/images/mascot/felink_images.png',
    Icons.photo_library_outlined,
  ),

  /// Pixel steganography section: detective kitten scanning pixels with a lens.
  stego('assets/images/mascot/felink_stego.png', Icons.search_outlined),

  /// Locked / sleeping / empty state: kitten napping on a blue padlock cushion.
  sleep('assets/images/mascot/felink_sleep.png', Icons.bedtime_outlined);

  const FelinkMascotPose(this.assetPath, this.fallbackIcon);

  /// Relative Flutter asset path retained for reference/icons.
  final String assetPath;

  /// Fallback Material icon.
  final IconData fallbackIcon;
}

/// Live articulated Felink tabby kitten mascot rendered with smooth 60 FPS
/// vector shading.
///
/// Individually animates the kitten's:
/// - wagging tabby tail (speeds up happily on hover/tap),
/// - curious head tilt & gentle breathing,
/// - natural periodic eye blinking and pupil glance,
/// - playful ear twitches,
/// - happy squint smile (`^ ◡ ^`) with cyber-sparkles on tap,
/// - and a dedicated animated tech-blue cybersecurity prop per [pose].
class FelinkMascot extends StatefulWidget {
  /// Creates a [FelinkMascot].
  const FelinkMascot({
    super.key,
    required this.pose,
    this.size = 112,
    this.showBackdrop = true,
    this.interactive = true,
    this.animate,
    this.tooltip,
  });

  /// Which mascot pose and cybersecurity accessory to render.
  final FelinkMascotPose pose;

  /// Width and height of the mascot widget.
  final double size;

  /// Whether to render a soft circular glow behind the kitten.
  final bool showBackdrop;

  /// Whether hovering or tapping triggers happy tail-wag and sparkle reactions.
  final bool interactive;

  /// Explicit override for continuous animations. Defaults to `true` at
  /// runtime and `false` inside automated Flutter widget tests so
  /// `pumpAndSettle()` completes deterministically.
  final bool? animate;

  /// Optional hover/long-press tooltip.
  final String? tooltip;

  static bool get _isRunningInWidgetTest {
    final String bindingName = WidgetsBinding.instance.runtimeType.toString();
    return bindingName.contains('Test');
  }

  @override
  State<FelinkMascot> createState() => _FelinkMascotState();
}

class _FelinkMascotState extends State<FelinkMascot>
    with TickerProviderStateMixin {
  late final AnimationController _loopController;
  late final AnimationController _reactController;
  bool _isHovered = false;

  bool get _shouldAnimate =>
      widget.animate ?? !FelinkMascot._isRunningInWidgetTest;

  @override
  void initState() {
    super.initState();
    _loopController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 6400),
    );
    _reactController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 780),
    );

    if (_shouldAnimate) {
      _loopController.repeat();
    }
  }

  @override
  void didUpdateWidget(covariant FelinkMascot oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (_shouldAnimate && !_loopController.isAnimating) {
      _loopController.repeat();
    } else if (!_shouldAnimate && _loopController.isAnimating) {
      _loopController.stop();
      _loopController.value = 0;
    }

    if (oldWidget.pose != widget.pose && _shouldAnimate) {
      _triggerReaction();
    }
  }

  @override
  void dispose() {
    _loopController.dispose();
    _reactController.dispose();
    super.dispose();
  }

  void _triggerReaction() {
    if (!widget.interactive) return;
    _reactController.forward(from: 0);
  }

  @override
  Widget build(BuildContext context) {
    Widget mascot = AnimatedBuilder(
      animation: Listenable.merge([_loopController, _reactController]),
      builder: (context, _) {
        final double phase = _shouldAnimate ? _loopController.value : 0.12;
        final double react = _reactController.value;

        return SizedBox(
          width: widget.size,
          height: widget.size,
          child: CustomPaint(
            painter: _FelinkLiveMascotPainter(
              pose: widget.pose,
              phase: phase,
              react: react,
              hovered: _isHovered,
              showBackdrop: widget.showBackdrop,
            ),
          ),
        );
      },
    );

    if (widget.interactive) {
      mascot = MouseRegion(
        cursor: SystemMouseCursors.click,
        onEnter: (_) => setState(() => _isHovered = true),
        onExit: (_) => setState(() => _isHovered = false),
        child: GestureDetector(
          behavior: HitTestBehavior.opaque,
          onTap: _triggerReaction,
          child: mascot,
        ),
      );
    }

    if (widget.tooltip != null && widget.tooltip!.isNotEmpty) {
      mascot = Tooltip(
        message: widget.tooltip!,
        child: mascot,
      );
    }

    return mascot;
  }
}

class _FelinkLiveMascotPainter extends CustomPainter {
  const _FelinkLiveMascotPainter({
    required this.pose,
    required this.phase,
    required this.react,
    required this.hovered,
    required this.showBackdrop,
  });

  final FelinkMascotPose pose;
  final double phase; // 0..1 over 6.4s
  final double react; // 0..1 on tap
  final bool hovered;
  final bool showBackdrop;

  static const Color _furLight = Color(0xFFFFC172);
  static const Color _furMid = Color(0xFFF9892C);
  static const Color _furDark = Color(0xFFD95B16);
  static const Color _furStripe = Color(0xFFC24A0E);
  static const Color _cream = Color(0xFFFFF4E6);
  static const Color _innerEar = Color(0xFFFFA7A7);
  static const Color _cheek = Color(0xFFFF8F8F);
  static const Color _eyeDark = Color(0xFF231815);
  static const Color _techBlueLight = Color(0xFF4F8BFF);
  static const Color _techBlue = Color(0xFF2563EB);
  static const Color _techBlueDark = Color(0xFF173FA8);
  static const Color _techCyan = Color(0xFF38BDF8);

  @override
  void paint(Canvas canvas, Size size) {
    final double s = math.min(size.width, size.height);
    canvas.save();
    canvas.translate((size.width - s) / 2, (size.height - s) / 2);
    canvas.scale(s / 100.0, s / 100.0);

    // 1. Soft radial backdrop
    if (showBackdrop) {
      final double pulse = 0.5 + 0.5 * math.sin(phase * math.pi * 4);
      final Paint haloPaint = Paint()
        ..shader = RadialGradient(
          colors: [
            AppTheme.secondaryBlueFill.withValues(alpha: 0.95),
            AppTheme.accentOrangeSoft.withValues(alpha: 0.65 + pulse * 0.15),
            Colors.transparent,
          ],
          stops: const [0.35, 0.72, 1.0],
        ).createShader(const Rect.fromLTWH(2, 2, 96, 96));
      canvas.drawCircle(const Offset(50, 52), 48, haloPaint);
    }

    // Subtle overall bounce on tap
    final double hop = math.sin(react * math.pi) * -3.8;
    final double breathe = math.sin(phase * math.pi * 4) * 1.1;
    canvas.translate(0, hop + breathe);

    if (pose == FelinkMascotPose.sleep) {
      _paintSleepingPose(canvas);
    } else {
      _paintActivePose(canvas);
    }

    // Playful sparkles when tapped or hovered
    if (react > 0.02 || hovered) {
      final double sparkAlpha =
          react > 0.02 ? math.sin(react * math.pi) : 0.65;
      _drawSparkle(canvas, const Offset(16, 20), 4.2, _techCyan, sparkAlpha);
      _drawSparkle(
        canvas,
        const Offset(85, 22),
        3.6,
        AppTheme.accentOrange,
        sparkAlpha,
      );
      _drawSparkle(canvas, const Offset(82, 12), 2.3, _techBlueLight, sparkAlpha);
    }

    canvas.restore();
  }

  void _paintActivePose(Canvas canvas) {
    final double tailFreq = (hovered || react > 0.02) ? 12.0 : 6.0;
    final double tailAngle = math.sin(phase * math.pi * tailFreq) * 0.34;
    final double headTilt =
        math.sin(phase * math.pi * 2) * 0.065 +
        math.sin(react * math.pi * 2) * 0.09;

    // Periodic blink window around phase ~0.46 and ~0.92
    final bool isBlinking = (phase > 0.45 && phase < 0.485) ||
        (phase > 0.91 && phase < 0.945);
    final bool happySquint =
        (react > 0.05 && react < 0.85) || pose == FelinkMascotPose.images;

    // Occasional playful ear twitch
    final double rightEarTwitch =
        (phase > 0.22 && phase < 0.28)
            ? math.sin(((phase - 0.22) / 0.06) * math.pi) * 0.16
            : 0.0;
    final double leftEarTwitch =
        (phase > 0.70 && phase < 0.76)
            ? -math.sin(((phase - 0.70) / 0.06) * math.pi) * 0.14
            : 0.0;

    // Gentle pupil gaze shift
    final Offset gaze = Offset(
      math.sin(phase * math.pi * 2) * 1.15,
      math.cos(phase * math.pi * 4) * 0.45,
    );

    // 1. Wagging Tail (drawn behind body)
    _drawTail(canvas, tailAngle);

    // 2. Body
    final bool isPeekingPose = pose == FelinkMascotPose.vault ||
        pose == FelinkMascotPose.credentials;
    if (!isPeekingPose) {
      _drawBody(canvas);
    }

    // 3. Articulated Head (tilts smoothly, ears twitch, eyes blink)
    final double headCenterY = isPeekingPose ? 36.0 : 39.5;
    canvas.save();
    canvas.translate(50, headCenterY);
    canvas.rotate(headTilt);
    canvas.translate(-50, -headCenterY);
    _drawHead(
      canvas,
      centerY: headCenterY,
      leftEarTwitch: leftEarTwitch,
      rightEarTwitch: rightEarTwitch,
      isBlinking: isBlinking,
      happySquint: happySquint,
      gaze: gaze,
    );
    canvas.restore();

    // 4. Dedicated cybersecurity prop + cute paws gripping it
    switch (pose) {
      case FelinkMascotPose.shield:
        _drawShieldProp(canvas);
      case FelinkMascotPose.vault:
        _drawVaultSafeProp(canvas);
      case FelinkMascotPose.credentials:
        _drawCredentialsBarProp(canvas);
      case FelinkMascotPose.images:
        _drawImageFrameProp(canvas);
      case FelinkMascotPose.stego:
        _drawStegoMagnifierProp(canvas);
      case FelinkMascotPose.sleep:
        break;
    }
  }

  void _drawTail(Canvas canvas, double wagAngle) {
    canvas.save();
    canvas.translate(27, 73);
    canvas.rotate(wagAngle);

    final Path tailPath = Path()
      ..moveTo(0, 0)
      ..cubicTo(-13, 2, -20, -10, -15, -22)
      ..cubicTo(-12, -28, -4, -26, -7, -18)
      ..cubicTo(-9, -12, -5, -5, 3, -5)
      ..close();

    final Paint tailPaint = Paint()
      ..shader = const LinearGradient(
        colors: [_furLight, _furMid, _furDark],
        begin: Alignment.topLeft,
        end: Alignment.bottomRight,
      ).createShader(const Rect.fromLTWH(-20, -28, 26, 34));
    canvas.drawPath(tailPath, tailPaint);

    // Cream tail tip
    canvas.drawCircle(const Offset(-12.5, -22.5), 3.6, Paint()..color = _cream);

    // Cute stripes on tail
    final Paint stripePaint = Paint()
      ..color = _furStripe.withValues(alpha: 0.6)
      ..strokeWidth = 2.0
      ..strokeCap = StrokeCap.round
      ..style = PaintingStyle.stroke;
    canvas.drawLine(const Offset(-13.5, -13), const Offset(-8.8, -14.5), stripePaint);
    canvas.drawLine(const Offset(-10.5, -6), const Offset(-6.0, -8.5), stripePaint);

    canvas.restore();
  }

  void _drawBody(Canvas canvas) {
    final Rect bodyRect = const Rect.fromLTWH(28, 52, 44, 34);
    final Paint bodyPaint = Paint()
      ..shader = const RadialGradient(
        center: Alignment(-0.2, -0.3),
        radius: 0.9,
        colors: [_furLight, _furMid, _furDark],
      ).createShader(bodyRect);
    canvas.drawOval(bodyRect, bodyPaint);

    // Cream belly
    canvas.drawOval(
      const Rect.fromLTWH(38, 58, 24, 24),
      Paint()..color = _cream.withValues(alpha: 0.85),
    );
  }

  void _drawHead(
    Canvas canvas, {
    required double centerY,
    required double leftEarTwitch,
    required double rightEarTwitch,
    required bool isBlinking,
    required bool happySquint,
    required Offset gaze,
  }) {
    // Left ear
    canvas.save();
    canvas.translate(31, centerY - 12);
    canvas.rotate(leftEarTwitch);
    _drawEar(canvas, isRight: false);
    canvas.restore();

    // Right ear
    canvas.save();
    canvas.translate(69, centerY - 12);
    canvas.rotate(rightEarTwitch);
    _drawEar(canvas, isRight: true);
    canvas.restore();

    // Chubby head oval with 3D warm radial gradient
    final Rect headRect = Rect.fromCenter(
      center: Offset(50, centerY),
      width: 52,
      height: 42,
    );
    final Paint headPaint = Paint()
      ..shader = const RadialGradient(
        center: Alignment(-0.25, -0.4),
        radius: 0.95,
        colors: [_furLight, _furMid, _furDark],
        stops: [0.0, 0.65, 1.0],
      ).createShader(headRect);
    canvas.drawOval(headRect, headPaint);

    // Soft muzzle cream patch
    canvas.drawOval(
      Rect.fromCenter(
        center: Offset(50, centerY + 7.5),
        width: 24,
        height: 15,
      ),
      Paint()..color = _cream.withValues(alpha: 0.92),
    );

    // Forehead tabby stripes (3 cute strokes)
    final Paint stripePaint = Paint()
      ..color = _furStripe.withValues(alpha: 0.72)
      ..strokeWidth = 2.6
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(
      Offset(50, centerY - 19),
      Offset(50, centerY - 11.5),
      stripePaint,
    );
    canvas.drawLine(
      Offset(43.5, centerY - 18),
      Offset(45, centerY - 12.2),
      stripePaint..strokeWidth = 2.1,
    );
    canvas.drawLine(
      Offset(56.5, centerY - 18),
      Offset(55, centerY - 12.2),
      stripePaint,
    );

    // Cheek stripes
    final Paint sideStripe = Paint()
      ..color = _furStripe.withValues(alpha: 0.55)
      ..strokeWidth = 1.7
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(
      Offset(25.5, centerY + 2),
      Offset(31, centerY + 3.2),
      sideStripe,
    );
    canvas.drawLine(
      Offset(26.5, centerY + 6.5),
      Offset(31.5, centerY + 6.8),
      sideStripe,
    );
    canvas.drawLine(
      Offset(74.5, centerY + 2),
      Offset(69, centerY + 3.2),
      sideStripe,
    );
    canvas.drawLine(
      Offset(73.5, centerY + 6.5),
      Offset(68.5, centerY + 6.8),
      sideStripe,
    );

    // Rosy cheeks
    final Paint blushPaint = Paint()..color = _cheek.withValues(alpha: 0.42);
    canvas.drawOval(
      Rect.fromCenter(center: Offset(34.5, centerY + 6), width: 7.5, height: 4.5),
      blushPaint,
    );
    canvas.drawOval(
      Rect.fromCenter(center: Offset(65.5, centerY + 6), width: 7.5, height: 4.5),
      blushPaint,
    );

    // Eyes (open with sparkle, blinking, or happy curved squint)
    _drawEye(
      canvas,
      Offset(39.5, centerY - 0.5),
      isBlinking: isBlinking,
      happySquint: happySquint,
      gaze: gaze,
    );
    _drawEye(
      canvas,
      Offset(60.5, centerY - 0.5),
      isBlinking: isBlinking,
      happySquint: happySquint,
      gaze: gaze,
    );

    // Little pink nose
    final Path nose = Path()
      ..moveTo(47.8, centerY + 4.0)
      ..lineTo(52.2, centerY + 4.0)
      ..lineTo(50.0, centerY + 6.4)
      ..close();
    canvas.drawPath(nose, Paint()..color = const Color(0xFFFF758F));

    // Cute cat smile "w"
    final Paint mouthPaint = Paint()
      ..color = _eyeDark
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.7
      ..strokeCap = StrokeCap.round;
    final Path mouth = Path()
      ..moveTo(45.2, centerY + 8.0)
      ..quadraticBezierTo(47.6, centerY + 11.0, 50.0, centerY + 7.6)
      ..quadraticBezierTo(52.4, centerY + 11.0, 54.8, centerY + 8.0);
    canvas.drawPath(mouth, mouthPaint);

    // Whiskers
    final Paint whiskerPaint = Paint()
      ..color = const Color(0xFF8C4619).withValues(alpha: 0.72)
      ..strokeWidth = 1.15
      ..strokeCap = StrokeCap.round;
    canvas.drawLine(
      Offset(29, centerY + 4.5),
      Offset(19, centerY + 2.5),
      whiskerPaint,
    );
    canvas.drawLine(
      Offset(29, centerY + 7.5),
      Offset(19.5, centerY + 9.0),
      whiskerPaint,
    );
    canvas.drawLine(
      Offset(71, centerY + 4.5),
      Offset(81, centerY + 2.5),
      whiskerPaint,
    );
    canvas.drawLine(
      Offset(71, centerY + 7.5),
      Offset(80.5, centerY + 9.0),
      whiskerPaint,
    );
  }

  void _drawEar(Canvas canvas, {required bool isRight}) {
    final double dir = isRight ? 1.0 : -1.0;
    final Path outer = Path()
      ..moveTo(0, 6)
      ..quadraticBezierTo(dir * 10, -14, dir * -2, -13)
      ..quadraticBezierTo(dir * -12, -12, dir * -11, 5)
      ..close();

    final Paint earPaint = Paint()
      ..shader = LinearGradient(
        colors: const [_furLight, _furMid, _furDark],
        begin: Alignment.topCenter,
        end: Alignment.bottomCenter,
      ).createShader(const Rect.fromLTWH(-14, -16, 28, 24));
    canvas.drawPath(outer, earPaint);

    final Path inner = Path()
      ..moveTo(dir * -1.5, 3)
      ..quadraticBezierTo(dir * 4.5, -8.5, dir * -2.5, -8.5)
      ..quadraticBezierTo(dir * -8, -8, dir * -7.5, 3)
      ..close();
    canvas.drawPath(inner, Paint()..color = _innerEar);
  }

  void _drawEye(
    Canvas canvas,
    Offset center, {
    required bool isBlinking,
    required bool happySquint,
    required Offset gaze,
  }) {
    if (happySquint) {
      final Paint arcPaint = Paint()
        ..color = _eyeDark
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.4
        ..strokeCap = StrokeCap.round;
      final Path arc = Path()
        ..moveTo(center.dx - 4.8, center.dy + 1.0)
        ..quadraticBezierTo(
          center.dx,
          center.dy - 4.5,
          center.dx + 4.8,
          center.dy + 1.0,
        );
      canvas.drawPath(arc, arcPaint);
      return;
    }

    if (isBlinking) {
      final Paint blinkPaint = Paint()
        ..color = _eyeDark
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.2
        ..strokeCap = StrokeCap.round;
      canvas.drawLine(
        Offset(center.dx - 4.6, center.dy + 0.5),
        Offset(center.dx + 4.6, center.dy + 0.5),
        blinkPaint,
      );
      return;
    }

    // Big glossy expressive kitten eye
    canvas.drawCircle(center, 5.4, Paint()..color = _eyeDark);
    // Warm amber iris rim
    canvas.drawCircle(
      center + Offset(gaze.dx * 0.4, gaze.dy * 0.4 + 0.6),
      3.9,
      Paint()..color = const Color(0xFF5A2B0C),
    );
    canvas.drawCircle(
      center + Offset(gaze.dx * 0.6, gaze.dy * 0.6),
      2.9,
      Paint()..color = _eyeDark,
    );
    // Catchlights
    canvas.drawCircle(
      center + Offset(-1.7 + gaze.dx * 0.35, -1.8 + gaze.dy * 0.35),
      1.8,
      Paint()..color = Colors.white,
    );
    canvas.drawCircle(
      center + Offset(1.8 + gaze.dx * 0.2, 1.8 + gaze.dy * 0.2),
      0.85,
      Paint()..color = Colors.white.withValues(alpha: 0.85),
    );
  }

  void _drawPaw(Canvas canvas, Offset center, {double radius = 5.4}) {
    final Paint pawPaint = Paint()
      ..shader = const RadialGradient(
        center: Alignment(-0.2, -0.3),
        colors: [_cream, _furLight, _furMid],
      ).createShader(Rect.fromCircle(center: center, radius: radius));
    canvas.drawOval(
      Rect.fromCenter(center: center, width: radius * 2.15, height: radius * 1.7),
      pawPaint,
    );
  }

  void _drawShieldProp(Canvas canvas) {
    final double glow = 0.5 + 0.5 * math.sin(phase * math.pi * 4);
    final Path shield = Path()
      ..moveTo(57, 47)
      ..lineTo(79, 53)
      ..quadraticBezierTo(80, 76, 57, 90)
      ..quadraticBezierTo(34, 76, 35, 53)
      ..close();

    // Subtle cyber glow
    canvas.drawPath(
      shield,
      Paint()
        ..color = _techCyan.withValues(alpha: 0.22 + glow * 0.16)
        ..maskFilter = const MaskFilter.blur(BlurStyle.normal, 4),
    );

    final Paint shieldPaint = Paint()
      ..shader = const LinearGradient(
        colors: [_techBlueLight, _techBlue, _techBlueDark],
        begin: Alignment.topLeft,
        end: Alignment.bottomRight,
      ).createShader(const Rect.fromLTWH(34, 46, 46, 44));
    canvas.drawPath(shield, shieldPaint);

    canvas.drawPath(
      shield,
      Paint()
        ..color = Colors.white.withValues(alpha: 0.35)
        ..style = PaintingStyle.stroke
        ..strokeWidth = 1.6,
    );

    _drawPadlock(canvas, const Offset(57, 68), scale: 0.95);

    // Cute paws hugging the shield
    _drawPaw(canvas, const Offset(37, 64), radius: 5.2);
    _drawPaw(canvas, const Offset(75, 54), radius: 5.0);
  }

  void _drawVaultSafeProp(Canvas canvas) {
    final RRect safeRect = RRect.fromRectAndRadius(
      const Rect.fromLTWH(16, 52, 68, 39),
      const Radius.circular(9),
    );
    final Paint safePaint = Paint()
      ..shader = const LinearGradient(
        colors: [_techBlueLight, _techBlue, _techBlueDark],
        begin: Alignment.topLeft,
        end: Alignment.bottomRight,
      ).createShader(safeRect.outerRect);
    canvas.drawRRect(safeRect, safePaint);

    canvas.drawRRect(
      RRect.fromRectAndRadius(
        const Rect.fromLTWH(21, 57, 58, 29),
        const Radius.circular(6),
      ),
      Paint()
        ..color = Colors.white.withValues(alpha: 0.24)
        ..style = PaintingStyle.stroke
        ..strokeWidth = 1.4,
    );

    // Slowly rotating circular paw dial
    canvas.save();
    canvas.translate(50, 71.5);
    canvas.rotate(math.sin(phase * math.pi * 2) * 0.45);
    canvas.drawCircle(
      Offset.zero,
      11.5,
      Paint()..color = const Color(0xFF93C5FD),
    );
    canvas.drawCircle(
      Offset.zero,
      8.8,
      Paint()..color = _techBlueDark,
    );
    _drawMiniPawEmblem(canvas, Offset.zero, scale: 0.72, color: Colors.white);
    canvas.restore();

    // Paws resting on top of the safe
    _drawPaw(canvas, const Offset(33, 52), radius: 5.2);
    _drawPaw(canvas, const Offset(67, 52), radius: 5.2);
  }

  void _drawCredentialsBarProp(Canvas canvas) {
    final RRect bar = RRect.fromRectAndRadius(
      const Rect.fromLTWH(11, 55, 72, 26),
      const Radius.circular(13),
    );
    canvas.drawRRect(bar, Paint()..color = _techBlue);
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        const Rect.fromLTWH(14, 58, 66, 20),
        const Radius.circular(10),
      ),
      Paint()..color = Colors.white,
    );

    // Sequentially pulsing asterisks (* * * *)
    final int activeDot = (phase * 8).floor() % 4;
    for (int i = 0; i < 4; i++) {
      final bool lit = i == activeDot;
      final Offset c = Offset(24.0 + i * 13.5, 68.0);
      final Paint starPaint = Paint()
        ..color = lit ? _techCyan : _techBlue
        ..strokeWidth = lit ? 2.5 : 2.0
        ..strokeCap = StrokeCap.round;
      final double r = lit ? 4.3 : 3.6;
      canvas.drawLine(Offset(c.dx, c.dy - r), Offset(c.dx, c.dy + r), starPaint);
      canvas.drawLine(
        Offset(c.dx - r * 0.85, c.dy - r * 0.5),
        Offset(c.dx + r * 0.85, c.dy + r * 0.5),
        starPaint,
      );
      canvas.drawLine(
        Offset(c.dx + r * 0.85, c.dy - r * 0.5),
        Offset(c.dx - r * 0.85, c.dy + r * 0.5),
        starPaint,
      );
    }

    // Glossy green check badge
    canvas.drawCircle(
      const Offset(80, 68),
      11.5,
      Paint()..color = const Color(0xFF22C55E),
    );
    final Path check = Path()
      ..moveTo(74.8, 68.0)
      ..lineTo(78.6, 72.0)
      ..lineTo(85.5, 64.2);
    canvas.drawPath(
      check,
      Paint()
        ..color = Colors.white
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.8
        ..strokeCap = StrokeCap.round
        ..strokeJoin = StrokeJoin.round,
    );

    // Paws resting on the password bar
    _drawPaw(canvas, const Offset(27, 54), radius: 5.0);
    _drawPaw(canvas, const Offset(65, 54), radius: 5.0);
  }

  void _drawImageFrameProp(Canvas canvas) {
    final RRect frame = RRect.fromRectAndRadius(
      const Rect.fromLTWH(20, 52, 56, 36),
      const Radius.circular(9),
    );
    final Paint framePaint = Paint()
      ..shader = const LinearGradient(
        colors: [_techBlueLight, _techBlue, _techBlueDark],
        begin: Alignment.topLeft,
        end: Alignment.bottomRight,
      ).createShader(frame.outerRect);
    canvas.drawRRect(frame, framePaint);

    canvas.drawRRect(
      RRect.fromRectAndRadius(
        const Rect.fromLTWH(25, 57, 46, 26),
        const Radius.circular(5),
      ),
      Paint()..color = _techBlueLight.withValues(alpha: 0.45),
    );

    // Minimalist white mountains + sun inside photo frame
    final Path mountain = Path()
      ..moveTo(27, 81)
      ..lineTo(41, 65)
      ..lineTo(52, 76)
      ..lineTo(59, 70)
      ..lineTo(69, 81)
      ..close();
    canvas.drawPath(mountain, Paint()..color = Colors.white);
    canvas.drawCircle(
      const Offset(57, 62.5),
      3.4,
      Paint()..color = Colors.white,
    );

    // Padlock badge on bottom-right corner
    canvas.drawCircle(
      const Offset(75, 81),
      10.5,
      Paint()..color = _techBlueDark,
    );
    _drawPadlock(canvas, const Offset(75, 81), scale: 0.65);

    // Paws holding frame
    _drawPaw(canvas, const Offset(22, 68), radius: 4.8);
    _drawPaw(canvas, const Offset(74, 64), radius: 4.8);
  }

  void _drawStegoMagnifierProp(Canvas canvas) {
    // Magnifier moves gently side-to-side as if scanning secret pixels!
    final double scanX = math.sin(phase * math.pi * 4) * 3.8;
    final double scanY = math.cos(phase * math.pi * 4) * 1.8;

    canvas.save();
    canvas.translate(scanX, scanY);

    // Handle
    canvas.drawLine(
      const Offset(42, 70),
      const Offset(55, 84),
      Paint()
        ..color = _techBlueDark
        ..strokeWidth = 6.5
        ..strokeCap = StrokeCap.round,
    );

    // Glowing lens
    const Offset lensCenter = Offset(33, 60);
    canvas.drawCircle(
      lensCenter,
      15.5,
      Paint()..color = _techBlue,
    );
    canvas.drawCircle(
      lensCenter,
      12.2,
      Paint()
        ..shader = const RadialGradient(
          colors: [Color(0xFFE0F2FE), Color(0xFFBAE6FD)],
        ).createShader(Rect.fromCircle(center: lensCenter, radius: 12.2)),
    );

    // Secret paw + twinkling pixels inside lens
    _drawMiniPawEmblem(
      canvas,
      lensCenter,
      scale: 0.78,
      color: _techBlueLight,
    );
    final double twinkle = 0.4 + 0.6 * math.sin(phase * math.pi * 8);
    canvas.drawRect(
      const Rect.fromLTWH(25, 53, 2.5, 2.5),
      Paint()..color = _techBlue.withValues(alpha: twinkle),
    );
    canvas.drawRect(
      const Rect.fromLTWH(39, 64, 2.5, 2.5),
      Paint()..color = _techCyan.withValues(alpha: 1.0 - twinkle * 0.5),
    );

    // Paw gripping the handle
    _drawPaw(canvas, const Offset(50, 77), radius: 5.0);
    canvas.restore();

    _drawPaw(canvas, const Offset(66, 74), radius: 4.8);
  }

  void _paintSleepingPose(Canvas canvas) {
    // Blue padlock cushion at bottom
    final RRect cushion = RRect.fromRectAndRadius(
      const Rect.fromLTWH(16, 56, 68, 32),
      const Radius.circular(14),
    );
    final Paint cushionPaint = Paint()
      ..shader = const LinearGradient(
        colors: [_techBlueLight, _techBlue, _techBlueDark],
        begin: Alignment.topLeft,
        end: Alignment.bottomRight,
      ).createShader(cushion.outerRect);
    canvas.drawRRect(cushion, cushionPaint);

    // Shackle arch behind sleeping kitten
    canvas.drawArc(
      const Rect.fromLTWH(28, 22, 44, 42),
      math.pi,
      math.pi,
      false,
      Paint()
        ..color = _techBlue
        ..style = PaintingStyle.stroke
        ..strokeWidth = 7.5
        ..strokeCap = StrokeCap.round,
    );

    // Padlock emblem on cushion
    _drawPadlock(canvas, const Offset(50, 73), scale: 0.78);

    // Curled-up sleeping kitten breathing gently
    final double sleepScale = 1.0 + math.sin(phase * math.pi * 4) * 0.025;
    canvas.save();
    canvas.translate(50, 52);
    canvas.scale(sleepScale, 2.0 - sleepScale);
    canvas.translate(-50, -52);

    // Curled body
    final Paint furPaint = Paint()
      ..shader = const RadialGradient(
        colors: [_furLight, _furMid, _furDark],
      ).createShader(const Rect.fromLTWH(26, 36, 48, 26));
    canvas.drawOval(const Rect.fromLTWH(28, 38, 46, 22), furPaint);

    // Sleeping head (eyes closed peacefully)
    _drawHead(
      canvas,
      centerY: 44,
      leftEarTwitch: 0,
      rightEarTwitch: 0,
      isBlinking: true,
      happySquint: false,
      gaze: Offset.zero,
    );

    _drawPaw(canvas, const Offset(36, 56), radius: 4.5);
    _drawPaw(canvas, const Offset(52, 56), radius: 4.5);
    canvas.restore();

    // Floating Zzz symbols rising gently
    for (int i = 0; i < 3; i++) {
      final double t = (phase * 2 + i * 0.33) % 1.0;
      final double alpha = math.sin(t * math.pi);
      final double zx = 72.0 + i * 6.0 + math.sin(t * math.pi * 2) * 1.8;
      final double zy = 36.0 - t * 22.0;
      final TextPainter tp = TextPainter(
        text: TextSpan(
          text: i == 2 ? 'Z' : 'z',
          style: TextStyle(
            color: _techBlue.withValues(alpha: alpha * 0.9),
            fontSize: 9.0 + i * 2.0,
            fontWeight: FontWeight.w900,
          ),
        ),
        textDirection: TextDirection.ltr,
      )..layout();
      tp.paint(canvas, Offset(zx, zy));
    }
  }

  void _drawPadlock(Canvas canvas, Offset center, {double scale = 1.0}) {
    canvas.save();
    canvas.translate(center.dx, center.dy);
    canvas.scale(scale, scale);

    // Shackle
    canvas.drawArc(
      const Rect.fromLTWH(-6, -12, 12, 12),
      math.pi,
      math.pi,
      false,
      Paint()
        ..color = Colors.white
        ..style = PaintingStyle.stroke
        ..strokeWidth = 3.0
        ..strokeCap = StrokeCap.round,
    );

    // Body
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        const Rect.fromLTWH(-9, -4, 18, 14),
        const Radius.circular(3.5),
      ),
      Paint()..color = Colors.white,
    );

    // Keyhole
    canvas.drawCircle(const Offset(0, 1.5), 2.1, Paint()..color = _techBlueDark);
    canvas.drawRect(
      const Rect.fromLTWH(-1.0, 2.5, 2.0, 4.2),
      Paint()..color = _techBlueDark,
    );
    canvas.restore();
  }

  void _drawMiniPawEmblem(
    Canvas canvas,
    Offset center, {
    required double scale,
    required Color color,
  }) {
    canvas.save();
    canvas.translate(center.dx, center.dy);
    canvas.scale(scale, scale);
    final Paint p = Paint()..color = color;
    canvas.drawOval(
      const Rect.fromLTWH(-5.2, -0.5, 10.4, 7.6),
      p,
    );
    canvas.drawCircle(const Offset(-5.8, -3.5), 2.2, p);
    canvas.drawCircle(const Offset(-2.0, -6.2), 2.3, p);
    canvas.drawCircle(const Offset(2.0, -6.2), 2.3, p);
    canvas.drawCircle(const Offset(5.8, -3.5), 2.2, p);
    canvas.restore();
  }

  void _drawSparkle(
    Canvas canvas,
    Offset center,
    double radius,
    Color color,
    double alpha,
  ) {
    final Path star = Path()
      ..moveTo(center.dx, center.dy - radius)
      ..quadraticBezierTo(center.dx, center.dy, center.dx + radius, center.dy)
      ..quadraticBezierTo(center.dx, center.dy, center.dx, center.dy + radius)
      ..quadraticBezierTo(center.dx, center.dy, center.dx - radius, center.dy)
      ..quadraticBezierTo(center.dx, center.dy, center.dx, center.dy - radius)
      ..close();
    canvas.drawPath(star, Paint()..color = color.withValues(alpha: alpha));
  }

  @override
  bool shouldRepaint(covariant _FelinkLiveMascotPainter oldDelegate) {
    return oldDelegate.pose != pose ||
        oldDelegate.phase != phase ||
        oldDelegate.react != react ||
        oldDelegate.hovered != hovered ||
        oldDelegate.showBackdrop != showBackdrop;
  }
}
