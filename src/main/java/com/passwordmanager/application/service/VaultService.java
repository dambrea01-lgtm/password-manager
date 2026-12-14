
package com.passwordmanager.application.service;

import com.passwordmanager.application.port.SaltGenerator;
import com.passwordmanager.application.port.VaultStorage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;

/**
 * Coordinates application operations related to vault lifecycle management.
 *
 * <p>This service uses application ports to interact with vault storage
 * and cryptographic salt generation without depending on infrastructure
 * implementations.</p>
 *
 * <p>It is responsible for coordinating vault creation and, in future
 * implementations, vault unlocking, locking and session state management.</p>
 */
public class VaultService {

    /**
     * Port used to check whether a vault exists and persist a new vault.
     */
    private final VaultStorage vaultStorage;

    /**
     * Port used to generate cryptographically secure salts.
     */
    private final SaltGenerator saltGenerator;

    /**
     * Creates a new VaultService with its required dependencies.
     *
     * <p>Both dependencies are mandatory because vault creation requires
     * persistent storage and a cryptographically secure salt.</p>
     *
     * @param vaultStorage the application port responsible for vault storage
     * @param saltGenerator the application port responsible for salt generation
     * @throws NullPointerException if either dependency is null
     */
    public VaultService(
            VaultStorage vaultStorage,
            SaltGenerator saltGenerator
    ) {

        // Validate and store the vault storage dependency.
        // Objects.requireNonNull prevents the service from being created
        // without the ability to check or persist vault data.
        this.vaultStorage = Objects.requireNonNull(
                vaultStorage,
                "VaultStorage must not be null."
        );

        // Validate and store the salt generator dependency.
        // A secure random salt is required when initializing a new vault.
        this.saltGenerator = Objects.requireNonNull(
                saltGenerator,
                "SaltGenerator must not be null."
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
     * it to the storage port. This prevents the storage implementation
     * from receiving the original array reference returned by the generator.</p>
     *
     * <p>The storage implementation is responsible for creating and
     * persisting the corresponding empty vault.</p>
     *
     * <p>This method follows the dependency inversion principle because
     * it coordinates application ports without depending on infrastructure
     * implementations.</p>
     *
     * @throws IllegalStateException if a vault already exists
     * @throws NullPointerException if the salt generator returns null
     * @throws IllegalArgumentException if the generated salt does not
     *         contain exactly 16 bytes
     * @throws UncheckedIOException if an I/O error occurs while creating
     *         the vault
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
        // The salt is required later to derive the encryption key
        // from the user's master password.
        byte[] salt = Objects.requireNonNull(
                saltGenerator.generateSalt(),
                "Generated salt must not be null."
        );

        // Validate the salt length before passing it to persistent storage.
        // The application expects a 16-byte salt for the key derivation process.
        if (salt.length != 16) {
            throw new IllegalArgumentException(
                    "Generated salt must contain exactly 16 bytes."
            );
        }

        // Create a defensive copy of the generated salt.
        // This prevents the storage implementation from sharing
        // the original array reference owned by the salt generator.
        byte[] saltToStore = salt.clone();

        try {

            // Delegate the creation and persistence of the empty vault
            // to the storage port using the defensive copy.
            vaultStorage.createEmptyVault(saltToStore);

        } catch (IOException exception) {

            // Convert the checked I/O exception into an unchecked exception.
            // This keeps the application service API simple while preserving
            // the original exception as the cause.
            throw new UncheckedIOException(
                    "Failed to create the vault.",
                    exception
            );
        }
    }
}
