import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/security/master_password_validator.dart';

void main() {
  late MasterPasswordValidator validator;

  setUp(() {
    validator = const MasterPasswordValidator();
  });

  group('MasterPasswordValidator', () {
    group('getValidationErrors', () {
      test('shouldReturnEmptyListWhenPasswordIsValid', () {
        final errors = validator.getValidationErrors('StrongPassword123!');

        expect(errors, isEmpty);
      });

      test('shouldReturnLengthErrorWhenPasswordIsTooShort', () {
        final errors = validator.getValidationErrors('Short123!');

        expect(
          errors,
          contains(
            'Master password must contain at least 16 characters.',
          ),
        );
      });

      test('shouldReturnUppercaseErrorWhenPasswordHasNoUppercaseLetters', () {
        final errors = validator.getValidationErrors('strongpassword123!');

        expect(
          errors,
          contains(
            'Master password must contain at least one uppercase letter (A-Z).',
          ),
        );
      });

      test('shouldReturnLowercaseErrorWhenPasswordHasNoLowercaseLetters', () {
        final errors = validator.getValidationErrors('STRONGPASSWORD123!');

        expect(
          errors,
          contains(
            'Master password must contain at least one lowercase letter (a-z).',
          ),
        );
      });

      test('shouldReturnDigitErrorWhenPasswordHasNoDigits', () {
        final errors = validator.getValidationErrors('StrongPasswordABC!');

        expect(
          errors,
          contains(
            'Master password must contain at least one digit (0-9).',
          ),
        );
      });

      test('shouldReturnSymbolErrorWhenPasswordHasNoSymbols', () {
        final errors = validator.getValidationErrors('StrongPassword123456');

        expect(
          errors,
          contains(
            'Master password must contain at least one symbol '
                '(e.g. @, _, !, #, \$, %, &, *).',
          ),
        );
      });

      test('shouldReturnWhitespaceErrorWhenPasswordStartsWithWhitespace', () {
        final errors =
        validator.getValidationErrors(' StrongPassword123!');

        expect(
          errors,
          contains(
            'Master password must not start or end with whitespace.',
          ),
        );
      });

      test('shouldReturnWhitespaceErrorWhenPasswordEndsWithWhitespace', () {
        final errors =
        validator.getValidationErrors('StrongPassword123! ');

        expect(
          errors,
          contains(
            'Master password must not start or end with whitespace.',
          ),
        );
      });

      test('shouldAllowInternalWhitespace', () {
        final errors =
        validator.getValidationErrors('Strong Password 123!');

        expect(errors, isEmpty);
      });

      test('shouldReturnAllMissingCharacterCategoryErrors', () {
        final errors = validator.getValidationErrors('abcdefghijklmnop');

        expect(
          errors,
          containsAll([
            'Master password must contain at least one uppercase letter (A-Z).',
            'Master password must contain at least one digit (0-9).',
            'Master password must contain at least one symbol '
                '(e.g. @, _, !, #, \$, %, &, *).',
          ]),
        );

        expect(
          errors,
          isNot(
            contains(
              'Master password must contain at least one lowercase letter (a-z).',
            ),
          ),
        );
      });

      test('shouldReturnSingleWhitespaceErrorWhenBothEndsContainWhitespace', () {
        final errors =
        validator.getValidationErrors(' StrongPassword123! ');

        expect(
          errors.where(
                (error) => error ==
                'Master password must not start or end with whitespace.',
          ),
          hasLength(1),
        );
      });

      test('shouldReturnUnmodifiableValidationErrorsList', () {
        final errors = validator.getValidationErrors('weakpassword');

        expect(
              () => errors.add('Unexpected error'),
          throwsUnsupportedError,
        );
      });

      test('shouldClassifyNonAsciiCharactersAsSymbols', () {
        final errors = validator.getValidationErrors('Ábcdefghijklmn123');

        expect(
          errors,
          isNot(
            contains(
              'Master password must contain at least one symbol '
                  '(e.g. @, _, !, #, \$, %, &, *).',
            ),
          ),
        );
      });
    });

    group('validate', () {
      test('shouldNotThrowExceptionWhenPasswordIsValid', () {
        expect(
              () => validator.validate('StrongPassword123!'),
          returnsNormally,
        );
      });

      test('shouldThrowExceptionWhenPasswordIsInvalid', () {
        expect(
              () => validator.validate('weakpassword'),
          throwsA(
            isA<ArgumentError>().having(
                  (error) => error.message,
              'message',
              'Master password must contain at least 16 characters. '
                  'Master password must contain at least one uppercase letter (A-Z). '
                  'Master password must contain at least one digit (0-9). '
                  'Master password must contain at least one symbol '
                  '(e.g. @, _, !, #, \$, %, &, *).',
            ),
          ),
        );
      });

      test('shouldThrowExceptionWhenPasswordStartsAndEndsWithWhitespace', () {
        expect(
              () => validator.validate(' StrongPassword123! '),
          throwsA(isA<ArgumentError>()),
        );
      });
    });
  });
}