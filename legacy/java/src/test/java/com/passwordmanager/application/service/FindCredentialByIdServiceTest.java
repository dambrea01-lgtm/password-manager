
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
 * Unit tests for {@link FindCredentialByIdService}.
 *
 * <p>These tests verify that the application service correctly retrieves
 * credentials using their unique identifiers.</p>
 *
 * <p>A fake implementation of {@link CredentialRepository} is used to
 * isolate the service from the actual persistence layer. This allows
 * the tests to focus exclusively on the service's behavior.</p>
 */
class FindCredentialByIdServiceTest {

    /**
     * Verifies that the service returns the expected credential when
     * the requested identifier exists in the repository.
     *
     * <p>The test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Create a credential and a fake repository
     *     containing that credential.</li>
     *     <li>Act: Execute the service using the credential's identifier.</li>
     *     <li>Assert: Verify that the returned Optional contains
     *     the expected credential.</li>
     * </ul>
     */
    @Test
    void shouldReturnCredentialWhenIdExists() {

        // Arrange

        // Generate a unique identifier that will be used to locate
        // the credential throughout this test.
        UUID credentialId = UUID.randomUUID();

        // Create a credential using the constructor intended for
        // reconstructing existing credentials with their original ID
        // and creation timestamp.
        Credential expectedCredential = new Credential(
                credentialId,
                "GitHub",
                "test-user",
                "fake-password",
                "Development account",
                LocalDateTime.now()
        );

        // Create a fake repository containing the credential.
        // This repository replaces the real persistence implementation
        // so that the test does not need to access files or databases.
        CredentialRepository repository = new CredentialRepository() {

            // Store the test credential in an internal list.
            // The list simulates the data managed by a repository.
            private final List<Credential> credentials =
                    new ArrayList<>(List.of(expectedCredential));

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
             * Returns an immutable snapshot of all stored credentials.
             *
             * @return an immutable list containing the stored credentials
             */
            @Override
            public List<Credential> findAll() {
                return List.copyOf(credentials);
            }

            /**
             * Searches for a credential using its unique identifier.
             *
             * @param id the identifier of the credential to find
             * @return an Optional containing the matching credential,
             *         or an empty Optional if no match exists
             */
            @Override
            public Optional<Credential> findById(UUID id) {

                // Search the internal list and return the first credential
                // whose identifier matches the requested identifier.
                return credentials.stream()
                        .filter(credential ->
                                credential.getId().equals(id))
                        .findFirst();
            }

            /**
             * Removes all credentials matching the specified identifier.
             *
             * @param id the identifier of the credentials to remove
             */
            @Override
            public void deleteById(UUID id) {

                // Remove every credential whose identifier matches
                // the supplied value.
                credentials.removeIf(
                        credential -> credential.getId().equals(id)
                );
            }
        };

        // Inject the fake repository into the application service.
        // This ensures that the service uses our controlled test data.
        FindCredentialByIdService service =
                new FindCredentialByIdService(repository);

        // Act

        // Execute the service using the identifier of the credential
        // stored in the fake repository.
        Optional<Credential> result = service.execute(credentialId);

        // Assert

        // Verify that the result contains a credential.
        assertTrue(
                result.isPresent(),
                "The result should contain the requested credential."
        );

        // Verify that the returned credential is the expected object.
        assertEquals(
                expectedCredential,
                result.get(),
                "The returned credential should match the expected credential."
        );

        // Verify explicitly that the returned credential has the
        // requested identifier.
        assertEquals(
                credentialId,
                result.get().getId(),
                "The returned credential should have the requested ID."
        );
    }


    /**
     * Verifies that the service returns an empty Optional when the
     * requested identifier does not exist in the repository.
     *
     * <p>The test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Create a fake repository containing no credentials.</li>
     *     <li>Act: Search for a credential using an identifier that does not exist.</li>
     *     <li>Assert: Verify that the returned Optional is empty.</li>
     * </ul>
     */
    @Test
    void shouldReturnEmptyOptionalWhenIdDoesNotExist() {

        // Arrange

        // Generate an identifier that will not be present in the repository.
        UUID nonExistingId = UUID.randomUUID();

        // Create a fake repository with an empty credential list.
        // Since no credentials are stored, every search must return empty.
        CredentialRepository repository = new CredentialRepository() {

            /**
             * Does nothing because this test does not require saving credentials.
             *
             * @param credential the credential that would be stored
             */
            @Override
            public void save(Credential credential) {
                // No implementation is needed for this test.
            }

            /**
             * Returns an empty list because the fake repository contains no credentials.
             *
             * @return an empty immutable list
             */
            @Override
            public List<Credential> findAll() {
                return List.of();
            }

            /**
             * Searches for a credential by its identifier.
             *
             * @param id the identifier to search for
             * @return an empty Optional because no credentials are stored
             */
            @Override
            public Optional<Credential> findById(UUID id) {
                return Optional.empty();
            }

            /**
             * Does nothing because there are no credentials to delete.
             *
             * @param id the identifier of the credential to delete
             */
            @Override
            public void deleteById(UUID id) {
                // No implementation is needed for this test.
            }
        };

        // Inject the fake repository into the service.
        FindCredentialByIdService service =
                new FindCredentialByIdService(repository);

        // Act

        // Execute the search using an identifier that does not exist.
        Optional<Credential> result = service.execute(nonExistingId);

        // Assert

        // Verify that the result is empty instead of containing a credential.
        assertTrue(
                result.isEmpty(),
                "The result should be empty when the credential does not exist."
        );
    }


    /**
     * Verifies that the service rejects a null credential identifier.
     *
     * <p>A null identifier is invalid because the repository requires
     * a valid UUID to perform a credential search.</p>
     *
     * <p>The test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Create a fake repository and the application service.</li>
     *     <li>Act: Execute the service with a null identifier.</li>
     *     <li>Assert: Verify that an IllegalArgumentException is thrown.</li>
     * </ul>
     */
    @Test
    void shouldRejectNullId() {

        // Arrange

        // Create a fake repository that does not contain any credentials.
        CredentialRepository repository = new CredentialRepository() {

            @Override
            public void save(Credential credential) {
                // No implementation is needed for this test.
            }

            @Override
            public List<Credential> findAll() {
                return List.of();
            }

            @Override
            public Optional<Credential> findById(UUID id) {
                return Optional.empty();
            }

            @Override
            public void deleteById(UUID id) {
                // No implementation is needed for this test.
            }
        };

        // Inject the fake repository into the application service.
        FindCredentialByIdService service =
                new FindCredentialByIdService(repository);

        // Act and Assert

        // Execute the service with a null identifier and verify
        // that the expected exception is thrown.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.execute(null)
        );

        // Verify that the exception contains the expected error message.
        assertEquals(
                "Credential ID cannot be null.",
                exception.getMessage(),
                "The exception should explain that the credential ID cannot be null."
        );
    }


    /**
     * Verifies that the service propagates exceptions thrown by the repository.
     *
     * <p>The application service should not silently ignore persistence errors
     * or transform them into empty search results. The original exception
     * must reach the caller.</p>
     *
     * <p>The test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Create a fake repository that throws an exception
     *     whenever a credential search is performed.</li>
     *     <li>Act: Execute the service using a valid identifier.</li>
     *     <li>Assert: Verify that the original exception is propagated
     *     with its expected message.</li>
     * </ul>
     */
    @Test
    void shouldPropagateExceptionWhenRepositoryFailsToFindCredential() {

        // Arrange

        // Generate a valid identifier to ensure that the test focuses
        // on repository failure rather than input validation.
        UUID credentialId = UUID.randomUUID();

        // Define the expected error message produced by the fake repository.
        String expectedMessage = "Simulated repository search failure.";

        // Create a fake repository that simulates a persistence failure.
        CredentialRepository repository = new CredentialRepository() {

            @Override
            public void save(Credential credential) {
                // No implementation is needed for this test.
            }

            @Override
            public List<Credential> findAll() {
                return List.of();
            }

            @Override
            public Optional<Credential> findById(UUID id) {

                // Simulate a repository failure during the search operation.
                throw new IllegalStateException(expectedMessage);
            }

            @Override
            public void deleteById(UUID id) {
                // No implementation is needed for this test.
            }
        };

        // Inject the fake repository into the application service.
        FindCredentialByIdService service =
                new FindCredentialByIdService(repository);

        // Act and Assert

        // Execute the service and verify that the repository exception
        // is propagated without being swallowed or replaced.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.execute(credentialId)
        );

        // Verify that the original exception message is preserved.
        assertEquals(
                expectedMessage,
                exception.getMessage(),
                "The service should preserve the original repository exception message."
        );
    }


    /**
     * Verifies that the repository is not accessed when the supplied
     * credential identifier is null.
     *
     * <p>Input validation must happen before delegating the search
     * operation to the repository.</p>
     *
     * <p>The test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Create a fake repository that counts search calls.</li>
     *     <li>Act: Execute the service with a null identifier.</li>
     *     <li>Assert: Verify that an exception is thrown and that
     *     the repository was never accessed.</li>
     * </ul>
     */
    @Test
    void shouldNotSearchRepositoryWhenIdIsNull() {

        // Arrange

        // Track how many times the repository search method is called.
        int[] findByIdCallCount = {0};

        // Create a fake repository that records search operations.
        CredentialRepository repository = new CredentialRepository() {

            @Override
            public void save(Credential credential) {
                // No implementation is needed for this test.
            }

            @Override
            public List<Credential> findAll() {
                return List.of();
            }

            @Override
            public Optional<Credential> findById(UUID id) {

                // Increment the counter whenever a search is attempted.
                findByIdCallCount[0]++;

                return Optional.empty();
            }

            @Override
            public void deleteById(UUID id) {
                // No implementation is needed for this test.
            }
        };

        // Inject the fake repository into the service.
        FindCredentialByIdService service =
                new FindCredentialByIdService(repository);

        // Act

        // Execute the service with a null identifier.
        assertThrows(
                IllegalArgumentException.class,
                () -> service.execute(null)
        );

        // Assert

        // Verify that the repository was never consulted.
        assertEquals(
                0,
                findByIdCallCount[0],
                "The repository should not be searched when the ID is null."
        );
    }




}
