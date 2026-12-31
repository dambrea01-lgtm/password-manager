import 'package:flutter/material.dart';

/// Visual identity and theme configuration for Felink.
///
/// Harmonizes the Felink orange tabby mascot palette (warm orange accents and
/// soft cream highlights) with glossy cybersecurity tech-blue controls, crisp
/// deep-navy typography, and clear semantic colors in Material 3.
abstract final class AppTheme {
  static const Color background = Color(0xFFF3F7FE);
  static const Color surface = Color(0xFFFFFFFF);
  static const Color border = Color(0xFFDCE7FA);
  static const Color cardBorder = Color(0xFFE0EAFA);

  static const Color navyText = Color(0xFF102448);
  static const Color secondaryText = Color(0xFF5A6B86);
  static const Color mutedText = Color(0xFF7D8FA8);

  /// Tech-blue cybersecurity accent matching Felink's shields and icons.
  static const Color primaryBlue = Color(0xFF2563EB);
  static const Color primaryBlueHover = Color(0xFF1D4ED8);
  static const Color techCyan = Color(0xFF38BDF8);
  static const Color secondaryBlueFill = Color(0xFFEBF2FF);
  static const Color secondaryBlueBorder = Color(0xFFC7DAFD);

  /// Warm tabby-orange accents inspired by the Felink kitten mascot.
  static const Color accentOrange = Color(0xFFF97316);
  static const Color accentOrangeSoft = Color(0xFFFFF4E8);
  static const Color accentOrangeBorder = Color(0xFFFED7AA);
  static const Color selectedOrangeText = Color(0xFF9A3412);

  static const Color dangerRed = Color(0xFFDC2626);
  static const Color dangerBorder = Color(0xFFFECACA);
  static const Color dangerLightFill = Color(0xFFFEF2F2);

  static const Color successGreen = Color(0xFF16A34A);

  /// Builds the global Material 3 [ThemeData] for Felink.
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
            borderRadius: BorderRadius.circular(11),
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
            borderRadius: BorderRadius.circular(11),
          ),
        ),
      ),
      navigationRailTheme: NavigationRailThemeData(
        backgroundColor: surface,
        indicatorColor: secondaryBlueFill,
        selectedIconTheme: const IconThemeData(color: primaryBlue, size: 22),
        unselectedIconTheme:
            const IconThemeData(color: secondaryText, size: 22),
        selectedLabelTextStyle: const TextStyle(
          color: primaryBlue,
          fontWeight: FontWeight.w700,
          fontSize: 12.5,
        ),
        unselectedLabelTextStyle: const TextStyle(
          color: secondaryText,
          fontWeight: FontWeight.w500,
          fontSize: 12.5,
        ),
      ),
      navigationBarTheme: NavigationBarThemeData(
        backgroundColor: surface,
        indicatorColor: secondaryBlueFill,
        iconTheme: WidgetStateProperty.resolveWith((states) {
          if (states.contains(WidgetState.selected)) {
            return const IconThemeData(color: primaryBlue, size: 22);
          }
          return const IconThemeData(color: secondaryText, size: 22);
        }),
        labelTextStyle: WidgetStateProperty.resolveWith((states) {
          if (states.contains(WidgetState.selected)) {
            return const TextStyle(
              color: primaryBlue,
              fontWeight: FontWeight.w700,
              fontSize: 12,
            );
          }
          return const TextStyle(
            color: secondaryText,
            fontWeight: FontWeight.w500,
            fontSize: 12,
          );
        }),
      ),
      inputDecorationTheme: InputDecorationTheme(
        filled: true,
        fillColor: background,
        contentPadding: const EdgeInsets.symmetric(
          horizontal: 14,
          vertical: 13,
        ),
        border: OutlineInputBorder(
          borderRadius: BorderRadius.circular(10),
          borderSide: const BorderSide(color: border),
        ),
        enabledBorder: OutlineInputBorder(
          borderRadius: BorderRadius.circular(10),
          borderSide: const BorderSide(color: Color(0xFFD6E3FA)),
        ),
        focusedBorder: OutlineInputBorder(
          borderRadius: BorderRadius.circular(10),
          borderSide: const BorderSide(color: primaryBlue, width: 1.7),
        ),
        hintStyle: const TextStyle(color: mutedText, fontSize: 14),
        labelStyle: const TextStyle(color: navyText, fontSize: 14),
      ),
      dialogTheme: DialogThemeData(
        backgroundColor: surface,
        surfaceTintColor: Colors.transparent,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(16),
          side: const BorderSide(color: border),
        ),
      ),
    );
  }

  /// Button style for destructive actions such as deleting a vault, credential,
  /// or private image.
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
        borderRadius: BorderRadius.circular(11),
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
