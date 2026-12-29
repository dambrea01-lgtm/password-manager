
package com.passwordmanager.application.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import com.passwordmanager.application.port.MasterKeyDerivation;
import com.passwordmanager.application.port.MasterPasswordValidation;
import com.passwordmanager.application.port.PasswordVerification;
import com.passwordmanager.application.port.PasswordVerifierGenerator;
import com.passwordmanager.application.port.SaltGenerator;
import com.passwordmanager.application.port.VaultMetadataStorage;
import com.passwordmanager.application.port.VaultStorage;
import com.passwordmanager.domain.model.VaultMetadata;

/**
 * Application service responsible for managing vault creation and unlocking.
 *
 * <p>This service coordinates vault storage, metadata persistence,
 * salt generation, password verifier generation, password verification,
 * and master key derivation.</p>
 *
 * <p>It keeps the application layer independent of concrete infrastructure
 * implementations by relying on application ports.</p>
 */
public class VaultService {

    /**
     * Validates master passwords before they are used to create
     * password-protected vaults.
     */
    private final MasterPasswordValidation masterPasswordValidation;

    /**
     * Provides access to vault storage operations.
     */
    private final VaultStorage vaultStorage;

    /**
     * Derives the master encryption key from the master password
     * and the cryptographic salt.
     */
    private final MasterKeyDerivation masterKeyDerivation;

    /**
     * Verifies supplied master passwords against stored verifiers.
     */
    private final PasswordVerification passwordVerification;

    /**
     * Generates cryptographically secure random salts.
     */
    private final SaltGenerator saltGenerator;

    /**
     * Provides access to vault metadata storage operations.
     */
    private final VaultMetadataStorage vaultMetadataStorage;

    /**
     * Generates password verifiers during vault creation.
     */
    private final PasswordVerifierGenerator passwordVerifierGenerator;

    /**
     * Shared vault session used by the application and credential repository.
     *
     * <p>When provided, this instance ensures that the master encryption
     * key derived during unlocking is available to the encrypted
     * credential repository.</p>
     */
    private final VaultSession vaultSession;

    /**
     * Creates a VaultService without authentication dependencies.
     *
     * <p>This constructor preserves compatibility with workflows
     * that only require basic vault creation.</p>
     *
     * @param vaultStorage storage used to create and manage vault files
     * @param saltGenerator generator used to create cryptographic salts
     * @param vaultMetadataStorage storage used to persist vault metadata
     * @param passwordVerifierGenerator generator used to create password verifiers
     */
    public VaultService(
            VaultStorage vaultStorage,
            SaltGenerator saltGenerator,
            VaultMetadataStorage vaultMetadataStorage,
            PasswordVerifierGenerator passwordVerifierGenerator
    ) {
        this(
                vaultStorage,
                saltGenerator,
                vaultMetadataStorage,
                passwordVerifierGenerator,
                null,
                null,
                null,
                null
        );
    }

    /**
     * Creates a VaultService with authentication dependencies.
     *
     * <p>This constructor preserves compatibility with existing
     * application workflows that do not provide a shared session.</p>
     *
     * @param vaultStorage storage used to create and manage vault files
     * @param saltGenerator generator used to create cryptographic salts
     * @param vaultMetadataStorage storage used to persist vault metadata
     * @param passwordVerifierGenerator generator used to create password verifiers
     * @param masterKeyDerivation service used to derive the master encryption key
     * @param passwordVerification service used to verify the master password
     * @param masterPasswordValidation service used to validate master passwords
     */
    public VaultService(
            VaultStorage vaultStorage,
            SaltGenerator saltGenerator,
            VaultMetadataStorage vaultMetadataStorage,
            PasswordVerifierGenerator passwordVerifierGenerator,
            MasterKeyDerivation masterKeyDerivation,
            PasswordVerification passwordVerification,
            MasterPasswordValidation masterPasswordValidation
    ) {
        this(
                vaultStorage,
                saltGenerator,
                vaultMetadataStorage,
                passwordVerifierGenerator,
                masterKeyDerivation,
                passwordVerification,
                masterPasswordValidation,
                null
        );
    }

    /**
     * Creates a VaultService with all dependencies, including an optional
     * shared vault session.
     *
     * <p>The shared session must be the same instance used by the encrypted
     * credential repository. This allows both components to access
     * the same unlocked master encryption key.</p>
     *
     * @param vaultStorage storage used to create and manage vault files
     * @param saltGenerator generator used to create cryptographic salts
     * @param vaultMetadataStorage storage used to persist vault metadata
     * @param passwordVerifierGenerator generator used to create password verifiers
     * @param masterKeyDerivation service used to derive the master encryption key
     * @param passwordVerification service used to verify the master password
     * @param masterPasswordValidation service used to validate master passwords
     * @param vaultSession shared session used to manage the unlocked vault
     */
    public VaultService(
            VaultStorage vaultStorage,
            SaltGenerator saltGenerator,
            VaultMetadataStorage vaultMetadataStorage,
            PasswordVerifierGenerator passwordVerifierGenerator,
            MasterKeyDerivation masterKeyDerivation,
            PasswordVerification passwordVerification,
            MasterPasswordValidation masterPasswordValidation,
            VaultSession vaultSession
    ) {
        this.vaultStorage = Objects.requireNonNull(
                vaultStorage,
                "VaultStorage must not be null."
        );

        this.saltGenerator = Objects.requireNonNull(
                saltGenerator,
                "SaltGenerator must not be null."
        );

        this.vaultMetadataStorage = Objects.requireNonNull(
                vaultMetadataStorage,
                "Vault metadata storage must not be null."
        );

        this.passwordVerifierGenerator = Objects.requireNonNull(
                passwordVerifierGenerator,
                "Password verifier generator must not be null."
        );

        this.masterKeyDerivation = masterKeyDerivation;
        this.passwordVerification = passwordVerification;
        this.masterPasswordValidation = masterPasswordValidation;
        this.vaultSession = vaultSession;
    }

    /**
     * Checks whether a complete password vault exists.
     *
     * @return true if both the vault and its metadata exist;
     *         false otherwise
     */
    public boolean vaultExists() {

        // Check whether the encrypted vault file exists.
        boolean vaultFileExists = vaultStorage.exists();

        // Check whether the authentication metadata exists.
        boolean metadataExists = vaultMetadataStorage.exists();

        // A complete vault requires both files to be present.
        return vaultFileExists && metadataExists;
    }

    /**
     * Creates an empty vault without password protection metadata.
     *
     * @throws IllegalStateException if a vault already exists
     * @throws NullPointerException if the salt generator returns null
     * @throws IllegalArgumentException if the generated salt has an invalid length
     * @throws UncheckedIOException if vault creation fails
     */
    public void createVault() {

        ensureVaultDoesNotExist();

        byte[] salt = saltGenerator.generateSalt();

        try {
            Objects.requireNonNull(
                    salt,
                    "Generated salt must not be null."
            );

            if (salt.length != 16) {
                throw new IllegalArgumentException(
                        "Generated salt must contain exactly 16 bytes."
                );
            }

            vaultStorage.createEmptyVault(salt);

        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Failed to create the vault.",
                    exception
            );

        } finally {
            if (salt != null) {
                Arrays.fill(salt, (byte) 0);
            }
        }
    }

    /**
     * Creates a password-protected vault.
     *
     * <p>The method generates a cryptographic salt and a password verifier,
     * persists the resulting metadata, and then creates the empty vault.</p>
     *
     * <p>If vault creation fails after metadata has been saved, the method
     * attempts to delete the metadata to avoid leaving an inconsistent
     * partially created vault.</p>
     *
     * @param masterPassword password used to protect the vault
     */
    public void createVault(char[] masterPassword) {

        // Ensure that master password validation is configured.
        if (masterPasswordValidation == null) {
            throw new IllegalStateException(
                    "Master password validation is not configured."
            );
        }

        // Validate the password against the application's security requirements.
        masterPasswordValidation.validate(masterPassword);

        if (vaultStorage.exists()) {
            throw new IllegalStateException("A vault already exists.");
        }

        if (vaultMetadataStorage.exists()) {
            throw new IllegalStateException(
                    "Vault metadata already exists."
            );
        }

        byte[] salt = null;
        byte[] verifier = null;

        try {
            salt = saltGenerator.generateSalt();

            Objects.requireNonNull(
                    salt,
                    "Generated salt must not be null."
            );

            if (salt.length != 16) {
                throw new IllegalArgumentException(
                        "Generated salt must contain exactly 16 bytes."
                );
            }

            verifier = passwordVerifierGenerator.generateVerifier(
                    masterPassword,
                    salt
            );

            Objects.requireNonNull(
                    verifier,
                    "Generated password verifier must not be null."
            );

            if (verifier.length != 32) {
                throw new IllegalArgumentException(
                        "Password verifier must contain exactly 32 bytes."
                );
            }

            VaultMetadata metadata = new VaultMetadata(salt, verifier);

            // Save metadata separately to preserve its specific error message.
            try {
                vaultMetadataStorage.save(metadata);

            } catch (IOException exception) {
                throw new UncheckedIOException(
                        "Failed to save vault metadata.",
                        exception
                );
            }

            // Create the vault after metadata has been persisted.
            try {
                vaultStorage.createEmptyVault(salt);

            } catch (IOException creationException) {

                // Attempt to roll back metadata if vault creation fails.
                try {
                    vaultMetadataStorage.delete();

                } catch (IOException rollbackException) {

                    // Preserve the original failure.
                    creationException.addSuppressed(rollbackException);
                }

                throw new UncheckedIOException(
                        "Failed to create the vault.",
                        creationException
                );
            }

        } finally {
            // Clear temporary cryptographic material from memory.
            if (salt != null) {
                Arrays.fill(salt, (byte) 0);
            }

            if (verifier != null) {
                Arrays.fill(verifier, (byte) 0);
            }
        }
    }

    /**
     * Returns the validation errors found in a master password.
     *
     * @param masterPassword password to inspect
     * @return a list containing every validation error;
     *         an empty list means the password is valid
     * @throws IllegalStateException if password validation is not configured
     */
    public List<String> getMasterPasswordValidationErrors(
            char[] masterPassword
    ) {

        // Ensure that password validation is available.
        if (masterPasswordValidation == null) {
            throw new IllegalStateException(
                    "Master password validation is not configured."
            );
        }

        // Delegate validation to the configured application port.
        return masterPasswordValidation.getValidationErrors(masterPassword);
    }

    /**
     * Unlocks an existing vault after verifying the master password.
     *
     * <p>When a shared session has been injected, that session is unlocked
     * and returned. Otherwise, a new session is created for compatibility
     * with existing constructors.</p>
     *
     * @param masterPassword master password used to unlock the vault
     * @return an unlocked vault session
     */
    public VaultSession unlockVault(char[] masterPassword) {

        // Validate the password before accessing storage or cryptographic services.
        if (masterPassword == null
                || masterPassword.length == 0
                || isBlankPassword(masterPassword)) {

            throw new IllegalArgumentException(
                    "Master password must not be null, empty or blank."
            );
        }

        ensureAuthenticationDependenciesAvailable();

        if (!vaultStorage.exists()) {
            throw new IllegalStateException("Vault does not exist.");
        }

        if (!vaultMetadataStorage.exists()) {
            throw new IllegalStateException(
                    "Vault metadata does not exist."
            );
        }

        // Load the metadata required for password verification and key derivation.
        VaultMetadata metadata;

        try {
            metadata = vaultMetadataStorage.load();

        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Failed to load vault metadata.",
                    exception
            );
        }

        // Ensure that the metadata storage returned a valid object.
        if (metadata == null) {
            throw new IllegalStateException(
                    "Vault metadata is invalid."
            );
        }

        byte[] salt = null;
        byte[] expectedVerifier = null;

        try {
            // Obtain defensive copies of the cryptographic metadata.
            salt = metadata.salt();
            expectedVerifier = metadata.passwordVerifier();

            // Verify the password before deriving the master encryption key.
            boolean passwordMatches = passwordVerification.verifyPassword(
                    masterPassword,
                    salt,
                    expectedVerifier
            );

            if (!passwordMatches) {
                throw new IllegalStateException(
                        "Incorrect master password."
                );
            }

            // Reuse the injected session when available.
            // Otherwise, create a session for backward compatibility.
            VaultSession session = vaultSession != null
                    ? vaultSession
                    : new VaultSession(masterKeyDerivation);

            // Unlock the selected session using the verified password.
            session.unlock(masterPassword, salt);

            return session;

        } finally {
            // Clear temporary copies of sensitive metadata.
            if (salt != null) {
                Arrays.fill(salt, (byte) 0);
            }

            if (expectedVerifier != null) {
                Arrays.fill(expectedVerifier, (byte) 0);
            }
        }
    }

    /**
     * Checks whether the authentication dependencies are configured.
     *
     * @throws IllegalStateException if a required dependency is missing
     */
    private void ensureAuthenticationDependenciesAvailable() {

        if (masterKeyDerivation == null) {
            throw new IllegalStateException(
                    "Master key derivation is not configured."
            );
        }

        if (passwordVerification == null) {
            throw new IllegalStateException(
                    "Password verification is not configured."
            );
        }
    }

    /**
     * Checks whether a password contains only whitespace characters.
     *
     * <p>The method examines the character array directly and does not
     * create an immutable String containing the password.</p>
     *
     * @param password password to inspect
     * @return true if every character is whitespace; otherwise false
     */
    private boolean isBlankPassword(char[] password) {

        for (char character : password) {
            if (!Character.isWhitespace(character)) {
                return false;
            }
        }

        return true;
    }

    /**
     * Ensures that neither the vault file nor its metadata already exists.
     *
     * @throws IllegalStateException if a vault or its metadata already exists
     */
    private void ensureVaultDoesNotExist() {

        // Check whether the vault file already exists.
        if (vaultStorage.exists()) {
            throw new IllegalStateException("A vault already exists.");
        }

        // Check whether vault metadata already exists.
        if (vaultMetadataStorage.exists()) {
            throw new IllegalStateException("Vault metadata already exists.");
        }
    }

    /**
     * Deletes the password vault after successfully authenticating
     * the master password.
     *
     * <p>The vault file is deleted first, followed by its metadata.
     * The session used for authentication is locked after the operation.</p>
     *
     * @param masterPassword master password used to authenticate deletion
     */
    public void deleteVault(char[] masterPassword) {

        // Authenticate the password and unlock the vault session.
        VaultSession session = unlockVault(masterPassword);

        try {

            // Delete the encrypted vault data first.
            vaultStorage.delete();

            try {

                // Delete authentication metadata after vault deletion.
                vaultMetadataStorage.delete();

            } catch (IOException exception) {

                // Report incomplete cleanup if metadata deletion fails.
                throw new UncheckedIOException(
                        "Vault data was deleted, but vault metadata could not be deleted.",
                        exception
                );
            }

        } catch (IOException exception) {

            // Wrap any I/O error that occurs while deleting the vault.
            throw new UncheckedIOException(
                    "Failed to delete the vault.",
                    exception
            );

        } finally {

            // Lock the session and discard its master encryption key.
            session.lock();
        }
    }
}
