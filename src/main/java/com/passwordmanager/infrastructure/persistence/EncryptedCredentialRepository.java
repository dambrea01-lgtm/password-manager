
package com.passwordmanager.infrastructure.persistence;

// Domain imports.
import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.repository.CredentialRepository;

// Security infrastructure imports.
import com.passwordmanager.infrastructure.security.CredentialEncryptor;
import com.passwordmanager.infrastructure.security.VaultSession;

// Java standard library imports.
import java.io.IOException;
import java.io.UncheckedIOException;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;


/**
 * Encrypted implementation of the {@link CredentialRepository} interface.
 *
 * <p>This repository stores credentials in an encrypted vault file instead of
 * keeping them in memory or writing their sensitive information directly to
 * disk. It coordinates the persistence, serialization, encryption, and
 * decryption components required to manage credential data securely.</p>
 *
 * <p>Before saving or retrieving credentials, the vault must be unlocked
 * through the associated {@link VaultSession}. The session provides the
 * master encryption key required by the {@link CredentialEncryptor}.</p>
 *
 * <h2>Saving credentials</h2>
 *
 * <p>When a credential is saved, the repository:</p>
 * <ol>
 *     <li>Checks that the credential is not null.</li>
 *     <li>Obtains the master encryption key from the unlocked vault session.</li>
 *     <li>Loads the existing vault file.</li>
 *     <li>Converts the domain credential into a {@link CredentialData} object.</li>
 *     <li>Serializes the credential data into JSON.</li>
 *     <li>Converts the JSON into UTF-8 bytes and encrypts those bytes.</li>
 *     <li>Stores the encrypted data together with the credential identifier.</li>
 *     <li>Creates an updated vault and persists it to disk.</li>
 * </ol>
 *
 * <h2>Retrieving credentials</h2>
 *
 * <p>When credentials are retrieved, the repository:</p>
 * <ol>
 *     <li>Checks that the vault session is unlocked.</li>
 *     <li>Obtains the master encryption key.</li>
 *     <li>Loads the existing vault file.</li>
 *     <li>Decrypts each stored credential entry.</li>
 *     <li>Deserializes the decrypted JSON into {@link CredentialData} objects.</li>
 *     <li>Converts the data transfer objects back into domain credentials.</li>
 *     <li>Verifies that each decrypted credential identifier matches its
 *         corresponding encrypted record identifier.</li>
 * </ol>
 *
 * <h2>Security considerations</h2>
 *
 * <p>Credential information is encrypted before being persisted. The
 * repository does not intentionally write plaintext credential data to the
 * vault file.</p>
 *
 * <p>During processing, sensitive information may temporarily exist in
 * application memory as Java objects, JSON strings, or byte arrays. Encryption
 * protects the persisted data but does not eliminate the need to handle
 * in-memory sensitive information carefully.</p>
 *
 * <h2>Persistence and operational behavior</h2>
 *
 * <p>The repository identifies credentials by their UUID. When
 * {@link #save(Credential)} receives a credential whose UUID already exists
 * in the vault, the existing encrypted entry is replaced with the newly
 * encrypted representation. The replacement preserves the entry's original
 * position in the vault.</p>
 *
 * <p>When a credential with a new UUID is saved, it is appended to the end
 * of the existing entries. This behavior prevents repeated saves of the same
 * credential from creating additional entries.</p>
 *
 * <p>The repository preserves the order of stored credential entries when
 * retrieving them. The returned list is unmodifiable.</p>
 *
 * <p>This implementation does not provide synchronization for concurrent
 * repository operations. Concurrent modifications may therefore interfere
 * with one another.</p>
 *
 * <p>The repository uses constructor injection for all its dependencies,
 * allowing the persistence, serialization, encryption, and session
 * components to be replaced independently during testing.</p>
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
     *
     * <p>The repository uses this component to retrieve the current
     * vault contents and persist updated encrypted credential records.</p>
     */
    private final VaultFileStorage vaultFileStorage;

    /**
     * Component responsible for serializing and deserializing persistence data.
     *
     * <p>This dependency centralizes JSON conversion and prevents the
     * repository from implementing serialization logic directly.</p>
     *
     * <p>It converts {@link CredentialData} objects into JSON strings
     * before their contents are encrypted.</p>
     */
    private final VaultJsonMapper vaultJsonMapper;

    /**
     * Component responsible for encrypting and decrypting credential data.
     *
     * <p>This dependency centralizes cryptographic operations and prevents
     * the repository from implementing encryption algorithms directly.</p>
     *
     * <p>It uses AES-256-GCM to provide confidentiality and authentication
     * of the encrypted credential information.</p>
     */
    private final CredentialEncryptor credentialEncryptor;

    /**
     * Component responsible for managing the current vault session.
     *
     * <p>This dependency provides controlled access to the derived master
     * encryption key while the vault is unlocked.</p>
     *
     * <p>The repository does not own the lifecycle of the master key.
     * That responsibility remains with {@link VaultSession}.</p>
     */
    private final VaultSession vaultSession;

    /**
     * Creates an encrypted credential repository with its required dependencies.
     *
     * <p>All dependencies are injected through the constructor.
     * This approach makes the repository independent of the concrete
     * creation and configuration of its collaborators.</p>
     *
     * <p>Constructor injection also ensures that the repository cannot
     * be instantiated without the components required for its operation.</p>
     *
     * @param vaultFileStorage component responsible for vault file persistence;
     *                         must not be null
     * @param vaultJsonMapper component responsible for JSON serialization
     *                        and deserialization; must not be null
     * @param credentialEncryptor component responsible for encryption
     *                            and decryption; must not be null
     * @param vaultSession component responsible for managing the unlocked
     *                     vault session; must not be null
     * @throws NullPointerException if any required dependency is null
     */
    public EncryptedCredentialRepository(
            VaultFileStorage vaultFileStorage,
            VaultJsonMapper vaultJsonMapper,
            CredentialEncryptor credentialEncryptor,
            VaultSession vaultSession
    ) {

        // Validate and store the vault file storage dependency.
        // Without this component, the repository cannot access persistent vault data.
        this.vaultFileStorage = Objects.requireNonNull(
                vaultFileStorage,
                "VaultFileStorage must not be null."
        );

        // Validate and store the JSON mapper dependency.
        // The repository uses this component to serialize and deserialize
        // credential persistence data without implementing JSON handling itself.
        this.vaultJsonMapper = Objects.requireNonNull(
                vaultJsonMapper,
                "VaultJsonMapper must not be null."
        );

        // Validate and store the cryptographic component.
        // The repository delegates encryption and decryption to this dependency.
        this.credentialEncryptor = Objects.requireNonNull(
                credentialEncryptor,
                "CredentialEncryptor must not be null."
        );

        // Validate and store the active vault session dependency.
        // The session provides access to the master key when the vault is unlocked.
        this.vaultSession = Objects.requireNonNull(
                vaultSession,
                "VaultSession must not be null."
        );
    }

    /**
     * Saves a credential by serializing and encrypting its data before
     * persisting it in the vault file.
     *
     * <p>If a credential with the same identifier already exists, its
     * encrypted entry is replaced while preserving its original position.
     * Otherwise, a new entry is appended to the vault.
     *
     * <p>The credential data is converted into JSON, encoded as UTF-8,
     * encrypted using the master key, and stored in the updated vault.
     *
     * <p>The temporary plaintext byte array is cleared after encryption,
     * regardless of whether the encryption operation succeeds or fails.
     *
     * @param credential the domain credential to serialize, encrypt, and save
     * @throws NullPointerException if {@code credential} is null
     * @throws IllegalStateException if the vault is locked, serialization fails,
     *         or encryption fails
     * @throws UncheckedIOException if loading or saving the vault file fails
     */
    @Override
    public void save(Credential credential) {

        // Validate the supplied credential before performing any operation.
        Objects.requireNonNull(credential, "Credential must not be null.");

        // Retrieve the master encryption key from the unlocked vault session.
        var masterKey = vaultSession.getMasterKey();

        // Load the existing vault so that previously stored credentials
        // are preserved when the new credential is added or updated.
        VaultFile currentVault;

        try {
            currentVault = vaultFileStorage.load();

        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Failed to load the existing vault before saving the credential.",
                    exception
            );
        }

        // Convert the domain entity into a persistence-specific data object.
        CredentialData credentialData = CredentialData.fromCredential(credential);

        // Serialize the credential data into JSON.
        String credentialJson = vaultJsonMapper.credentialDataToJson(credentialData);

        // Convert the JSON string into UTF-8 bytes for encryption.
        byte[] credentialBytes = credentialJson.getBytes(
                java.nio.charset.StandardCharsets.UTF_8
        );

        // Declare the encrypted result outside the try block.
        byte[] encryptedBytes;

        try {
            // Encrypt the plaintext credential data using the master key.
            encryptedBytes = credentialEncryptor.encrypt(
                    credentialBytes,
                    masterKey
            );

        } catch (GeneralSecurityException exception) {
            // Convert the cryptographic exception into an application-level exception.
            throw new IllegalStateException(
                    "Failed to encrypt credential data.",
                    exception
            );

        } finally {
            // Overwrite the temporary plaintext byte array after encryption.
            java.util.Arrays.fill(credentialBytes, (byte) 0);
        }

        // Associate the encrypted data with the original credential identifier.
        EncryptedCredentialData encryptedCredential =
                new EncryptedCredentialData(
                        credential.getId(),
                        encryptedBytes
                );

        // Create a mutable copy of the existing encrypted entries.
        List<EncryptedCredentialData> updatedCredentials =
                new java.util.ArrayList<>(currentVault.credentials());


        // Track whether an entry with the same identifier has already been found.
        boolean credentialAlreadyExists = false;

        // Search for entries with the same UUID.
        // The first matching entry will be replaced, while any additional
        // matching entries will be removed to prevent duplicate identifiers.
        for (int i = 0; i < updatedCredentials.size();) {

            // Retrieve the identifier of the current encrypted entry.
            UUID existingId = updatedCredentials.get(i).id();

            // Check whether the current entry belongs to the credential
            // currently being saved.
            if (existingId.equals(credential.getId())) {

                // If this is the first matching entry, replace it in place.
                if (!credentialAlreadyExists) {

                    // Preserve the original insertion position while updating
                    // the encrypted representation.
                    updatedCredentials.set(i, encryptedCredential);

                    // Record that the first matching entry has been replaced.
                    credentialAlreadyExists = true;

                    // Move to the next position because the replacement
                    // must remain in the updated list.
                    i++;

                } else {

                    // Remove additional entries with the same UUID.
                    // Do not increment the index because the next element
                    // shifts into the current position.
                    updatedCredentials.remove(i);
                }

            } else {

                // Keep entries with different UUIDs unchanged.
                // Move forward to inspect the next entry.
                i++;
            }
        }

        // If no matching identifier was found, append the new credential
        // after all existing entries.
        if (!credentialAlreadyExists) {
            updatedCredentials.add(encryptedCredential);
        }


        // Create an updated vault while preserving its format version and salt.
        VaultFile updatedVault = new VaultFile(
                currentVault.formatVersion(),
                currentVault.salt(),
                updatedCredentials
        );

        // Persist the updated vault to disk.
        try {
            vaultFileStorage.save(updatedVault);

        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Failed to save the updated vault.",
                    exception
            );
        }
    }


    /**
     * Retrieves and decrypts all credentials stored in the vault.
     *
     * <p>The method first verifies that the vault session is unlocked and
     * obtains the master encryption key. It then loads the persisted vault
     * and processes each encrypted credential entry.
     *
     * <p>For every entry, the method:
     * <ol>
     *     <li>Decrypts the stored credential data using the master key.</li>
     *     <li>Converts the decrypted bytes into a UTF-8 JSON string.</li>
     *     <li>Deserializes the JSON into a {@link CredentialData} object.</li>
     *     <li>Converts the data transfer object into a domain {@link Credential}.</li>
     *     <li>Verifies that the decrypted credential identifier matches the
     *         identifier stored alongside the encrypted data.</li>
     * </ol>
     *
     * <p>The credentials are returned in their original insertion order.
     * The returned list is unmodifiable.
     *
     * <p>If the vault contains no credential entries, this method returns
     * an empty list.
     *
     * @return an unmodifiable list containing all successfully decrypted
     *         and reconstructed credentials
     * @throws IllegalStateException if the vault is locked, decryption fails,
     *         or an encrypted entry contains inconsistent credential identifiers
     * @throws IllegalArgumentException if the decrypted JSON or credential data
     *         is invalid
     * @throws UncheckedIOException if loading the vault file fails
     */
    @Override
    public List<Credential> findAll() {

        // Ensure that the vault session is unlocked before accessing stored credentials.
        if (!vaultSession.isUnlocked()) {
            throw new IllegalStateException("Vault is locked.");
        }

        // Retrieve the master encryption key from the active vault session.
        var masterKey = vaultSession.getMasterKey();

        // Load the encrypted vault data from disk.
        VaultFile vaultFile;

        try {
            vaultFile = vaultFileStorage.load();

        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Failed to load the vault before retrieving credentials.",
                    exception
            );
        }

        // Create a collection to hold the reconstructed domain credentials.
        // The credentials will be added in the same order as their encrypted entries.
        List<Credential> credentials = new java.util.ArrayList<>();

        // Process each encrypted credential entry independently.
        for (EncryptedCredentialData encryptedCredential : vaultFile.credentials()) {

            // Declare the temporary plaintext byte array outside the try block
            // so that it can be cleared in the finally block.
            byte[] decryptedBytes = null;

            try {
                // Decrypt the stored credential data using the master encryption key.
                // AES-GCM verifies the authentication tag before returning plaintext.
                decryptedBytes = credentialEncryptor.decrypt(
                        encryptedCredential.encryptedData(),
                        masterKey
                );

                // Convert the decrypted UTF-8 bytes into a JSON string.
                // The JSON contains sensitive credential information in plaintext.
                String credentialJson = new String(
                        decryptedBytes,
                        java.nio.charset.StandardCharsets.UTF_8
                );

                // Deserialize the JSON into the persistence-specific data object.
                CredentialData credentialData =
                        vaultJsonMapper.credentialDataFromJson(credentialJson);

                // Convert the persistence object into a validated domain entity.
                Credential credential = credentialData.toCredential();

                // Verify that the identifier stored alongside the encrypted data
                // matches the identifier contained inside the decrypted credential.
                if (!encryptedCredential.id().equals(credential.getId())) {
                    throw new IllegalStateException(
                            "Encrypted credential ID does not match decrypted credential ID."
                    );
                }

                // Add the successfully reconstructed credential to the result collection.
                credentials.add(credential);

            } catch (GeneralSecurityException exception) {
                // Convert cryptographic failures into an application-level exception.
                throw new IllegalStateException(
                        "Failed to decrypt credential data.",
                        exception
                );

            } finally {
                // Clear the temporary plaintext byte array after processing.
                // This happens whether decryption is followed by successful processing
                // or an exception during deserialization or domain conversion.
                //
                // The JSON String and reconstructed Credential may still contain
                // sensitive information in memory.
                if (decryptedBytes != null) {
                    java.util.Arrays.fill(decryptedBytes, (byte) 0);
                }
            }
        }

        // Return an unmodifiable snapshot of the reconstructed credentials.
        return List.copyOf(credentials);
    }

}
