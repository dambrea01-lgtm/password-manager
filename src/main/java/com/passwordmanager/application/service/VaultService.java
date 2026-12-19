
package com.passwordmanager.application.service;

import java.util.List;

// Application layer port for deriving the master encryption key.
import com.passwordmanager.application.port.MasterKeyDerivation;

// Application layer port for verifying master passwords against stored verifiers.
import com.passwordmanager.application.port.PasswordVerification;

// Application layer port for generating password verifiers during vault creation.
import com.passwordmanager.application.port.PasswordVerifierGenerator;

// Application layer port for generating cryptographic salts.
import com.passwordmanager.application.port.SaltGenerator;

// Application layer port for persisting and retrieving vault metadata.
import com.passwordmanager.application.port.VaultMetadataStorage;

// Application layer port for creating and managing vault storage.
import com.passwordmanager.application.port.VaultStorage;

// Domain model containing the cryptographic metadata required by the vault.
import com.passwordmanager.domain.model.VaultMetadata;

// Provides checked exceptions for input/output operations.
import java.io.IOException;

// Converts checked I/O exceptions into unchecked exceptions.
import java.io.UncheckedIOException;

// Provides utility methods for manipulating arrays.
import java.util.Arrays;

// Provides utility methods for validating and handling object references.
import java.util.Objects;

// Application layer port for validating master passwords.
import com.passwordmanager.application.port.MasterPasswordValidation;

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
     *
     * <p>This dependency keeps password validation independent from
     * the vault creation logic and allows the application layer
     * to rely on an abstraction instead of a concrete implementation.</p>
     */
    private final MasterPasswordValidation masterPasswordValidation;

    /**
     * Provides access to the vault storage operations.
     *
     * <p>This dependency is responsible for checking whether a vault
     * exists and creating the vault file.</p>
     */
    private final VaultStorage vaultStorage;

    /**
     * Derives the master encryption key from the master password
     * and the cryptographic salt.
     *
     * <p>The derived key is used to encrypt and decrypt vault credentials.</p>
     */
    private final MasterKeyDerivation masterKeyDerivation;

    /**
     * Verifies whether a supplied master password matches the
     * password verifier stored in the vault metadata.
     *
     * <p>Password verification takes place before deriving the
     * master encryption key.</p>
     */
    private final PasswordVerification passwordVerification;

    /**
     * Generates cryptographically secure random salts.
     *
     * <p>A salt is generated when creating a new vault and stored
     * as part of the vault metadata.</p>
     */
    private final SaltGenerator saltGenerator;

    /**
     * Provides access to the vault metadata storage operations.
     *
     * <p>This dependency is responsible for saving, loading,
     * checking and deleting vault metadata.</p>
     */
    private final VaultMetadataStorage vaultMetadataStorage;

    /**
     * Generates a password verifier from the master password
     * and the generated cryptographic salt.
     *
     * <p>The verifier is stored in the vault metadata and later
     * used to authenticate the master password.</p>
     */
    private final PasswordVerifierGenerator passwordVerifierGenerator;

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
                null
        );
    }

    /**
     * Creates a VaultService with the required dependencies.
     *
     * <p>The authentication and password validation dependencies
     * are optional during construction to preserve compatibility
     * with workflows that only create basic vaults.</p>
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
    }

    /**
     * Checks whether a complete password vault exists.
     *
     * <p>A vault is considered to exist only when both the encrypted
     * vault file and its authentication metadata are present.</p>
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
     * @throws IllegalArgumentException if the password or generated
     *                                  cryptographic data is invalid
     * @throws IllegalStateException if a vault or its metadata already exists
     * @throws UncheckedIOException if metadata or vault persistence fails
     */
    public void createVault(char[] masterPassword) {
        // Ensure that master password validation is configured before proceeding.
        if (masterPasswordValidation == null) {
            throw new IllegalStateException(
                    "Master password validation is not configured."
            );
        }

        // Validate the master password against the application's security requirements.
        // This prevents the creation of vaults protected by weak master passwords.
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

                    // Preserve the original failure and attach the rollback failure.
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
     * <p>This method allows the presentation layer to inspect each
     * password requirement without duplicating validation rules.</p>
     *
     * <p>The supplied password is not modified.</p>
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
     * <p>The password is first checked against the verifier stored in
     * the vault metadata. Only after successful verification is the
     * master encryption key derived and a new unlocked session returned.</p>
     *
     * @param masterPassword master password used to unlock the vault
     * @return an unlocked vault session
     * @throws IllegalArgumentException if the password is null, empty or blank
     * @throws IllegalStateException if the vault or metadata does not exist,
     *                                authentication dependencies are unavailable,
     *                                metadata is invalid, or the password is incorrect
     * @throws UncheckedIOException if metadata cannot be loaded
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

        // Ensure that the metadata storage returned a valid metadata object.
        if (metadata == null) {
            throw new IllegalStateException(
                    "Vault metadata is invalid."
            );
        }

        // Initialize temporary copies before entering the protected block.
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

            // Create the session only after successful password verification.
            VaultSession session = new VaultSession(masterKeyDerivation);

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
     * @throws IllegalStateException if any required authentication
     *                               dependency is missing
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
     * <p>This method examines the character array directly and does not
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
     * This order ensures that the encrypted credential data is
     * removed before the authentication metadata.</p>
     *
     * <p>If deleting the metadata fails after the vault file has
     * already been deleted, the operation cannot be rolled back.
     * An exception is therefore thrown to indicate that the vault
     * data was deleted but metadata cleanup remains incomplete.</p>
     *
     * @param masterPassword the master password used to authenticate
     *                       the deletion request
     * @throws IllegalStateException if the vault does not exist
     *                                or authentication fails
     * @throws UncheckedIOException if an I/O error occurs while
     *                              deleting the vault or its metadata
     */
    public void deleteVault(char[] masterPassword) {

        // Authenticate the master password and create a temporary
        // unlocked session before performing any deletion.
        VaultSession session = unlockVault(masterPassword);

        try {

            // Delete the encrypted vault data first.
            vaultStorage.delete();

            try {

                // Delete the authentication metadata after the
                // encrypted vault file has been successfully deleted.
                vaultMetadataStorage.delete();

            } catch (IOException exception) {

                // The vault data is already gone, but its metadata
                // could not be deleted. This is a partial deletion.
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

            // Lock the temporary session and discard its master key.
            session.lock();
        }
    }

}
