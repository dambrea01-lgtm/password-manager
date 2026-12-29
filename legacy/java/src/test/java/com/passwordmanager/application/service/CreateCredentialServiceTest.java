package com.passwordmanager.application.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.passwordmanager.application.service.CreateCredentialService;

import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.repository.CredentialRepository;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


/**
 * Unit tests for the {@link CreateCredentialService} application service.
 *
 * <p>This test class verifies the behavior of the credential creation
 * use case and ensures that the application service interacts correctly
 * with its dependencies.</p>
 *
 * <p>The tests focus on the following responsibilities:</p>
 *
 * <ul>
 *     <li>Verifying that a credential is created with the expected data.</li>
 *     <li>Ensuring that the repository receives the created credential
 *     through its {@code save()} method.</li>
 *     <li>Checking that the service returns the created credential
 *     after successful execution.</li>
 *     <li>Verifying that invalid input data causes the expected exception
 *     and prevents the repository from being called.</li>
 * </ul>
 *
 * <p>These tests use a test double that implements
 * {@link CredentialRepository} to simulate repository behavior without
 * requiring a real persistence mechanism.</p>
 *
 * <p>Test methods follow the Arrange-Act-Assert (AAA) pattern:</p>
 *
 * <ul>
 *     <li><b>Arrange:</b> Prepare the test data and required dependencies.</li>
 *     <li><b>Act:</b> Execute the application service behavior being tested.</li>
 *     <li><b>Assert:</b> Verify the expected result and interactions
 *     with the repository.</li>
 * </ul>
 *
 * <p>This approach keeps tests independent from file systems or databases,
 * making them easier to execute, understand and maintain.</p>
 *
 * @see CreateCredentialService
 * @see CredentialRepository
 * @see Credential
 */
class CreateCredentialServiceTest {


    /**
     * Test double that simulates a credential repository.
     *
     * <p>This implementation stores the last credential received through
     * the {@code save()} method and keeps track of how many times the method
     * has been called.</p>
     *
     * <p>It allows unit tests to verify repository interactions without
     * accessing a real file system or database.</p>
     */
    private static class FakeCredentialRepository implements CredentialRepository{

        private Credential savedCredential;
        private int saveCallCount;

        /**
         * Stores the received credential and records the method invocation.
         *
         * @param credential the credential received from the application service
         */
        @Override
        public void save(Credential credential) {
            this.savedCredential = credential;
            this.saveCallCount++;
        }

        /**
         * Returns an empty list because this test repository
         * does not need to retrieve credentials.
         *
         * @return an empty list of credentials
         */
        @Override
        public List<Credential> findAll() {
            return List.of();
        }

        /**
         * Returns an empty result because this test repository
         * does not need to search for individual credentials.
         *
         * @param id the UUID of the credential to find
         * @return an empty Optional
         */
        @Override
        public Optional<Credential> findById(UUID id) {

            // This fake repository does not implement credential searching.
            // Returning Optional.empty() is sufficient for these tests.
            return Optional.empty();
        }

        /**
         * Does nothing because deletion is not required by these tests.
         *
         * @param id the UUID of the credential to delete
         */
        @Override
        public void deleteById(UUID id) {

            // Deletion is intentionally not implemented in this test double.
            // The tests for CreateCredentialService only verify credential creation.
        }

        /**
         * Returns the last credential received by the repository.
         *
         * @return the saved credential, or {@code null} if none was received
         */
        public Credential getSavedCredential() {
            return savedCredential;
        }

        /**
         * Returns the number of times the {@code save()} method was called.
         *
         * @return the number of save method invocations
         */
        public int getSaveCallCount() {
            return saveCallCount;
        }
    }


    /**
     * Verifies that the application service creates a credential,
     * delegates its persistence to the repository and returns the created object.
     *
     * <p>This test follows the Arrange-Act-Assert (AAA) pattern:</p>
     *
     * <ul>
     *     <li><b>Arrange:</b> Prepare valid credential data, create a fake
     *     repository and inject it into the application service.</li>
     *
     *     <li><b>Act:</b> Execute the service with the prepared credential data.</li>
     *
     *     <li><b>Assert:</b> Verify that the returned credential contains
     *     the expected values, that the repository received the same object
     *     and that {@code save()} was called exactly once.</li>
     * </ul>
     *
     * @see CreateCredentialService#execute(String, String, String, String)
     */
    @Test
    void shouldCreateCredentialAndSaveItToRepository() {

        // Arrange
        String service = "GitHub";
        String username = "test-user";
        String password = "TestPassword123!";
        String notes = "Test account";

        FakeCredentialRepository repository = new FakeCredentialRepository();

        CreateCredentialService createCredentialService =
                new CreateCredentialService(repository);

        // Act
        Credential result = createCredentialService.execute(
                service,
                username,
                password,
                notes
        );

        // Assert
        // Verify that the application service returned a non-null credential.
        assertNotNull(result);

        // Verify that the credential contains the expected service name.
        assertEquals(service, result.getService());

        // Verify that the credential contains the expected username.
        assertEquals(username, result.getUsername());

        // Verify that the credential contains the expected password.
        assertEquals(password, result.getPassword());

        // Verify that the credential contains the expected notes.
        assertEquals(notes, result.getNotes());

        // Verify that the repository received exactly the same object
        // returned by the application service.
        assertSame(result, repository.getSavedCredential());

        // Verify that the repository's save() method was called exactly once.
        assertEquals(1, repository.getSaveCallCount());
    }


    /**
     * Verifies that invalid service values are rejected by the application service.
     *
     * <p>The test uses a parameterized approach to check null, empty and
     * whitespace-only values.</p>
     *
     * <p>It also verifies that the repository is not called when credential
     * validation fails.</p>
     *
     * @param service the service value to validate
     */
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void shouldRejectInvalidServiceWithoutSaving(String service) {

        // Arrange
        String username = "test-user";
        String password = "TestPassword123!";

        FakeCredentialRepository repository = new FakeCredentialRepository();

        CreateCredentialService createCredentialService =
                new CreateCredentialService(repository);

        // Act & Assert

        // Verify that invalid service data causes an IllegalArgumentException.
        assertThrows(
                IllegalArgumentException.class,
                () -> createCredentialService.execute(
                        service,
                        username,
                        password,
                        null
                )
        );

        // Verify that the repository was not called because validation failed.
        assertEquals(0, repository.getSaveCallCount());
    }

    /**
     * Verifies that invalid username values are rejected by the application service.
     *
     * <p>The parameterized test checks null, empty and whitespace-only values.
     * It also ensures that the repository is not called when validation fails.</p>
     *
     * @param username the username value to validate
     */
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void shouldRejectInvalidUsernameWithoutSaving(String username) {

        // Arrange
        String service = "GitHub";
        String password = "TestPassword123!";

        FakeCredentialRepository repository = new FakeCredentialRepository();

        CreateCredentialService createCredentialService =
                new CreateCredentialService(repository);

        // Act & Assert

        // Verify that invalid username data causes an IllegalArgumentException.
        assertThrows(
                IllegalArgumentException.class,
                () -> createCredentialService.execute(
                        service,
                        username,
                        password,
                        null
                )
        );

        // Verify that the repository was not called because validation failed.
        assertEquals(0, repository.getSaveCallCount());
    }

    /**
     * Verifies that invalid password values are rejected by the application service.
     *
     * <p>The parameterized test checks null, empty and whitespace-only values.
     * It also ensures that the repository is not called when validation fails.</p>
     *
     * @param password the password value to validate
     */
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void shouldRejectInvalidPasswordWithoutSaving(String password) {

        // Arrange
        String service = "GitHub";
        String username = "test-user";

        FakeCredentialRepository repository = new FakeCredentialRepository();

        CreateCredentialService createCredentialService =
                new CreateCredentialService(repository);

        // Act & Assert

        // Verify that invalid password data causes an IllegalArgumentException.
        assertThrows(
                IllegalArgumentException.class,
                () -> createCredentialService.execute(
                        service,
                        username,
                        password,
                        null
                )
        );

        // Verify that the repository was not called because validation failed.
        assertEquals(0, repository.getSaveCallCount());
    }

    /**
     * Verifies that the application service cannot be instantiated
     * with a null repository dependency.
     *
     * <p>This test ensures that the constructor validates its required
     * dependency and throws an IllegalArgumentException when no repository
     * implementation is provided.</p>
     *
     * <p>The test follows the Arrange-Act-Assert (AAA) pattern:</p>
     *
     * <ul>
     *     <li><b>Arrange:</b> Prepare a null repository reference.</li>
     *     <li><b>Act:</b> Attempt to create the application service.</li>
     *     <li><b>Assert:</b> Verify that the expected exception is thrown.</li>
     * </ul>
     */
    @Test
    void shouldThrowExceptionWhenRepositoryIsNull() {

        // Arrange
        CredentialRepository repository = null;

        // Act & Assert

        // Verify that the constructor rejects a null repository dependency.
        assertThrows(
                IllegalArgumentException.class,
                () -> new CreateCredentialService(repository)
        );
    }

    /**
     * Verifies that the constructor provides the expected error message
     * when a null repository dependency is supplied.
     *
     * <p>This test checks both the exception type and its message to ensure
     * that the constructor communicates the validation failure clearly.</p>
     */
    @Test
    void shouldProvideExpectedMessageWhenRepositoryIsNull() {

        // Arrange
        String expectedMessage = "CredentialRepository cannot be null.";

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new CreateCredentialService(null)
        );

        // Assert

        // Verify that the exception contains the expected validation message.
        assertEquals(expectedMessage, exception.getMessage());
    }

    /**
     * Verifies that a credential can be created successfully
     * when the optional notes field is null.
     *
     * <p>The notes field is optional and must not prevent
     * credential creation when no additional information
     * is provided.</p>
     */
    @Test
    void shouldCreateCredentialWhenNotesAreNull() {

        // Arrange:
        // Prepare valid required fields and a null optional notes field.
        String service = "GitHub";
        String username = "test-user";
        String password = "fake-password-123";
        String notes = null;

        FakeCredentialRepository repository =
                new FakeCredentialRepository();

        CreateCredentialService createCredentialService =
                new CreateCredentialService(repository);

        // Act:
        // Execute the credential creation use case.
        Credential result = createCredentialService.execute(
                service,
                username,
                password,
                notes
        );

        // Assert:
        // Verify that the credential was created successfully.
        assertNotNull(result);

        // Verify that the optional notes field remains null.
        assertNull(result.getNotes());

        // Verify that the repository received the created credential.
        assertSame(result, repository.getSavedCredential());

        // Verify that the repository was called exactly once.
        assertEquals(1, repository.getSaveCallCount());
    }

    /**
     * Verifies that a credential can be created successfully
     * when the optional notes field is an empty string.
     *
     * <p>An empty notes field must not prevent credential
     * creation because notes are optional.</p>
     */
    @Test
    void shouldCreateCredentialWhenNotesAreEmpty() {

        // Arrange:
        // Prepare valid required fields and an empty optional notes field.
        String service = "GitHub";
        String username = "test-user";
        String password = "fake-password-123";
        String notes = "";

        FakeCredentialRepository repository =
                new FakeCredentialRepository();

        CreateCredentialService createCredentialService =
                new CreateCredentialService(repository);

        // Act:
        // Execute the credential creation use case.
        Credential result = createCredentialService.execute(
                service,
                username,
                password,
                notes
        );

        // Assert:
        // Verify that the credential was created successfully.
        assertNotNull(result);

        // Verify that the optional notes field remains an empty string.
        assertEquals("", result.getNotes());

        // Verify that the repository received the created credential.
        assertSame(result, repository.getSavedCredential());

        // Verify that the repository was called exactly once.
        assertEquals(1, repository.getSaveCallCount());
    }

    /**
     * Verifies that the service propagates the exception
     * when the repository fails to save a credential.
     *
     * <p>The service must not silently ignore persistence
     * errors because the caller needs to know whether
     * the credential was successfully stored.</p>
     *
     * <p>The test also verifies that the repository's save()
     * method is invoked exactly once.</p>
     */
    @Test
    void shouldPropagateExceptionWhenRepositoryFailsToSave() {

        // Arrange:
        // Track how many times the repository's save() method is called.
        int[] saveCallCount = {0};

        // Create a repository that simulates a persistence failure.
        CredentialRepository repository = new CredentialRepository() {

            @Override
            public void save(Credential credential) {
                saveCallCount[0]++;

                throw new IllegalStateException(
                        "Simulated repository failure."
                );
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
                // No operation is required for this test.
            }
        };

        CreateCredentialService createCredentialService =
                new CreateCredentialService(repository);

        // Act:
        // Execute the service and capture the propagated exception.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> createCredentialService.execute(
                        "GitHub",
                        "test-user",
                        "fake-password-123",
                        "Test notes"
                )
        );

        // Assert:
        // Verify that the original exception message is preserved.
        assertEquals(
                "Simulated repository failure.",
                exception.getMessage()
        );

        // Verify that save() was invoked exactly once.
        assertEquals(1, saveCallCount[0]);
    }
}