package com.passwordmanager.domain.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;


/**
 * Unit tests for the {@link Credential} entity.
 *
 * <p>These tests verify the creation, data integrity and validation rules
 * of the Credential entity.</p>
 *
 * <p>Test methods follow the Arrange-Act-Assert (AAA) pattern, a common
 * testing structure that divides each test into three distinct phases:</p>
 *
 * <ul>
 *     <li><b>Arrange:</b> Prepare the test data, objects and initial
 *     conditions required to execute the test.</li>
 *
 *     <li><b>Act:</b> Execute the specific method or behavior being tested.</li>
 *
 *     <li><b>Assert:</b> Verify that the actual result matches the expected
 *     result using assertions provided by JUnit.</li>
 * </ul>
 *
 * <p>This structure improves test readability, maintainability and
 * separation of responsibilities within each test method.</p>
 *
 * @see Credential
 */
class CredentialTest {

    /**
     * Verifies that a Credential can be created with valid data
     * and that all provided values are correctly stored.
     *
     * <p>This test follows the Arrange-Act-Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Prepare valid credential data.</li>
     *     <li>Act: Create a new Credential instance.</li>
     *     <li>Assert: Verify that all fields contain the expected values.</li>
     * </ul>
     */
    @Test
    void shouldCreateCredentialWithValidData(){

        //Arrange
        String service = "GitHub";
        String username = "test-user";
        String password = "TestPassword123!";
        String notes = "Test account";

        //Act
        Credential credential = new Credential(
                service,
                username,
                password,
                notes
        );

        //Assert
        assertEquals(service, credential.getService());
        assertEquals(username, credential.getUsername());
        assertEquals(password, credential.getPassword());
        assertEquals(notes, credential.getNotes());

    }

    /**
     * Verifies that each Credential receives a unique identifier.
     *
     * <p>The test checks that the generated UUID is not null and that
     * two different Credential instances receive different identifiers.</p>
     *
     * <p>Arrange: Prepare the data required to create two credentials.</p>
     * <p>Act: Create two Credential instances.</p>
     * <p>Assert: Verify that both identifiers exist and are different.</p>
     */
    @Test
    void shouldGenerateUniqueIdForEachCredential() {

        // Arrange
        String service = "GitHub";
        String username = "test-user";
        String password = "TestPassword123!";

        // Act
        Credential firstCredential = new Credential( service, username, password, null );
        Credential secondCredential = new Credential( service, username, password, null );

        // Assert
        assertNotNull(firstCredential.getId());
        assertNotNull(secondCredential.getId());

        assertNotEquals( firstCredential.getId(), secondCredential.getId());
    }

    /**
     * Verifies that a Credential receives its creation date and time
     * when it is instantiated.
     *
     * <p>Arrange: Capture the current date and time before creating
     * the Credential.</p>
     * <p>Act: Create a new Credential instance.</p>
     * <p>Assert: Verify that the creation timestamp is not null and
     * falls between the captured start and end times.</p>
     */
    @Test
    void shouldSetCreationDateWhenCredentialIsCreated() {

        // Arrange
        String service = "GitHub";
        String username = "test-user";
        String password = "TestPassword123!";

        LocalDateTime startTime = LocalDateTime.now();

        // Act
        Credential credential = new Credential(
                service, username, password, null
        );

        LocalDateTime endTime = LocalDateTime.now();

        // Assert
        assertNotNull(credential.getCreatedAt());

        // Verify that the creation timestamp is not before the start time
        // and not after the end time.
        // isBefore() returns true if the creation timestamp is earlier than the given time.
        // isAfter() returns true if the creation timestamp is later than the given time.
        // assertFalse() ensures that neither condition is true, meaning the timestamp
        // falls within the expected time interval.
        assertFalse(credential.getCreatedAt().isBefore(startTime));
        assertFalse(credential.getCreatedAt().isAfter(endTime));
    }

    /**
     * Verifies that a Credential can be created with null notes.
     *
     * <p>Arrange: Prepare valid credential data with notes set to null.</p>
     *
     * <p>Act: Create a new Credential instance.</p>
     *
     * <p>Assert: Verify that the Credential is created successfully
     * and its notes field remains null.</p>
     */
    @Test
    void shouldAllowNullNotes() {

        // Arrange
        String service = "GitHub";
        String username = "test-user";
        String password = "TestPassword123!";
        String notes = null;

        // Act
        Credential credential = new Credential(
                service, username, password, notes
        );

        // Assert
        assertNull(credential.getNotes());
    }

    /**
     * Verifies that a Credential can be created with empty notes.
     *
     * <p>Arrange: Prepare valid credential data with notes set to
     * an empty string.</p>
     *
     * <p>Act: Create a new Credential instance.</p>
     *
     * <p>Assert: Verify that the Credential is created successfully
     * and its notes field contains an empty string.</p>
     */
    @Test
    void shouldAllowEmptyNotes() {

        // Arrange
        String service = "GitHub";
        String username = "test-user";
        String password = "TestPassword123!";
        String notes = "";

        // Act
        Credential credential = new Credential(
                service, username, password, notes
        );

        // Assert
        assertEquals("", credential.getNotes());
    }

    /**
     * Verifies that a Credential can be created with notes
     * containing only whitespace characters.
     *
     * <p>Arrange: Prepare valid credential data with notes
     * containing only whitespace characters.</p>
     *
     * <p>Act: Create a new Credential instance.</p>
     *
     * <p>Assert: Verify that the Credential is created successfully
     * and its notes field preserves the whitespace characters.</p>
     */
    @Test
    void shouldAllowBlankNotes() {

        // Arrange
        String service = "GitHub";
        String username = "test-user";
        String password = "TestPassword123!";
        String notes = "   ";

        // Act
        Credential credential = new Credential(
                service, username, password, notes
        );

        // Assert
        assertEquals(notes, credential.getNotes());
    }

    /**
     * Verifies that creating a Credential with a null service
     * throws an IllegalArgumentException with the expected message.
     *
     * <p>Arrange: Prepare valid data except for the service field,
     * which is set to null.</p>
     *
     * <p>Act: Attempt to create a Credential instance and capture
     * the thrown exception.</p>
     *
     * <p>Assert: Verify that the exception contains the expected message.</p>
     */
    @Test
    void shouldThrowExpectedMessageWhenServiceIsNull() {

        // Arrange
        String service = null;
        String username = "test-user";
        String password = "TestPassword123!";

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Credential(service, username, password, null)
        );

        // Assert
        assertEquals("Service cannot be null or blank.", exception.getMessage());
    }

    /**
     * Verifies that creating a Credential with a null username
     * throws an IllegalArgumentException with the expected message.
     *
     * <p>Arrange: Prepare valid data except for the username field,
     * which is set to null.</p>
     *
     * <p>Act: Attempt to create a Credential instance and capture
     * the thrown exception.</p>
     *
     * <p>Assert: Verify that the exception contains the expected message.</p>
     */
    @Test
    void shouldThrowExpectedMessageWhenUsernameIsNull() {

        // Arrange
        String service = "GitHub";
        String username = null;
        String password = "TestPassword123!";

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Credential(service, username, password, null)
        );

        // Assert
        assertEquals("Username cannot be null or blank.", exception.getMessage());
    }

    /**
     * Verifies that creating a Credential with a null password
     * throws an IllegalArgumentException with the expected message.
     *
     * <p>Arrange: Prepare valid data except for the password field,
     * which is set to null.</p>
     *
     * <p>Act: Attempt to create a Credential instance and capture
     * the thrown exception.</p>
     *
     * <p>Assert: Verify that the exception contains the expected message.</p>
     */
    @Test
    void shouldThrowExpectedMessageWhenPasswordIsNull() {

        // Arrange
        String service = "GitHub";
        String username = "test-user";
        String password = null;

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Credential(service, username, password, null)
        );

        // Assert
        assertEquals("Password cannot be null or blank.", exception.getMessage());
    }

    /**
     * Verifies that creating a Credential with an invalid service value
     * throws an IllegalArgumentException.
     *
     * <p>This test uses JUnit 5 parameterized testing to execute the same
     * test method multiple times with different input values.</p>
     *
     * <p>The {@link ParameterizedTest} annotation indicates that this method
     * must be executed once for each parameter provided by the configured
     * argument source.</p>
     *
     * <p>The {@link ValueSource} annotation supplies the following String
     * values to the test method:</p>
     *
     * <ul>
     *     <li>An empty string ("").</li>
     *     <li>A string containing only whitespace characters ("   ").</li>
     * </ul>
     *
     * <p>JUnit automatically assigns each supplied value to the service
     * parameter when executing the test.</p>
     *
     * <p>Each execution follows the Arrange-Act-Assert (AAA) pattern:</p>
     *
     * <ul>
     *     <li><b>Arrange:</b> Prepare valid username and password values.
     *     The service value is provided automatically by JUnit.</li>
     *
     *     <li><b>Act:</b> Attempt to create a new Credential instance using
     *     the provided service value.</li>
     *
     *     <li><b>Assert:</b> Verify that the constructor throws an
     *     IllegalArgumentException when the service value is empty
     *     or contains only whitespace characters.</li>
     * </ul>
     *
     * <p>Using parameterized tests avoids duplicating test methods when
     * verifying the same behavior with different input values.</p>
     *
     * @param service the service value supplied by JUnit for each test execution
     *
     * @see ParameterizedTest
     * @see ValueSource
     * @see Credential
     */
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void shouldRejectInvalidService(String service) {

        // Arrange
        String username = "test-user";
        String password = "TestPassword123!";

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new Credential(service, username, password, null)
        );
    }

    /**
     * Verifies that Credential instances can be created correctly
     * using different combinations of valid input data.
     *
     * <p>This test uses JUnit 5 parameterized testing with the
     * {@link CsvSource} annotation to provide multiple arguments
     * for each test execution.</p>
     *
     * <p>Each row defined in {@link CsvSource} represents an
     * independent test execution. The values in each row are
     * separated by commas and assigned to the corresponding
     * method parameters in their declared order.</p>
     *
     * <p>The test receives three parameters:</p>
     *
     * <ul>
     *     <li><b>service:</b> The name of the service associated
     *     with the credential.</li>
     *
     *     <li><b>username:</b> The username associated with
     *     the service account.</li>
     *
     *     <li><b>password:</b> The password associated with
     *     the service account.</li>
     * </ul>
     *
     * <p>Each execution follows the Arrange-Act-Assert (AAA) pattern:</p>
     *
     * <ul>
     *     <li><b>Arrange:</b> Receive the test data provided
     *     automatically by JUnit through CsvSource.</li>
     *
     *     <li><b>Act:</b> Create a new Credential instance using
     *     the supplied values.</li>
     *
     *     <li><b>Assert:</b> Verify that the Credential instance
     *     stores all provided values correctly.</li>
     * </ul>
     *
     * <p>Using CsvSource allows multiple combinations of input data
     * to be tested without duplicating test methods.</p>
     *
     * @param service the service associated with the credential
     * @param username the username associated with the service account
     * @param password the password associated with the service account
     *
     * @see ParameterizedTest
     * @see CsvSource
     * @see Credential
     */
    @ParameterizedTest
    @CsvSource({
            "GitHub, test-user, TestPassword123!",
            "Google, another-user, AnotherPassword456!",
            "GitLab, developer, DeveloperPassword789!"
    })
    void shouldCreateCredentialWithDifferentValidData(
            String service,
            String username,
            String password
    ) {

        // Arrange
        // Test data is provided automatically by CsvSource.

        // Act
        Credential credential = new Credential(
                service,
                username,
                password,
                null
        );

        // Assert
        assertEquals(service, credential.getService());
        assertEquals(username, credential.getUsername());
        assertEquals(password, credential.getPassword());
    }

    /**
     * Verifies that creating a Credential with an invalid username value
     * throws an IllegalArgumentException.
     *
     * <p>This test uses JUnit 5 parameterized testing to execute the same
     * test method with different invalid username values.</p>
     *
     * <p>The {@link NullSource} annotation supplies a null value, while
     * the {@link ValueSource} annotation supplies an empty string and
     * a string containing only whitespace characters.</p>
     *
     * <p>JUnit automatically assigns each supplied value to the username
     * parameter for each test execution.</p>
     *
     * <p>Each execution follows the Arrange-Act-Assert (AAA) pattern:</p>
     *
     * <ul>
     *     <li><b>Arrange:</b> Prepare a valid service and password.
     *     The username value is provided automatically by JUnit.</li>
     *
     *     <li><b>Act:</b> Attempt to create a new Credential instance
     *     using the provided username value.</li>
     *
     *     <li><b>Assert:</b> Verify that the constructor throws an
     *     IllegalArgumentException when the username is null,
     *     empty or contains only whitespace characters.</li>
     * </ul>
     *
     * <p>This approach avoids duplicating test methods while ensuring
     * that all username validation scenarios are covered.</p>
     *
     * @param username the username value supplied by JUnit
     *
     * @see ParameterizedTest
     * @see NullSource
     * @see ValueSource
     * @see Credential
     */
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void shouldRejectInvalidUsername(String username) {

        // Arrange
        String service = "GitHub";
        String password = "TestPassword123!";

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new Credential(service, username, password, null)
        );
    }

    /**
     * Verifies that creating a Credential with an invalid password value
     * throws an IllegalArgumentException.
     *
     * <p>This test uses JUnit 5 parameterized testing to execute the same
     * test method with different invalid password values.</p>
     *
     * <p>The {@link NullSource} annotation supplies a null value, while
     * the {@link ValueSource} annotation supplies an empty string and
     * a string containing only whitespace characters.</p>
     *
     * <p>JUnit automatically assigns each supplied value to the password
     * parameter for each test execution.</p>
     *
     * <p>Each execution follows the Arrange-Act-Assert (AAA) pattern:</p>
     *
     * <ul>
     *     <li><b>Arrange:</b> Prepare a valid service and username.
     *     The password value is provided automatically by JUnit.</li>
     *
     *     <li><b>Act:</b> Attempt to create a new Credential instance
     *     using the provided password value.</li>
     *
     *     <li><b>Assert:</b> Verify that the constructor throws an
     *     IllegalArgumentException when the password is null,
     *     empty or contains only whitespace characters.</li>
     * </ul>
     *
     * <p>This approach avoids duplicating test methods while ensuring
     * that all password validation scenarios are covered.</p>
     *
     * @param password the password value supplied by JUnit
     *
     * @see ParameterizedTest
     * @see NullSource
     * @see ValueSource
     * @see Credential
     */
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void shouldRejectInvalidPassword(String password) {

        // Arrange
        String service = "GitHub";
        String username = "test-user";

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new Credential(service, username, password, null)
        );
    }

    /**
     * Verifies that leading and trailing whitespace is removed
     * from the service name.
     */
    @Test
    void shouldTrimServiceWhitespace() {
        // Arrange
        String service = "  GitHub  ";
        String username = "test-user";
        String password = "TestPassword123!";

        // Act
        Credential credential = new Credential(
                service, username, password, null
        );

        // Assert
        assertEquals("GitHub", credential.getService());
    }

    /**
     * Verifies that leading and trailing whitespace is removed
     * from the username.
     */
    @Test
    void shouldTrimUsernameWhitespace() {
        // Arrange
        String service = "GitHub";
        String username = "  test-user  ";
        String password = "TestPassword123!";

        // Act
        Credential credential = new Credential(
                service, username, password, null
        );

        // Assert
        assertEquals("test-user", credential.getUsername());
    }

}