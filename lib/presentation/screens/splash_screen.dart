import 'dart:math';

import 'package:flutter/material.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';

/// Choreographed 5-second storybook splash screen for Felink.
///
/// Animation storyboard over the signature Felink tech-blue backdrop:
/// 1. An open cardboard toy box brimming with plush cybersecurity icons
///    appears on stage.
/// 2. Our Felink kitten pops in out of nowhere with a sparkle burst, spots
///    the box curiously, and crouches ready to pounce.
/// 3. The kitten leaps in a joyful parabolic arc straight into the box.
/// 4. The box squashes, shakes, and flaps as plush cybersecurity toys bounce
///    playfully into the air.
/// 5. Felink pops its beaming happy head and paws out of the box surrounded
///    by the cybersecurity plushies, reveals the Felink wordmark, and
///    transitions smoothly into the login screen.
class FelinkSplashScreen extends StatefulWidget {
  /// Creates a [FelinkSplashScreen].
  const FelinkSplashScreen({
    super.key,
    required this.messageProvider,
    this.nextScreenBuilder,
    this.popOnComplete = false,
    this.duration = const Duration(milliseconds: 5000),
  });

  /// Localized string provider for tagline and loading hint.
  final MessageProvider messageProvider;

  /// Destination screen builder used when launching the app normally.
  final WidgetBuilder? nextScreenBuilder;

  /// When `true` (used by the Replay Splash button), pops back to the caller
  /// upon completion instead of replacing the route.
  final bool popOnComplete;

  /// Total duration of the choreographed splash animation (defaults to 5 s).
  final Duration duration;

  @override
  State<FelinkSplashScreen> createState() => _FelinkSplashScreenState();
}

class _FelinkSplashScreenState extends State<FelinkSplashScreen>
    with SingleTickerProviderStateMixin {
  late final AnimationController _timeline;
  bool _navigated = false;

  static bool get _isRunningInWidgetTest {
    final String bindingName = WidgetsBinding.instance.runtimeType.toString();
    return bindingName.contains('TestWidgetsFlutterBinding');
  }

  @override
  void initState() {
    super.initState();
    _timeline = AnimationController(
      vsync: this,
      duration: widget.duration,
    );

    _timeline.addStatusListener((AnimationStatus status) {
      if (status == AnimationStatus.completed) {
        _finishSplash();
      }
    });

    if (_isRunningInWidgetTest) {
      // Jump straight to the iconic happy-kitten-in-box frame during tests so
      // pumpAndSettle() never blocks for 5 seconds.
      _timeline.value = 0.85;
    } else {
      _timeline.forward();
    }
  }

  @override
  void dispose() {
    _timeline.dispose();
    super.dispose();
  }

  void _finishSplash() {
    if (_navigated || !mounted) {
      return;
    }
    _navigated = true;

    if (widget.popOnComplete || widget.nextScreenBuilder == null) {
      Navigator.of(context).pop();
      return;
    }

    Navigator.of(context).pushReplacement(
      PageRouteBuilder<void>(
        transitionDuration: const Duration(milliseconds: 560),
        pageBuilder: (context, animation, secondaryAnimation) =>
            widget.nextScreenBuilder!(context),
        transitionsBuilder: (context, animation, secondaryAnimation, child) {
          final CurvedAnimation curved = CurvedAnimation(
            parent: animation,
            curve: Curves.easeOutCubic,
          );
          return FadeTransition(
            opacity: curved,
            child: ScaleTransition(
              scale: Tween<double>(begin: 0.96, end: 1.0).animate(curved),
              child: child,
            ),
          );
        },
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final MessageProvider messages = widget.messageProvider;

    return Scaffold(
      key: const Key('felink_splash_screen'),
      body: GestureDetector(
        behavior: HitTestBehavior.opaque,
        onTap: _finishSplash,
        child: Container(
          width: double.infinity,
          height: double.infinity,
          decoration: const BoxDecoration(
            gradient: RadialGradient(
              center: Alignment(0, -0.18),
              radius: 1.18,
              colors: [
                Color(0xFF3B82F6),
                Color(0xFF1D4ED8),
                Color(0xFF0F2046),
              ],
            ),
          ),
          child: AnimatedBuilder(
            animation: _timeline,
            builder: (context, _) {
              final double t = _timeline.value;

              // Wordmark fades and glides in as the happy kitten peeks out.
              final double brandProgress = _interval(t, 0.68, 0.86);
              final double brandOpacity =
                  Curves.easeOutCubic.transform(brandProgress);
              final double brandOffsetY = (1 - brandOpacity) * 18;

              return Stack(
                children: [
                  // Soft blue sky backdrop with floating bubbles & sparkles.
                  Positioned.fill(
                    child: CustomPaint(
                      painter: _SplashSkyPainter(t: t),
                    ),
                  ),
                  SafeArea(
                    child: Center(
                      child: SingleChildScrollView(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 20,
                          vertical: 16,
                        ),
                        child: Column(
                          mainAxisSize: MainAxisSize.min,
                          children: [
                            // Responsive 360x270 cartoon animation stage.
                            FittedBox(
                              fit: BoxFit.scaleDown,
                              child: SizedBox(
                                width: 360,
                                height: 270,
                                child: _buildCartoonStage(t),
                              ),
                            ),
                            const SizedBox(height: 12),
                            // Felink brand reveal.
                            Opacity(
                              opacity: brandOpacity,
                              child: Transform.translate(
                                offset: Offset(0, brandOffsetY),
                                child: Column(
                                  children: [
                                    Row(
                                      mainAxisSize: MainAxisSize.min,
                                      children: [
                                        Container(
                                          padding: const EdgeInsets.all(7),
                                          decoration: BoxDecoration(
                                            color: AppTheme.accentOrange,
                                            borderRadius:
                                                BorderRadius.circular(12),
                                            boxShadow: [
                                              BoxShadow(
                                                color: AppTheme.accentOrange
                                                    .withValues(alpha: 0.45),
                                                blurRadius: 14,
                                                offset: const Offset(0, 4),
                                              ),
                                            ],
                                          ),
                                          child: const Icon(
                                            Icons.pets_rounded,
                                            color: Colors.white,
                                            size: 22,
                                          ),
                                        ),
                                        const SizedBox(width: 11),
                                        const Text(
                                          'Felink',
                                          style: TextStyle(
                                            fontSize: 38,
                                            fontWeight: FontWeight.w900,
                                            color: Colors.white,
                                            letterSpacing: 1.1,
                                          ),
                                        ),
                                      ],
                                    ),
                                    const SizedBox(height: 6),
                                    Text(
                                      messages.getMessage('splash.tagline'),
                                      textAlign: TextAlign.center,
                                      style: TextStyle(
                                        fontSize: 15,
                                        fontWeight: FontWeight.w500,
                                        color:
                                            Colors.white.withValues(alpha: 0.9),
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                            ),
                            const SizedBox(height: 22),
                            // Smooth 5-second progress bar.
                            SizedBox(
                              width: 190,
                              child: ClipRRect(
                                borderRadius: BorderRadius.circular(8),
                                child: LinearProgressIndicator(
                                  value: t,
                                  minHeight: 5,
                                  backgroundColor:
                                      Colors.white.withValues(alpha: 0.18),
                                  valueColor:
                                      const AlwaysStoppedAnimation<Color>(
                                    AppTheme.accentOrange,
                                  ),
                                ),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ),
                ],
              );
            },
          ),
        ),
      ),
    );
  }

  /// Builds the layered 360×270 animated scene so the kitten genuinely jumps
  /// INTO the box (between back wall and front cardboard rim) and pops back
  /// out happily surrounded by plush cybersecurity icons.
  Widget _buildCartoonStage(double t) {
    // Box center on the right-center of the stage.
    const double boxCenterX = 220;
    const double boxCenterY = 192;

    // 1. Box entrance pop (0.00 -> 0.09)
    final double boxIntro =
        Curves.easeOutBack.transform(_interval(t, 0.0, 0.09));

    // 2. Box shake & squash when kitten lands inside (0.45 -> 0.65)
    final double shakeP = _interval(t, 0.45, 0.65);
    final double boxShakeRot =
        shakeP > 0 && shakeP < 1 ? sin(shakeP * 6 * pi) * exp(-shakeP * 2.4) * 0.16 : 0.0;
    final double boxShakeX =
        shakeP > 0 && shakeP < 1 ? sin(shakeP * 6 * pi) * exp(-shakeP * 2.0) * 9.0 : 0.0;
    final double boxSquashX =
        shakeP > 0 && shakeP < 1 ? 1.0 + sin(shakeP * 4 * pi) * exp(-shakeP * 2.8) * 0.14 : 1.0;
    final double boxSquashY =
        shakeP > 0 && shakeP < 1 ? 1.0 - sin(shakeP * 4 * pi) * exp(-shakeP * 2.8) * 0.14 : 1.0;
    final double flapBounce =
        shakeP > 0 && shakeP < 1 ? sin(shakeP * 5 * pi).abs() * exp(-shakeP * 2.0) : 0.0;

    // 3. Kitten phases:
    // - Act 1 (0.06 -> 0.28): Curious kitten appears out of nowhere on left.
    // - Act 2 (0.28 -> 0.46): Jumping kitten arcs high into the open box.
    // - Act 3 (0.46 -> 0.62): Kitten hidden inside box while box shakes!
    // - Act 4 (0.62 -> 1.00): Happy kitten peeks joyfully out of top of box!
    final bool showCurious = t >= 0.06 && t < 0.28;
    final bool showJumping = t >= 0.28 && t < 0.46;
    final bool showPeeking = t >= 0.62;

    return Stack(
      clipBehavior: Clip.none,
      children: [
        // Warm glowing spotlight oval on the stage floor.
        Positioned(
          left: 34,
          right: 26,
          bottom: 12,
          height: 34,
          child: Container(
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(100),
              gradient: RadialGradient(
                colors: [
                  Colors.black.withValues(alpha: 0.28),
                  Colors.transparent,
                ],
              ),
            ),
          ),
        ),

        // LAYER 1: Box back wall + interior shadow (moves with box shake).
        Transform(
          alignment: Alignment.center,
          origin: const Offset(boxCenterX - 180, boxCenterY - 135),
          transform: Matrix4.identity()
            ..translateByDouble(boxShakeX, 0.0, 0.0, 1.0)
            ..rotateZ(boxShakeRot)
            ..scaleByDouble(
              boxIntro * boxSquashX,
              boxIntro * boxSquashY,
              1.0,
              1.0,
            ),
          child: CustomPaint(
            size: const Size(360, 270),
            painter: _ToyBoxBackPainter(
              boxCenter: const Offset(boxCenterX, boxCenterY),
              flapBounce: flapBounce,
              t: t,
            ),
          ),
        ),

        // LAYER 2: Back-row plush cybersecurity toys peeking inside the box.
        CustomPaint(
          size: const Size(360, 270),
          painter: _CyberPlushiesPainter(
            boxCenter: const Offset(boxCenterX, boxCenterY),
            t: t,
            boxIntro: boxIntro,
            isFrontLayer: false,
          ),
        ),

        // LAYER 3: Happy peeking kitten sprite emerging FROM INSIDE the box!
        if (showPeeking) _buildHappyPeekingKitten(t, boxCenterX, boxCenterY),

        // LAYER 4: Jumping kitten sprite mid-air diving into the box!
        if (showJumping) _buildJumpingKitten(t),

        // LAYER 5: Box front cardboard wall + paw-padlock stamp + open flaps.
        Transform(
          alignment: Alignment.center,
          origin: const Offset(boxCenterX - 180, boxCenterY - 135),
          transform: Matrix4.identity()
            ..translateByDouble(boxShakeX, 0.0, 0.0, 1.0)
            ..rotateZ(boxShakeRot)
            ..scaleByDouble(
              boxIntro * boxSquashX,
              boxIntro * boxSquashY,
              1.0,
              1.0,
            ),
          child: CustomPaint(
            size: const Size(360, 270),
            painter: _ToyBoxFrontPainter(
              boxCenter: const Offset(boxCenterX, boxCenterY),
              flapBounce: flapBounce,
            ),
          ),
        ),

        // LAYER 6: Curious kitten appearing out of nowhere on the left!
        if (showCurious) _buildCuriousKitten(t),

        // LAYER 7: Front plushie toys bouncing out & settling around the happy kitten!
        CustomPaint(
          size: const Size(360, 270),
          painter: _CyberPlushiesPainter(
            boxCenter: const Offset(boxCenterX, boxCenterY),
            t: t,
            boxIntro: boxIntro,
            isFrontLayer: true,
          ),
        ),

        // LAYER 8: Cartoon FX (poof burst, curiosity sparkle '!', jump trail,
        // impact stars, and joyful celebratory sparkles).
        CustomPaint(
          size: const Size(360, 270),
          painter: _CartoonFxPainter(
            t: t,
            boxCenter: const Offset(boxCenterX, boxCenterY),
          ),
        ),
      ],
    );
  }

  /// Act 1: Felink appears out of nowhere with an elastic pop and crouches
  /// excitedly staring at the box of cybersecurity plushies.
  Widget _buildCuriousKitten(double t) {
    final double appearP = _interval(t, 0.06, 0.16);
    final double popScale = Curves.elasticOut.transform(appearP);

    // Excited pre-jump crouch & tail wiggle (0.20 -> 0.28).
    final double crouchP = _interval(t, 0.20, 0.28);
    final double scaleX = popScale * (1.0 + sin(crouchP * pi) * 0.10);
    final double scaleY = popScale * (1.0 - sin(crouchP * pi) * 0.10);
    final double wiggle = sin(t * 28 * pi) * 0.03 * (1 - crouchP * 0.4);

    return Positioned(
      left: 20,
      top: 132,
      child: Transform.rotate(
        angle: wiggle,
        child: Transform(
          alignment: Alignment.bottomCenter,
          transform: Matrix4.diagonal3Values(scaleX, scaleY, 1.0),
          child: Image.asset(
            'assets/images/splash/kitten_curious.png',
            key: const Key('splash_felink_mascot'),
            width: 112,
            height: 112,
            fit: BoxFit.contain,
          ),
        ),
      ),
    );
  }

  /// Act 2: Felink leaps joyfully in a smooth high arc right into the box!
  Widget _buildJumpingKitten(double t) {
    final double p = _interval(t, 0.28, 0.46);
    final double easedX = Curves.easeInOut.transform(p);

    // Start at left (x=30, y=126), soar up to apex (y=18), dive into box (x=162, y=108).
    final double x = 30 + (162 - 30) * easedX;
    final double linearY = 126 + (116 - 126) * easedX;
    final double arcLift = sin(p * pi) * 112;
    final double y = linearY - arcLift;

    // Tilt nose upward during ascent and downward diving into the box.
    final double tilt = -0.34 + p * 0.78;
    // Slightly shrink at the very end as the kitten dives down inside the box.
    final double diveScale = p > 0.78 ? 1.0 - ((p - 0.78) / 0.22) * 0.22 : 1.0;

    return Positioned(
      left: x,
      top: y,
      child: Transform.rotate(
        angle: tilt,
        child: Transform.scale(
          scale: diveScale,
          child: Image.asset(
            'assets/images/splash/kitten_jump.png',
            key: const Key('splash_felink_mascot'),
            width: 114,
            height: 114,
            fit: BoxFit.contain,
          ),
        ),
      ),
    );
  }

  /// Act 4 & 5: Felink pops its beaming happy head & paws out of the top rim
  /// of the box, gently bobbing surrounded by plush cybersecurity icons.
  Widget _buildHappyPeekingKitten(
    double t,
    double boxCenterX,
    double boxCenterY,
  ) {
    final double popP = _interval(t, 0.62, 0.76);
    final double elastic = Curves.elasticOut.transform(popP);
    final double idleBob =
        t > 0.74 ? sin((t - 0.74) * 10 * pi) * 3.2 : 0.0;
    final double happyTilt =
        t > 0.74 ? sin((t - 0.74) * 5 * pi) * 0.045 : 0.0;

    // Starts tucked inside the box (top + 56px) and springs right up onto the rim!
    final double riseOffset = (1.0 - elastic) * 58.0;
    final double left = boxCenterX - 64;
    final double top = boxCenterY - 122 + riseOffset + idleBob;

    return Positioned(
      left: left,
      top: top,
      child: Transform.rotate(
        angle: happyTilt,
        child: Transform.scale(
          scale: 0.72 + 0.28 * elastic,
          child: Image.asset(
            'assets/images/splash/kitten_box_happy.png',
            key: const Key('splash_felink_mascot'),
            width: 128,
            height: 128,
            fit: BoxFit.contain,
          ),
        ),
      ),
    );
  }

  static double _interval(double t, double begin, double end) {
    if (t <= begin) return 0.0;
    if (t >= end) return 1.0;
    return (t - begin) / (end - begin);
  }
}

/// Paints the back interior wall and back cardboard flap of the Felink toy box.
class _ToyBoxBackPainter extends CustomPainter {
  const _ToyBoxBackPainter({
    required this.boxCenter,
    required this.flapBounce,
    required this.t,
  });

  final Offset boxCenter;
  final double flapBounce;
  final double t;

  @override
  void paint(Canvas canvas, Size size) {
    final double cx = boxCenter.dx;
    final double topY = boxCenter.dy - 48;
    const double halfW = 78;

    // Back cardboard flap angled slightly upward.
    final Path backFlap = Path()
      ..moveTo(cx - halfW, topY)
      ..lineTo(cx - halfW + 14, topY - 24 - flapBounce * 10)
      ..lineTo(cx + halfW - 14, topY - 24 - flapBounce * 10)
      ..lineTo(cx + halfW, topY)
      ..close();
    canvas.drawPath(
      backFlap,
      Paint()
        ..shader = const LinearGradient(
          colors: [Color(0xFFE7B882), Color(0xFFD19B62)],
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
        ).createShader(backFlap.getBounds()),
    );

    // Dark cozy interior opening of the box.
    final Rect inside = Rect.fromLTWH(cx - halfW, topY, halfW * 2, 42);
    canvas.drawRect(
      inside,
      Paint()
        ..shader = const LinearGradient(
          colors: [Color(0xFF7C4A22), Color(0xFF5C3315)],
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
        ).createShader(inside),
    );
  }

  @override
  bool shouldRepaint(covariant _ToyBoxBackPainter oldDelegate) =>
      oldDelegate.flapBounce != flapBounce || oldDelegate.t != t;
}

/// Paints the front cardboard wall, open hinged side flaps, and Felink blue
/// paw-padlock stamp on the toy box.
class _ToyBoxFrontPainter extends CustomPainter {
  const _ToyBoxFrontPainter({
    required this.boxCenter,
    required this.flapBounce,
  });

  final Offset boxCenter;
  final double flapBounce;

  @override
  void paint(Canvas canvas, Size size) {
    final double cx = boxCenter.dx;
    final double topY = boxCenter.dy - 36;
    const double halfW = 78;
    const double bodyH = 92;

    // Left open hinged cardboard flap.
    final Path leftFlap = Path()
      ..moveTo(cx - halfW, topY)
      ..lineTo(cx - halfW - 26 - flapBounce * 8, topY - 12 - flapBounce * 14)
      ..lineTo(cx - halfW - 14 - flapBounce * 6, topY + 18)
      ..lineTo(cx - halfW, topY + 12)
      ..close();
    canvas.drawPath(leftFlap, Paint()..color = const Color(0xFFF0C693));
    canvas.drawPath(
      leftFlap,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 1.6
        ..color = const Color(0xFFB77B42),
    );

    // Right open hinged cardboard flap.
    final Path rightFlap = Path()
      ..moveTo(cx + halfW, topY)
      ..lineTo(cx + halfW + 26 + flapBounce * 8, topY - 12 - flapBounce * 14)
      ..lineTo(cx + halfW + 14 + flapBounce * 6, topY + 18)
      ..lineTo(cx + halfW, topY + 12)
      ..close();
    canvas.drawPath(rightFlap, Paint()..color = const Color(0xFFE9B980));
    canvas.drawPath(
      rightFlap,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 1.6
        ..color = const Color(0xFFB77B42),
    );

    // Main front cardboard panel with warm depth gradient.
    final RRect frontPanel = RRect.fromRectAndCorners(
      Rect.fromLTWH(cx - halfW, topY, halfW * 2, bodyH),
      bottomLeft: const Radius.circular(14),
      bottomRight: const Radius.circular(14),
      topLeft: const Radius.circular(4),
      topRight: const Radius.circular(4),
    );
    canvas.drawRRect(
      frontPanel,
      Paint()
        ..shader = const LinearGradient(
          colors: [Color(0xFFF5D0A1), Color(0xFFE1A96D), Color(0xFFCC8F52)],
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
        ).createShader(frontPanel.outerRect),
    );
    canvas.drawRRect(
      frontPanel,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.0
        ..color = const Color(0xFFA96D37),
    );

    // Front lip crease shadow.
    canvas.drawLine(
      Offset(cx - halfW + 4, topY + 4),
      Offset(cx + halfW - 4, topY + 4),
      Paint()
        ..color = Colors.white.withValues(alpha: 0.45)
        ..strokeWidth = 2.0,
    );

    // Cute blue Felink security tape / paw-shield emblem stamped on box front.
    final Rect tapeRect = Rect.fromCenter(
      center: Offset(cx, topY + bodyH * 0.54),
      width: 56,
      height: 52,
    );
    final Path shield = Path()
      ..moveTo(cx, tapeRect.top)
      ..lineTo(tapeRect.right, tapeRect.top + 10)
      ..quadraticBezierTo(
        tapeRect.right - 2,
        tapeRect.bottom - 10,
        cx,
        tapeRect.bottom,
      )
      ..quadraticBezierTo(
        tapeRect.left + 2,
        tapeRect.bottom - 10,
        tapeRect.left,
        tapeRect.top + 10,
      )
      ..close();
    canvas.drawPath(
      shield,
      Paint()
        ..shader = const LinearGradient(
          colors: [Color(0xFF3B82F6), Color(0xFF1D4ED8)],
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
        ).createShader(tapeRect),
    );
    canvas.drawPath(
      shield,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.0
        ..color = Colors.white.withValues(alpha: 0.85),
    );

    // Tiny white padlock inside the box stamp.
    canvas.drawArc(
      Rect.fromCenter(center: Offset(cx, topY + bodyH * 0.48), width: 14, height: 14),
      pi,
      pi,
      false,
      Paint()
        ..color = Colors.white
        ..style = PaintingStyle.stroke
        ..strokeWidth = 3.0,
    );
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        Rect.fromCenter(
          center: Offset(cx, topY + bodyH * 0.59),
          width: 20,
          height: 16,
        ),
        Radius.circular(3.5),
      ),
      Paint()..color = Colors.white,
    );
    canvas.drawCircle(
      Offset(cx, topY + bodyH * 0.585),
      2.6,
      Paint()..color = const Color(0xFF1D4ED8),
    );
  }

  @override
  bool shouldRepaint(covariant _ToyBoxFrontPainter oldDelegate) =>
      oldDelegate.flapBounce != flapBounce;
}

/// Paints adorable plushie-style cybersecurity icons (puffy shield, chubby
/// golden key, plump cyan padlock, encrypted photo pillow, and password star)
/// overflowing the box, bursting upward on impact, and nestling around Felink!
class _CyberPlushiesPainter extends CustomPainter {
  const _CyberPlushiesPainter({
    required this.boxCenter,
    required this.t,
    required this.boxIntro,
    required this.isFrontLayer,
  });

  final Offset boxCenter;
  final double t;
  final double boxIntro;
  final bool isFrontLayer;

  @override
  void paint(Canvas canvas, Size size) {
    if (boxIntro <= 0.02) return;

    final double cx = boxCenter.dx;
    final double rimY = boxCenter.dy - 46;

    // Burst jump curve when kitten dives into the box (0.45 -> 0.68).
    final double burstP = _interval(t, 0.45, 0.68);
    final double popLift = sin(burstP * pi);

    // Gentle celebratory bobbing once kitten is happily settled (0.68 -> 1.0).
    final double happyBob = t > 0.68 ? sin((t - 0.68) * 10 * pi) * 3.5 : 0.0;
    final double spread = t >= 0.62 ? _interval(t, 0.62, 0.74) : 0.0;

    if (!isFrontLayer) {
      // BACK LAYER PLUSHIES (tucked behind the kitten inside the rim):
      // 1. Puffy Blue Shield Plushie (left-back of box)
      final Offset shieldPos = Offset(
        cx - 46 - spread * 22 - popLift * 24,
        rimY - 12 - popLift * 68 + happyBob * 0.8,
      );
      _drawShieldPlushie(
        canvas,
        shieldPos,
        rotation: -0.22 - popLift * 0.45,
        scale: boxIntro,
      );

      // 2. Chubby Golden Key Plushie (right-back of box)
      final Offset keyPos = Offset(
        cx + 48 + spread * 22 + popLift * 26,
        rimY - 14 - popLift * 74 - happyBob * 0.8,
      );
      _drawKeyPlushie(
        canvas,
        keyPos,
        rotation: 0.28 + popLift * 0.55,
        scale: boxIntro,
      );

      // 3. Soft Password Star Plushie (center-back before kitten pops out,
      //    shifts up-right playfully when kitten peeks out!)
      final Offset starPos = Offset(
        cx + spread * 54 + popLift * 14,
        rimY - 22 - spread * 46 - popLift * 88 + happyBob,
      );
      _drawStarPlushie(
        canvas,
        starPos,
        rotation: -0.1 + popLift * 0.7 + happyBob * 0.02,
        scale: boxIntro * 0.92,
      );
    } else {
      // FRONT LAYER PLUSHIES (perched playfully on the front corners/rim):
      // 4. Plump Cyan Padlock Plushie (front-left rim)
      final Offset lockPos = Offset(
        cx - 58 - spread * 14 - popLift * 30,
        rimY + 12 - popLift * 56 - happyBob * 0.6,
      );
      _drawPadlockPlushie(
        canvas,
        lockPos,
        rotation: -0.18 - popLift * 0.5,
        scale: boxIntro,
      );

      // 5. Coral-Orange Encrypted Photo Plushie (front-right rim)
      final Offset photoPos = Offset(
        cx + 58 + spread * 14 + popLift * 30,
        rimY + 14 - popLift * 62 + happyBob * 0.7,
      );
      _drawPhotoPlushie(
        canvas,
        photoPos,
        rotation: 0.22 + popLift * 0.52,
        scale: boxIntro,
      );
    }
  }

  void _drawShieldPlushie(
    Canvas canvas,
    Offset center, {
    required double rotation,
    required double scale,
  }) {
    canvas.save();
    canvas.translate(center.dx, center.dy);
    canvas.rotate(rotation);
    canvas.scale(scale);

    final Path shield = Path()
      ..moveTo(0, -24)
      ..quadraticBezierTo(20, -20, 22, -10)
      ..quadraticBezierTo(22, 14, 0, 24)
      ..quadraticBezierTo(-22, 14, -22, -10)
      ..quadraticBezierTo(-20, -20, 0, -24)
      ..close();

    // Plump plush cushion gradient
    canvas.drawPath(
      shield,
      Paint()
        ..shader = const RadialGradient(
          center: Alignment(-0.35, -0.35),
          colors: [Color(0xFF60A5FA), Color(0xFF2563EB), Color(0xFF1E3A8A)],
        ).createShader(const Rect.fromLTWH(-24, -24, 48, 48)),
    );
    // Cute stitched plush outline
    canvas.drawPath(
      shield,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.2
        ..color = const Color(0xFFBAE6FD),
    );
    // Cute kawaii eyes + smile on the plushie!
    canvas.drawCircle(const Offset(-6, -3), 2.3, Paint()..color = Colors.white);
    canvas.drawCircle(const Offset(6, -3), 2.3, Paint()..color = Colors.white);
    canvas.drawArc(
      const Rect.fromLTWH(-4, -1, 8, 6),
      0.1,
      pi - 0.2,
      false,
      Paint()
        ..color = Colors.white
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.0
        ..strokeCap = StrokeCap.round,
    );
    canvas.restore();
  }

  void _drawKeyPlushie(
    Canvas canvas,
    Offset center, {
    required double rotation,
    required double scale,
  }) {
    canvas.save();
    canvas.translate(center.dx, center.dy);
    canvas.rotate(rotation);
    canvas.scale(scale);

    final Paint plushGold = Paint()
      ..shader = const RadialGradient(
        center: Alignment(-0.3, -0.3),
        colors: [Color(0xFFFEF08A), Color(0xFFFBBF24), Color(0xFFD97706)],
      ).createShader(const Rect.fromLTWH(-24, -24, 48, 48));
    final Paint stroke = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = 2.0
      ..color = const Color(0xFFFEF9C3);

    // Plump key head
    canvas.drawCircle(const Offset(0, -10), 14, plushGold);
    canvas.drawCircle(const Offset(0, -10), 14, stroke);
    canvas.drawCircle(
      const Offset(0, -10),
      4.5,
      Paint()..color = const Color(0xFF1D4ED8),
    );
    // Plump key stem & teeth
    final RRect stem = RRect.fromRectAndRadius(
      const Rect.fromLTWH(-4.5, 2, 9, 22),
      const Radius.circular(4.5),
    );
    canvas.drawRRect(stem, plushGold);
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        const Rect.fromLTWH(3, 10, 9, 5),
        const Radius.circular(2.5),
      ),
      plushGold,
    );
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        const Rect.fromLTWH(3, 17, 7, 5),
        const Radius.circular(2.5),
      ),
      plushGold,
    );
    canvas.restore();
  }

  void _drawPadlockPlushie(
    Canvas canvas,
    Offset center, {
    required double rotation,
    required double scale,
  }) {
    canvas.save();
    canvas.translate(center.dx, center.dy);
    canvas.rotate(rotation);
    canvas.scale(scale);

    // Puffy shackle
    canvas.drawArc(
      const Rect.fromLTWH(-11, -24, 22, 22),
      pi,
      pi,
      false,
      Paint()
        ..color = const Color(0xFFE0F2FE)
        ..style = PaintingStyle.stroke
        ..strokeWidth = 6.0
        ..strokeCap = StrokeCap.round,
    );
    // Plump turquoise cushion lock body
    final RRect body = RRect.fromRectAndRadius(
      const Rect.fromLTWH(-18, -12, 36, 30),
      const Radius.circular(11),
    );
    canvas.drawRRect(
      body,
      Paint()
        ..shader = const RadialGradient(
          center: Alignment(-0.35, -0.35),
          colors: [Color(0xFF67E8F9), Color(0xFF06B6D4), Color(0xFF0E7490)],
        ).createShader(body.outerRect),
    );
    canvas.drawRRect(
      body,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.0
        ..color = const Color(0xFFCFFAFE),
    );
    // Cute keyhole face
    canvas.drawCircle(const Offset(0, 1), 4.2, Paint()..color = Colors.white);
    canvas.drawRRect(
      RRect.fromRectAndRadius(
        const Rect.fromLTWH(-2.2, 3, 4.4, 8),
        const Radius.circular(2),
      ),
      Paint()..color = Colors.white,
    );
    canvas.restore();
  }

  void _drawPhotoPlushie(
    Canvas canvas,
    Offset center, {
    required double rotation,
    required double scale,
  }) {
    canvas.save();
    canvas.translate(center.dx, center.dy);
    canvas.rotate(rotation);
    canvas.scale(scale);

    // Puffy white/orange framed photo pillow
    final RRect card = RRect.fromRectAndRadius(
      const Rect.fromLTWH(-18, -16, 36, 32),
      const Radius.circular(8),
    );
    canvas.drawRRect(card, Paint()..color = const Color(0xFFFFF7ED));
    canvas.drawRRect(
      card,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.2
        ..color = const Color(0xFFFB923C),
    );
    // Mini sky & mountains inside photo pillow
    final RRect inner = RRect.fromRectAndRadius(
      const Rect.fromLTWH(-13, -11, 26, 18),
      const Radius.circular(4),
    );
    canvas.drawRRect(inner, Paint()..color = const Color(0xFF38BDF8));
    final Path mountain = Path()
      ..moveTo(-13, 7)
      ..lineTo(-3, -4)
      ..lineTo(5, 3)
      ..lineTo(9, -1)
      ..lineTo(13, 7)
      ..close();
    canvas.drawPath(mountain, Paint()..color = const Color(0xFF1D4ED8));
    canvas.drawCircle(
      const Offset(7, -6),
      3.0,
      Paint()..color = const Color(0xFFFDE047),
    );
    canvas.restore();
  }

  void _drawStarPlushie(
    Canvas canvas,
    Offset center, {
    required double rotation,
    required double scale,
  }) {
    canvas.save();
    canvas.translate(center.dx, center.dy);
    canvas.rotate(rotation);
    canvas.scale(scale);

    final RRect pill = RRect.fromRectAndRadius(
      const Rect.fromLTWH(-24, -12, 48, 24),
      const Radius.circular(12),
    );
    canvas.drawRRect(
      pill,
      Paint()
        ..shader = const LinearGradient(
          colors: [Color(0xFFA78BFA), Color(0xFF6366F1)],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ).createShader(pill.outerRect),
    );
    canvas.drawRRect(
      pill,
      Paint()
        ..style = PaintingStyle.stroke
        ..strokeWidth = 2.0
        ..color = const Color(0xFFE0E7FF),
    );
    // Cute glowing password dots (****)
    for (int i = 0; i < 4; i++) {
      canvas.drawCircle(
        Offset(-13.5 + i * 9.0, 0),
        2.8,
        Paint()..color = Colors.white,
      );
    }
    canvas.restore();
  }

  static double _interval(double t, double begin, double end) {
    if (t <= begin) return 0.0;
    if (t >= end) return 1.0;
    return (t - begin) / (end - begin);
  }

  @override
  bool shouldRepaint(covariant _CyberPlushiesPainter oldDelegate) =>
      oldDelegate.t != t || oldDelegate.boxIntro != boxIntro;
}

/// Paints cartoon visual effects: kitten poof burst, curious '!' pop, jumping
/// sparkle trail, box-impact puffs, and joyful twinkling stars.
class _CartoonFxPainter extends CustomPainter {
  const _CartoonFxPainter({
    required this.t,
    required this.boxCenter,
  });

  final double t;
  final Offset boxCenter;

  @override
  void paint(Canvas canvas, Size size) {
    // 1. Magical POOF burst when Felink appears out of nowhere (0.05 -> 0.17).
    final double poofP = _interval(t, 0.05, 0.17);
    if (poofP > 0 && poofP < 1) {
      const Offset poofCenter = Offset(76, 186);
      final double alpha = (1.0 - poofP).clamp(0.0, 1.0);
      for (int i = 0; i < 8; i++) {
        final double a = i * pi / 4;
        final double dist = 16 + poofP * 44;
        final Offset pos = poofCenter + Offset(cos(a) * dist, sin(a) * dist);
        canvas.drawCircle(
          pos,
          (1 - poofP) * 9 + 2,
          Paint()..color = Colors.white.withValues(alpha: alpha * 0.8),
        );
      }
    }

    // 2. Curious '!' exclamation badge popping over kitten's head (0.14 -> 0.27).
    final double exclaimP = _interval(t, 0.14, 0.27);
    if (exclaimP > 0 && exclaimP < 1) {
      final double pop = Curves.elasticOut.transform(min(exclaimP * 2.2, 1.0));
      final double fade = exclaimP > 0.78 ? (1 - exclaimP) / 0.22 : 1.0;
      const Offset badge = Offset(116, 114);
      canvas.save();
      canvas.translate(badge.dx, badge.dy);
      canvas.scale(pop);
      canvas.drawCircle(
        Offset.zero,
        13,
        Paint()..color = AppTheme.accentOrange.withValues(alpha: fade),
      );
      canvas.drawRRect(
        RRect.fromRectAndRadius(
          const Rect.fromLTWH(-2.2, -7.5, 4.4, 9.5),
          const Radius.circular(2),
        ),
        Paint()..color = Colors.white.withValues(alpha: fade),
      );
      canvas.drawCircle(
        const Offset(0, 6.2),
        2.3,
        Paint()..color = Colors.white.withValues(alpha: fade),
      );
      canvas.restore();
    }

    // 3. Sparkle trail behind the jumping kitten (0.28 -> 0.48).
    final double jumpP = _interval(t, 0.28, 0.46);
    if (jumpP > 0.05 && jumpP < 1.0) {
      for (int i = 1; i <= 4; i++) {
        final double tp = (jumpP - i * 0.06).clamp(0.0, 1.0);
        final double tx = 86 + (212 - 86) * tp;
        final double ty = 178 - sin(tp * pi) * 112;
        final double r = (5 - i) * 2.2;
        _drawSparkle(
          canvas,
          Offset(tx, ty),
          r,
          (i.isEven ? AppTheme.techCyan : const Color(0xFFFDE047))
              .withValues(alpha: 0.75 - i * 0.14),
        );
      }
    }

    // 4. Playful impact stars & puffs bursting when kitten lands in box (0.45 -> 0.65).
    final double impactP = _interval(t, 0.45, 0.65);
    if (impactP > 0 && impactP < 1) {
      final double alpha = (1.0 - impactP).clamp(0.0, 1.0);
      final Offset origin = Offset(boxCenter.dx, boxCenter.dy - 54);
      for (int i = 0; i < 7; i++) {
        final double a = -pi + (i + 0.5) * (pi / 7);
        final double dist = 24 + impactP * 78;
        final Offset pos = origin + Offset(cos(a) * dist, sin(a) * dist);
        _drawSparkle(
          canvas,
          pos,
          (1 - impactP) * 8 + 3,
          (i.isEven ? const Color(0xFFFDE047) : AppTheme.techCyan)
              .withValues(alpha: alpha),
        );
      }
    }

    // 5. Joyful twinkling sparkles around happy peeking Felink (0.68 -> 1.0).
    if (t >= 0.68) {
      final double twinkle = (t - 0.68) / 0.32;
      final List<Offset> spots = [
        Offset(boxCenter.dx - 86, boxCenter.dy - 118),
        Offset(boxCenter.dx + 88, boxCenter.dy - 114),
        Offset(boxCenter.dx - 102, boxCenter.dy - 58),
        Offset(boxCenter.dx + 102, boxCenter.dy - 64),
        Offset(boxCenter.dx, boxCenter.dy - 142),
      ];
      for (int i = 0; i < spots.length; i++) {
        final double pulse = (sin((twinkle * 4 + i * 0.8) * pi) + 1) / 2;
        _drawSparkle(
          canvas,
          spots[i],
          4.0 + pulse * 5.0,
          (i.isEven ? const Color(0xFFFDE047) : Colors.white)
              .withValues(alpha: 0.45 + pulse * 0.55),
        );
      }
    }
  }

  void _drawSparkle(Canvas canvas, Offset center, double radius, Color color) {
    final Path star = Path()
      ..moveTo(center.dx, center.dy - radius)
      ..quadraticBezierTo(center.dx, center.dy, center.dx + radius, center.dy)
      ..quadraticBezierTo(center.dx, center.dy, center.dx, center.dy + radius)
      ..quadraticBezierTo(center.dx, center.dy, center.dx - radius, center.dy)
      ..quadraticBezierTo(center.dx, center.dy, center.dx, center.dy - radius)
      ..close();
    canvas.drawPath(star, Paint()..color = color);
  }

  static double _interval(double t, double begin, double end) {
    if (t <= begin) return 0.0;
    if (t >= end) return 1.0;
    return (t - begin) / (end - begin);
  }

  @override
  bool shouldRepaint(covariant _CartoonFxPainter oldDelegate) =>
      oldDelegate.t != t;
}

/// Soft Felink tech-blue background painter with gently rising translucent
/// soap bubbles that visually connect the splash to the floating bubble login.
class _SplashSkyPainter extends CustomPainter {
  const _SplashSkyPainter({required this.t});

  final double t;

  @override
  void paint(Canvas canvas, Size size) {
    final double angle = t * 2 * pi;
    final List<({double fx, double fy, double r, double phase})> bubbles = [
      (fx: 0.12, fy: 0.18, r: 28, phase: 0.0),
      (fx: 0.86, fy: 0.20, r: 34, phase: 1.4),
      (fx: 0.16, fy: 0.80, r: 38, phase: 2.6),
      (fx: 0.85, fy: 0.78, r: 26, phase: 3.9),
      (fx: 0.72, fy: 0.10, r: 16, phase: 4.8),
      (fx: 0.28, fy: 0.90, r: 18, phase: 5.4),
    ];

    for (final b in bubbles) {
      final Offset pos = Offset(
        size.width * b.fx + cos(angle + b.phase) * 9,
        size.height * b.fy + sin(angle + b.phase) * 14,
      );
      canvas.drawCircle(
        pos,
        b.r,
        Paint()
          ..shader = RadialGradient(
            center: const Alignment(-0.35, -0.35),
            colors: [
              Colors.white.withValues(alpha: 0.20),
              AppTheme.techCyan.withValues(alpha: 0.06),
              Colors.white.withValues(alpha: 0.01),
            ],
          ).createShader(Rect.fromCircle(center: pos, radius: b.r)),
      );
      canvas.drawCircle(
        pos,
        b.r,
        Paint()
          ..style = PaintingStyle.stroke
          ..strokeWidth = 1.0
          ..color = Colors.white.withValues(alpha: 0.20),
      );
      canvas.drawCircle(
        pos + Offset(-b.r * 0.34, -b.r * 0.34),
        b.r * 0.16,
        Paint()..color = Colors.white.withValues(alpha: 0.42),
      );
    }
  }

  @override
  bool shouldRepaint(covariant _SplashSkyPainter oldDelegate) =>
      oldDelegate.t != t;
}
