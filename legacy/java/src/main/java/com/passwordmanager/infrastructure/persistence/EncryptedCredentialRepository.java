
package com.passwordmanager.infrastructure.persistence;

// Domain imports.
import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.repository.CredentialRepository;

// Application imports.
import com.passwordmanager.application.service.VaultSession;

// Security infrastructure imports.
import com.passwordmanager.infrastructure.security.CredentialEncryptor;

// Java standard library imports.
import javax.crypto.SecretKey;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Encrypted implementation of the {@link CredentialRepository} interface.
 *
 * <p>This repository stores credentials in an encrypted vault file instead of
 * writing their sensitive information directly to disk. It coordinates
 * persistence, serialization, encryption, and decryption operations.</p>
 *
 * <p>Before saving or retrieving credentials, the vault must be unlocked
 * through the associated {@link VaultSession}. The session provides the
 * master encryption key required by {@link CredentialEncryptor}.</p>
 *
 * <h2>Saving credentials</h2>
 *
 * <p>When a credential is saved, the repository:</p>
 * <ol>
 *     <li>Validates the supplied credential.</li>
 *     <li>Obtains the master encryption key.</li>
 *     <li>Loads the existing vault file.</li>
 *     <li>Converts the domain credential into a {@link CredentialData} object.</li>
 *     <li>Serializes the credential data into JSON.</li>
 *     <li>Converts the JSON into UTF-8 bytes and encrypts those bytes.</li>
 *     <li>Stores the encrypted data alongside the credential identifier.</li>
 *     <li>Persists the updated vault.</li>
 * </ol>
 *
 * <h2>Retrieving credentials</h2>
 *
 * <p>When credentials are retrieved, the repository decrypts their stored
 * representations, reconstructs their persistence objects, and converts
 * those objects back into domain credentials.</p>
 *
 * <h2>Security considerations</h2>
 *
 * <p>Credential information is encrypted before being persisted. Temporary
 * plaintext byte arrays are overwritten after processing. However, Java
 * strings and domain objects containing sensitive information may remain
 * in memory until they are garbage-collected.</p>
 *
 * <h2>Persistence behavior</h2>
 *
 * <p>Credentials are identified by UUID. Saving a credential with an
 * existing identifier replaces its encrypted entry while preserving its
 * original position. New credentials are appended to the vault.</p>
 *
 * <p>Retrieval preserves the insertion order of the stored entries. The
 * collection returned by {@link #findAll()} is unmodifiable.</p>
 *
 * <p>This implementation does not provide synchronization for concurrent
 * repository operations.</p>
 *
 * @see CredentialRepository
 * @see Credential
 * @see CredentialData
 * @see EncryptedCredentialData
 * @see VaultFile
 * @see VaultFileStorage
 * @see VaultJsonMapper
 * @see CredentialEncryptor
 * @see VaultSession
 */
public class EncryptedCredentialRepository implements CredentialRepository {

    /**
     * Component responsible for loading and saving the vault file.
     *
     * <p>This dependency isolates file-system operations from the
     * repository's credential management responsibilities.</p>
     */
    private final VaultFileStorage vaultFileStorage;

    /**
     * Component responsible for serializing and deserializing persistence data.
     *
     * <p>It converts credential data objects into JSON before encryption
     * and reconstructs those objects after decryption.</p>
     */
    private final VaultJsonMapper vaultJsonMapper;

    /**
     * Component responsible for encrypting and decrypting credential data.
     *
     * <p>Cryptographic operations are delegated to this component rather
     * than being implemented directly inside the repository.</p>
     */
    private final CredentialEncryptor credentialEncryptor;

    /**
     * Component responsible for managing the current vault session.
     *
     * <p>The session provides access to the master encryption key while
     * the vault is unlocked.</p>
     */
    private final VaultSession vaultSession;

    /**
     * Creates an encrypted credential repository using constructor injection.
     *
     * <p>All required dependencies are validated and stored during
     * construction. This prevents the repository from being created
     * without the components required for its operation.</p>
     *
     * @param vaultFileStorage component responsible for vault file persistence
     * @param vaultJsonMapper component responsible for JSON conversion
     * @param credentialEncryptor component responsible for encryption and decryption
     * @param vaultSession component responsible for the active vault session
     * @throws NullPointerException if any dependency is null
     */
    public EncryptedCredentialRepository(
            VaultFileStorage vaultFileStorage,
            VaultJsonMapper vaultJsonMapper,
            CredentialEncryptor credentialEncryptor,
            VaultSession vaultSession
    ) {

        // Validate and store the vault persistence dependency.
        // Without it, the repository cannot load or save vault data.
        this.vaultFileStorage = Objects.requireNonNull(
                vaultFileStorage,
                "VaultFileStorage must not be null."
        );

        // Validate and store the JSON mapper dependency.
        // This component centralizes serialization and deserialization.
        this.vaultJsonMapper = Objects.requireNonNull(
                vaultJsonMapper,
                "VaultJsonMapper must not be null."
        );

        // Validate and store the cryptographic dependency.
        // All encryption and decryption operations are delegated to it.
        this.credentialEncryptor = Objects.requireNonNull(
                credentialEncryptor,
                "CredentialEncryptor must not be null."
        );

        // Validate and store the vault session dependency.
        // The session controls access to the master encryption key.
        this.vaultSession = Objects.requireNonNull(
                vaultSession,
                "VaultSession must not be null."
        );
    }

    /**
     * Saves a credential by serializing and encrypting its data.
     *
     * <p>If a credential with the same UUID already exists, its encrypted
     * entry is replaced while preserving its original position. Additional
     * historical entries with the same UUID are removed.</p>
     *
     * <p>If the UUID does not exist, the new entry is appended.</p>
     *
     * <p>The temporary plaintext byte array is overwritten after encryption,
     * regardless of whether encryption succeeds or fails.</p>
     *
     * @param credential the domain credential to save
     * @throws NullPointerException if credential is null
     * @throws IllegalStateException if encryption fails or the vault is locked
     * @throws UncheckedIOException if loading or saving the vault fails
     */
    @Override
    public void save(Credential credential) {

        // Reject null credentials before performing any operation.
        Objects.requireNonNull(
                credential,
                "Credential must not be null."
        );

        // Obtain the master key from the active vault session.
        // getMasterKey() also prevents access when the session is locked.
        SecretKey masterKey = vaultSession.getMasterKey();

        // Load the existing vault so that previously stored credentials
        // can be preserved when this credential is added or updated.
        VaultFile currentVault;

        try {
            currentVault = vaultFileStorage.load();

        } catch (IOException exception) {

            // Convert the checked I/O exception into an unchecked exception.
            throw new UncheckedIOException(
                    "Failed to load the existing vault before saving the credential.",
                    exception
            );
        }

        // Convert the domain entity into its persistence representation.
        CredentialData credentialData =
                CredentialData.fromCredential(credential);

        // Serialize the persistence object into JSON.
        String credentialJson =
                vaultJsonMapper.credentialDataToJson(credentialData);

        // Convert the JSON string into UTF-8 bytes.
        // These bytes contain plaintext sensitive information.
        byte[] credentialBytes =
                credentialJson.getBytes(StandardCharsets.UTF_8);

        // Declare the encrypted result outside the try block.
        // It is needed later when constructing the encrypted vault entry.
        byte[] encryptedBytes;

        try {

            // Encrypt the plaintext bytes using the master encryption key.
            encryptedBytes = credentialEncryptor.encrypt(
                    credentialBytes,
                    masterKey
            );

        } catch (GeneralSecurityException exception) {

            // Translate the cryptographic failure into an application-level exception.
            throw new IllegalStateException(
                    "Failed to encrypt credential data.",
                    exception
            );

        } finally {

            // Overwrite the temporary plaintext byte array.
            // This reduces the time that sensitive bytes remain available in memory.
            Arrays.fill(credentialBytes, (byte) 0);
        }

        // Associate the encrypted bytes with the credential's UUID.
        EncryptedCredentialData encryptedCredential =
                new EncryptedCredentialData(
                        credential.getId(),
                        encryptedBytes
                );

        // Create a mutable copy of the existing encrypted entries.
        // The original VaultFile remains unchanged.
        List<EncryptedCredentialData> updatedCredentials =
                new ArrayList<>(currentVault.credentials());

        // Track whether an entry with this UUID has already been found.
        boolean credentialAlreadyExists = false;

        // Search for entries with the same UUID.
        // The first matching entry is replaced; additional duplicates are removed.
        for (int i = 0; i < updatedCredentials.size();) {

            // Retrieve the UUID of the entry at the current position.
            UUID existingId = updatedCredentials.get(i).id();

            // Check whether this entry belongs to the credential being saved.
            if (existingId.equals(credential.getId())) {

                // Preserve the first matching entry's original position.
                if (!credentialAlreadyExists) {

                    // Replace the existing encrypted representation.
                    updatedCredentials.set(i, encryptedCredential);

                    // Remember that the first matching entry was replaced.
                    credentialAlreadyExists = true;

                    // Advance because the replacement remains in the list.
                    i++;

                } else {

                    // Remove any additional entries with the same UUID.
                    // Do not advance because the next element shifts into this position.
                    updatedCredentials.remove(i);
                }

            } else {

                // Keep entries with different UUIDs unchanged.
                i++;
            }
        }

        // If no matching UUID was found, append the new entry.
        if (!credentialAlreadyExists) {
            updatedCredentials.add(encryptedCredential);
        }

        // Create the updated vault while preserving its format version and salt.
        VaultFile updatedVault = new VaultFile(
                currentVault.formatVersion(),
                currentVault.salt(),
                updatedCredentials
        );

        // Persist the updated vault file.
        try {
            vaultFileStorage.save(updatedVault);

        } catch (IOException exception) {

            // Convert the checked persistence exception into an unchecked exception.
            throw new UncheckedIOException(
                    "Failed to save the updated vault.",
                    exception
            );
        }
    }

    /**
     * Retrieves and decrypts all credentials stored in the vault.
     *
     * <p>Each encrypted entry is decrypted independently. Its plaintext JSON
     * is reconstructed into a {@link CredentialData} object and then
     * converted into a domain {@link Credential}.</p>
     *
     * <p>The method also verifies that the UUID stored alongside each
     * encrypted entry matches the UUID inside the decrypted credential.</p>
     *
     * <p>The returned list preserves the original insertion order and
     * cannot be modified.</p>
     *
     * @return an unmodifiable list of reconstructed credentials
     * @throws IllegalStateException if the vault is locked, decryption fails,
     *         or an encrypted entry contains inconsistent identifiers
     * @throws IllegalArgumentException if the decrypted JSON or credential data is invalid
     * @throws UncheckedIOException if loading the vault fails
     */
    @Override
    public List<Credential> findAll() {

        // Ensure that the vault session is unlocked before accessing credentials.
        if (!vaultSession.isUnlocked()) {
            throw new IllegalStateException("Vault is locked.");
        }

        // Obtain the master encryption key from the active session.
        SecretKey masterKey = vaultSession.getMasterKey();

        // Load the encrypted vault file from persistent storage.
        VaultFile vaultFile;

        try {
            vaultFile = vaultFileStorage.load();

        } catch (IOException exception) {

            // Translate the checked I/O exception into an unchecked exception.
            throw new UncheckedIOException(
                    "Failed to load the vault before retrieving credentials.",
                    exception
            );
        }

        // Prepare a list for the reconstructed domain credentials.
        // Entries are added in the same order in which they appear in the vault.
        List<Credential> credentials = new ArrayList<>();

        // Process every encrypted credential entry.
        for (EncryptedCredentialData encryptedCredential : vaultFile.credentials()) {

            // Keep a reference to the temporary plaintext bytes.
            // The reference is initialized to null so the finally block
            // can safely check whether decryption produced a result.
            byte[] decryptedBytes = null;

            try {

                // Decrypt the stored bytes using the master key.
                // AES-GCM also verifies the authentication tag.
                decryptedBytes = credentialEncryptor.decrypt(
                        encryptedCredential.encryptedData(),
                        masterKey
                );

                // Convert the decrypted UTF-8 bytes into a JSON string.
                String credentialJson = new String(
                        decryptedBytes,
                        StandardCharsets.UTF_8
                );

                // Reconstruct the persistence object from its JSON representation.
                CredentialData credentialData =
                        vaultJsonMapper.credentialDataFromJson(credentialJson);

                // Convert the persistence object into a domain entity.
                Credential credential = credentialData.toCredential();

                // Verify that the external UUID matches the UUID inside the decrypted data.
                if (!encryptedCredential.id().equals(credential.getId())) {
                    throw new IllegalStateException(
                            "Encrypted credential ID does not match decrypted credential ID."
                    );
                }

                // Add the successfully reconstructed credential to the result list.
                credentials.add(credential);

            } catch (GeneralSecurityException exception) {

                // Convert cryptographic failures into application-level exceptions.
                throw new IllegalStateException(
                        "Failed to decrypt credential data.",
                        exception
                );

            } finally {

                // Overwrite the temporary decrypted byte array after processing.
                // This executes even if deserialization or domain conversion fails.
                if (decryptedBytes != null) {
                    Arrays.fill(decryptedBytes, (byte) 0);
                }
            }
        }

        // Return an unmodifiable snapshot of the reconstructed credentials.
        return List.copyOf(credentials);
    }

    /**
     * Retrieves a credential using its unique identifier.
     *
     * <p>Only the encrypted entry matching the requested UUID is decrypted.
     * Other entries remain untouched.</p>
     *
     * <p>After decryption, the method reconstructs a {@link CredentialData}
     * object and verifies that its internal UUID matches the external UUID
     * stored alongside the encrypted data.</p>
     *
     * @param id the unique identifier of the credential
     * @return an Optional containing the credential if found;
     *         otherwise an empty Optional
     * @throws NullPointerException if id is null
     * @throws IllegalStateException if the vault is locked, decryption fails,
     *         or the identifiers do not match
     * @throws IllegalArgumentException if the decrypted JSON or credential data is invalid
     * @throws UncheckedIOException if loading the vault fails
     */
    @Override
    public Optional<Credential> findById(UUID id) {

        // Reject null identifiers before accessing the vault.
        Objects.requireNonNull(
                id,
                "Credential identifier must not be null."
        );

        // A locked vault must never expose its credentials.
        if (!vaultSession.isUnlocked()) {
            throw new IllegalStateException("Vault is locked.");
        }

        // Obtain the master encryption key from the active session.
        SecretKey masterKey = vaultSession.getMasterKey();

        // Load the encrypted vault file.
        VaultFile vaultFile;

        try {
            vaultFile = vaultFileStorage.load();

        } catch (IOException exception) {

            // Translate the checked I/O exception into an unchecked exception.
            throw new UncheckedIOException(
                    "Failed to load encrypted credentials.",
                    exception
            );
        }

        // Search for the entry matching the requested UUID.
        for (EncryptedCredentialData encryptedCredential : vaultFile.credentials()) {

            // Skip entries that do not belong to the requested credential.
            if (!encryptedCredential.id().equals(id)) {
                continue;
            }

            // Declare the plaintext buffer outside the try block.
            // This allows it to be cleared in the finally block.
            byte[] decryptedBytes = null;

            try {

                // Decrypt only the matching entry.
                // The encryptor extracts the IV from the encrypted data itself.
                decryptedBytes = credentialEncryptor.decrypt(
                        encryptedCredential.encryptedData(),
                        masterKey
                );

                // Convert the decrypted bytes into their UTF-8 JSON representation.
                String credentialJson = new String(
                        decryptedBytes,
                        StandardCharsets.UTF_8
                );

                // Deserialize the JSON into CredentialData.
                // This is the correct mapper method for an individual credential.
                CredentialData credentialData =
                        vaultJsonMapper.credentialDataFromJson(credentialJson);

                // Verify that the UUID inside the decrypted data matches
                // the UUID stored alongside the encrypted entry.
                if (!id.equals(credentialData.getId())) {
                    throw new IllegalStateException(
                            "Encrypted credential ID does not match decrypted credential ID."
                    );
                }

                // Convert the validated persistence object into a domain credential.
                Credential credential = credentialData.toCredential();

                // Return the reconstructed credential.
                return Optional.of(credential);

            } catch (GeneralSecurityException exception) {

                // Convert cryptographic failures into an application-level exception.
                throw new IllegalStateException(
                        "Failed to decrypt credential data.",
                        exception
                );

            } finally {

                // Overwrite the temporary plaintext byte array.
                // This also runs when deserialization or validation fails.
                if (decryptedBytes != null) {
                    Arrays.fill(decryptedBytes, (byte) 0);
                }
            }
        }

        // No entry matched the requested UUID.
        return Optional.empty();
    }

    /**
     * Deletes a credential using its unique identifier.
     *
     * <p>The method removes every encrypted entry matching the supplied UUID.
     * Remaining entries are preserved without decrypting or modifying
     * their encrypted contents.</p>
     *
     * <p>If no entry matches the UUID, the vault is not rewritten.</p>
     *
     * @param id the unique identifier of the credential to delete
     * @throws NullPointerException if id is null
     * @throws IllegalStateException if the vault is locked
     * @throws UncheckedIOException if loading or saving the vault fails
     */
    @Override
    public void deleteById(UUID id) {

        // Reject null identifiers before accessing the vault.
        Objects.requireNonNull(
                id,
                "Credential identifier must not be null."
        );

        // Ensure that the vault session is unlocked.
        if (!vaultSession.isUnlocked()) {
            throw new IllegalStateException("Vault is locked.");
        }

        // Retrieve the master key to validate access to the active session.
        // The key is not needed to remove an already encrypted entry.
        vaultSession.getMasterKey();

        try {

            // Load the current encrypted vault file.
            VaultFile vaultFile = vaultFileStorage.load();

            // Create a list containing only entries whose UUID differs
            // from the identifier being deleted.
            List<EncryptedCredentialData> updatedCredentials =
                    vaultFile.credentials().stream()
                            .filter(credential -> !credential.id().equals(id))
                            .toList();

            // If the list size has not changed, no matching entry existed.
            // Avoid an unnecessary write operation.
            if (updatedCredentials.size() == vaultFile.credentials().size()) {
                return;
            }

            // Create an updated vault preserving its format version and salt.
            VaultFile updatedVaultFile = new VaultFile(
                    vaultFile.formatVersion(),
                    vaultFile.salt(),
                    updatedCredentials
            );

            // Persist the updated encrypted vault.
            vaultFileStorage.save(updatedVaultFile);

        } catch (IOException exception) {

            // Convert checked I/O failures into an unchecked exception.
            throw new UncheckedIOException(
                    "Failed to delete credential.",
                    exception
            );
        }
    }
}
