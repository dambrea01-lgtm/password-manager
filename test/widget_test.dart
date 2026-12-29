import 'package:flutter_test/flutter_test.dart';

import 'package:password_manager/app.dart';

/// Widget tests for the Password Manager application.
void main() {
  /// Verifies that the application starts successfully
  /// and displays its initial screen.
  testWidgets('should display the application name', (WidgetTester tester) async {
    // Arrange: Build the root application widget.
    await tester.pumpWidget(const PasswordManagerApp());

    // Act: Find the application name displayed on the screen.
    final titleFinder = find.text('Password Manager');

    // Assert: Verify that the application name is visible.
    expect(titleFinder, findsOneWidget);
  });
}