import 'package:flutter/material.dart';

/// Root widget of the Password Manager application.
///
/// This widget defines the global application configuration, including:
/// - Application title.
/// - Material Design theme.
/// - Initial screen.
///
/// It serves as the root of the application's widget tree.
class PasswordManagerApp extends StatelessWidget {
  /// Creates the root application widget.
  ///
  /// The [key] identifies this widget in the Flutter widget tree.
  const PasswordManagerApp({super.key});

  /// Builds the application interface.
  ///
  /// Configures the Material Design environment and defines
  /// the initial screen displayed when the application starts.
  ///
  /// Returns a [MaterialApp] containing the application configuration.
  @override
  Widget build(BuildContext context) {
    // MaterialApp provides the application's navigation,
    // theme configuration, and overall Material Design structure.
    return MaterialApp(
      // Defines the application name.
      title: 'Password Manager',

      // Hides the debug banner displayed during development.
      debugShowCheckedModeBanner: false,

      // Defines the global visual configuration of the application.
      theme: ThemeData(
        // Generates a consistent color scheme based on the
        // selected seed color.
        colorScheme: ColorScheme.fromSeed(
          seedColor: Colors.blueGrey,
        ),

        // Enables Material Design 3 components and styling.
        useMaterial3: true,
      ),

      // Defines the initial screen displayed when the application starts.
      //
      // This is a temporary placeholder that will later be replaced
      // by the main screen from the presentation layer.
      home: const Scaffold(
        body: Center(
          // Displays the initial application name.
          child: Text('Password Manager'),
        ),
      ),
    );
  }
}