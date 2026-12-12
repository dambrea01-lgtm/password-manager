package com.passwordmanager.application.service;

import org.junit.jupiter.api.Test;
import com.passwordmanager.application.service.CreateCredentialService;
import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.repository.CredentialRepository;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;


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

}