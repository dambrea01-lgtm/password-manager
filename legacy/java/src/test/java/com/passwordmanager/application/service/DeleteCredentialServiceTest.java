
package com.passwordmanager.application.service;

import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.repository.CredentialRepository;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link DeleteCredentialService} application service.
 *
 * <p>This test class verifies the behavior of the credential deletion
 * use case and ensures that the application service delegates deletion
 * requests correctly to the repository.</p>
 *
 * <p>The tests cover the following responsibilities:</p>
 *
 * <ul>
 *     <li>Verifying that a credential is deleted using the correct UUID.</li>
 *     <li>Ensuring that the repository receives the deletion request
 *     exactly once.</li>
 *     <li>Checking that null identifiers are rejected before the
 *     repository is called.</li>
 * </ul>
 *
 * <p>A fake repository is used to simulate repository behavior without
 * requiring a real file system or database.</p>
 *
 * <p>Test methods follow the Arrange-Act-Assert (AAA) pattern.</p>
 *
 * @see DeleteCredentialService
 * @see CredentialRepository
 * @see Credential
 */
class DeleteCredentialServiceTest {

    /**
     * Test double that simulates a credential repository.
     *
     * <p>This fake implementation records the UUID received through
     * {@code deleteById()} and counts how many times the method is called.</p>
     *
     * <p>The remaining repository methods provide minimal implementations
     * because they are not required by these tests.</p>
     */
    private static class FakeCredentialRepository
            implements CredentialRepository {

        private UUID deletedCredentialId;
        private int deleteCallCount;

        /**
         * Does nothing because saving credentials is not required
         * by the deletion service tests.
         *
         * @param credential the credential to save
         */
        @Override
        public void save(Credential credential) {
            // Saving is not required by these tests.
        }

        /**
         * Returns an empty list because retrieving all credentials
         * is not required by these tests.
         *
         * @return an empty list of credentials
         */
        @Override
        public List<Credential> findAll() {
            return List.of();
        }

        /**
         * Returns an empty Optional because searching for credentials
         * is not required by these tests.
         *
         * @param id the UUID of the credential to find
         * @return an empty Optional
         */
        @Override
        public Optional<Credential> findById(UUID id) {
            return Optional.empty();
        }

        /**
         * Records the UUID received and increments the invocation counter.
         *
         * @param id the UUID of the credential to delete
         */
        @Override
        public void deleteById(UUID id) {

            this.deletedCredentialId = id;
            this.deleteCallCount++;
        }

        /**
         * Returns the UUID received by the deleteById() method.
         *
         * @return the UUID of the deleted credential
         */
        public UUID getDeletedCredentialId() {
            return deletedCredentialId;
        }

        /**
         * Returns the number of deleteById() invocations.
         *
         * @return the deletion method invocation count
         */
        public int getDeleteCallCount() {
            return deleteCallCount;
        }
    }

    /**
     * Verifies that the service delegates the deletion request
     * to the repository using the correct credential UUID.
     *
     * <p>The test also verifies that the repository's deletion
     * method is called exactly once.</p>
     */
    @Test
    void shouldDeleteCredentialUsingCorrectId() {

        // Arrange:
        // Generate a UUID and prepare the fake repository.
        UUID credentialId = UUID.randomUUID();

        FakeCredentialRepository repository =
                new FakeCredentialRepository();

        DeleteCredentialService deleteCredentialService =
                new DeleteCredentialService(repository);

        // Act:
        // Execute the credential deletion use case.
        deleteCredentialService.execute(credentialId);

        // Assert:
        // Verify that the repository received the expected UUID.
        assertEquals(
                credentialId,
                repository.getDeletedCredentialId()
        );

        // Verify that deleteById() was called exactly once.
        assertEquals(1, repository.getDeleteCallCount());
    }

    /**
     * Verifies that the service rejects a null UUID.
     *
     * <p>A null identifier is invalid and must be rejected
     * before the repository receives a deletion request.</p>
     */
    @Test
    void shouldRejectNullId() {

        // Arrange:
        // Prepare the fake repository and the application service.
        FakeCredentialRepository repository =
                new FakeCredentialRepository();

        DeleteCredentialService deleteCredentialService =
                new DeleteCredentialService(repository);

        // Act & Assert:
        // Verify that executing the service with a null UUID
        // throws an IllegalArgumentException.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> deleteCredentialService.execute(null)
        );

        // Verify that the exception contains the expected message.
        assertEquals(
                "Credential ID cannot be null.",
                exception.getMessage()
        );

        // Verify that the repository was never called.
        assertEquals(0, repository.getDeleteCallCount());

        // Verify that no UUID was passed to the repository.
        assertNull(repository.getDeletedCredentialId());
    }


    /**
     * Verifies that the service propagates exceptions thrown
     * by the repository during credential deletion.
     *
     * <p>The application service must not silently ignore
     * persistence errors because the caller needs to know
     * whether the deletion operation failed.</p>
     */
    @Test
    void shouldPropagateExceptionWhenRepositoryFailsToDelete() {

        // Arrange:
        // Create a repository that simulates a deletion failure.
        CredentialRepository repository = new CredentialRepository() {

            @Override
            public void save(Credential credential) {
                // Saving is not required by this test.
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
                throw new IllegalStateException(
                        "Simulated repository deletion failure."
                );
            }
        };

        DeleteCredentialService deleteCredentialService =
                new DeleteCredentialService(repository);

        UUID credentialId = UUID.randomUUID();

        // Act:
        // Execute the deletion operation and capture the exception.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> deleteCredentialService.execute(credentialId)
        );

        // Assert:
        // Verify that the original exception message is preserved.
        assertEquals(
                "Simulated repository deletion failure.",
                exception.getMessage()
        );
    }

}
