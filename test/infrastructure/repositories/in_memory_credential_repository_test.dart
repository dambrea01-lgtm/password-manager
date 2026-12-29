import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/infrastructure/repositories/in_memory_credential_repository.dart';

void main() {
  late InMemoryCredentialRepository repository;

  setUp(() {
    repository = InMemoryCredentialRepository();
  });

  group('InMemoryCredentialRepository', () {
    test('should return an empty list when repository is new', () async {
      final result = await repository.findAll();

      expect(result, isEmpty);
    });

    test('should store a valid credential', () async {
      final credential = Credential(
        service: 'Example Service',
        username: 'test-user',
        password: 'fake-password-123',
        notes: 'Fictitious test credential',
      );

      await repository.save(credential);
      final result = await repository.findAll();

      expect(result, hasLength(1));
      expect(result.first, same(credential));
    });

    test('should preserve insertion order for multiple credentials', () async {
      final first = Credential(
        service: 'Service A',
        username: 'user-a',
        password: 'fake-password-a',
      );
      final second = Credential(
        service: 'Service B',
        username: 'user-b',
        password: 'fake-password-b',
      );
      final third = Credential(
        service: 'Service C',
        username: 'user-c',
        password: 'fake-password-c',
      );

      await repository.save(first);
      await repository.save(second);
      await repository.save(third);

      final result = await repository.findAll();

      expect(result, [first, second, third]);
    });

    test('should return an unmodifiable independent snapshot from findAll',
        () async {
      final first = Credential(
        service: 'Service One',
        username: 'user-1',
        password: 'fake-password-1',
      );
      final second = Credential(
        service: 'Service Two',
        username: 'user-2',
        password: 'fake-password-2',
      );

      await repository.save(first);
      final previousSnapshot = await repository.findAll();

      expect(() => previousSnapshot.add(second), throwsUnsupportedError);

      await repository.save(second);
      final currentSnapshot = await repository.findAll();

      expect(previousSnapshot, [first]);
      expect(currentSnapshot, [first, second]);
    });

    test('should find credential when id exists', () async {
      final credential = Credential(
        service: 'Example Service',
        username: 'test-user',
        password: 'fake-password-123',
      );
      await repository.save(credential);

      final result = await repository.findById(credential.id);

      expect(result, same(credential));
    });

    test('should return null when id does not exist', () async {
      final result = await repository.findById('non-existing-id');

      expect(result, isNull);
    });

    test('should delete credential when id exists', () async {
      final credential = Credential(
        service: 'Example Service',
        username: 'test-user',
        password: 'fake-password-123',
      );
      await repository.save(credential);

      await repository.deleteById(credential.id);

      expect(await repository.findById(credential.id), isNull);
      expect(await repository.findAll(), isEmpty);
    });

    test('should not modify repository when deleting non-existing id',
        () async {
      final credential = Credential(
        service: 'Example Service',
        username: 'test-user',
        password: 'fake-password-123',
      );
      await repository.save(credential);

      await repository.deleteById('unknown-id');

      expect(await repository.findAll(), [credential]);
    });

    test('should preserve insertion order after deleting a credential',
        () async {
      final first = Credential(
        service: 'First Service',
        username: 'first-user',
        password: 'fake-password-123',
      );
      final second = Credential(
        service: 'Second Service',
        username: 'second-user',
        password: 'fake-password-456',
      );
      final third = Credential(
        service: 'Third Service',
        username: 'third-user',
        password: 'fake-password-789',
      );

      await repository.save(first);
      await repository.save(second);
      await repository.save(third);

      await repository.deleteById(second.id);

      expect(await repository.findAll(), [first, third]);
    });

    test('should update existing credential in place when saving same id',
        () async {
      final first = Credential(
        service: 'First Service',
        username: 'first-user',
        password: 'fake-password-123',
      );
      final second = Credential(
        service: 'Second Service',
        username: 'second-user',
        password: 'fake-password-456',
      );
      final third = Credential(
        service: 'Third Service',
        username: 'third-user',
        password: 'fake-password-789',
      );

      await repository.save(first);
      await repository.save(second);
      await repository.save(third);

      final updatedSecond = Credential.restore(
        id: second.id,
        service: 'Updated Second Service',
        username: 'updated-second-user',
        password: 'fake-password-updated',
        notes: 'Updated notes',
        createdAt: second.createdAt,
      );

      await repository.save(updatedSecond);

      final result = await repository.findAll();
      expect(result, [first, updatedSecond, third]);
      expect(result[1].service, 'Updated Second Service');
      expect(result[1].createdAt, second.createdAt);
    });
  });
}
