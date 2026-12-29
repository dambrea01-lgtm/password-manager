package com.passwordmanager.application.service;

import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.repository.CredentialRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link UpdateCredentialService}.
 *
 * <p>These tests verify that existing credentials can be updated while
 * preserving their original UUID and creation timestamp.</p>
 *
 * <p>The tests also verify input validation, missing credentials and
 * repository failure propagation.</p>
 *
 * <p>A fake repository is used to isolate the application service
 * from persistence implementations.</p>
 */
class UpdateCredentialServiceTest {

    /**
     * Verifies that an existing credential is updated successfully.
     */
    @Test
    void shouldUpdateCredentialWhenIdExists() {

        // Arrange
        FakeCredentialRepository repository = new FakeCredentialRepository();

        UUID credentialId = UUID.randomUUID();
        LocalDateTime createdAt = LocalDateTime.of(
                2025, 1, 10, 12, 30
        );

        Credential existingCredential = new Credential(
                credentialId,
                "GitHub",
                "old-user",
                "old-password",
                "Old notes",
                createdAt
        );

        repository.save(existingCredential);

        UpdateCredentialService service =
                new UpdateCredentialService(repository);

        // Act
        Credential result = service.execute(
                credentialId,
                "GitLab",
                "new-user",
                "new-password",
                "Updated notes"
        );

        // Assert
        assertNotNull(result);
        assertEquals(credentialId, result.getId());
        assertEquals("GitLab", result.getService());
        assertEquals("new-user", result.getUsername());
        assertEquals("new-password", result.getPassword());
        assertEquals("Updated notes", result.getNotes());
        assertEquals(createdAt, result.getCreatedAt());

        assertEquals(1, repository.findAll().size());
        assertEquals(result, repository.findAll().get(0));
    }

    /**
     * Verifies that the repository does not receive a save operation
     * when the requested credential does not exist.
     */
    @Test
    void shouldThrowExceptionWhenCredentialDoesNotExist() {

        // Arrange
        FakeCredentialRepository repository = new FakeCredentialRepository();

        UpdateCredentialService service =
                new UpdateCredentialService(repository);

        UUID nonExistingId = UUID.randomUUID();

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.execute(
                        nonExistingId,
                        "GitHub",
                        "test-user",
                        "fake-password",
                        "Test notes"
                )
        );

        // Assert
        assertEquals(
                "Credential not found: " + nonExistingId,
                exception.getMessage()
        );

        assertEquals(0, repository.getSaveCallCount());
    }

    /**
     * Verifies that a null credential ID is rejected before
     * accessing the repository.
     */
    @Test
    void shouldRejectNullId() {

        // Arrange
        FakeCredentialRepository repository = new FakeCredentialRepository();

        UpdateCredentialService service =
                new UpdateCredentialService(repository);

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.execute(
                        null,
                        "GitHub",
                        "test-user",
                        "fake-password",
                        "Test notes"
                )
        );

        // Assert
        assertEquals(
                "Credential ID cannot be null.",
                exception.getMessage()
        );

        assertEquals(0, repository.getFindByIdCallCount());
        assertEquals(0, repository.getSaveCallCount());
    }

    /**
     * Verifies that the constructor rejects a null repository.
     */
    @Test
    void shouldThrowExceptionWhenRepositoryIsNull() {

        // Arrange
        // No repository is provided.

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new UpdateCredentialService(null)
        );
    }

    /**
     * Verifies that the constructor provides the expected exception
     * message when the repository is null.
     */
    @Test
    void shouldProvideExpectedMessageWhenRepositoryIsNull() {

        // Arrange
        // No repository is provided.

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new UpdateCredentialService(null)
        );

        // Assert
        assertEquals(
                "CredentialRepository cannot be null.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that invalid updated credential data is rejected
     * without modifying the repository.
     */
    @Test
    void shouldNotUpdateCredentialWhenUpdatedDataIsInvalid() {

        // Arrange
        FakeCredentialRepository repository = new FakeCredentialRepository();

        Credential existingCredential = new Credential(
                "GitHub",
                "old-user",
                "old-password",
                "Original notes"
        );

        repository.save(existingCredential);

        UpdateCredentialService service =
                new UpdateCredentialService(repository);

        // Act
        assertThrows(
                IllegalArgumentException.class,
                () -> service.execute(
                        existingCredential.getId(),
                        "GitLab",
                        "new-user",
                        "",
                        "Updated notes"
                )
        );

        // Assert
        assertEquals(1, repository.findAll().size());
        assertEquals(
                existingCredential,
                repository.findAll().get(0)
        );

        assertEquals(1, repository.getSaveCallCount());
    }

    /**
     * Verifies that repository exceptions are propagated when
     * searching for the credential to update.
     */
    @Test
    void shouldPropagateExceptionWhenRepositoryFailsToFindCredential() {

        // Arrange
        UUID credentialId = UUID.randomUUID();

        CredentialRepository repository = new FakeCredentialRepository() {

            @Override
            public Optional<Credential> findById(UUID id) {
                throw new IllegalStateException(
                        "Simulated repository search failure."
                );
            }
        };

        UpdateCredentialService service =
                new UpdateCredentialService(repository);

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.execute(
                        credentialId,
                        "GitHub",
                        "test-user",
                        "fake-password",
                        "Test notes"
                )
        );

        // Assert
        assertEquals(
                "Simulated repository search failure.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that repository exceptions are propagated when
     * saving the updated credential.
     */
    @Test
    void shouldPropagateExceptionWhenRepositoryFailsToSaveUpdatedCredential() {

        // Arrange
        UUID credentialId = UUID.randomUUID();

        Credential existingCredential = new Credential(
                credentialId,
                "GitHub",
                "old-user",
                "old-password",
                "Original notes",
                LocalDateTime.of(2025, 1, 10, 12, 30)
        );

        CredentialRepository repository = new FakeCredentialRepository() {

            @Override
            public Optional<Credential> findById(UUID id) {
                return Optional.of(existingCredential);
            }

            @Override
            public void save(Credential credential) {
                throw new IllegalStateException(
                        "Simulated repository update failure."
                );
            }
        };

        UpdateCredentialService service =
                new UpdateCredentialService(repository);

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.execute(
                        credentialId,
                        "GitLab",
                        "new-user",
                        "new-password",
                        "Updated notes"
                )
        );

        // Assert
        assertEquals(
                "Simulated repository update failure.",
                exception.getMessage()
        );
    }

    /**
     * Fake implementation of CredentialRepository used to isolate
     * the application service during unit testing.
     *
     * <p>This implementation stores credentials in memory and tracks
     * repository calls when required by the tests.</p>
     */
    private static class FakeCredentialRepository
            implements CredentialRepository {

        private final List<Credential> credentials = new ArrayList<>();

        private int saveCallCount;
        private int findByIdCallCount;

        /**
         * Saves a credential or replaces an existing credential
         * with the same UUID.
         *
         * @param credential the credential to save
         */
        @Override
        public void save(Credential credential) {

            saveCallCount++;

            for (int i = 0; i < credentials.size(); i++) {

                if (credentials.get(i).getId().equals(credential.getId())) {
                    credentials.set(i, credential);
                    return;
                }
            }

            credentials.add(credential);
        }

        /**
         * Returns all stored credentials.
         *
         * @return an immutable snapshot of the stored credentials
         */
        @Override
        public List<Credential> findAll() {
            return List.copyOf(credentials);
        }

        /**
         * Searches for a credential using its UUID.
         *
         * @param id the credential identifier
         * @return an optional containing the matching credential,
         *         or an empty optional if it does not exist
         */
        @Override
        public Optional<Credential> findById(UUID id) {

            findByIdCallCount++;

            return credentials.stream()
                    .filter(credential -> credential.getId().equals(id))
                    .findFirst();
        }

        /**
         * Deletes a credential using its UUID.
         *
         * @param id the credential identifier
         */
        @Override
        public void deleteById(UUID id) {
            credentials.removeIf(
                    credential -> credential.getId().equals(id)
            );
        }

        /**
         * Returns the number of save operations.
         *
         * @return the number of save calls
         */
        public int getSaveCallCount() {
            return saveCallCount;
        }

        /**
         * Returns the number of findById operations.
         *
         * @return the number of findById calls
         */
        public int getFindByIdCallCount() {
            return findByIdCallCount;
        }
    }
}