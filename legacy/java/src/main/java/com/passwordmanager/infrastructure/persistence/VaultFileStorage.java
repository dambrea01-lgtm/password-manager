
package com.passwordmanager.infrastructure.persistence;

// Import Path to represent the location of the vault file.
// Path is part of Java NIO (New I/O), the modern Java API for
// representing file-system locations in a platform-independent way.
// A Path can represent an existing file or a file that has not
// been created yet.
import java.nio.file.Path;

// Import Objects to perform explicit validation of constructor dependencies.
// Objects.requireNonNull() checks whether a reference is null and throws
// NullPointerException if it is. This avoids creating an object with
// missing dependencies that would cause errors later.
import java.util.Objects;


// Import Files to perform file-system operations such as creating
// temporary files, writing content, and moving files.
import java.nio.file.Files;

// Import StandardCopyOption to specify how an existing destination
// file should be handled when another file is moved over it.
import java.nio.file.StandardCopyOption;

// Import StandardOpenOption to control how files are opened
// when writing data.
import java.nio.file.StandardOpenOption;

// Import IOException to represent errors produced by file-system
// operations, such as reading, writing, or moving files.
import java.io.IOException;

// Import AtomicMoveNotSupportedException to detect when the file system
// does not support an atomic move operation.
import java.nio.file.AtomicMoveNotSupportedException;

import com.passwordmanager.application.port.VaultStorage;
import java.util.List;

/**
 * Provides file-based persistence for the application's encrypted vault.
 *
 * <p>This class belongs to the infrastructure layer of the application's
 * Clean Architecture structure. Its responsibility is to coordinate
 * communication between the application's vault data and the file system.</p>
 *
 * <h2>Main responsibilities</h2>
 *
 * <ul>
 *     <li>Store vault data in a JSON file on the local file system.</li>
 *     <li>Read previously stored vault data from a JSON file.</li>
 *     <li>Delegate JSON serialization and deserialization to
 *         {@link VaultJsonMapper}.</li>
 *     <li>Handle file-system operations independently from JSON conversion.</li>
 * </ul>
 *
 * <h2>Separation of responsibilities</h2>
 *
 * <p>This class does not implement JSON serialization or deserialization
 * directly. Those responsibilities belong to {@link VaultJsonMapper}.
 * Instead, this class coordinates the file operations and uses the mapper
 * whenever vault data needs to be converted between Java objects and JSON.</p>
 *
 * <p>This separation follows the Single Responsibility Principle:
 * VaultFileStorage manages file access, while VaultJsonMapper manages
 * JSON conversion.</p>
 *
 * <h2>Security considerations</h2>
 *
 * <p>The vault file is expected to contain encrypted credential data,
 * represented by {@link VaultFile}. This class must not introduce
 * plaintext credential data into the persistence process.</p>
 *
 * <p>Encryption and decryption are responsibilities of other components
 * in the infrastructure layer. VaultFileStorage only handles the
 * persistence of the already prepared vault representation.</p>
 *
 * <h2>File handling considerations</h2>
 *
 * <p>File operations can fail for several reasons, including missing
 * directories, insufficient permissions, unavailable storage devices,
 * or unexpected file-system errors.</p>
 *
 * <p>The implementation of the persistence methods must account for
 * these situations and communicate failures through appropriate
 * exceptions.</p>
 *
 * <p>When saving data, the implementation will use a temporary file
 * before replacing the destination file. This approach helps reduce
 * the risk of leaving the vault file partially written if an error
 * occurs during the save operation.</p>
 *
 * <h2>Dependency injection</h2>
 *
 * <p>The file location and JSON mapper are provided through the
 * constructor. This makes the class independent of hard-coded file
 * locations and allows tests to use temporary directories and
 * controlled mapper instances.</p>
 *
 * <p>Both dependencies are immutable references after construction,
 * ensuring that the storage component consistently uses the same
 * file location and mapper throughout its lifetime.</p>
 */
public class VaultFileStorage implements VaultStorage {

    /**
     * Represents the location of the JSON file used to persist the vault.
     *
     * <p>The {@link Path} abstraction represents a file-system location
     * independently of the operating system's path separator conventions.</p>
     *
     * <p>For example, a Path can represent a location such as:</p>
     *
     * <pre>
     * data/vault.json
     * </pre>
     *
     * <p>Storing the location as a Path instead of a String provides
     * access to Java NIO file-system operations and makes file handling
     * more expressive and portable.</p>
     *
     * <p>The field is final because the destination file must remain
     * consistent throughout the lifetime of this storage instance.</p>
     */
    private final Path filePath;

    /**
     * Provides JSON serialization and deserialization for vault data.
     *
     * <p>This dependency delegates the conversion between {@link VaultFile}
     * instances and their JSON representation to {@link VaultJsonMapper}.</p>
     *
     * <p>Keeping JSON conversion outside this class avoids mixing
     * serialization logic with file-system operations.</p>
     *
     * <p>The field is final because the storage component must consistently
     * use the same mapper instance after construction.</p>
     */
    private final VaultJsonMapper jsonMapper;

    /**
     * Creates a new file storage component for the specified vault location.
     *
     * <p>The constructor uses dependency injection to receive the file
     * location and the JSON mapper required by this component.</p>
     *
     * <p>Both arguments are validated immediately. This ensures that an
     * invalid storage instance cannot be created and that subsequent
     * operations can rely on the presence of these dependencies.</p>
     *
     * @param filePath the file-system location where the vault JSON file
     *                 will be stored and retrieved; must not be null
     * @param jsonMapper the component responsible for converting vault
     *                   data to JSON and JSON back into vault data;
     *                   must not be null
     *
     * @throws NullPointerException if filePath or jsonMapper is null
     */
    public VaultFileStorage(Path filePath, VaultJsonMapper jsonMapper) {

        // Validate the file path before assigning it to the instance field.
        // Objects.requireNonNull() returns the original reference when it
        // is valid, allowing validation and assignment in a single operation.
        // If filePath is null, it throws NullPointerException immediately.
        this.filePath = Objects.requireNonNull(
                filePath,
                "Vault file path must not be null."
        );

        // Validate the JSON mapper dependency using the same approach.
        // A valid mapper is essential because future save() and load()
        // operations will delegate JSON conversion to this component.
        // Rejecting null here prevents unexpected NullPointerException
        // errors when those operations are eventually executed.
        this.jsonMapper = Objects.requireNonNull(
                jsonMapper,
                "VaultJsonMapper must not be null."
        );
    }

    /**
     * Checks whether the configured vault file exists on the file system.
     *
     * <p>This method allows application services to determine whether a vault
     * has already been created without directly depending on Java file-system
     * operations.</p>
     *
     * <p>The actual existence check is delegated to {@link Files}, keeping
     * file-system responsibilities inside this infrastructure component.</p>
     *
     * @return true if the configured vault file exists; false otherwise
     */
    public boolean exists() {

        // Check whether a file or directory exists at the configured path.
        // The path is provided through the constructor and stored in filePath.
        return Files.exists(filePath);
    }


    /**
     * Saves the encrypted vault data to the configured JSON file.
     *
     * <p>The vault object is first converted into its JSON representation
     * by {@link VaultJsonMapper}. The resulting JSON content is then written
     * to a temporary file in the same directory as the destination file.</p>
     *
     * <p>Once the temporary file has been written successfully, it replaces
     * the destination file. This approach reduces the risk of leaving an
     * incomplete vault file if the writing operation fails.</p>
     *
     * <p>The temporary file is created in the destination directory to
     * improve the possibility of performing an atomic move. Atomic moves
     * are generally supported when both files belong to the same file system.</p>
     *
     * <p>If atomic replacement is not supported, the method falls back to
     * a regular replacement operation. This fallback is less protective
     * against interruptions during replacement.</p>
     *
     * @param vaultFile the encrypted vault data to persist; must not be null
     *
     * @throws IllegalArgumentException if vaultFile is null
     * @throws IOException if a file-system operation fails
     */
    public void save(VaultFile vaultFile) throws IOException {

        // Validate the vault before performing any file-system operation.
        // This prevents null data from being serialized or written.
        if (vaultFile == null) {
            throw new IllegalArgumentException(
                    "VaultFile must not be null."
            );
        }

        // Convert the vault object into its JSON representation.
        // The mapper handles the serialization details, including
        // converting byte arrays into their JSON Base64 representation.
        String json = jsonMapper.toJson(vaultFile);

        // Obtain the parent directory of the destination file.
        // The temporary file must be created in this directory so that
        // moving it to the destination has the best chance of being atomic.
        Path parentDirectory = filePath.toAbsolutePath().getParent();

        // Ensure that the destination directory exists before creating
        // the temporary file.
        // createDirectories() creates all missing parent directories.
        // If the directory already exists, the operation does nothing.
        Files.createDirectories(parentDirectory);

        // Create a temporary file in the same directory as the destination.
        // The prefix and suffix make it recognizable as a temporary vault file.
        Path temporaryFile = Files.createTempFile(
                parentDirectory,
                "vault-",
                ".tmp"
        );

        try {
            // Write the complete JSON content to the temporary file.
            // TRUNCATE_EXISTING ensures that any previous content is removed.
            // WRITE opens the file for writing.
            Files.writeString(
                    temporaryFile,
                    json,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );

            try {
                // Attempt to replace the destination using an atomic move.
                // REPLACE_EXISTING allows an existing vault file to be replaced.
                // ATOMIC_MOVE requests an atomic file-system operation.
                Files.move(
                        temporaryFile,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException exception) {

                // Some file systems do not support atomic moves.
                // In that situation, fall back to a regular replacement.
                // This still allows saving the vault, although it does not
                // provide the same atomicity guarantees.
                Files.move(
                        temporaryFile,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {

            // Attempt to delete the temporary file if it still exists.
            // If the move succeeded, the temporary path no longer exists.
            // If writing or moving failed, this cleanup prevents temporary
            // vault data from being left behind unnecessarily.
            Files.deleteIfExists(temporaryFile);
        }
    }

    /**
     * Loads the encrypted vault data from the configured JSON file.
     *
     * <p>This method retrieves the previously persisted vault by reading
     * the complete contents of the configured file and converting the
     * resulting JSON representation back into a {@link VaultFile} object.</p>
     *
     * <p>The method follows the separation of responsibilities established
     * by this class:
     * <ul>
     *     <li>{@link Files} handles the physical file-reading operation.</li>
     *     <li>{@link VaultJsonMapper} handles JSON deserialization.</li>
     *     <li>{@link VaultFile} represents the reconstructed vault data.</li>
     * </ul>
     * </p>
     *
     * <p>The stored file is not modified during this operation. Its contents
     * are only read and converted into an object held in memory.</p>
     *
     * <p>Any validation performed during JSON deserialization is delegated
     * to {@link VaultJsonMapper} and the {@link VaultFile} constructor.</p>
     *
     * @return the reconstructed {@link VaultFile} containing the persisted
     *         encrypted credentials and vault metadata
     *
     * @throws IOException if the file does not exist, cannot be accessed,
     *                     or an I/O error occurs while reading its contents
     * @throws IllegalArgumentException if the JSON content is invalid or
     *                                   cannot be converted into valid vault data
     */
    public VaultFile load() throws IOException {

        // Read the complete contents of the configured vault file.
        //
        // Files.readString() is a Java NIO utility that reads all the text
        // stored in the specified file and returns it as a String.
        //
        // The filePath field contains the location supplied through the
        // constructor, ensuring that this operation uses the same file
        // configured for the save() operation.
        //
        // If the file does not exist or cannot be read, Files.readString()
        // throws an IOException. We allow this exception to propagate to
        // the calling component because this method declares throws IOException.
        String json = Files.readString(filePath);

        // Convert the JSON text into a Java VaultFile object.
        //
        // The jsonMapper dependency is responsible for deserialization.
        // Its fromJson() method interprets the JSON structure and reconstructs
        // the corresponding VaultFile instance.
        //
        // This also allows the VaultFile constructor to enforce its own
        // validation rules, such as the format version and salt length.
        //
        // Keeping this conversion outside VaultFileStorage ensures that
        // this class remains focused on file-system operations.
        return jsonMapper.fromJson(json);
    }


    /**
     * Creates and persists a new empty vault using the supplied cryptographic salt.
     *
     * <p>The new vault starts with format version 1 and an empty credential list.
     * The file is created only if it does not already exist.</p>
     *
     * @param salt the cryptographic salt associated with the new vault
     * @throws IOException if the vault already exists or an I/O error occurs
     */
    @Override
    public void createEmptyVault(byte[] salt) throws IOException {

        // Check whether a vault file already exists.
        // A new vault must never overwrite an existing one.
        if (Files.exists(filePath)) {
            throw new IOException("A vault already exists.");
        }

        // Create a new vault with the initial format version.
        // The supplied salt will later be used to derive the master encryption key.
        // The credential list starts empty because this is a newly created vault.
        VaultFile emptyVault = new VaultFile(1, salt, List.of());

        // Delegate persistence to the existing save method.
        // This reuses its directory creation and temporary file logic.
        save(emptyVault);
    }

    /**
     * Deletes the vault file from persistent storage.
     *
     * <p>If the vault file does not exist, no action is performed.
     * Any I/O error encountered during deletion is propagated to
     * the caller.</p>
     *
     * @throws IOException if an error occurs while deleting the vault file
     */
    @Override
    public void delete() throws IOException {
        Files.deleteIfExists(filePath);
    }




}
