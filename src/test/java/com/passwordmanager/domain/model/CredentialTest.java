package com.passwordmanager.domain.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;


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

}