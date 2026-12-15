
package com.passwordmanager.application.service;

// Import JUnit 5's Test annotation to identify individual test methods.
import org.junit.jupiter.api.Test;

import com.passwordmanager.application.port.MasterKeyDerivation;

// Import SecretKey to represent the AES encryption key managed by VaultSession.
import javax.crypto.SecretKey;

// Import SecretKeySpec to create a predictable AES key for testing.
import javax.crypto.spec.SecretKeySpec;

// Import static JUnit assertions to verify expected results and exceptions.
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;

/**
 * Unit tests for the {@link VaultSession} class.
 *
 * <p>This test class verifies the complete lifecycle of a vault session,
 * from its initial locked state to unlocking, accessing the derived
 * encryption key, and locking the vault again.</p>
 *
 * <p>The main responsibility of {@link VaultSession} is to manage the
 * availability of the AES encryption key while the vault is unlocked.
 * These tests verify that the key is stored after successful derivation,
 * can only be accessed while the vault is unlocked, and is no longer
 * accessible after the session is locked.</p>
 *
 * <p>The test suite also verifies the interaction with
 * {@link MasterKeyDeriver}. In particular, it checks that the session
 * supplies the correct master password and salt to the derivation
 * component and handles derivation failures without incorrectly
 * changing its state.</p>
 *
 * <p>A controlled test implementation of {@link MasterKeyDeriver}
 * is used to simulate key derivation. This avoids executing the real
 * PBKDF2-HMAC-SHA-256 algorithm, which performs 600,000 iterations
 * and would unnecessarily increase the execution time of these
 * unit tests.</p>
 *
 * <p>The fake implementation also allows the tests to return a
 * predictable AES key or simulate a derivation failure. This makes
 * it possible to verify the behaviour of {@link VaultSession}
 * independently of the cryptographic implementation.</p>
 *
 * <p>Each test follows the Arrange-Act-Assert (AAA) pattern:</p>
 *
 * <ul>
 *     <li><strong>Arrange:</strong> Prepare the session, fake dependency
 *     and test data required for the scenario.</li>
 *
 *     <li><strong>Act:</strong> Execute the operation being tested,
 *     such as unlocking or locking the vault.</li>
 *
 *     <li><strong>Assert:</strong> Verify the resulting session state,
 *     returned encryption key, interactions or expected exceptions.</li>
 * </ul>
 *
 * <p>These tests focus exclusively on session management. They do not
 * test file persistence, credential encryption, credential storage
 * or the actual PBKDF2 implementation, which are covered by their
 * respective test classes.</p>
 *
 * @see VaultSession
 * @see MasterKeyDeriver
 * @see SecretKey
 */
class VaultSessionTest {

    /**
     * Fake implementation of MasterKeyDeriver used for testing VaultSession.
     *
     * <p>This class avoids performing real cryptographic key derivation.
     * It returns a predefined test key and allows tests to simulate
     * derivation failures.</p>
     *
     * <p>It also stores copies of the arguments received by deriveKey(),
     * allowing tests to verify that VaultSession passes the correct
     * master password and salt.</p>
     */
    private static class FakeMasterKeyDeriver implements MasterKeyDerivation {

        // Predefined AES key returned when key derivation succeeds.
        // A 32-byte array represents a 256-bit AES key.
        // SecretKeySpec wraps these bytes in an object implementing SecretKey.
        SecretKey testKey = new SecretKeySpec(new byte[32], "AES");

        // Stores a copy of the master password received by deriveKey().
        private char[] receivedPassword;

        // Stores a copy of the salt received by deriveKey().
        private byte[] receivedSalt;

        // Optional exception used to simulate a key derivation failure.
        // The value is null by default, meaning that no failure is configured.
        private RuntimeException derivationException;

        /**
         * Configures the fake implementation to throw an exception
         * when deriveKey() is called.
         *
         * @param exception the exception to simulate during key derivation
         */
        void setDerivationException(RuntimeException exception) {

            // Store the exception supplied by the test.
            // If the value is null, the fake will simulate a successful derivation.
            this.derivationException = exception;
        }

        /**
         * Simulates the master key derivation process for unit testing.
         *
         * <p>Unlike the real MasterKeyDeriver, this fake implementation
         * does not perform any cryptographic operation. Instead, it stores
         * copies of the received arguments and returns a predefined test key.</p>
         *
         * <p>It can also simulate a derivation failure by throwing a
         * configured exception. This allows tests to verify how VaultSession
         * behaves when key derivation does not complete successfully.</p>
         *
         * @param masterPassword the master password received from VaultSession
         * @param salt the salt received from VaultSession
         * @return the predefined test encryption key when derivation succeeds
         * @throws RuntimeException if a derivation exception has been configured
         */
        @Override
        public SecretKey deriveKey(char[] masterPassword, byte[] salt) {

            // Store a copy of the master password received by this method.
            // The clone() method creates a new array containing the same characters.
            // This prevents the test from storing a direct reference to the original array.
            // It also allows us to verify later that VaultSession passed the expected password.
            this.receivedPassword = masterPassword.clone();

            // Store a copy of the salt received by this method.
            // A salt is a byte array used during key derivation.
            // Creating a clone allows the test to inspect the received salt independently
            // of the original array supplied by the test.
            this.receivedSalt = salt.clone();

            // Check whether the test has configured an exception to simulate
            // a failure during the master key derivation process.
            // The derivationException field is null by default, meaning that
            // no failure has been configured.
            if (derivationException != null) {

                // Throw the previously configured exception.
                // This immediately interrupts the execution of this method.
                // The test can then verify that VaultSession correctly handles
                // the failure and does not incorrectly unlock the vault.
                throw derivationException;
            }

            // If no exception was configured, simulate a successful derivation.
            // Instead of performing real PBKDF2 key derivation, return the predefined
            // AES test key stored in the testKey field.
            // This makes unit tests faster and ensures that they do not depend
            // on actual cryptographic key generation.
            return testKey;
        }
    }

    /**
     * Verifies that a newly created vault session starts in the locked state.
     *
     * <p>A new session must not provide access to an encryption key until
     * the user has successfully unlocked the vault.</p>
     */
    @Test
    void shouldStartInLockedState() {

        // Arrange: create a fake key deriver and a new vault session.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Act: check whether the vault session is unlocked.
        boolean unlocked = vaultSession.isUnlocked();

        // Assert: verify that the session starts locked.
        assertFalse(unlocked);
    }

    /**
     * Verifies that the constructor rejects a null MasterKeyDeriver dependency.
     *
     * <p>The key derivation component is mandatory because the session
     * needs it to generate the AES encryption key when unlocking the vault.</p>
     */
    @Test
    void shouldRejectNullMasterKeyDeriver() {

        // Arrange: prepare a null reference instead of a key deriver.
        MasterKeyDerivation masterKeyDeriver = null;

        // Act and Assert: verify that construction throws NullPointerException.
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new VaultSession(masterKeyDeriver)
        );

        // Verify the exception message.
        assertEquals(
                "Master key derivation must not be null.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that unlocking the vault stores the derived AES key
     * and changes the session state to unlocked.
     *
     * <p>The fake key deriver returns a predefined AES key, allowing
     * this test to verify that VaultSession retains the exact key
     * returned by its dependency.</p>
     */
    @Test
    void shouldUnlockVaultAndStoreDerivedKey() {

        // Arrange: create the fake key deriver and the vault session.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Prepare fictional test data.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        // Act: unlock the vault using the test password and salt.
        vaultSession.unlock(masterPassword, salt);

        // Assert: verify that the vault session is unlocked.
        assertTrue(vaultSession.isUnlocked());

        // Verify that the session stores the key returned by the fake deriver.
        assertSame(fakeMasterKeyDeriver.testKey, vaultSession.getMasterKey());
    }

    /**
     * Verifies that VaultSession passes the supplied salt and master password
     * to MasterKeyDeriver without modifying their contents.
     */
    @Test
    void shouldPassMasterPasswordAndSaltToKeyDeriver() {

        // Arrange: create the fake dependency and the vault session.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Prepare fictional password and salt values.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        // Fill the salt with predictable test values.
        for (int i = 0; i < salt.length; i++) {
            salt[i] = (byte) i;
        }

        // Act: unlock the vault.
        vaultSession.unlock(masterPassword, salt);

        // Assert: verify that the original arguments were passed correctly.
        assertArrayEquals(masterPassword, fakeMasterKeyDeriver.receivedPassword);
        assertArrayEquals(salt, fakeMasterKeyDeriver.receivedSalt);

        // Verify that the original password and salt were not modified.
        assertArrayEquals("TestMasterPassword123!".toCharArray(), masterPassword);
        assertArrayEquals(fakeMasterKeyDeriver.receivedSalt, salt);
    }

    /**
     * Verifies that accessing the master encryption key is not allowed
     * while the vault session is locked.
     *
     * <p>A locked vault must prevent access to its encryption key.
     * This ensures that operations requiring the key cannot use it
     * before the user successfully unlocks the vault.</p>
     *
     * <p>The test also verifies the exception message returned when
     * an attempt is made to access the key in the locked state.</p>
     */
    @Test
    void shouldRejectMasterKeyAccessWhenVaultIsLocked() {

        // Arrange: create a new vault session with a fake key deriver.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Act and Assert: verify that accessing the key throws an exception.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                vaultSession::getMasterKey
        );

        // Verify the exception message.
        assertEquals("Vault is locked.", exception.getMessage());

        // Verify that the session remains locked.
        assertFalse(vaultSession.isUnlocked());
    }

    /**
     * Verifies that locking an unlocked vault prevents further access
     * to the master encryption key.
     *
     * <p>The test first unlocks the vault using a fake key deriver.
     * It then locks the session and verifies that the unlocked state
     * is disabled and the master key is no longer accessible.</p>
     */
    @Test
    void shouldLockVaultAndPreventMasterKeyAccess() {

        // Arrange: create a vault session with a fake key deriver.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Prepare fictitious master password and salt values.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        // Unlock the vault before testing the locking operation.
        vaultSession.unlock(masterPassword, salt);

        // Verify that the vault was successfully unlocked.
        assertTrue(vaultSession.isUnlocked());

        // Act: lock the vault session.
        vaultSession.lock();

        // Assert: verify that the vault is locked again.
        assertFalse(vaultSession.isUnlocked());

        // Verify that accessing the master key is no longer permitted.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                vaultSession::getMasterKey
        );

        // Verify the exception message.
        assertEquals("Vault is locked.", exception.getMessage());
    }

    /**
     * Verifies that locking an already locked vault does not cause
     * an error and preserves the locked state.
     *
     * <p>The lock operation should be idempotent. This means that
     * calling it multiple times must produce the same final state
     * as calling it once.</p>
     */
    @Test
    void shouldRemainLockedWhenLockingAlreadyLockedVault() {

        // Arrange: create a new vault session.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Act: lock the vault twice.
        vaultSession.lock();
        vaultSession.lock();

        // Assert: verify that the vault remains locked.
        assertFalse(vaultSession.isUnlocked());

        // Verify that the master key cannot be accessed.
        assertThrows(
                IllegalStateException.class,

                // Method reference (::) passes the getMasterKey method to JUnit
                // without executing it immediately.
                // JUnit executes the method to verify that the expected exception is thrown.
                vaultSession::getMasterKey
        );
    }

    /**
     * Verifies that the vault remains locked when master key derivation fails.
     *
     * <p>If key derivation throws an exception, the session must not
     * transition to the unlocked state.</p>
     */
    @Test
    void shouldRemainLockedWhenKeyDerivationFails() {

        // Arrange: create a fake key deriver configured to simulate a failure.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();

        // Create the exception that the fake key deriver will throw.
        IllegalArgumentException expectedException =
                new IllegalArgumentException("Master key derivation failed.");

        // Configure the fake dependency to throw the expected exception.
        fakeMasterKeyDeriver.setDerivationException(expectedException);

        // Create a vault session using the configured fake dependency.
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Prepare fictional master password and salt values.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        // Act: attempt to unlock the vault and capture the expected exception.
        IllegalArgumentException actualException = assertThrows(
                IllegalArgumentException.class,
                () -> vaultSession.unlock(masterPassword, salt)
        );

        // Assert: verify that the exact exception configured in the fake was propagated.
        assertSame(expectedException, actualException);

        // Verify that the vault remains locked because key derivation failed.
        assertFalse(vaultSession.isUnlocked());

        // Verify that the master key cannot be accessed after the failed attempt.
        assertThrows(
                IllegalStateException.class,
                vaultSession::getMasterKey
        );
    }

    /**
     * Verifies that a failed key derivation does not replace the existing
     * master key or change the state of an already unlocked vault.
     *
     * <p>The test first unlocks the vault successfully. It then configures
     * the fake key deriver to throw an exception during a second unlock
     * attempt.</p>
     *
     * <p>Because the new key derivation fails, the previously stored key
     * must remain unchanged and the vault must remain unlocked.</p>
     */
    @Test
    void shouldPreserveExistingMasterKeyWhenReunlockingFails() {

        // Arrange: create a fake key deriver and a new vault session.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Prepare fictional master password and salt values.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        // Perform the first unlock successfully.
        vaultSession.unlock(masterPassword, salt);

        // Store a reference to the master key currently used by the session.
        SecretKey originalMasterKey = vaultSession.getMasterKey();

        // Create an exception to simulate a failure during the second derivation.
        IllegalArgumentException expectedException =
                new IllegalArgumentException("Master key derivation failed.");

        // Configure the fake deriver to throw the exception on its next invocation.
        fakeMasterKeyDeriver.setDerivationException(expectedException);

        // Act: attempt to unlock the already unlocked vault again.
        IllegalArgumentException actualException = assertThrows(
                IllegalArgumentException.class,
                () -> vaultSession.unlock(masterPassword, salt)
        );

        // Assert: verify that the expected exception was propagated.
        assertSame(expectedException, actualException);

        // Verify that the vault remains unlocked.
        assertTrue(vaultSession.isUnlocked());

        // Verify that the original master key has not been replaced.
        assertSame(originalMasterKey, vaultSession.getMasterKey());
    }

    /**
     * Verifies that a vault session can be unlocked again after it
     * has been locked.
     *
     * <p>The test first unlocks the vault, locks the session, and then
     * unlocks it again using the same fictional password and salt.</p>
     *
     * <p>The second unlock must derive and store the key successfully,
     * allowing the session to return to the unlocked state.</p>
     */
    @Test
    void shouldUnlockVaultAgainAfterBeingLocked() {

        // Arrange: create a fake key deriver and a new vault session.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Prepare fictional master password and salt values.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        // Unlock the vault for the first time.
        vaultSession.unlock(masterPassword, salt);

        // Lock the vault before attempting to unlock it again.
        vaultSession.lock();

        // Verify that the lock operation changed the session state.
        assertFalse(vaultSession.isUnlocked());

        // Act: unlock the vault again using the same password and salt.
        vaultSession.unlock(masterPassword, salt);

        // Assert: verify that the vault has successfully been unlocked again.
        assertTrue(vaultSession.isUnlocked());

        // Verify that the session provides the key returned by the fake deriver.
        assertSame(fakeMasterKeyDeriver.testKey, vaultSession.getMasterKey());
    }

    /**
     * Verifies that unlocking the vault does not modify the original
     * master password or salt arrays supplied by the caller.
     *
     * <p>The test creates copies of both arrays before unlocking the vault.
     * After the operation, it compares the original arrays with those
     * copies to ensure that their contents remain unchanged.</p>
     */
    @Test
    void shouldNotModifyOriginalPasswordOrSaltArraysWhenUnlocking() {

        // Arrange: create a fake key deriver and a new vault session.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Prepare fictional master password and salt values.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        // Fill the salt with fictional test values.
        Arrays.fill(salt, (byte) 7);

        // Create copies of the original arrays before unlocking.
        char[] originalPassword = masterPassword.clone();
        byte[] originalSalt = salt.clone();

        // Act: unlock the vault using the original arrays.
        vaultSession.unlock(masterPassword, salt);

        // Assert: verify that the original password remains unchanged.
        assertArrayEquals(originalPassword, masterPassword);

        // Verify that the original salt remains unchanged.
        assertArrayEquals(originalSalt, salt);
    }


    /**
     * Verifies that the vault session maintains the correct state
     * after multiple lock and unlock operations.
     *
     * <p>The test performs several state transitions and checks that
     * each operation produces the expected session state.</p>
     */
    @Test
    void shouldMaintainCorrectStateAfterMultipleLockAndUnlockOperations() {

        // Arrange: create a fake key deriver and a new vault session.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Prepare fictional master password and salt values.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        // Act and Assert: perform the first unlock operation.
        vaultSession.unlock(masterPassword, salt);
        assertTrue(vaultSession.isUnlocked());

        // Lock the vault and verify its state.
        vaultSession.lock();
        assertFalse(vaultSession.isUnlocked());

        // Unlock the vault again and verify its state.
        vaultSession.unlock(masterPassword, salt);
        assertTrue(vaultSession.isUnlocked());

        // Lock the vault a second time and verify its state.
        vaultSession.lock();
        assertFalse(vaultSession.isUnlocked());

        // Unlock the vault one final time.
        vaultSession.unlock(masterPassword, salt);

        // Assert: verify that the vault is unlocked and its key is accessible.
        assertTrue(vaultSession.isUnlocked());
        assertSame(fakeMasterKeyDeriver.testKey, vaultSession.getMasterKey());
    }

    /**
     * Verifies that the vault remains locked when the key derivation
     * process unexpectedly returns null.
     *
     * <p>A null encryption key must never be accepted as a valid
     * derived key. The session must reject the result and remain
     * in its initial locked state.</p>
     */
    @Test
    void shouldRemainLockedWhenKeyDerivationReturnsNull() {

        // Arrange: create a fake key deriver and a new vault session.
        FakeMasterKeyDeriver fakeMasterKeyDeriver = new FakeMasterKeyDeriver();
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Configure the fake deriver to return null instead of an AES key.
        fakeMasterKeyDeriver.testKey = null;

        // Prepare fictional master password and salt values.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        // Act: attempt to unlock the vault and capture the expected exception.
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> vaultSession.unlock(masterPassword, salt)
        );

        // Assert: verify the exception message.
        assertEquals("Derived master key must not be null.", exception.getMessage());

        // Verify that the vault remains locked.
        assertFalse(vaultSession.isUnlocked());

        // Verify that the master key cannot be accessed.
        assertThrows(
                IllegalStateException.class,
                vaultSession::getMasterKey
        );
    }

}
