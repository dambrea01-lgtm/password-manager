package com.passwordmanager.infrastructure.security;

// JUnit 5 annotations used to define and organize unit tests.
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// JUnit 5 assertions used to verify expected test outcomes.
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link MasterKeyDeriver}.
 *
 * <p>This test class verifies the behavior of the master key
 * derivation component, focusing initially on cryptographically
 * secure random salt generation.</p>
 *
 * <p>The tests verify the following requirements:</p>
 *
 * <ul>
 *     <li>Generated salts must never be null.</li>
 *     <li>Generated salts must contain exactly 16 bytes.</li>
 *     <li>Consecutive salt generation operations should produce
 *     different values.</li>
 * </ul>
 *
 * <p>These tests help ensure that the salt generation mechanism
 * complies with the requirements established by the
 * {@link MasterKeyDeriver} implementation.</p>
 *
 * <p>All test data is fictional and is used exclusively
 * for testing purposes.</p>
 *
 * <p>Tests follow the Arrange-Act-Assert (AAA) pattern to
 * maintain a consistent structure, improve readability
 * and make failures easier to identify.</p>
 *
 * @see MasterKeyDeriver
 */
class MasterKeyDeriverTest {

    /**
     * Component under test.
     *
     * <p>A fresh instance is created before each test to ensure
     * that individual test executions remain independent.</p>
     */
    private MasterKeyDeriver masterKeyDeriver;

    /**
     * Initializes the component under test before each test.
     *
     * <p>JUnit executes this method before every test method,
     * ensuring that each test receives a newly initialized
     * {@link MasterKeyDeriver} instance.</p>
     *
     * <p>This prevents accidental dependencies between tests
     * and helps maintain test isolation.</p>
     */
    @BeforeEach
    void setUp() {
        masterKeyDeriver = new MasterKeyDeriver();
    }

    /**
     * Verifies that {@link MasterKeyDeriver#generateSalt()}
     * returns a non-null salt containing exactly 16 bytes.
     *
     * <p>The salt length is configured through the
     * {@code SALT_LENGTH_BYTES} constant in the component.</p>
     *
     * <p>A 16-byte salt provides 128 bits of random data and
     * is the configured salt size for the PBKDF2 key
     * derivation process.</p>
     *
     * <p>This test ensures that the generated salt complies
     * with the expected length and that the method returns
     * a valid byte array.</p>
     */
    @Test
    void generateSaltShouldReturn16Bytes() {

        // Arrange
        // The MasterKeyDeriver instance is initialized in setUp().

        // Act
        byte[] salt = masterKeyDeriver.generateSalt();

        // Assert
        assertNotNull(salt);
        assertEquals(16, salt.length);
    }

    /**
     * Verifies that consecutive calls to
     * {@link MasterKeyDeriver#generateSalt()} produce
     * different salt values.
     *
     * <p>Each independent key derivation should use a newly
     * generated random salt. This ensures that identical
     * master passwords do not automatically produce
     * identical derived keys.</p>
     *
     * <p>The test compares the contents of both byte arrays
     * rather than their object references.</p>
     *
     * <p>Although a cryptographically secure random generator
     * makes collisions extremely unlikely, random generation
     * cannot mathematically guarantee that two generated
     * salts will always be different.</p>
     */
    @Test
    void generateSaltShouldProduceDifferentValues() {

        // Arrange
        // No additional setup is required.

        // Act
        byte[] firstSalt = masterKeyDeriver.generateSalt();
        byte[] secondSalt = masterKeyDeriver.generateSalt();

        // Assert
        assertFalse(
                java.util.Arrays.equals(firstSalt, secondSalt),
                "Consecutive salt generations should produce different values."
        );
    }
}