
package com.passwordmanager.infrastructure.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.passwordmanager.application.port.VaultMetadataStorage;
import com.passwordmanager.domain.model.VaultMetadata;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/**
 * Provides a file-based implementation of the
 * {@link VaultMetadataStorage} output port.
 *
 * <p>This class belongs to the infrastructure layer of the application.
 * Its responsibility is to manage the physical persistence of vault
 * security metadata using the local file system.</p>
 *
 * <p>The class implements the {@link VaultMetadataStorage} interface
 * defined in the application layer. This follows the Dependency
 * Inversion Principle: application services depend on an abstraction,
 * while infrastructure provides the concrete implementation.</p>
 *
 * <p>Vault metadata is represented by a {@link VaultMetadata} object.
 * This object contains the cryptographic salt and password verifier
 * required by the vault security process.</p>
 *
 * <p>Jackson's {@link ObjectMapper} is responsible for converting
 * metadata objects into JSON and reconstructing them from JSON.
 * Byte arrays are represented as Base64-encoded values by Jackson's
 * default serialization behavior.</p>
 *
 * <p>The metadata file is stored separately from the encrypted
 * credential vault. This separation allows the application to manage
 * security metadata independently from the encrypted credential data.</p>
 *
 * <p>This class does not derive cryptographic keys, verify master
 * passwords, encrypt credentials, or manage vault session state.
 * Those responsibilities belong to other application and security
 * components.</p>
 *
 * <p>When saving metadata, this implementation first writes the
 * serialized content to a temporary file in the destination directory.
 * It then attempts to replace the destination file atomically.
 * This reduces the risk of leaving a partially written metadata file
 * if an error occurs during persistence.</p>
 *
 * <p>File operations are performed through the {@link Path} supplied
 * to the constructor. The class does not decide where the metadata
 * file should be located; that decision belongs to the component
 * responsible for configuring and assembling the application.</p>
 */
public class VaultMetadataFileStorage implements VaultMetadataStorage {

    /**
     * Represents the location of the metadata file in the local
     * file system.
     *
     * <p>Keeping this value as a {@link Path}, rather than a plain
     * string, allows the implementation to use the Java NIO API
     * for file operations in a platform-independent way.</p>
     *
     * <p>The reference is immutable because the field is declared
     * final. Once this storage component has been constructed,
     * its target file location cannot be replaced.</p>
     */
    private final Path filePath;

    /**
     * Provides the JSON serialization and deserialization operations
     * required to persist vault metadata.
     *
     * <p>Using an injected {@link ObjectMapper} avoids coupling this
     * class to the creation and configuration of Jackson itself.
     * It also allows tests to provide a specifically configured
     * mapper when necessary.</p>
     *
     * <p>The mapper converts a VaultMetadata object into JSON when
     * saving metadata and reconstructs the object when loading it.</p>
     */
    private final ObjectMapper objectMapper;

    /**
     * Creates a new file-based vault metadata storage component.
     *
     * <p>The constructor receives all dependencies required by this
     * class instead of creating them internally. This is an example
     * of constructor-based dependency injection.</p>
     *
     * <p>Dependency injection keeps the class independent from
     * infrastructure configuration and makes it easier to replace
     * dependencies during unit testing.</p>
     *
     * <p>Both arguments are validated immediately. A storage component
     * without a valid file location or JSON mapper would not be able
     * to fulfil its responsibilities, so construction must fail
     * rather than allowing an invalid object to exist.</p>
     *
     * @param filePath the path of the file used to persist vault
     *                 security metadata
     * @param objectMapper the Jackson mapper responsible for
     *                     serializing and deserializing metadata
     *                     objects
     * @throws NullPointerException if filePath or objectMapper is null
     */
    public VaultMetadataFileStorage(
            Path filePath,
            ObjectMapper objectMapper
    ) {

        /*
         * Validate the file location before storing it.
         *
         * Objects.requireNonNull throws NullPointerException when
         * the supplied reference is null. The explicit message makes
         * configuration errors easier to identify during development
         * and debugging.
         *
         * The validated reference is then assigned to the final field,
         * ensuring that this storage component always uses the same
         * target location throughout its lifetime.
         */
        this.filePath = Objects.requireNonNull(
                filePath,
                "File path must not be null."
        );

        /*
         * Validate the JSON mapper in the same way.
         *
         * The mapper is an essential dependency because this class
         * must translate between the domain metadata object and its
         * persistent JSON representation.
         *
         * Requiring the mapper through the constructor also prevents
         * the class from silently creating its own configuration,
         * keeping object creation under the application's control.
         */
        this.objectMapper = Objects.requireNonNull(
                objectMapper,
                "ObjectMapper must not be null."
        );
    }

    /**
     * Checks whether the vault metadata file exists in the file system.
     *
     * <p>This method uses {@link Files#exists(Path,
     * java.nio.file.LinkOption...)} to determine whether the configured
     * path currently points to an existing file or directory.</p>
     *
     * <p>No file is created, modified, opened, or deleted by this
     * operation. It only performs an existence check.</p>
     *
     * <p>This operation is useful when the application needs to
     * determine whether vault security metadata has already been
     * persisted before deciding whether it should create new metadata
     * or retrieve existing metadata.</p>
     *
     * <p>A false result does not necessarily prove that the file
     * does not exist. The file system may be unable to determine
     * its existence because of permissions or other access
     * restrictions.</p>
     *
     * @return true if the configured path is confirmed to exist;
     *         false otherwise
     */
    @Override
    public boolean exists() {

        /*
         * Perform a read-only existence check using the configured Path.
         *
         * We deliberately do not create the file here because checking
         * whether metadata exists must not modify the file system.
         */
        return Files.exists(filePath);
    }

    /**
     * Serializes and persists vault security metadata as a JSON file.
     *
     * <p>The supplied {@link VaultMetadata} object is converted into
     * JSON using the injected Jackson mapper. The resulting JSON
     * representation is written to a temporary file before replacing
     * the destination file.</p>
     *
     * <p>The temporary file is created in the same directory as the
     * destination file. Keeping both files in the same directory
     * increases the possibility that the file system supports an
     * atomic move between them.</p>
     *
     * <p>The destination is replaced only after the temporary file
     * has been successfully written. If atomic replacement is not
     * supported, the method falls back to a regular replacement.</p>
     *
     * <p>The temporary file is deleted in a finally block so that
     * unsuccessful operations do not unnecessarily leave temporary
     * files behind.</p>
     *
     * @param metadata the vault security metadata to persist
     * @throws NullPointerException if metadata is null
     * @throws IOException if directory creation, JSON serialization,
     *                     file writing, or file replacement fails
     */
    @Override
    public void save(VaultMetadata metadata) throws IOException {

        /*
         * Validate the metadata before performing any file operation.
         *
         * A null metadata object cannot represent valid vault security
         * information. Rejecting it immediately prevents accidentally
         * creating a file containing an invalid or meaningless value.
         */
        Objects.requireNonNull(
                metadata,
                "Vault metadata must not be null."
        );

        /*
         * Serialize the complete metadata object into JSON.
         *
         * Jackson handles the conversion of the salt and password
         * verifier byte arrays into Base64 strings. This allows the
         * binary values to be represented safely in a text-based
         * JSON document.
         *
         * Serialization is performed before creating the temporary
         * file. If serialization fails, the existing metadata file
         * remains untouched.
         */
        String json = objectMapper.writeValueAsString(metadata);

        /*
         * Determine the parent directory of the destination file.
         *
         * The parent directory is needed because the temporary file
         * should be created alongside the destination. If the Path
         * does not explicitly contain a parent directory, use the
         * current working directory as the parent.
         */
        Path parentDirectory = filePath.toAbsolutePath().getParent();

        /*
         * Ensure that the destination directory exists.
         *
         * createDirectories creates any missing parent directories
         * in the path. If the directories already exist, the operation
         * does not fail merely because they are present.
         */
        Files.createDirectories(parentDirectory);

        /*
         * Create a temporary file in the destination directory.
         *
         * The temporary file acts as an intermediate destination:
         * metadata is fully written there before the original file
         * is replaced.
         *
         * This helps protect the existing metadata from being
         * overwritten by an incomplete write operation.
         */
        Path temporaryFile = Files.createTempFile(
                parentDirectory,
                "vault-metadata-",
                ".tmp"
        );

        try {

            /*
             * Write the serialized JSON into the temporary file.
             *
             * If this operation fails, the destination file has not
             * yet been replaced. The finally block will attempt to
             * remove the temporary file.
             */
            Files.writeString(temporaryFile, json);

            try {

                /*
                 * Attempt to replace the destination atomically.
                 *
                 * ATOMIC_MOVE requests that the file system perform
                 * the replacement as a single atomic operation.
                 * REPLACE_EXISTING allows an already existing
                 * metadata file to be replaced.
                 *
                 * Atomic replacement helps prevent readers from
                 * observing a partially written destination file.
                 */
                Files.move(
                        temporaryFile,
                        filePath,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );

            } catch (AtomicMoveNotSupportedException exception) {

                /*
                 * Some file systems do not support atomic moves.
                 *
                 * In that situation, fall back to a regular file
                 * replacement. This preserves compatibility with
                 * file systems that cannot fulfil the atomic move
                 * request.
                 *
                 * The fallback does not provide the same atomicity
                 * guarantee as the preferred operation.
                 */
                Files.move(
                        temporaryFile,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {

            /*
             * Attempt to remove the temporary file.
             *
             * After a successful move, the temporary path no longer
             * exists, so this operation has nothing to delete.
             *
             * If writing or moving failed, this cleanup removes the
             * remaining temporary file when possible.
             *
             * If cleanup itself fails, its IOException is propagated.
             */
            Files.deleteIfExists(temporaryFile);
        }
    }

    /**
     * Loads vault security metadata from the configured JSON file.
     *
     * <p>The method reads the complete contents of the metadata file
     * and asks Jackson to deserialize the JSON representation into
     * a {@link VaultMetadata} object.</p>
     *
     * <p>The constructor of {@code VaultMetadata} performs its own
     * validation when Jackson reconstructs the object. This ensures
     * that the salt and password verifier retain their required
     * lengths and defensive-copying behavior.</p>
     *
     * <p>This method does not create a new metadata file when the
     * destination does not exist. Instead, the underlying file
     * operation reports the problem through an {@link IOException}.</p>
     *
     * @return the metadata object reconstructed from the JSON file
     * @throws IOException if the file cannot be read or its JSON
     *                     contents cannot be deserialized
     */
    @Override
    public VaultMetadata load() throws IOException {

        /*
         * Read the complete metadata file as a string.
         *
         * readString reports an IOException if the file does not exist
         * or cannot be accessed. We intentionally propagate that
         * exception because the storage interface already declares
         * IOException as the contract for persistence failures.
         */
        String json = Files.readString(filePath);

        /*
         * Deserialize the JSON representation into the domain model.
         *
         * Jackson reconstructs the VaultMetadata record, including
         * its byte arrays. The record's canonical constructor then
         * validates the supplied values and creates defensive copies.
         *
         * If the JSON is malformed or the metadata values are invalid,
         * Jackson reports a deserialization failure through IOException.
         */
        return objectMapper.readValue(json, VaultMetadata.class);
    }

    /**
     * Deletes the vault metadata file from persistent storage.
     *
     * <p>If the metadata file does not exist, no action is performed.
     * Any I/O error encountered during deletion is propagated to
     * the caller.</p>
     *
     * @throws IOException if an error occurs while deleting the metadata file
     */
    @Override
    public void delete() throws IOException {
        Files.deleteIfExists(filePath);
    }
}
