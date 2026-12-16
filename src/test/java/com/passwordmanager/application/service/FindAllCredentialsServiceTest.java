package com.passwordmanager.application.service;

import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.repository.CredentialRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link FindAllCredentialsService}.
 *
 * <p>These tests verify that the service retrieves all credentials
 * from the repository and correctly handles different repository
 * states and failures.</p>
 *
 * <p>The tests use a fake repository to isolate the application
 * service from persistence implementations.</p>
 */
class FindAllCredentialsServiceTest {

    /**
     * Verifies that all stored credentials are returned.
     */
    @Test
    void shouldReturnAllCredentialsWhenCredentialsExist() {

        // Arrange
        FakeCredentialRepository repository = new FakeCredentialRepository();

        Credential firstCredential = new Credential(
                "GitHub",
                "test-user",
                "fake-password-1",
                "First test credential."
        );

        Credential secondCredential = new Credential(
                "Google",
                "test-user",
                "fake-password-2",
                "Second test credential."
        );

        repository.save(firstCredential);
        repository.save(secondCredential);

        FindAllCredentialsService service =
                new FindAllCredentialsService(repository);

        // Act
        List<Credential> result = service.execute();

        // Assert
        assertEquals(2, result.size());
        assertEquals(firstCredential, result.get(0));
        assertEquals(secondCredential, result.get(1));
    }

    /**
     * Verifies that an empty list is returned when the repository
     * does not contain any credentials.
     */
    @Test
    void shouldReturnEmptyListWhenNoCredentialsExist() {

        // Arrange
        FakeCredentialRepository repository = new FakeCredentialRepository();

        FindAllCredentialsService service =
                new FindAllCredentialsService(repository);

        // Act
        List<Credential> result = service.execute();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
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
                () -> new FindAllCredentialsService(null)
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
                () -> new FindAllCredentialsService(null)
        );

        // Assert
        assertEquals(
                "CredentialRepository cannot be null.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that repository exceptions are propagated to the caller.
     */
    @Test
    void shouldPropagateExceptionWhenRepositoryFailsToFindAllCredentials() {

        // Arrange
        CredentialRepository repository = new CredentialRepository() {

            @Override
            public void save(Credential credential) {
                // Saving is not required for this test.
            }

            @Override
            public List<Credential> findAll() {
                throw new IllegalStateException(
                        "Simulated repository failure."
                );
            }

            @Override
            public Optional<Credential> findById(UUID id) {
                // Searching by ID is not required for this test.
                return Optional.empty();
            }

            @Override
            public void deleteById(UUID id) {
                // Deletion is not required for this test.
            }
        };

        FindAllCredentialsService service =
                new FindAllCredentialsService(repository);

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                service::execute
        );

        // Assert
        assertEquals(
                "Simulated repository failure.",
                exception.getMessage()
        );
    }

    /**
     * Fake implementation of CredentialRepository used to isolate
     * the application service during unit testing.
     *
     * <p>This implementation stores credentials in memory and provides
     * only the behavior required by these tests.</p>
     */
    private static class FakeCredentialRepository
            implements CredentialRepository {

        private final List<Credential> credentials = new ArrayList<>();

        /**
         * Stores a credential in the fake repository.
         *
         * @param credential the credential to store
         */
        @Override
        public void save(Credential credential) {
            credentials.add(credential);
        }

        /**
         * Returns all credentials stored in memory.
         *
         * @return a list containing the stored credentials
         */
        @Override
        public List<Credential> findAll() {
            return List.copyOf(credentials);
        }

        /**
         * Searches for a credential by its UUID.
         *
         * @param id the credential identifier
         * @return an empty optional because this operation is not
         *         required by these tests
         */
        @Override
        public Optional<Credential> findById(UUID id) {
            return Optional.empty();
        }

        /**
         * Deletes a credential by its UUID.
         *
         * <p>This operation is not required by these tests.</p>
         *
         * @param id the credential identifier
         */
        @Override
        public void deleteById(UUID id) {
            // No implementation is required for these tests.
        }
    }
}