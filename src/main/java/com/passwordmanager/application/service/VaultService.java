package com.passwordmanager.application.service;

import com.passwordmanager.application.port.PasswordVerifierGenerator;
import com.passwordmanager.application.port.SaltGenerator;
import com.passwordmanager.application.port.VaultMetadataStorage;
import com.passwordmanager.application.port.VaultStorage;
import com.passwordmanager.domain.model.VaultMetadata;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;

import java.util.Arrays;

/**
 * Coordinates application operations related to password vault lifecycle
 * management.
 *
 * <p>This service acts as an application-layer coordinator. It delegates
 * vault persistence, metadata persistence, cryptographic salt generation
 * and password verifier generation to their corresponding application
 * ports.</p>
 *
 * <p>By depending on interfaces rather than concrete infrastructure
 * implementations, this service follows the Dependency Inversion Principle
 * and remains independent of specific storage or security technologies.</p>
 *
 * <p>The service is responsible for coordinating vault creation and will
 * also provide the application-level operations required for managing
 * vault metadata and vault lifecycle in future implementations.</p>
 */
public class VaultService {

    /**
     * Port used to check whether a vault exists and to perform
     * operations related to the persistent vault file.
     *
     * <p>The service delegates vault creation and deletion to this
     * dependency instead of accessing the file system directly.</p>
     */
    private final VaultStorage vaultStorage;

    /**
     * Port used to generate cryptographically secure salts.
     *
     * <p>A generated salt is associated with a vault and is required
     * during master key derivation and password verification.</p>
     */
    private final SaltGenerator saltGenerator;

    /**
     * Port responsible for persisting and retrieving vault metadata.
     *
     * <p>The metadata contains the salt and password verifier associated
     * with the vault. It allows the application to perform the operations
     * required for password verification without storing the master
     * password itself.</p>
     */
    private final VaultMetadataStorage vaultMetadataStorage;

    /**
     * Port responsible for generating password verifiers.
     *
     * <p>The verifier is derived from the user's master password and
     * the vault salt. Depending on an application-layer interface
     * keeps this service independent of the concrete cryptographic
     * implementation.</p>
     */
    private final PasswordVerifierGenerator passwordVerifierGenerator;

    /**
     * Creates a new VaultService with all the dependencies required
     * to coordinate vault operations.
     *
     * <p>The service receives its dependencies through application-layer
     * interfaces rather than concrete implementations. This follows
     * the Dependency Inversion Principle and allows infrastructure
     * components to be replaced without modifying the application
     * service.</p>
     *
     * <p>All dependencies are mandatory. Each one provides a specific
     * responsibility required by the vault creation workflow:
     * vault persistence, salt generation, metadata persistence
     * and password verifier generation.</p>
     *
     * @param vaultStorage the application port responsible for checking
     *                     the existence of the vault and managing
     *                     its persistent storage
     * @param saltGenerator the application port responsible for generating
     *                      cryptographically secure salts
     * @param vaultMetadataStorage the application port responsible for
     *                             checking, saving, loading and deleting
     *                             vault metadata
     * @param passwordVerifierGenerator the application port responsible
     *                                  for generating password verifiers
     *                                  from a master password and salt
     * @throws NullPointerException if any of the supplied dependencies
     *                              is null
     */
    public VaultService(
            VaultStorage vaultStorage,
            SaltGenerator saltGenerator,
            VaultMetadataStorage vaultMetadataStorage,
            PasswordVerifierGenerator passwordVerifierGenerator
    ) {

        // Validate and store the vault storage dependency.
        // Objects.requireNonNull ensures that the service cannot be
        // initialized without the ability to manage vault persistence.
        this.vaultStorage = Objects.requireNonNull(
                vaultStorage,
                "VaultStorage must not be null."
        );

        // Validate and store the salt generator dependency.
        // A valid salt generator is required to produce the cryptographic
        // salt associated with a newly created vault.
        this.saltGenerator = Objects.requireNonNull(
                saltGenerator,
                "SaltGenerator must not be null."
        );

        // Validate and store the metadata storage dependency.
        // This component will be responsible for persisting and retrieving
        // the metadata associated with the vault.
        this.vaultMetadataStorage = Objects.requireNonNull(
                vaultMetadataStorage,
                "VaultMetadataStorage must not be null."
        );

        // Validate and store the password verifier generator dependency.
        // This component will derive a verifier from the master password
        // and the salt, without exposing its concrete security implementation
        // to the application service.
        this.passwordVerifierGenerator = Objects.requireNonNull(
                passwordVerifierGenerator,
                "PasswordVerifierGenerator must not be null."
        );
    }

    /**
     * Creates a new empty vault if no vault currently exists.
     *
     * <p>The method first checks whether a vault is already present in
     * persistent storage. If one exists, creation is rejected to prevent
     * accidentally overwriting previously stored data.</p>
     *
     * <p>If no vault exists, the method requests a cryptographically secure
     * salt from the salt generator. The generated salt must not be null
     * and must contain exactly 16 bytes.</p>
     *
     * <p>A defensive copy of the generated salt is created before passing
     * it to the storage port. Both the original salt and the temporary
     * defensive copy are cleared when they are no longer required.</p>
     *
     * <p>The storage implementation is responsible for creating and
     * persisting the corresponding empty vault.</p>
     *
     * @throws IllegalStateException if a vault already exists
     * @throws NullPointerException if the salt generator returns null
     * @throws IllegalArgumentException if the generated salt does not
     *                                  contain exactly 16 bytes
     * @throws UncheckedIOException if an I/O error occurs while creating
     *                              the vault
     */
    public void createVault() {

        // Check whether a vault already exists.
        // Creating another vault must not overwrite existing user data.
        if (vaultStorage.exists()) {
            throw new IllegalStateException(
                    "A vault already exists."
            );
        }

        // Generate a new cryptographically secure salt.
        byte[] salt = Objects.requireNonNull(
                saltGenerator.generateSalt(),
                "Generated salt must not be null."
        );

        try {

            // Validate the salt length before using it.
            if (salt.length != 16) {
                throw new IllegalArgumentException(
                        "Generated salt must contain exactly 16 bytes."
                );
            }

            // Create a defensive copy of the generated salt.
            byte[] saltToStore = salt.clone();

            try {

                // Delegate vault creation to the storage port.
                vaultStorage.createEmptyVault(saltToStore);

            } catch (IOException exception) {

                // Convert the checked I/O exception into an unchecked exception.
                throw new UncheckedIOException(
                        "Failed to create the vault.",
                        exception
                );

            } finally {

                // Clear the temporary salt copy.
                Arrays.fill(saltToStore, (byte) 0);
            }

        } finally {

            // Clear the original array returned by the salt generator.
            Arrays.fill(salt, (byte) 0);
        }
    }


    /**
     * Creates a new empty vault associated with the supplied master password.
     *
     * <p>The method validates the supplied password and checks that neither
     * the vault nor its metadata already exists.</p>
     *
     * <p>A cryptographically secure salt is generated and used to derive
     * the password verifier. Temporary arrays containing the generated salt,
     * its defensive copy and the password verifier are cleared when they
     * are no longer required.</p>
     *
     * <p>VaultMetadata retains its own defensive copies of the salt and
     * password verifier. Therefore, clearing the temporary arrays does
     * not modify the metadata that is persisted.</p>
     *
     * <p>Metadata is saved before the empty vault is created. If vault
     * creation fails, the method attempts to delete the previously saved
     * metadata. Any rollback failure is attached to the original exception
     * as a suppressed exception.</p>
     *
     * <p>The supplied password array remains owned by the caller.
     * This method does not modify or clear it.</p>
     *
     * @param masterPassword the master password associated with the new vault
     * @throws IllegalStateException if a vault or its metadata already exists
     * @throws NullPointerException if the generated salt or password verifier
     *                              is null
     * @throws IllegalArgumentException if the generated salt or password
     *                                  verifier has an invalid length
     * @throws UncheckedIOException if an I/O error occurs while saving metadata
     *                              or creating the vault
     */
    public void createVault(char[] masterPassword) {

        // Validate the master password before performing any vault operations.
        if (masterPassword == null
                || masterPassword.length == 0
                || isBlankPassword(masterPassword)) {

            throw new IllegalArgumentException(
                    "Master password must not be null, empty, or blank."
            );
        }

        // Prevent overwriting an existing vault.
        if (vaultStorage.exists()) {
            throw new IllegalStateException(
                    "A vault already exists."
            );
        }

        // Prevent overwriting existing metadata.
        if (vaultMetadataStorage.exists()) {
            throw new IllegalStateException(
                    "Vault metadata already exists."
            );
        }

        // Generate the salt associated with the new vault.
        byte[] salt = Objects.requireNonNull(
                saltGenerator.generateSalt(),
                "Generated salt must not be null."
        );

        try {

            // Validate the generated salt before using it.
            if (salt.length != 16) {
                throw new IllegalArgumentException(
                        "Generated salt must contain exactly 16 bytes."
                );
            }

            // Create a defensive copy for metadata and vault creation.
            byte[] saltCopy = salt.clone();

            try {

                // Create a separate temporary salt copy for verifier generation.
                byte[] verifierSalt = saltCopy.clone();

                byte[] passwordVerifier;

                try {

                    // Generate the password verifier.
                    passwordVerifier = Objects.requireNonNull(
                            passwordVerifierGenerator.generateVerifier(
                                    masterPassword,
                                    verifierSalt
                            ),
                            "Generated password verifier must not be null."
                    );

                } finally {

                    // Clear the temporary salt used by the verifier generator.
                    Arrays.fill(verifierSalt, (byte) 0);
                }

                VaultMetadata metadata;

                try {

                    // Create metadata with defensive copies of both arrays.
                    metadata = new VaultMetadata(
                            saltCopy,
                            passwordVerifier
                    );

                } finally {

                    // Clear the temporary password verifier.
                    Arrays.fill(passwordVerifier, (byte) 0);
                }

                try {

                    // Persist metadata before creating the empty vault.
                    vaultMetadataStorage.save(metadata);

                } catch (IOException exception) {

                    throw new UncheckedIOException(
                            "Failed to save vault metadata.",
                            exception
                    );
                }

                // Create an independent salt copy for vault creation.
                byte[] vaultSalt = saltCopy.clone();

                try {

                    // Pass the independent salt copy to the vault storage.
                    vaultStorage.createEmptyVault(vaultSalt);

                } catch (IOException exception) {

                    // Attempt to roll back metadata if vault creation fails.
                    try {

                        vaultMetadataStorage.delete();

                    } catch (IOException rollbackException) {

                        // Preserve the rollback failure without replacing
                        // the original vault creation exception.
                        exception.addSuppressed(rollbackException);
                    }

                    throw new UncheckedIOException(
                            "Failed to create the vault.",
                            exception
                    );

                } finally {

                    // Clear the temporary salt copy used for vault creation.
                    Arrays.fill(vaultSalt, (byte) 0);
                }

            } finally {

                // Clear the temporary salt copy after all operations finish.
                Arrays.fill(saltCopy, (byte) 0);
            }

        } finally {

            // Clear the original array returned by the salt generator.
            Arrays.fill(salt, (byte) 0);
        }
    }

    /**
     * Checks whether a password contains only whitespace characters.
     *
     * <p>This method examines the original character array directly,
     * avoiding the creation of an immutable String containing
     * a copy of the master password.</p>
     *
     * @param password the password character array to inspect
     * @return true if every character is whitespace; otherwise false
     */
    private boolean isBlankPassword(char[] password) {

        // Inspect each character without creating a String copy.
        for (char character : password) {

            // A single non-whitespace character makes the password non-blank.
            if (!Character.isWhitespace(character)) {
                return false;
            }
        }

        // An empty array or an array containing only whitespace is blank.
        return true;
    }


}