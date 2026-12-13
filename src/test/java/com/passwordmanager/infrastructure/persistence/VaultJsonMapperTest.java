
package com.passwordmanager.infrastructure.persistence;

// Import Jackson's ObjectMapper class.
// ObjectMapper is the central Jackson component used to convert Java objects
// into JSON representations and JSON content back into Java objects.
//
// In these tests, ObjectMapper is injected into VaultJsonMapper so that
// the class under test can use Jackson without creating its own dependency.
import com.fasterxml.jackson.databind.ObjectMapper;

// Import Java's Base64 utility class.
// Base64 converts binary data, such as byte arrays, into text that can be
// safely represented inside JSON strings.
//
// We use it to calculate the expected textual representation of the salt
// and compare it with the representation produced by Jackson.
import java.util.Base64;

// Import the List interface.
// VaultFile stores its encrypted credentials as a List.
// List.of() creates an immutable list, which is suitable for these tests
// because we do not need to modify the credential collection.
import java.util.List;

// Import JUnit's @Test annotation.
// This annotation tells JUnit that the annotated method is an independent
// test case that must be discovered and executed by the test engine.
import org.junit.jupiter.api.Test;

// Import JUnit assertion methods.
//
// assertEquals() verifies that two values are equal.
// assertThrows() verifies that an operation throws the expected exception.
// assertTrue() verifies that a boolean condition evaluates to true.
//
// Static imports allow us to call these methods directly without writing
// Assertions.assertEquals(), Assertions.assertThrows(), or Assertions.assertTrue().
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the {@link VaultJsonMapper} class.
 *
 * <p>This test class verifies the JSON serialization behaviour of
 * {@code VaultJsonMapper}. Serialization is the process of converting
 * an in-memory Java object into a textual representation that can be
 * stored or transmitted. In this project, that textual representation
 * is JSON.</p>
 *
 * <p>The tests focus on three important behaviours:</p>
 *
 * <ul>
 *     <li>A valid {@link VaultFile} must be converted into a JSON string.</li>
 *     <li>A null {@link VaultFile} must be rejected with a clear exception.</li>
 *     <li>Binary data stored in byte arrays must be represented correctly
 *     using Base64 encoding.</li>
 * </ul>
 *
 * <p>These tests use a real Jackson {@link ObjectMapper}, rather than a mock.
 * This is intentional because we want to verify Jackson's actual
 * serialization behaviour, including how it represents byte arrays.</p>
 *
 * <p>The tests follow the Arrange-Act-Assert (AAA) pattern:</p>
 *
 * <ol>
 *     <li><b>Arrange:</b> prepare the objects and dependencies required
 *     by the test.</li>
 *     <li><b>Act:</b> execute the operation being tested.</li>
 *     <li><b>Assert:</b> verify that the observed result matches
 *     the expected behaviour.</li>
 * </ol>
 *
 * <p>All data used in this test class is fictitious. No real credentials
 * or sensitive information are required to test JSON serialization.</p>
 */
class VaultJsonMapperTest {

    /**
     * Verifies that a valid {@link VaultFile} can be serialized into JSON.
     *
     * <p>This test checks that Jackson successfully converts the main
     * properties of a vault into a JSON string.</p>
     *
     * <p>The test creates a vault containing:</p>
     *
     * <ul>
     *     <li>A format version with the value {@code 1}.</li>
     *     <li>A 16-byte salt, which satisfies the validation rules
     *     defined by {@link VaultFile}.</li>
     *     <li>An empty credential collection.</li>
     * </ul>
     *
     * <p>The empty credential collection is intentional. It allows us
     * to test the serialization of a newly created vault without
     * introducing unrelated credential data.</p>
     *
     * <p>After serialization, the test verifies that the resulting JSON
     * contains the expected property names and values.</p>
     *
     * <p>This test does not verify the exact formatting or property order
     * of the entire JSON document. Those details are not important for
     * determining whether serialization works correctly.</p>
     */
    @Test
    void shouldSerializeVaultFileToJson() {

        // Arrange

        // Create a byte array containing 16 bytes.
        //
        // In Java, the 'new byte[16]' expression creates an array whose
        // length is exactly 16. Every element initially contains zero.
        //
        // VaultFile requires a salt containing exactly 16 bytes, so this
        // array satisfies the constructor's length validation.
        //
        // This is test data only. A real vault must use a randomly
        // generated salt produced by the application's security component.
        byte[] salt = new byte[16];

        // Create a valid VaultFile instance.
        //
        // The constructor receives three arguments:
        //
        // 1. formatVersion: identifies the version of the vault file format.
        // 2. salt: the 16-byte salt associated with the vault.
        // 3. credentials: the collection of encrypted credential records.
        //
        // List.of() creates an immutable empty list. This represents a vault
        // that currently contains no saved credentials.
        //
        // The VaultFile constructor also performs its own validation,
        // ensuring that the supplied version, salt and collection are valid.
        VaultFile vaultFile = new VaultFile(
                1,
                salt,
                List.of()
        );

        // Create the VaultJsonMapper instance.
        //
        // The constructor receives a Jackson ObjectMapper as a dependency.
        // This is an example of constructor dependency injection.
        //
        // We use a real ObjectMapper because this test must verify the
        // actual JSON produced by Jackson, not the behaviour of a mock.
        VaultJsonMapper vaultJsonMapper = new VaultJsonMapper(
                new ObjectMapper()
        );

        // Act

        // Serialize the VaultFile object into a JSON string.
        //
        // The toJson() method delegates the conversion to Jackson's
        // ObjectMapper.writeValueAsString() method.
        //
        // The returned String contains the JSON representation of the vault.
        String json = vaultJsonMapper.toJson(vaultFile);

        // Assert

        // Verify that the JSON contains the formatVersion property
        // with the expected numeric value.
        //
        // The escaped quotation marks (\") are necessary because quotation
        // marks are special characters inside a Java String literal.
        //
        // The actual text being searched for is:
        // "formatVersion":1
        assertTrue(json.contains("\"formatVersion\":1"));

        // Verify that the JSON contains an empty credentials array.
        //
        // JSON arrays are represented using square brackets.
        // An empty array is therefore represented by [].
        //
        // This assertion confirms that the empty Java List was serialized
        // as an empty JSON array.
        assertTrue(json.contains("\"credentials\":[]"));

        // Verify that the JSON contains the salt property.
        //
        // The salt is represented as a JSON string because Jackson
        // automatically encodes Java byte arrays using Base64.
        //
        // At this point we only check that the property exists.
        // A separate test verifies the actual Base64 representation.
        assertTrue(json.contains("\"salt\""));
    }

    /**
     * Verifies that {@code toJson()} rejects a null {@link VaultFile}.
     *
     * <p>A null reference does not represent a valid vault object.
     * Allowing it to reach Jackson would make the behaviour of the
     * serialization operation less explicit.</p>
     *
     * <p>For this reason, {@link VaultJsonMapper#toJson(VaultFile)}
     * performs an explicit null validation and throws
     * {@link IllegalArgumentException} when the supplied argument is null.</p>
     *
     * <p>This test verifies both the exception type and its message.
     * Checking the message ensures that the failure communicates clearly
     * which argument was invalid.</p>
     */
    @Test
    void shouldRejectNullVaultFileWhenSerializingToJson() {

        // Arrange

        // Create a VaultJsonMapper with a valid ObjectMapper dependency.
        //
        // The dependency itself must be valid so that the test isolates
        // the null VaultFile argument as the only invalid input.
        VaultJsonMapper vaultJsonMapper = new VaultJsonMapper(
                new ObjectMapper()
        );

        // Act and Assert

        // Execute toJson(null) and verify that it throws
        // IllegalArgumentException.
        //
        // assertThrows() executes the supplied operation.
        // If the expected exception is thrown, assertThrows() returns
        // the exception object so that its properties can be inspected.
        //
        // If no exception is thrown, or a different exception type is
        // thrown, the test fails.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vaultJsonMapper.toJson(null)
        );

        // Verify the exception message.
        //
        // getMessage() returns the explanatory message stored inside
        // the exception.
        //
        // This assertion ensures that the validation error remains
        // understandable and consistent for future maintainers.
        assertEquals(
                "VaultFile must not be null.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that Jackson serializes Java byte arrays using Base64 encoding.
     *
     * <p>The vault format contains binary information, such as the salt
     * and encrypted credential data. JSON does not have a dedicated binary
     * data type, so binary values must be represented using a textual format.</p>
     *
     * <p>Jackson handles this conversion automatically for Java byte arrays.
     * By default, it encodes their contents using Base64 and writes the
     * resulting text as a JSON string.</p>
     *
     * <p>This test creates a salt containing known byte values, calculates
     * its expected Base64 representation independently, serializes the vault
     * and verifies that the expected representation appears in the JSON.</p>
     *
     * <p>Using known byte values makes the test deterministic: the expected
     * Base64 result will always be the same for the same input array.</p>
     */
    @Test
    void shouldSerializeByteArraysAsBase64() {

        // Arrange

        // Create a byte array containing exactly 16 known values.
        //
        // Unlike 'new byte[16]', which initializes every element to zero,
        // this array uses explicit values so that the Base64 result can
        // be calculated and verified.
        //
        // Each integer literal is automatically converted to a byte
        // because all supplied values are within the byte range.
        //
        // The array has the exact length required by VaultFile.
        byte[] salt = {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        // Create a VaultFile containing the known salt.
        //
        // The format version is set to 1 and the credential collection
        // is empty because this test focuses exclusively on binary data
        // serialization.
        VaultFile vaultFile = new VaultFile(
                1,
                salt,
                List.of()
        );

        // Create the VaultJsonMapper with a real Jackson ObjectMapper.
        //
        // Jackson's default byte-array serializer will be used.
        // No custom serializer or additional configuration is necessary
        // for the Base64 conversion.
        VaultJsonMapper vaultJsonMapper = new VaultJsonMapper(
                new ObjectMapper()
        );

        // Calculate the expected Base64 representation independently.
        //
        // Base64.getEncoder() returns Java's standard Base64 encoder.
        // encodeToString(salt) converts the supplied byte array into
        // its Base64 textual representation.
        //
        // Calculating the expected value independently allows the test
        // to compare Jackson's output against a known encoding result,
        // instead of simply assuming that serialization succeeded.
        String expectedBase64 = Base64.getEncoder().encodeToString(salt);

        // Act

        // Convert the VaultFile object into JSON.
        //
        // During this operation, Jackson encounters the byte[] salt field
        // and automatically converts its binary contents into Base64 text.
        String json = vaultJsonMapper.toJson(vaultFile);

        // Assert

        // Verify that the resulting JSON contains the expected Base64 text.
        //
        // String.contains() returns true when the specified sequence of
        // characters exists anywhere inside the JSON string.
        //
        // This confirms that the binary salt was converted into the
        // expected textual representation during serialization.
        assertTrue(json.contains(expectedBase64));
    }
}
