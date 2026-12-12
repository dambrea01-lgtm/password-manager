
package com.passwordmanager.infrastructure.persistence;

// Import the domain Credential model to create objects for persistence conversion tests.
import com.passwordmanager.domain.model.Credential;

// Import LocalDateTime to work with the credential creation timestamp.
import java.time.LocalDateTime;

// Import UUID to work with unique credential identifiers.
import java.util.UUID;

// Import JUnit's Test annotation to identify methods executed as tests.
import org.junit.jupiter.api.Test;

// Import static assertion methods to compare expected and actual values.
import static org.junit.jupiter.api.Assertions.assertEquals;

// Import assertThrows to verify that invalid operations produce the expected exception.
import static org.junit.jupiter.api.Assertions.assertThrows;

// Imports Jackson classes required for JSON serialization.
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Provides serialization and deserialization support for Java time classes.
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

// Provides configuration options that control Jackson serialization behavior.
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Unit tests for the {@link CredentialData} persistence model.
 *
 * <p>This test class verifies the conversion operations between the
 * domain model {@code Credential} and the persistence representation
 * {@code CredentialData}.</p>
 *
 * <p>The main purpose of these tests is to ensure that credential
 * information is transferred correctly between application layers
 * without losing or modifying any of its original values.</p>
 *
 * <p>Particular attention is given to preserving the credential UUID
 * and creation timestamp. These values represent the identity and
 * historical creation information of a credential and must remain
 * unchanged when converting between domain and persistence objects.</p>
 *
 * <p>The tests follow the Arrange, Act, Assert (AAA) pattern:</p>
 *
 * <ul>
 *     <li><strong>Arrange:</strong> Prepare the objects and test data
 *     required for the operation.</li>
 *     <li><strong>Act:</strong> Execute the method or operation being tested.</li>
 *     <li><strong>Assert:</strong> Verify that the actual result matches
 *     the expected behavior.</li>
 * </ul>
 *
 * <p>All test credentials use fictional information. No real account
 * credentials or sensitive user information should be used in unit tests.</p>
 *
 * @author Miguel Brea
 * @version 1.0
 *
 * @see CredentialData
 * @see com.passwordmanager.domain.model.Credential
 */
class CredentialDataTest {

    /**
     * Verifies that {@link CredentialData#fromCredential(
     * com.passwordmanager.domain.model.Credential)} correctly transfers
     * all fields from a domain credential to its persistence representation.
     *
     * <p>This test verifies that the conversion process preserves all six
     * properties of the original credential:</p>
     *
     * <ul>
     *     <li><strong>ID:</strong> The original UUID must be preserved.
     *     A new identifier must not be generated during conversion.</li>
     *
     *     <li><strong>Service:</strong> The name of the service associated
     *     with the credential must remain unchanged.</li>
     *
     *     <li><strong>Username:</strong> The account username must be
     *     transferred without modification.</li>
     *
     *     <li><strong>Password:</strong> The password must be copied
     *     correctly so that it can later be serialized and encrypted.</li>
     *
     *     <li><strong>Notes:</strong> Optional additional information
     *     must be preserved.</li>
     *
     *     <li><strong>CreatedAt:</strong> The original creation timestamp
     *     must be preserved instead of being replaced with the current date
     *     and time.</li>
     * </ul>
     *
     * <p>Preserving these values is essential for persistence because
     * the application must be able to serialize a credential, store its
     * information, and later reconstruct the same logical credential
     * without losing its identity or historical information.</p>
     *
     * <p>The test follows the AAA pattern:</p>
     *
     * <p><strong>Arrange:</strong> Create a domain credential containing
     * fictional test information. Its UUID and creation timestamp are
     * generated automatically by the domain constructor.</p>
     *
     * <p><strong>Act:</strong> Invoke {@code fromCredential()} to create
     * the corresponding persistence object.</p>
     *
     * <p><strong>Assert:</strong> Compare each field of the original
     * credential with the corresponding field in the resulting
     * {@code CredentialData} object.</p>
     *
     * @see CredentialData#fromCredential(
     *      com.passwordmanager.domain.model.Credential)
     * @see com.passwordmanager.domain.model.Credential#getId()
     * @see com.passwordmanager.domain.model.Credential#getCreatedAt()
     */
    @Test
    void shouldCopyAllFieldsWhenConvertingFromCredential() {

        // Arrange

        // Create a domain credential using fictional test information.
        // The constructor automatically generates its UUID and creation timestamp.
        Credential credential = new Credential(
                "Example Service",
                "testUser",
                "FakeTestPassword123!",
                "Test notes"
        );

        // Act

        // Convert the domain object into its persistence representation.
        // This operation should transfer all six fields without losing
        // the original identifier or creation timestamp.
        CredentialData credentialData =
                CredentialData.fromCredential(credential);

        // Assert

        // Verify that the original UUID has been preserved.
        // Generating a new UUID during conversion would break the identity
        // of the credential across persistence operations.
        assertEquals(credential.getId(), credentialData.getId());

        // Verify that the service name has been copied correctly.
        assertEquals(credential.getService(), credentialData.getService());

        // Verify that the username has been copied correctly.
        assertEquals(credential.getUsername(), credentialData.getUsername());

        // Verify that the password has been copied correctly.
        // This ensures that the persistence representation contains
        // the information required for the subsequent encryption process.
        assertEquals(credential.getPassword(), credentialData.getPassword());

        // Verify that the optional notes have been copied correctly.
        assertEquals(credential.getNotes(), credentialData.getNotes());

        // Verify that the original creation timestamp has been preserved.
        // The conversion must not replace it with a new LocalDateTime value.
        assertEquals(credential.getCreatedAt(), credentialData.getCreatedAt());
    }


    /**
     * Verifies that toCredential() correctly reconstructs a domain Credential
     * from its persistence representation.
     *
     * <p>This test ensures that all six credential fields are restored
     * correctly, including the original UUID and creation timestamp.</p>
     *
     * <p>Preserving the UUID is essential because it identifies the credential
     * across application sessions. Preserving the creation timestamp is
     * equally important because restoring an existing credential must not
     * make it appear as though it was created again.</p>
     *
     * <p>The test follows the AAA pattern:</p>
     *
     * <ul>
     *     <li><strong>Arrange:</strong> Create a domain Credential and convert
     *     it into a CredentialData persistence object.</li>
     *     <li><strong>Act:</strong> Invoke toCredential() to reconstruct
     *     the domain object.</li>
     *     <li><strong>Assert:</strong> Compare all restored fields against
     *     the original credential.</li>
     * </ul>
     *
     * @see CredentialData#toCredential()
     * @see Credential#Credential(
     *      java.util.UUID,
     *      String,
     *      String,
     *      String,
     *      String,
     *      java.time.LocalDateTime)
     */
    @Test
    void shouldRestoreAllFieldsWhenConvertingToCredential() {

        // Arrange

        // Create a domain credential with fictional test information.
        // Its UUID and creation timestamp are generated automatically.
        Credential originalCredential = new Credential(
                "Example Service",
                "testUser",
                "FakeTestPassword123!",
                "Test notes"
        );

        // Convert the original domain object into its persistence representation.
        // This prepares the data that will be used to reconstruct the credential.
        CredentialData credentialData =
                CredentialData.fromCredential(originalCredential);

        // Act

        // Reconstruct a new domain Credential from the persistence object.
        // The restoration constructor must preserve the original UUID
        // and creation timestamp instead of generating new values.
        Credential restoredCredential = credentialData.toCredential();

        // Assert

        // Verify that the restored credential has the original UUID.
        assertEquals(originalCredential.getId(), restoredCredential.getId());

        // Verify that the service name has been restored correctly.
        assertEquals(originalCredential.getService(), restoredCredential.getService());

        // Verify that the username has been restored correctly.
        assertEquals(originalCredential.getUsername(), restoredCredential.getUsername());

        // Verify that the password has been restored correctly.
        assertEquals(originalCredential.getPassword(), restoredCredential.getPassword());

        // Verify that the optional notes have been restored correctly.
        assertEquals(originalCredential.getNotes(), restoredCredential.getNotes());

        // Verify that the original creation timestamp has been preserved.
        assertEquals(originalCredential.getCreatedAt(), restoredCredential.getCreatedAt());
    }


    /**
     * Verifies that fromCredential() rejects a null domain credential.
     *
     * <p>A null reference cannot be converted into a persistence object
     * because there is no source information from which to copy the
     * credential fields.</p>
     *
     * <p>The method must explicitly validate its argument and throw
     * an IllegalArgumentException with the expected error message.
     * This provides a clear indication that the supplied argument
     * is invalid, rather than allowing an unexpected exception to
     * occur when attempting to access its fields.</p>
     *
     * <p>The test follows the AAA pattern:</p>
     *
     * <ul>
     *     <li><strong>Arrange:</strong> Prepare a null reference instead
     *     of a valid domain Credential.</li>
     *     <li><strong>Act:</strong> Invoke fromCredential() with the null
     *     reference and capture the expected exception.</li>
     *     <li><strong>Assert:</strong> Verify the exception type and
     *     its exact error message.</li>
     * </ul>
     *
     * @see CredentialData#fromCredential(Credential)
     * @see IllegalArgumentException
     */
    @Test
    void shouldRejectNullCredentialWhenConvertingFromCredential() {

        // Arrange

        // Declare a Credential reference with a null value.
        // This simulates an invalid argument supplied by another component.
        Credential credential = null;

        // Act

        // Assert

        // Verify that fromCredential() rejects the null reference
        // by throwing the expected IllegalArgumentException.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> CredentialData.fromCredential(credential)
        );

        // Verify that the exception contains the expected error message.
        assertEquals(
                "Credential must not be null.",
                exception.getMessage()
        );
    }



    /**
     * Verifies that toCredential() rejects a null UUID when reconstructing
     * a domain Credential.
     *
     * <p>The UUID is an essential part of a credential because it provides
     * a stable identity across application sessions and persistence
     * operations. A credential without an identifier cannot be restored
     * as a valid domain object.</p>
     *
     * <p>CredentialData allows its fields to be populated through setters
     * because Jackson uses them during JSON deserialization. Consequently,
     * the persistence object may contain incomplete information if a field
     * is missing from the JSON representation.</p>
     *
     * <p>The domain Credential constructor is responsible for enforcing
     * domain validation when the persistence object is converted back
     * into a domain object. It must reject a missing UUID with an
     * IllegalArgumentException.</p>
     *
     * <p>The test follows the AAA pattern:</p>
     *
     * <ul>
     *     <li><strong>Arrange:</strong> Create a CredentialData object and
     *     populate every required field except its UUID.</li>
     *     <li><strong>Act:</strong> Invoke toCredential() to attempt to
     *     reconstruct the domain object.</li>
     *     <li><strong>Assert:</strong> Verify that the operation throws
     *     IllegalArgumentException with the expected message.</li>
     * </ul>
     *
     * @see CredentialData#toCredential()
     * @see Credential#Credential(
     *      java.util.UUID,
     *      String,
     *      String,
     *      String,
     *      String,
     *      java.time.LocalDateTime)
     */
    @Test
    void shouldRejectNullIdWhenConvertingToCredential() {

        // Arrange

        // Create an empty persistence object.
        // Its fields will be populated manually to simulate deserialized data.
        CredentialData credentialData = new CredentialData();

        // Leave the UUID unset to simulate missing identifier information.
        // All other fields receive valid values so that the test isolates
        // the UUID validation behavior.
        credentialData.setService("Example Service");
        credentialData.setUsername("testUser");
        credentialData.setPassword("FakeTestPassword123!");
        credentialData.setNotes("Test notes");
        credentialData.setCreatedAt(LocalDateTime.of(2025, 5, 10, 12, 30));

        // Act

        // Assert

        // Verify that reconstructing the credential rejects its null UUID.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                credentialData::toCredential
        );

        // Verify that the domain constructor provides the expected message.
        assertEquals(
                "Credential ID must not be null.",
                exception.getMessage()
        );
    }


    /**
     * Verifies that toCredential() rejects a null creation timestamp
     * when reconstructing a domain Credential.
     *
     * <p>The creation timestamp represents the original date and time
     * when the credential was created. It is important for preserving
     * the historical information of a credential across persistence
     * operations.</p>
     *
     * <p>When restoring an existing credential, the application must
     * preserve its original timestamp instead of generating a new one.
     * Consequently, a missing creation timestamp must be treated as
     * invalid persistence data.</p>
     *
     * <p>Although CredentialData allows its fields to be populated
     * through setters for JSON deserialization, the domain Credential
     * constructor enforces the required domain rules during restoration.</p>
     *
     * <p>The test follows the AAA pattern:</p>
     *
     * <ul>
     *     <li><strong>Arrange:</strong> Create a CredentialData object
     *     with a valid UUID and valid required text fields, but leave
     *     its creation timestamp null.</li>
     *     <li><strong>Act:</strong> Invoke toCredential() to attempt
     *     to reconstruct the domain object.</li>
     *     <li><strong>Assert:</strong> Verify that the operation throws
     *     IllegalArgumentException with the expected message.</li>
     * </ul>
     *
     * @see CredentialData#toCredential()
     * @see Credential#Credential(
     *      java.util.UUID,
     *      String,
     *      String,
     *      String,
     *      String,
     *      java.time.LocalDateTime)
     */
    @Test
    void shouldRejectNullCreatedAtWhenConvertingToCredential() {

        // Arrange

        // Create an empty persistence object.
        CredentialData credentialData = new CredentialData();

        // Assign a valid UUID because this test focuses exclusively
        // on the creation timestamp validation.
        credentialData.setId(UUID.randomUUID());

        // Populate all required text fields with valid fictional data.
        credentialData.setService("Example Service");
        credentialData.setUsername("testUser");
        credentialData.setPassword("FakeTestPassword123!");

        // Assign optional notes.
        credentialData.setNotes("Test notes");

        // Leave createdAt unset so that its value remains null.
        // This simulates incomplete persistence data.

        // Act

        // Assert

        // Verify that reconstructing the credential rejects its null timestamp.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                credentialData::toCredential
        );

        // Verify that the expected validation message is returned.
        assertEquals(
                "Credential creation date must not be null.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that converting a CredentialData object with a null service
     * into a Credential throws an IllegalArgumentException.
     *
     * <p>The service field is mandatory in the domain model. Although
     * CredentialData allows null values because Jackson may populate
     * its fields from incomplete or invalid JSON data, the conversion
     * to Credential must enforce the domain validation rules.</p>
     *
     * <p>This test also verifies the exception message so that the
     * validation behavior remains explicit and predictable.</p>
     */
    @Test
    void shouldRejectNullServiceWhenConvertingToCredential() {
        // Arrange: Create a CredentialData object with valid values
        // for every required field except service.
        CredentialData credentialData = new CredentialData();

        credentialData.setId(UUID.randomUUID());
        credentialData.setUsername("testUser");
        credentialData.setPassword("FakeTestPassword123!");
        credentialData.setNotes("Test notes");
        credentialData.setCreatedAt(LocalDateTime.of(2025, 5, 10, 12, 30));

        // Act and Assert: Verify that conversion rejects the null service.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                credentialData::toCredential
        );

        // Assert: Verify the exact validation message.
        assertEquals("Service cannot be null or blank.", exception.getMessage());
    }


    /**
     * Verifies that converting a CredentialData object with a blank service
     * into a Credential throws an IllegalArgumentException.
     *
     * <p>A service containing only whitespace is not considered a valid
     * service name. The domain model uses String.isBlank() to reject
     * empty strings and strings containing only whitespace characters.</p>
     */
    @Test
    void shouldRejectBlankServiceWhenConvertingToCredential() {
        // Arrange: Create a CredentialData object with a blank service
        // and valid values for all other required fields.
        CredentialData credentialData = new CredentialData();

        credentialData.setId(UUID.randomUUID());
        credentialData.setService("   ");
        credentialData.setUsername("testUser");
        credentialData.setPassword("FakeTestPassword123!");
        credentialData.setNotes("Test notes");
        credentialData.setCreatedAt(LocalDateTime.of(2025, 5, 10, 12, 30));

        // Act and Assert: Verify that conversion rejects the blank service.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                credentialData::toCredential
        );

        // Assert: Verify the exact validation message.
        assertEquals("Service cannot be null or blank.", exception.getMessage());
    }

    /**
     * Verifies that converting a CredentialData object with a null username
     * into a Credential throws an IllegalArgumentException.
     *
     * <p>The username is a mandatory field in the domain model.
     * CredentialData does not validate its fields during assignment,
     * so the validation must take place when converting the persistence
     * object into a domain object.</p>
     */
    @Test
    void shouldRejectNullUsernameWhenConvertingToCredential() {
        // Arrange: Create a CredentialData object with valid values
        // for every required field except username.
        CredentialData credentialData = new CredentialData();

        credentialData.setId(UUID.randomUUID());
        credentialData.setService("Example Service");
        credentialData.setPassword("FakeTestPassword123!");
        credentialData.setNotes("Test notes");
        credentialData.setCreatedAt(LocalDateTime.of(2025, 5, 10, 12, 30));

        // Act and Assert: Verify that conversion rejects the null username.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                credentialData::toCredential
        );

        // Assert: Verify the exact validation message.
        assertEquals("Username cannot be null or blank.", exception.getMessage());
    }

    /**
     * Verifies that converting a CredentialData object with a blank username
     * into a Credential throws an IllegalArgumentException.
     *
     * <p>The domain model uses String.isBlank() to ensure that a username
     * contains at least one non-whitespace character. This prevents
     * incomplete or invalid persistence data from entering the domain layer.</p>
     */
    @Test
    void shouldRejectBlankUsernameWhenConvertingToCredential() {
        // Arrange: Create a CredentialData object with a blank username
        // and valid values for all other required fields.
        CredentialData credentialData = new CredentialData();

        credentialData.setId(UUID.randomUUID());
        credentialData.setService("Example Service");
        credentialData.setUsername("   ");
        credentialData.setPassword("FakeTestPassword123!");
        credentialData.setNotes("Test notes");
        credentialData.setCreatedAt(LocalDateTime.of(2025, 5, 10, 12, 30));

        // Act and Assert: Verify that conversion rejects the blank username.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                credentialData::toCredential
        );

        // Assert: Verify the exact validation message.
        assertEquals("Username cannot be null or blank.", exception.getMessage());
    }

    /**
     * Verifies that converting a CredentialData object with a null password
     * into a Credential throws an IllegalArgumentException.
     *
     * <p>The password is a mandatory field in the domain model.
     * Although CredentialData allows null values during deserialization,
     * the conversion process must enforce the domain validation rules.</p>
     */
    @Test
    void shouldRejectNullPasswordWhenConvertingToCredential() {
        // Arrange: Create a CredentialData object with valid values
        // for every required field except password.
        CredentialData credentialData = new CredentialData();

        credentialData.setId(UUID.randomUUID());
        credentialData.setService("Example Service");
        credentialData.setUsername("testUser");
        credentialData.setNotes("Test notes");
        credentialData.setCreatedAt(LocalDateTime.of(2025, 5, 10, 12, 30));

        // Act and Assert: Verify that conversion rejects the null password.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                credentialData::toCredential
        );

        // Assert: Verify the exact validation message.
        assertEquals("Password cannot be null or blank.", exception.getMessage());
    }

    /**
     * Verifies that converting a CredentialData object with a blank password
     * into a Credential throws an IllegalArgumentException.
     *
     * <p>The domain model uses String.isBlank() to reject passwords
     * containing no meaningful characters. This ensures that invalid
     * persistence data cannot be converted into a valid domain object.</p>
     */
    @Test
    void shouldRejectBlankPasswordWhenConvertingToCredential() {
        // Arrange: Create a CredentialData object with a blank password
        // and valid values for all other required fields.
        CredentialData credentialData = new CredentialData();

        credentialData.setId(UUID.randomUUID());
        credentialData.setService("Example Service");
        credentialData.setUsername("testUser");
        credentialData.setPassword("   ");
        credentialData.setNotes("Test notes");
        credentialData.setCreatedAt(LocalDateTime.of(2025, 5, 10, 12, 30));

        // Act and Assert: Verify that conversion rejects the blank password.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                credentialData::toCredential
        );

        // Assert: Verify the exact validation message.
        assertEquals("Password cannot be null or blank.", exception.getMessage());
    }

    /**
     * Verifies that a CredentialData object can be successfully serialized
     * into a JSON string using the Jackson ObjectMapper.
     *
     * <p>JSON serialization is the process of converting a Java object
     * into a textual JSON representation. This operation is necessary
     * for preparing persistence data that will eventually be stored
     * in the vault file.</p>
     *
     * <p>The test uses Jackson's ObjectMapper together with the
     * JavaTimeModule. The JavaTimeModule provides serialization support
     * for Java 8 date and time classes, including LocalDateTime.
     * Without registering this module, Jackson cannot serialize the
     * createdAt field because LocalDateTime is not supported by the
     * default ObjectMapper configuration.</p>
     *
     * <p>Additionally, the ObjectMapper is configured to disable
     * timestamp-based date serialization. By default, Jackson may
     * represent LocalDateTime as an array of numerical components.
     * Disabling SerializationFeature.WRITE_DATES_AS_TIMESTAMPS makes
     * Jackson serialize the date and time as a readable ISO-8601 string,
     * for example: 2025-05-10T12:30:00.</p>
     *
     * <p>The test creates a CredentialData object containing all six
     * persistence fields: id, service, username, password, notes and
     * createdAt. It then serializes the object and verifies that the
     * resulting JSON contains the expected values.</p>
     *
     * <p>The UUID and LocalDateTime values are generated or assigned
     * explicitly so that their expected representations can be checked.
     * The credential information is fictitious and is used exclusively
     * for testing purposes.</p>
     *
     * <p>Important security consideration: CredentialData contains
     * sensitive information in plaintext while it exists in memory.
     * Successful JSON serialization does not mean that the resulting
     * JSON is safe to store directly. In the actual vault persistence
     * process, the serialized credential data must be encrypted before
     * being written to the vault file.</p>
     *
     * @throws JsonProcessingException if Jackson encounters an error
     *         while converting the CredentialData object into JSON
     */
    @Test
    void shouldSerializeCredentialDataToJson() throws JsonProcessingException {

        // Arrange

        // Create a CredentialData instance that represents the information
        // that will be serialized into JSON.
        CredentialData credentialData = new CredentialData();

        // Generate a unique identifier for this test credential.
        // UUID.randomUUID() creates a randomly generated UUID value.
        UUID id = UUID.randomUUID();

        // Define a fixed creation date and time.
        // Using a fixed value makes the test data predictable and easier
        // to understand when inspecting the serialized JSON.
        LocalDateTime createdAt = LocalDateTime.of(2025, 5, 10, 12, 30);

        // Populate every field using the corresponding setter.
        // This simulates a CredentialData object prepared for persistence.
        credentialData.setId(id);
        credentialData.setService("Example Service");
        credentialData.setUsername("testUser");
        credentialData.setPassword("FakeTestPassword123!");
        credentialData.setNotes("Test notes");
        credentialData.setCreatedAt(createdAt);

        // Create a Jackson ObjectMapper.
        // ObjectMapper is responsible for converting Java objects into JSON
        // and JSON strings back into Java objects.
        //
        // JavaTimeModule registers the serializers and deserializers needed
        // to handle Java 8 date and time classes, such as LocalDateTime.
        //
        // SerializationFeature.WRITE_DATES_AS_TIMESTAMPS controls whether
        // date and time values are represented as numerical timestamps
        // or as readable textual representations.
        //
        // Disabling this feature ensures that LocalDateTime is serialized
        // as an ISO-8601 string instead of an array of numerical components.
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Act

        // Serialize the CredentialData object into a JSON string.
        // writeValueAsString() examines the object's properties and
        // converts their values into their corresponding JSON representation.
        String json = objectMapper.writeValueAsString(credentialData);

        // Assert

        // Verify that the generated JSON contains the expected UUID.
        // UUID values are represented as strings in the JSON document.
        assertTrue(json.contains(id.toString()));

        // Verify that the service name was included in the JSON.
        assertTrue(json.contains("Example Service"));

        // Verify that the username was included in the JSON.
        assertTrue(json.contains("testUser"));

        // Verify that the fictitious password was included in the JSON.
        // This confirms that Jackson serialized the password property.
        assertTrue(json.contains("FakeTestPassword123!"));

        // Verify that the optional notes field was included in the JSON.
        assertTrue(json.contains("Test notes"));

        // Verify that the LocalDateTime value was serialized correctly.
        // With timestamp serialization disabled, JavaTimeModule represents
        // the date and time using the ISO-8601 textual format.
        assertTrue(json.contains("2025-05-10T12:30:00"));
    }

    /**
     * Verifies that a JSON string can be deserialized into a CredentialData object.
     *
     * <p>This test checks that Jackson correctly restores every field, including
     * the UUID identifier and the LocalDateTime creation date. It also verifies
     * that the JavaTimeModule supports the deserialization of Java date and time
     * types from their ISO-8601 string representation.</p>
     *
     * @throws JsonProcessingException if an error occurs while deserializing JSON
     */
    @Test
    void shouldDeserializeCredentialDataFromJson() throws JsonProcessingException {

        // Arrange: Define a fixed JSON document containing fictitious credential data.
        UUID expectedId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

        String json = """
            {
                "id": "123e4567-e89b-12d3-a456-426614174000",
                "service": "Example Service",
                "username": "testUser",
                "password": "FakeTestPassword123!",
                "notes": "Test notes",
                "createdAt": "2025-05-10T12:30:00"
            }
            """;

        // Configure Jackson to support Java date and time types.
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Act: Deserialize the JSON document into a CredentialData object.
        CredentialData credentialData =
                objectMapper.readValue(json, CredentialData.class);

        // Assert: Verify that every field has been correctly restored.
        assertEquals(expectedId, credentialData.getId());
        assertEquals("Example Service", credentialData.getService());
        assertEquals("testUser", credentialData.getUsername());
        assertEquals("FakeTestPassword123!", credentialData.getPassword());
        assertEquals("Test notes", credentialData.getNotes());
        assertEquals(
                LocalDateTime.of(2025, 5, 10, 12, 30),
                credentialData.getCreatedAt()
        );
    }

    /**
     * Verifies that a CredentialData object restored from JSON can be converted
     * into a valid domain Credential object without losing any information.
     *
     * <p>This test covers the complete restoration path: JSON deserialization,
     * data transfer object conversion, and domain object reconstruction.</p>
     *
     * @throws JsonProcessingException if an error occurs while deserializing JSON
     */
    @Test
    void shouldRestoreCredentialFromJson() throws JsonProcessingException {

        // Arrange: Define a JSON document with fictitious credential information.
        String json = """
            {
                "id": "123e4567-e89b-12d3-a456-426614174000",
                "service": "Example Service",
                "username": "testUser",
                "password": "FakeTestPassword123!",
                "notes": "Test notes",
                "createdAt": "2025-05-10T12:30:00"
            }
            """;

        // Configure Jackson to support Java date and time types.
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Act: Deserialize the JSON into the persistence data object.
        CredentialData credentialData =
                objectMapper.readValue(json, CredentialData.class);

        // Convert the persistence data object into a domain object.
        Credential credential = credentialData.toCredential();

        // Assert: Verify that the domain object contains all original values.
        assertEquals(
                UUID.fromString("123e4567-e89b-12d3-a456-426614174000"),
                credential.getId()
        );
        assertEquals("Example Service", credential.getService());
        assertEquals("testUser", credential.getUsername());
        assertEquals("FakeTestPassword123!", credential.getPassword());
        assertEquals("Test notes", credential.getNotes());
        assertEquals(
                LocalDateTime.of(2025, 5, 10, 12, 30),
                credential.getCreatedAt()
        );
    }

}
