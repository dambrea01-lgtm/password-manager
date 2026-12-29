
package com.passwordmanager.infrastructure.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.passwordmanager.domain.model.VaultMetadata;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link VaultMetadataFileStorage}.
 *
 * <p>These tests verify the actual file-system behavior of the
 * metadata storage implementation rather than relying on a fake
 * implementation of the storage interface.</p>
 *
 * <p>JUnit's {@link TempDir} provides an isolated temporary directory
 * for each test. This prevents test data from interfering with the
 * real vault files or with other tests.</p>
 */
class VaultMetadataFileStorageTest {

    /**
     * Temporary directory managed by JUnit.
     *
     * <p>JUnit creates this directory before the test and manages
     * its lifecycle automatically. It allows file-system operations
     * to be tested without using permanent application files.</p>
     */
    @TempDir
    Path temporaryDirectory;

    /**
     * Storage implementation being tested.
     *
     * <p>The instance uses a real file path and a real Jackson
     * ObjectMapper so that tests exercise the actual implementation.</p>
     */
    private VaultMetadataFileStorage metadataStorage;

    /**
     * Initializes the storage component before each test.
     *
     * <p>A new storage instance is created for every test to ensure
     * that tests remain independent and do not share mutable state.</p>
     */
    @BeforeEach
    void setUp() {

        // Define the location of the metadata file inside the
        // temporary directory managed by JUnit.
        Path metadataFile = temporaryDirectory.resolve("vault-metadata.json");

        // Inject a real Jackson mapper and the temporary file path.
        metadataStorage = new VaultMetadataFileStorage(
                metadataFile,
                new ObjectMapper()
        );
    }

    /**
     * Verifies that exists() returns false when the metadata file
     * has not been created.
     *
     * <p>This test checks the initial state of the storage component.
     * Creating the storage object must not automatically create
     * the metadata file.</p>
     *
     * <p>Arrange: initialize the storage component using a path
     * inside an empty temporary directory.</p>
     *
     * <p>Act: invoke exists() to check whether the metadata file
     * is present.</p>
     *
     * <p>Assert: verify that the returned value is false because
     * no metadata file has been persisted yet.</p>
     */
    @Test
    void shouldReturnFalseWhenMetadataFileDoesNotExist() {

        // Arrange
        // The storage component was initialized in setUp().
        // JUnit provides an empty temporary directory.

        // Act
        boolean exists = metadataStorage.exists();

        // Assert
        assertFalse(
                exists,
                "Metadata file should not exist before saving metadata."
        );
    }


    /**
     * Verifies that exists() returns true when the metadata file
     * is already present in the file system.
     *
     * <p>This test ensures that the storage implementation correctly
     * detects an existing file at the configured metadata path.</p>
     *
     * <p>Arrange: create a file at the configured metadata location.
     * The file does not need to contain valid metadata because this
     * test only verifies file existence, not JSON deserialization.</p>
     *
     * <p>Act: invoke exists() to check whether the metadata file
     * is present.</p>
     *
     * <p>Assert: verify that the method returns true after the file
     * has been created.</p>
     *
     * @throws IOException if the test cannot create the temporary file
     */
    @Test
    void shouldReturnTrueWhenMetadataFileExists() throws IOException {

        // Arrange
        // Create the metadata file at the path configured in setUp().
        // An empty file is sufficient because exists() only checks
        // whether the path is present in the file system.
        Path metadataFile = temporaryDirectory.resolve("vault-metadata.json");
        Files.createFile(metadataFile);

        // Act
        boolean exists = metadataStorage.exists();

        // Assert
        assertTrue(
                exists,
                "Metadata file should exist after being created."
        );
    }

    /**
     * Verifies that save() creates the metadata file when valid
     * vault metadata is provided.
     *
     * <p>This test checks the basic persistence responsibility
     * of VaultMetadataFileStorage. When metadata is saved for
     * the first time, the implementation must create the target
     * file if it does not already exist.</p>
     *
     * <p>The test uses valid metadata containing a 16-byte salt
     * and a 32-byte password verifier, matching the constraints
     * enforced by the VaultMetadata domain model.</p>
     *
     * <p>Arrange: create a valid VaultMetadata instance using
     * deterministic byte arrays. These values are test data only
     * and do not represent real credentials or cryptographic secrets.</p>
     *
     * <p>Act: invoke save() to persist the metadata through
     * the configured storage implementation.</p>
     *
     * <p>Assert: verify that the metadata file now exists at
     * the configured location.</p>
     *
     * @throws IOException if the metadata cannot be written
     *                     to the temporary file system location
     */
    @Test
    void shouldCreateMetadataFileWhenSavingMetadata() throws IOException {

        // Arrange
        // Create valid test metadata.
        // The salt must contain exactly 16 bytes.
        // The password verifier must contain exactly 32 bytes.
        // Zero-filled arrays are sufficient because this test
        // verifies file creation, not cryptographic correctness.
        VaultMetadata metadata = new VaultMetadata(
                new byte[16],
                new byte[32]
        );

        // Act
        // Persist the metadata using the real file storage implementation.
        metadataStorage.save(metadata);

        // Assert
        // Verify that saving metadata created the expected file.
        assertTrue(
                metadataStorage.exists(),
                "Metadata file should exist after saving metadata."
        );
    }

    /**
     * Verifies that metadata can be saved and subsequently loaded
     * without losing or modifying its original values.
     *
     * <p>This test checks the serialization and deserialization
     * process performed by VaultMetadataFileStorage and Jackson.
     * It ensures that the metadata recovered from the file
     * contains the same salt and password verifier as the
     * original metadata.</p>
     *
     * <p>Arrange: create valid metadata with deterministic byte
     * arrays and persist it using the storage implementation.</p>
     *
     * <p>Act: load the metadata from the file.</p>
     *
     * <p>Assert: compare the original and loaded byte arrays
     * to verify that both metadata values have been preserved.</p>
     *
     * @throws IOException if saving or loading the metadata fails
     */
    @Test
    void shouldLoadMetadataWithSameValuesAfterSaving() throws IOException {

        // Arrange
        // Create valid metadata using deterministic test values.
        // The salt must contain exactly 16 bytes.
        // The password verifier must contain exactly 32 bytes.
        byte[] expectedSalt = new byte[16];
        byte[] expectedVerifier = new byte[32];

        // Fill the arrays with recognizable values so the test
        // verifies actual byte preservation rather than only lengths.
        Arrays.fill(expectedSalt, (byte) 1);
        Arrays.fill(expectedVerifier, (byte) 2);

        VaultMetadata originalMetadata = new VaultMetadata(
                expectedSalt,
                expectedVerifier
        );

        // Persist the original metadata before attempting to load it.
        metadataStorage.save(originalMetadata);

        // Act
        // Read the metadata back from the file.
        VaultMetadata loadedMetadata = metadataStorage.load();

        // Assert
        // Verify that both byte arrays retain their original contents.
        assertArrayEquals(
                expectedSalt,
                loadedMetadata.salt(),
                "Loaded salt should match the original salt."
        );

        assertArrayEquals(
                expectedVerifier,
                loadedMetadata.passwordVerifier(),
                "Loaded password verifier should match the original verifier."
        );
    }

    /**
     * Verifies that saving new metadata replaces the previously
     * stored metadata instead of leaving the old values unchanged.
     *
     * <p>This test ensures that the storage implementation supports
     * updating an existing metadata file. The most recently saved
     * metadata must be the one returned by load().</p>
     *
     * <p>Arrange: create and save an initial metadata object,
     * then create a second metadata object containing different
     * salt and password verifier values.</p>
     *
     * <p>Act: save the second metadata object and load the contents
     * of the metadata file.</p>
     *
     * <p>Assert: verify that the loaded values match the second
     * metadata object and no longer match the original values.</p>
     *
     * @throws IOException if saving or loading metadata fails
     */
    @Test
    void shouldReplaceExistingMetadataWhenSavingNewMetadata() throws IOException {

        // Arrange
        // Create the initial metadata using recognizable test values.
        byte[] firstSalt = new byte[16];
        byte[] firstVerifier = new byte[32];

        Arrays.fill(firstSalt, (byte) 1);
        Arrays.fill(firstVerifier, (byte) 2);

        VaultMetadata firstMetadata = new VaultMetadata(
                firstSalt,
                firstVerifier
        );

        // Save the initial metadata to create the file.
        metadataStorage.save(firstMetadata);

        // Create different metadata that will replace the initial values.
        byte[] secondSalt = new byte[16];
        byte[] secondVerifier = new byte[32];

        Arrays.fill(secondSalt, (byte) 3);
        Arrays.fill(secondVerifier, (byte) 4);

        VaultMetadata secondMetadata = new VaultMetadata(
                secondSalt,
                secondVerifier
        );

        // Act
        // Save the new metadata to the same configured file.
        metadataStorage.save(secondMetadata);

        // Load the metadata currently stored in the file.
        VaultMetadata loadedMetadata = metadataStorage.load();

        // Assert
        // Verify that the file contains the most recently saved values.
        assertArrayEquals(
                secondSalt,
                loadedMetadata.salt(),
                "Loaded salt should match the newly saved salt."
        );

        assertArrayEquals(
                secondVerifier,
                loadedMetadata.passwordVerifier(),
                "Loaded verifier should match the newly saved verifier."
        );
    }

    /**
     * Verifies that load() throws an IOException when the metadata
     * file does not exist.
     *
     * <p>Loading metadata requires an existing file containing
     * serialized metadata. If the configured file is missing,
     * the storage implementation must propagate the resulting
     * IOException instead of returning null or an invalid object.</p>
     *
     * <p>Arrange: use the storage instance configured in setUp().
     * The temporary directory is initially empty, so the metadata
     * file does not exist.</p>
     *
     * <p>Act: invoke load() and capture the expected exception.</p>
     *
     * <p>Assert: verify that an IOException is thrown.</p>
     *
     * @throws Exception if the test setup or execution fails
     */
    @Test
    void shouldThrowIOExceptionWhenLoadingMetadataFileDoesNotExist() {

        // Arrange
        // setUp() configured the storage with a file path inside
        // the temporary directory. No metadata file has been created.

        // Act and Assert
        // Loading a missing file should propagate an IOException.
        assertThrows(
                IOException.class,
                () -> metadataStorage.load(),
                "Loading metadata from a missing file should throw IOException."
        );
    }

    /**
     * Verifies that save() rejects null metadata with a
     * NullPointerException.
     *
     * <p>Saving metadata requires a valid VaultMetadata instance.
     * A null reference cannot represent valid vault metadata
     * and must be rejected before any file operation takes place.</p>
     *
     * <p>Arrange: use the storage instance configured in setUp().
     * No additional setup is required because null is the value
     * being tested.</p>
     *
     * <p>Act: invoke save() with a null argument.</p>
     *
     * <p>Assert: verify that a NullPointerException is thrown.</p>
     */
    @Test
    void shouldThrowNullPointerExceptionWhenSavingNullMetadata() {

        // Arrange
        // The storage instance has already been initialized in setUp().
        // A null metadata reference is intentionally used as invalid input.

        // Act and Assert
        // save() must reject null before attempting serialization or file I/O.
        assertThrows(
                NullPointerException.class,
                () -> metadataStorage.save(null),
                "Saving null metadata should throw NullPointerException."
        );
    }

    /**
     * Verifies that load() throws an IOException when the metadata
     * file contains invalid JSON.
     *
     * <p>The existence of a file does not guarantee that its contents
     * represent valid vault metadata. Jackson must be able to parse
     * the JSON and construct a valid VaultMetadata object.</p>
     *
     * <p>If the JSON is malformed, the storage implementation must
     * propagate the deserialization failure as an IOException.</p>
     *
     * <p>Arrange: create the metadata file and write malformed JSON
     * into it.</p>
     *
     * <p>Act: invoke load() to deserialize the file contents.</p>
     *
     * <p>Assert: verify that an IOException is thrown.</p>
     *
     * @throws IOException if the test cannot create or write the file
     */
    @Test
    void shouldThrowIOExceptionWhenLoadingInvalidJson() throws IOException {

        // Arrange
        // Create the metadata file at the path configured in setUp().
        Path metadataFile = temporaryDirectory.resolve("vault-metadata.json");

        // Write deliberately malformed JSON.
        // This content cannot be deserialized into VaultMetadata.
        Files.writeString(metadataFile, "{ invalid json }");

        // Act and Assert
        // Jackson's parsing failure should be propagated as IOException.
        assertThrows(
                IOException.class,
                () -> metadataStorage.load(),
                "Loading invalid JSON should throw IOException."
        );
    }

    /**
     * Verifies that load() throws an IOException when the JSON
     * is syntactically valid but cannot represent valid vault metadata.
     *
     * <p>Valid JSON syntax does not necessarily mean that the content
     * satisfies the requirements of the VaultMetadata domain model.
     * The metadata record requires a salt containing exactly 16 bytes
     * and a password verifier containing exactly 32 bytes.</p>
     *
     * <p>An empty JSON object does not provide either required value.
     * Jackson must therefore fail when attempting to construct
     * the VaultMetadata record.</p>
     *
     * <p>Arrange: create the metadata file and write an empty JSON object.</p>
     *
     * <p>Act: invoke load() to deserialize the file.</p>
     *
     * <p>Assert: verify that an IOException is thrown.</p>
     *
     * @throws IOException if the test cannot create or write the file
     */
    @Test
    void shouldThrowIOExceptionWhenLoadingJsonWithoutRequiredMetadataFields()
            throws IOException {

        // Arrange
        // Create the metadata file at the configured storage location.
        Path metadataFile = temporaryDirectory.resolve("vault-metadata.json");

        // Write syntactically valid JSON that does not contain
        // the fields required to construct a valid VaultMetadata object.
        Files.writeString(metadataFile, "{}");

        // Act and Assert
        // Jackson should fail when it cannot construct valid metadata.
        assertThrows(
                IOException.class,
                () -> metadataStorage.load(),
                "Loading JSON without required metadata fields should throw IOException."
        );
    }

    /**
     * Verifies that save() creates the parent directories required
     * to store the metadata file when those directories do not exist.
     *
     * <p>The storage implementation is responsible for creating
     * the directory structure before writing the metadata file.
     * This allows the application to use a new storage location
     * without requiring the directories to be created manually.</p>
     *
     * <p>Arrange: configure a new storage instance with a metadata
     * file located inside multiple directories that do not exist.
     * Create valid metadata using the required byte array lengths.</p>
     *
     * <p>Act: save the metadata using the new storage instance.</p>
     *
     * <p>Assert: verify that the parent directories and metadata
     * file have been created.</p>
     *
     * @throws IOException if the directories or metadata file
     *                     cannot be created
     */
    @Test
    void shouldCreateParentDirectoriesWhenSavingMetadata() throws IOException {

        // Arrange
        // Define a nested directory structure that does not exist yet.
        Path nestedDirectory = temporaryDirectory
                .resolve("vault")
                .resolve("metadata");

        // Define the metadata file inside the nested directory.
        Path metadataFile = nestedDirectory.resolve("vault-metadata.json");

        // Create a storage instance configured with this new file path.
        VaultMetadataFileStorage nestedStorage = new VaultMetadataFileStorage(
                metadataFile,
                new ObjectMapper()
        );

        // Create valid metadata using the required byte array lengths.
        VaultMetadata metadata = new VaultMetadata(
                new byte[16],
                new byte[32]
        );

        // Act
        // Save metadata. The implementation should create all
        // missing parent directories before writing the file.
        nestedStorage.save(metadata);

        // Assert
        // Verify that the nested directory structure was created.
        assertTrue(
                Files.isDirectory(nestedDirectory),
                "Parent directories should be created when saving metadata."
        );

        // Verify that the metadata file was successfully created.
        assertTrue(
                Files.exists(metadataFile),
                "Metadata file should exist after saving metadata."
        );
    }

    /**
     * Verifies that save() removes its temporary file after a
     * successful metadata persistence operation.
     *
     * <p>The storage implementation writes metadata to a temporary
     * file before moving it to the final destination. This approach
     * helps prevent partially written metadata files from replacing
     * previously stored data.</p>
     *
     * <p>After the operation completes, the temporary file should
     * be deleted. Leaving temporary files behind could unnecessarily
     * accumulate data in the metadata directory.</p>
     *
     * <p>Arrange: create valid metadata and use the temporary
     * directory as the configured storage location.</p>
     *
     * <p>Act: save the metadata.</p>
     *
     * <p>Assert: verify that the final metadata file exists and
     * that no temporary files matching the implementation's
     * temporary filename prefix remain.</p>
     *
     * @throws IOException if saving metadata or inspecting the
     *                     temporary directory fails
     */
    @Test
    void shouldDeleteTemporaryFileAfterSuccessfulSave() throws IOException {

        // Arrange
        // Create valid metadata using the required byte array lengths.
        VaultMetadata metadata = new VaultMetadata(
                new byte[16],
                new byte[32]
        );

        // Act
        // Save metadata using the real file storage implementation.
        metadataStorage.save(metadata);

        // Assert
        // Verify that the final metadata file was successfully created.
        assertTrue(
                metadataStorage.exists(),
                "Metadata file should exist after saving metadata."
        );

        // Inspect the temporary directory and look for files
        // using the temporary filename prefix defined by save().
        try (Stream<Path> files = Files.list(temporaryDirectory)) {

            boolean temporaryFileExists = files
                    .anyMatch(path -> path.getFileName()
                            .toString()
                            .startsWith("vault-metadata-"));

            // No temporary file should remain after a successful save.
            assertFalse(
                    temporaryFileExists,
                    "Temporary metadata files should be deleted after saving."
            );
        }
    }

    /**
     * Verifies that load() rejects metadata containing a salt
     * whose length does not satisfy the VaultMetadata requirements.
     *
     * <p>Jackson deserializes byte arrays from Base64-encoded JSON
     * strings. However, successfully decoding a value does not
     * guarantee that the resulting byte array satisfies the domain
     * model's validation rules.</p>
     *
     * <p>The VaultMetadata constructor requires the salt to contain
     * exactly 16 bytes. A shorter salt must therefore cause
     * deserialization to fail.</p>
     *
     * <p>Arrange: create a JSON file containing a salt with only
     * 8 bytes and a password verifier with the valid length of
     * 32 bytes.</p>
     *
     * <p>Act: invoke load() to deserialize the metadata.</p>
     *
     * <p>Assert: verify that an IOException is thrown.</p>
     *
     * @throws IOException if the test cannot create or write the file
     */
    @Test
    void shouldThrowIOExceptionWhenLoadingMetadataWithInvalidSaltLength()
            throws IOException {

        // Arrange
        // Create a salt that violates the domain requirement.
        byte[] invalidSalt = new byte[8];

        // Create a password verifier with the correct length.
        byte[] validVerifier = new byte[32];

        // Create metadata JSON using Jackson.
        // Base64 encoding is handled automatically by ObjectMapper.
        String json = """
                {
                    "salt": "AAAAAAAAAAA=",
                    "passwordVerifier": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
                }
                """;

        // Write the JSON into the configured metadata file.
        Path metadataFile = temporaryDirectory.resolve("vault-metadata.json");
        Files.writeString(metadataFile, json);

        // Act and Assert
        // VaultMetadata should reject the salt during construction.
        assertThrows(
                IOException.class,
                () -> metadataStorage.load(),
                "Loading metadata with an invalid salt length should throw IOException."
        );
    }


    /**
     * Verifies that load() rejects metadata containing a password
     * verifier whose length does not satisfy the VaultMetadata requirements.
     *
     * <p>Jackson can successfully decode a Base64 value into a byte
     * array even when that array has an invalid length. The domain
     * model is responsible for enforcing the required length.</p>
     *
     * <p>The VaultMetadata constructor requires the password verifier
     * to contain exactly 32 bytes. A shorter verifier must therefore
     * cause deserialization to fail.</p>
     *
     * <p>Arrange: create a JSON file containing a valid 16-byte salt
     * and an invalid 16-byte password verifier.</p>
     *
     * <p>Act: invoke load() to deserialize the metadata.</p>
     *
     * <p>Assert: verify that an IOException is thrown.</p>
     *
     * @throws IOException if the test cannot create or write the file
     */
    @Test
    void shouldThrowIOExceptionWhenLoadingMetadataWithInvalidVerifierLength()
            throws IOException {

        // Arrange
        // This JSON contains a valid 16-byte salt and an invalid
        // 16-byte password verifier. Both values are Base64 encoded.
        String json = """
                {
                    "salt": "AAAAAAAAAAAAAAAAAAAAAA==",
                    "passwordVerifier": "AAAAAAAAAAAAAAAAAAAAAA=="
                }
                """;

        // Create the metadata file and write the test JSON.
        Path metadataFile = temporaryDirectory.resolve("vault-metadata.json");
        Files.writeString(metadataFile, json);

        // Act and Assert
        // VaultMetadata should reject the verifier because it
        // does not contain the required 32 bytes.
        assertThrows(
                IOException.class,
                () -> metadataStorage.load(),
                "Loading metadata with an invalid verifier length should throw IOException."
        );
    }

    /**
     * Verifies that load() throws an IOException when the configured
     * metadata path points to a directory instead of a regular file.
     *
     * <p>The storage implementation expects the configured path
     * to identify a readable metadata file. A directory cannot
     * be interpreted as serialized JSON metadata.</p>
     *
     * <p>Arrange: create a directory and configure a new storage
     * instance to use that directory as its metadata path.</p>
     *
     * <p>Act: invoke load() on the storage instance.</p>
     *
     * <p>Assert: verify that an IOException is thrown because
     * the configured path does not identify a regular file.</p>
     *
     * @throws IOException if the test cannot create the directory
     */
    @Test
    void shouldThrowIOExceptionWhenLoadingMetadataFromDirectory()
            throws IOException {

        // Arrange
        // Create a directory that will be incorrectly used as
        // the metadata file path.
        Path directoryPath = temporaryDirectory.resolve("metadata-directory");
        Files.createDirectory(directoryPath);

        // Configure a storage instance using the directory path.
        VaultMetadataFileStorage directoryStorage =
                new VaultMetadataFileStorage(
                        directoryPath,
                        new ObjectMapper()
                );

        // Act and Assert
        // Reading a directory as a metadata file should fail.
        assertThrows(
                IOException.class,
                () -> directoryStorage.load(),
                "Loading metadata from a directory should throw IOException."
        );
    }

    /**
     * Verifies that save() throws an IOException when the parent
     * directory of the metadata file is actually an existing file.
     *
     * <p>The storage implementation uses Files.createDirectories()
     * to ensure that the parent directory exists before creating
     * the temporary metadata file.</p>
     *
     * <p>If a regular file already occupies the expected directory
     * path, the directory creation operation cannot succeed.
     * The resulting IOException must be propagated to the caller.</p>
     *
     * <p>Arrange: create a regular file and configure the metadata
     * storage to use a child path inside that file.</p>
     *
     * <p>Act: attempt to save valid metadata.</p>
     *
     * <p>Assert: verify that an IOException is thrown.</p>
     *
     * @throws IOException if the test cannot create the conflicting file
     */
    @Test
    void shouldThrowIOExceptionWhenParentPathIsAnExistingFile()
            throws IOException {

        // Arrange
        // Create a regular file that will prevent the creation
        // of a directory with the same path.
        Path parentFile = temporaryDirectory.resolve("vault-parent");
        Files.createFile(parentFile);

        // Configure the metadata file inside the path occupied
        // by the regular file.
        Path metadataFile = parentFile.resolve("vault-metadata.json");

        VaultMetadataFileStorage conflictingStorage =
                new VaultMetadataFileStorage(
                        metadataFile,
                        new ObjectMapper()
                );

        // Create valid metadata.
        VaultMetadata metadata = new VaultMetadata(
                new byte[16],
                new byte[32]
        );

        // Act and Assert
        // Saving must fail because the parent path is a file,
        // not a directory.
        assertThrows(
                IOException.class,
                () -> conflictingStorage.save(metadata),
                "Saving metadata should fail when its parent path is an existing file."
        );
    }

    /**
     * Verifies that exists() returns false when the configured
     * metadata path is located inside a directory that does not exist.
     *
     * <p>Files.exists() must report that the target metadata path
     * is absent even when one or more parent directories are also
     * missing.</p>
     *
     * <p>Arrange: configure a storage instance using a metadata
     * path inside a nonexistent nested directory.</p>
     *
     * <p>Act: invoke exists() on the configured storage instance.</p>
     *
     * <p>Assert: verify that the method returns false.</p>
     */
    @Test
    void shouldReturnFalseWhenMetadataParentDirectoryDoesNotExist() {

        // Arrange
        // Define a nested path without creating its parent directories.
        Path metadataFile = temporaryDirectory
                .resolve("missing-directory")
                .resolve("nested-directory")
                .resolve("vault-metadata.json");

        // Configure the storage instance using the nonexistent path.
        VaultMetadataFileStorage missingDirectoryStorage =
                new VaultMetadataFileStorage(
                        metadataFile,
                        new ObjectMapper()
                );

        // Act
        // Check whether the metadata file exists.
        boolean exists = missingDirectoryStorage.exists();

        // Assert
        // The method should return false because the path is absent.
        assertFalse(
                exists,
                "Metadata file should not exist when its parent directory is missing."
        );
    }


    /**
     * Verifies that delete() removes an existing metadata file
     * from the file system.
     *
     * <p>The storage implementation must remove the metadata file
     * when deletion is requested. After a successful deletion,
     * subsequent existence checks must report that the file
     * is no longer present.</p>
     *
     * <p>Arrange: create valid metadata and save it using the
     * configured storage implementation.</p>
     *
     * <p>Act: invoke delete() to remove the persisted metadata.</p>
     *
     * <p>Assert: verify that the metadata file no longer exists.</p>
     *
     * @throws IOException if saving or deleting metadata fails
     */
    @Test
    void shouldDeleteExistingMetadata() throws IOException {

        // Arrange
        // Create valid metadata using the required byte array lengths.
        VaultMetadata metadata = new VaultMetadata(
                new byte[16],
                new byte[32]
        );

        // Save metadata to ensure that the file exists before deletion.
        metadataStorage.save(metadata);

        // Verify the initial state before performing the deletion.
        assertTrue(
                metadataStorage.exists(),
                "Metadata file should exist before deletion."
        );

        // Act
        // Delete the persisted metadata file.
        metadataStorage.delete();

        // Assert
        // Verify that the metadata file no longer exists.
        assertFalse(
                metadataStorage.exists(),
                "Metadata file should not exist after deletion."
        );
    }


    /**
     * Verifies that delete() does not fail when the metadata file
     * does not exist.
     *
     * <p>The storage implementation uses Files.deleteIfExists(),
     * which must handle an absent file without throwing an exception.
     * This makes deletion safe to invoke even when the metadata
     * file has already been removed.</p>
     *
     * <p>Arrange: use the storage instance configured in setUp().
     * No metadata file is created.</p>
     *
     * <p>Act: invoke delete() on the storage implementation.</p>
     *
     * <p>Assert: verify that no exception is thrown and that the
     * metadata file remains absent.</p>
     *
     * @throws IOException if an unexpected I/O error occurs
     */
    @Test
    void shouldNotThrowExceptionWhenDeletingNonExistingMetadata()
            throws IOException {

        // Arrange
        // setUp() initialized the storage, but no metadata file exists.

        // Act
        // Attempt to delete a file that is already absent.
        metadataStorage.delete();

        // Assert
        // Verify that the metadata file is still absent.
        assertFalse(
                metadataStorage.exists(),
                "Metadata file should remain absent after deletion."
        );
    }



}
