import 'package:flutter/material.dart';

/// Visual identity and theme configuration for Password Manager.
///
/// Carries forward the v0.2.0 palette (deep navy, primary blue, subtle
/// light-blue surfaces, orange accents, and clear semantic colors) into
/// a responsive Material 3 Flutter theme.
abstract final class AppTheme {
  static const Color background = Color(0xFFF4F7FC);
  static const Color surface = Color(0xFFFFFFFF);
  static const Color border = Color(0xFFE3EAF5);
  static const Color cardBorder = Color(0xFFE5ECF6);

  static const Color navyText = Color(0xFF0B2454);
  static const Color secondaryText = Color(0xFF64748B);
  static const Color mutedText = Color(0xFF8492A6);

  static const Color primaryBlue = Color(0xFF1554C0);
  static const Color primaryBlueHover = Color(0xFF10449F);
  static const Color secondaryBlueFill = Color(0xFFDCE8FA);
  static const Color secondaryBlueBorder = Color(0xFFC6D8F4);

  static const Color accentOrange = Color(0xFFF28C28);
  static const Color selectedOrangeText = Color(0xFF8C3B08);

  static const Color dangerRed = Color(0xFFC62828);
  static const Color dangerBorder = Color(0xFFE7B8B8);
  static const Color dangerLightFill = Color(0xFFFFF1F1);

  static const Color successGreen = Color(0xFF2E7D32);

  /// Builds the global Material 3 [ThemeData] for the application.
  static ThemeData lightTheme() {
    final ColorScheme colorScheme = ColorScheme.fromSeed(
      seedColor: primaryBlue,
      primary: primaryBlue,
      secondary: accentOrange,
      error: dangerRed,
      surface: surface,
    );

    return ThemeData(
      useMaterial3: true,
      colorScheme: colorScheme,
      scaffoldBackgroundColor: background,
      appBarTheme: const AppBarTheme(
        backgroundColor: surface,
        foregroundColor: navyText,
        elevation: 0,
        surfaceTintColor: Colors.transparent,
      ),
      elevatedButtonTheme: ElevatedButtonThemeData(
        style: ElevatedButton.styleFrom(
          backgroundColor: primaryBlue,
          foregroundColor: Colors.white,
          disabledBackgroundColor: primaryBlue.withValues(alpha: 0.45),
          disabledForegroundColor: Colors.white.withValues(alpha: 0.85),
          padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 14),
          textStyle: const TextStyle(
            fontSize: 14,
            fontWeight: FontWeight.w600,
          ),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(9),
          ),
          elevation: 0,
        ),
      ),
      outlinedButtonTheme: OutlinedButtonThemeData(
        style: OutlinedButton.styleFrom(
          foregroundColor: primaryBlue,
          backgroundColor: secondaryBlueFill,
          side: const BorderSide(color: secondaryBlueBorder),
          padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 14),
          textStyle: const TextStyle(
            fontSize: 14,
            fontWeight: FontWeight.w600,
          ),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(9),
          ),
        ),
      ),
      inputDecorationTheme: InputDecorationTheme(
        filled: true,
        fillColor: background,
        contentPadding: const EdgeInsets.symmetric(
          horizontal: 14,
          vertical: 13,
        ),
        border: OutlineInputBorder(
          borderRadius: BorderRadius.circular(9),
          borderSide: const BorderSide(color: border),
        ),
        enabledBorder: OutlineInputBorder(
          borderRadius: BorderRadius.circular(9),
          borderSide: const BorderSide(color: Color(0xFFDCE5F2)),
        ),
        focusedBorder: OutlineInputBorder(
          borderRadius: BorderRadius.circular(9),
          borderSide: const BorderSide(color: primaryBlue, width: 1.6),
        ),
        hintStyle: const TextStyle(color: mutedText, fontSize: 14),
        labelStyle: const TextStyle(color: navyText, fontSize: 14),
      ),
      dialogTheme: DialogThemeData(
        backgroundColor: surface,
        surfaceTintColor: Colors.transparent,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(14),
          side: const BorderSide(color: border),
        ),
      ),
    );
  }

  /// Button style for destructive actions such as deleting a vault or credential.
  static ButtonStyle dangerButtonStyle() {
    return OutlinedButton.styleFrom(
      foregroundColor: dangerRed,
      backgroundColor: surface,
      side: const BorderSide(color: dangerBorder),
      padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 14),
      textStyle: const TextStyle(
        fontSize: 14,
        fontWeight: FontWeight.w600,
      ),
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(9),
      ),
    ).copyWith(
      overlayColor: WidgetStateProperty.resolveWith((states) {
        if (states.contains(WidgetState.hovered) ||
            states.contains(WidgetState.pressed)) {
          return dangerLightFill;
        }
        return null;
      }),
    );
  }
}
