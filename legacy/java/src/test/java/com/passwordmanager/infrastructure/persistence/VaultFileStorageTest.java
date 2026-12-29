
package com.passwordmanager.infrastructure.persistence;

// Import JUnit's @Test annotation.
// This annotation identifies methods that JUnit must execute as tests.
import org.junit.jupiter.api.Test;

// Import JUnit's @BeforeEach annotation.
// It allows us to execute initialization code before every test method.
import org.junit.jupiter.api.BeforeEach;

// Import Arrays to provide utility methods for manipulating arrays.
// We use Arrays.fill() to initialize the test salt with a predictable
// byte value, making the test data easier to understand and reproduce.
import java.util.Arrays;

// Import JUnit's @TempDir annotation.
// JUnit automatically creates a temporary directory and injects its Path
// into the annotated field or method parameter.
// The directory is isolated for testing purposes and is automatically
// cleaned up by JUnit after the tests have finished.
import org.junit.jupiter.api.io.TempDir;

// Import Assertions to verify expected test results.
// These methods allow us to compare values, verify conditions,
// and check whether specific exceptions are thrown.
import static org.junit.jupiter.api.Assertions.*;

// Import Path to represent the location of files and directories.
// Path belongs to Java NIO and provides a platform-independent
// abstraction for file-system locations.
import java.nio.file.Path;

// Import Files to create, read, and inspect files.
// We will use it to verify that the vault JSON file was actually created
// and that its contents match the expected serialized data.
import java.nio.file.Files;

// Import IOException because file-system operations can fail.
// Tests that interact with files may need to handle this checked exception.
import java.io.IOException;

// Import ObjectMapper to configure Jackson JSON serialization.
// It will be used to create the VaultJsonMapper dependency required
// by VaultFileStorage.
import com.fasterxml.jackson.databind.ObjectMapper;

// Import JavaTimeModule to support Java date and time types.
// This module allows Jackson to serialize and deserialize LocalDateTime.
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

// Import SerializationFeature to configure Jackson serialization behavior.
// We disable timestamp-based date serialization so LocalDateTime values
// are represented using readable ISO-8601 strings.
import com.fasterxml.jackson.databind.SerializationFeature;


// Import UUID to generate a unique identifier for the test credential.
// UUID values are used to identify credentials independently of their
// service names or usernames.
import java.util.UUID;

// Import List to create the collection of encrypted credentials
// stored inside the VaultFile object.
import java.util.List;



/**
 * Unit tests for the {@link VaultFileStorage} class.
 *
 * These tests verify that vault files can be correctly saved to
 * and loaded from the file system.
 *
 * The test suite covers:
 *
 * <ul>
 *     <li>Saving a vault file to disk.</li>
 *     <li>Creating parent directories when they do not exist.</li>
 *     <li>Replacing an existing vault file.</li>
 *     <li>Deleting temporary files after successful or failed saves.</li>
 *     <li>Loading an existing vault file.</li>
 *     <li>Throwing an IOException when the vault file does not exist.</li>
 *     <li>Throwing an IllegalArgumentException when the JSON is invalid.</li>
 *     <li>Loading a vault containing no credentials.</li>
 *     <li>Loading multiple credentials while preserving their order and data.</li>
 * </ul>
 *
 * A temporary directory is provided by JUnit's {@link TempDir}
 * annotation so that file system operations do not affect
 * the actual project files.
 *
 * The {@link BeforeEach} method initializes a fresh storage
 * instance and JSON mapper before every test.
 */
class VaultFileStorageTest {

    /**
     * Temporary directory automatically provided by JUnit 5.
     *
     * <p>The {@link TempDir} annotation tells JUnit to create a temporary
     * directory and inject its location into this field.</p>
     *
     * <p>We will use this directory as the parent directory of the
     * test vault file. This ensures that file operations performed
     * by the tests remain isolated from the application's real data.</p>
     *
     * <p>JUnit is responsible for managing the temporary directory's
     * lifecycle. We do not need to create or manually delete it.</p>
     */
    @TempDir
    Path temporaryDirectory;

    /**
     * Represents the location of the vault JSON file used during testing.
     *
     * <p>This path points to a file inside the temporary directory.
     * The file does not need to exist when the path is created.</p>
     *
     * <p>Using a fixed filename makes the tests easier to read while
     * keeping the actual file isolated inside JUnit's temporary directory.</p>
     */
    private Path vaultFilePath;

    /**
     * Provides the JSON conversion functionality required by the storage.
     *
     * <p>The mapper is configured with JavaTimeModule so Jackson can
     * process Java date and time values correctly.</p>
     */
    private VaultJsonMapper jsonMapper;

    /**
     * Represents the storage component being tested.
     *
     * <p>It receives the temporary vault file path and the configured
     * JSON mapper through constructor injection.</p>
     */
    private VaultFileStorage vaultFileStorage;

    /**
     * Initializes the objects required by each test.
     *
     * <p>JUnit executes this method before every method annotated
     * with {@link Test}.</p>
     *
     * <p>This guarantees that each test starts with a fresh storage
     * instance and its own temporary file location.</p>
     */
    @BeforeEach
    void setUp() {

        // Define the location of the JSON file inside the temporary directory.
        // resolve() combines the directory path with the filename.
        // It does not create the file; it only constructs its Path.
        vaultFilePath = temporaryDirectory.resolve("vault.json");

        // Create and configure Jackson's ObjectMapper.
        // ObjectMapper is responsible for converting Java objects into JSON
        // and JSON back into Java objects.
        ObjectMapper objectMapper = new ObjectMapper();

        // Register JavaTimeModule to support LocalDateTime serialization.
        objectMapper.registerModule(new JavaTimeModule());

        // Disable timestamp-based date serialization.
        // This makes LocalDateTime values appear as readable ISO-8601 strings
        // instead of arrays of numeric date and time components.
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Create the project's JSON mapper using the configured ObjectMapper.
        jsonMapper = new VaultJsonMapper(objectMapper);

        // Create the storage component with the temporary file path
        // and the JSON mapper that will handle serialization.
        vaultFileStorage = new VaultFileStorage(vaultFilePath, jsonMapper);
    }



    /**
     * Verifies that encrypted vault data is successfully saved to disk.
     *
     * <p>This test checks that the save operation creates the expected
     * JSON file inside the temporary directory and writes the correct
     * serialized representation of the vault.</p>
     *
     * <p>The test uses a VaultFile containing a format version, a valid
     * salt, and one encrypted credential entry. The encrypted data is
     * represented by a byte array containing fictitious test data.</p>
     *
     * <p>The temporary directory provided by JUnit ensures that the test
     * does not modify any real application vault file.</p>
     *
     * <h2>Arrange</h2>
     *
     * <p>Create the encrypted credential data and the VaultFile instance.
     * Also prepare the expected JSON representation using the same mapper
     * configuration as the storage component.</p>
     *
     * <h2>Act</h2>
     *
     * <p>Call {@link VaultFileStorage#save(VaultFile)} to persist the vault.</p>
     *
     * <h2>Assert</h2>
     *
     * <p>Verify that the destination file exists and that its content
     * matches the expected JSON representation.</p>
     *
     * @throws IOException if reading the generated test file fails
     */
    @Test
    void shouldSaveVaultFileToDisk() throws IOException {

        // Arrange

        // Generate a unique identifier for the fictitious credential.
        // UUID.randomUUID() creates a new random identifier.
        UUID credentialId = UUID.randomUUID();

        // Create fictitious encrypted credential bytes.
        // These bytes are only test data; they are not a real password
        // or a real encrypted credential.
        byte[] encryptedData = {
                10, 20, 30, 40, 50, 60
        };

        // Create an EncryptedCredentialData object.
        // Its constructor receives the credential identifier and
        // the encrypted byte array.
        EncryptedCredentialData credentialData =
                new EncryptedCredentialData(credentialId, encryptedData);

        // Create the VaultFile object that will be persisted.
        // Format version 1 identifies the current vault file format.
        // The salt contains 16 bytes, satisfying VaultFile validation.
        // List.of() creates an immutable list containing our test credential.
        VaultFile vaultFile = new VaultFile(
                1,
                new byte[]{
                        1, 2, 3, 4, 5, 6, 7, 8,
                        9, 10, 11, 12, 13, 14, 15, 16
                },
                List.of(credentialData)
        );

        // Serialize the expected VaultFile using the configured JSON mapper.
        // This allows us to compare the actual file content against
        // the JSON representation expected from the mapper.
        String expectedJson = jsonMapper.toJson(vaultFile);

        // Act

        // Execute the save operation.
        // The storage component should serialize the vault and write
        // the resulting JSON content to the configured destination file.
        vaultFileStorage.save(vaultFile);

        // Assert

        // Verify that the destination file was successfully created.
        // Files.exists() returns true when a file or directory exists
        // at the specified path.
        assertTrue(
                Files.exists(vaultFilePath),
                "The vault JSON file should exist after saving."
        );

        // Read the complete content of the generated JSON file.
        // Files.readString() reads the file using UTF-8 by default.
        String actualJson = Files.readString(vaultFilePath);

        // Verify that the saved JSON matches the expected representation.
        // This checks that the complete vault structure was persisted.
        assertEquals(
                expectedJson,
                actualJson,
                "The saved JSON content should match the expected vault representation."
        );
    }


    /**
     * Verifies that the save operation rejects a null VaultFile argument.
     *
     * <p>A null vault cannot be serialized or persisted. The storage
     * component must therefore validate the argument before performing
     * any file-system operation.</p>
     *
     * <p>This test ensures that the method fails immediately with the
     * expected IllegalArgumentException instead of allowing an invalid
     * value to reach the JSON mapper.</p>
     *
     * <h2>Arrange</h2>
     *
     * <p>Prepare a null reference representing an invalid vault argument.</p>
     *
     * <h2>Act</h2>
     *
     * <p>Call the save method with the null reference.</p>
     *
     * <h2>Assert</h2>
     *
     * <p>Verify that IllegalArgumentException is thrown and that its
     * message explains the validation failure.</p>
     *
     * @throws IOException if an unexpected file-system error occurs;
     *                     this exception is not expected in this test
     */
    @Test
    void shouldRejectNullVaultFileWhenSaving() throws IOException {

        // Arrange

        // Declare a VaultFile reference with a null value.
        // This represents invalid input because save() requires
        // a valid vault object to serialize and persist.
        VaultFile vaultFile = null;

        // Act and Assert

        // assertThrows() executes the supplied operation and verifies
        // that it throws the specified exception type.
        // If no exception is thrown, or a different exception is thrown,
        // the test fails.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vaultFileStorage.save(vaultFile)
        );

        // Verify that the exception contains the expected message.
        // This checks not only that validation occurs, but also that
        // the error communicates the reason for rejecting the input.
        assertEquals(
                "VaultFile must not be null.",
                exception.getMessage(),
                "The exception should explain that the vault cannot be null."
        );

        // Verify that no destination file was created.
        // Since validation must happen before any file operation,
        // the invalid input must not produce a vault JSON file.
        assertFalse(
                Files.exists(vaultFilePath),
                "No vault file should be created when the input is null."
        );
    }


    /**
     * Verifies that the save operation creates missing parent directories.
     *
     * <p>The storage component should be able to save a vault even when
     * the destination directory has not been created previously.</p>
     *
     * <p>This test verifies that the required directory structure is
     * created automatically before the temporary file is generated.</p>
     *
     * <h2>Arrange</h2>
     *
     * <p>Create a destination path containing a directory that does not
     * exist yet. Configure a storage instance using that path and prepare
     * a valid VaultFile.</p>
     *
     * <h2>Act</h2>
     *
     * <p>Execute the save operation.</p>
     *
     * <h2>Assert</h2>
     *
     * <p>Verify that the missing directory was created and that the
     * vault JSON file exists at the expected location.</p>
     *
     * @throws IOException if a file-system operation fails unexpectedly
     */
    @Test
    void shouldCreateVaultFileWhenParentDirectoryDoesNotExist()
            throws IOException {

        // Arrange

        // Define a nested directory inside the JUnit temporary directory.
        // resolve() constructs the path but does not create the directory.
        Path missingDirectory = temporaryDirectory.resolve("data/vault");

        // Define the destination file inside the missing directory.
        Path nestedVaultPath = missingDirectory.resolve("vault.json");

        // Create a new storage instance using the nested destination.
        VaultFileStorage nestedStorage = new VaultFileStorage(
                nestedVaultPath,
                jsonMapper
        );

        // Prepare a valid vault with a 16-byte salt and no credentials.
        // An empty immutable list is valid for a vault without credentials.
        VaultFile vaultFile = new VaultFile(
                1,
                new byte[]{
                        1, 2, 3, 4, 5, 6, 7, 8,
                        9, 10, 11, 12, 13, 14, 15, 16
                },
                List.of()
        );

        // Verify that the directory does not exist before saving.
        assertFalse(
                Files.exists(missingDirectory),
                "The destination directory should not exist before saving."
        );

        // Act

        // Save the vault.
        // The storage component should create the missing directories
        // before writing the JSON content.
        nestedStorage.save(vaultFile);

        // Assert

        // Verify that the complete directory structure was created.
        assertTrue(
                Files.isDirectory(missingDirectory),
                "The missing destination directory should be created."
        );

        // Verify that the vault JSON file was created successfully.
        assertTrue(
                Files.isRegularFile(nestedVaultPath),
                "The vault JSON file should exist inside the new directory."
        );
    }


    /**
     * Verifies that saving a new vault replaces an existing vault file.
     *
     * <p>The storage component must support updating an existing vault.
     * When a new VaultFile is saved to a destination that already contains
     * a vault file, the previous content must be replaced by the new content.</p>
     *
     * <p>This test verifies that the replacement operation does not leave
     * the previous JSON representation in the destination file.</p>
     *
     * <h2>Arrange</h2>
     *
     * <p>Create two different valid vault objects and save the first one
     * to establish an existing destination file.</p>
     *
     * <h2>Act</h2>
     *
     * <p>Save the second vault to the same destination.</p>
     *
     * <h2>Assert</h2>
     *
     * <p>Verify that the destination file contains the JSON representation
     * of the second vault rather than the first one.</p>
     *
     * @throws IOException if a file-system operation fails unexpectedly
     */
    @Test
    void shouldReplaceExistingVaultFileWhenSavingNewVault()
            throws IOException {

        // Arrange

        // Create the first valid vault.
        // Its salt contains 16 bytes, satisfying VaultFile validation.
        VaultFile firstVault = new VaultFile(
                1,
                new byte[]{
                        1, 1, 1, 1, 1, 1, 1, 1,
                        1, 1, 1, 1, 1, 1, 1, 1
                },
                List.of()
        );

        // Create a second vault with different data.
        // Its different salt makes its serialized representation distinct.
        VaultFile secondVault = new VaultFile(
                1,
                new byte[]{
                        2, 2, 2, 2, 2, 2, 2, 2,
                        2, 2, 2, 2, 2, 2, 2, 2
                },
                List.of()
        );

        // Serialize both vaults to obtain their expected JSON representations.
        String firstExpectedJson = jsonMapper.toJson(firstVault);
        String secondExpectedJson = jsonMapper.toJson(secondVault);

        // Save the first vault to create the destination file.
        vaultFileStorage.save(firstVault);

        // Confirm that the first vault was initially stored.
        assertEquals(
                firstExpectedJson,
                Files.readString(vaultFilePath),
                "The destination should initially contain the first vault."
        );

        // Act

        // Save the second vault to the same destination.
        // The existing file should be replaced rather than preserved.
        vaultFileStorage.save(secondVault);

        // Assert

        // Read the content after the replacement operation.
        String actualJson = Files.readString(vaultFilePath);

        // Verify that the destination now contains the second vault.
        assertEquals(
                secondExpectedJson,
                actualJson,
                "The existing vault file should contain the newly saved vault."
        );

        // Verify that the new content is different from the old content.
        assertNotEquals(
                firstExpectedJson,
                actualJson,
                "The previous vault content should no longer be present."
        );
    }


    /**
     * Verifies that temporary files are cleaned up when saving fails.
     *
     * <p>The save operation creates a temporary file before replacing
     * the destination vault file. If the replacement operation fails,
     * the temporary file should be deleted to avoid leaving unnecessary
     * intermediate data on the file system.</p>
     *
     * <p>This test simulates a replacement failure by creating a directory
     * at the destination path. The storage component cannot replace that
     * directory with the temporary vault file using the expected file
     * replacement operation.</p>
     *
     * <h2>Arrange</h2>
     *
     * <p>Create a directory at the destination path and prepare a valid
     * VaultFile instance.</p>
     *
     * <h2>Act</h2>
     *
     * <p>Attempt to save the vault and capture the expected IOException.</p>
     *
     * <h2>Assert</h2>
     *
     * <p>Verify that the operation fails and that no temporary file
     * remains in the temporary directory.</p>
     *
     * @throws IOException if creating the test directory fails
     */
    @Test
    void shouldDeleteTemporaryFileWhenSavingFails() throws IOException {

        // Arrange

        // Create a directory at the destination file path.
        // This intentionally creates an invalid destination for the save
        // operation because the destination is expected to be a regular file.
        Files.createDirectory(vaultFilePath);

        // Prepare a valid vault that can be serialized successfully.
        // The failure should occur during the file replacement operation,
        // not during vault validation or JSON serialization.
        VaultFile vaultFile = new VaultFile(
                1,
                new byte[]{
                        1, 2, 3, 4, 5, 6, 7, 8,
                        9, 10, 11, 12, 13, 14, 15, 16
                },
                List.of()
        );

        // Act and Assert

        // Attempt to save the vault.
        // An IOException is expected when the storage component attempts
        // to replace the destination directory with the temporary file.
        assertThrows(
                IOException.class,
                () -> vaultFileStorage.save(vaultFile),
                "Saving should fail when the destination is a directory."
        );

        // Assert

        // List the entries in the temporary directory.
        // Files.list() returns a Stream<Path> representing its contents.
        // try-with-resources ensures that the stream is closed after use.
        try (var files = Files.list(temporaryDirectory)) {

            // Verify that no temporary vault file remains.
            // The original destination directory is allowed to remain.
            assertFalse(
                    files.anyMatch(path ->
                            path.getFileName().toString().startsWith("vault-")
                    ),
                    "Temporary vault files should be deleted after a failed save."
            );
        }

        // Verify that the original destination directory still exists.
        assertTrue(
                Files.isDirectory(vaultFilePath),
                "The original destination directory should remain unchanged."
        );
    }


    /**
     * Verifies that saving a vault leaves no temporary files behind
     * after a successful operation.
     *
     * <p>The storage component creates a temporary file before moving
     * it to the final destination. After a successful save, that temporary
     * file should no longer exist because it has been moved to the
     * destination path.</p>
     *
     * <h2>Arrange</h2>
     *
     * <p>Prepare a valid vault that can be serialized and persisted.</p>
     *
     * <h2>Act</h2>
     *
     * <p>Save the vault using the configured storage component.</p>
     *
     * <h2>Assert</h2>
     *
     * <p>Verify that the destination file exists and that no temporary
     * files with the configured prefix remain in the temporary directory.</p>
     *
     * @throws IOException if a file-system operation fails unexpectedly
     */
    @Test
    void shouldNotLeaveTemporaryFilesAfterSuccessfulSave()
            throws IOException {

        // Arrange

        // Prepare a valid vault with no credentials.
        // An empty credential collection is valid because a newly created
        // vault may not contain any credentials yet.
        VaultFile vaultFile = new VaultFile(
                1,
                new byte[]{
                        1, 2, 3, 4, 5, 6, 7, 8,
                        9, 10, 11, 12, 13, 14, 15, 16
                },
                List.of()
        );

        // Act

        // Save the vault to the configured destination.
        // The implementation creates a temporary file, writes the JSON,
        // and then moves that file to the final destination.
        vaultFileStorage.save(vaultFile);

        // Assert

        // Verify that the final vault file exists.
        assertTrue(
                Files.isRegularFile(vaultFilePath),
                "The vault JSON file should exist after saving."
        );

        // Inspect the temporary directory to ensure that no temporary
        // vault files remain after the successful move operation.
        try (var files = Files.list(temporaryDirectory)) {

            assertFalse(
                    files.anyMatch(path ->
                            path.getFileName().toString().startsWith("vault-")
                    ),
                    "No temporary vault files should remain after a successful save."
            );
        }
    }

    /**
     * Verifies that a vault file can be successfully loaded from disk
     * after it has been saved.
     *
     * <p>This test verifies the complete persistence cycle:
     * converting a VaultFile object into JSON, storing that JSON
     * on disk, reading the stored content, and reconstructing
     * the original VaultFile object.</p>
     *
     * <p>It also verifies that the important vault properties remain
     * unchanged during serialization and deserialization.</p>
     *
     * <h2>Arrange</h2>
     *
     * <p>Create a valid vault containing a salt and one encrypted
     * credential entry.</p>
     *
     * <h2>Act</h2>
     *
     * <p>Save the vault and load it again using the same storage component.</p>
     *
     * <h2>Assert</h2>
     *
     * <p>Compare the original and restored vault properties to verify
     * that persistence preserves their values.</p>
     *
     * @throws IOException if a file-system operation fails unexpectedly
     */
    @Test
    void shouldLoadVaultFileFromDisk() throws IOException {

        // Arrange

        // Generate a unique identifier for the fictitious credential.
        // UUID.randomUUID() creates an identifier that can be used to
        // verify that the credential identity survives persistence.
        UUID credentialId = UUID.randomUUID();

        // Create a 16-byte salt required by the VaultFile constructor.
        // Arrays.fill() assigns the value 1 to every position in the array.
        // Using predictable test data makes the expected result easier to verify.
        byte[] salt = new byte[16];
        Arrays.fill(salt, (byte) 1);

        // Create fictitious encrypted credential data.
        // These bytes are only test data and do not represent a real password.
        byte[] encryptedData = new byte[]{10, 20, 30, 40};

        // Create the encrypted credential entry.
        // The UUID identifies the credential and the byte array represents
        // its encrypted content.
        EncryptedCredentialData encryptedCredential =
                new EncryptedCredentialData(credentialId, encryptedData);

        // Create the original vault that will be saved and subsequently loaded.
        // The format version is set to 1 and the credential collection
        // contains the encrypted entry created above.
        VaultFile originalVault = new VaultFile(
                1,
                salt,
                List.of(encryptedCredential)
        );

        // Act

        // Persist the original vault using the storage component initialized
        // by setUp().
        vaultFileStorage.save(originalVault);

        // Load the vault from the same destination file.
        // The storage component reads the JSON and delegates its conversion
        // into a VaultFile object to VaultJsonMapper.
        VaultFile loadedVault = vaultFileStorage.load();

        // Assert

        // Verify that the vault format version has been preserved.
        assertEquals(
                originalVault.formatVersion(),
                loadedVault.formatVersion(),
                "The vault format version should remain unchanged."
        );

        // Verify that the original salt and restored salt contain identical bytes.
        assertArrayEquals(
                originalVault.salt(),
                loadedVault.salt(),
                "The vault salt should remain unchanged."
        );

        // Verify that the number of encrypted credentials is preserved.
        assertEquals(
                originalVault.credentials().size(),
                loadedVault.credentials().size(),
                "The number of encrypted credentials should remain unchanged."
        );

        // Retrieve the original and restored credential entries.
        // Both collections contain one element, located at index zero.
        EncryptedCredentialData originalCredential =
                originalVault.credentials().get(0);

        EncryptedCredentialData loadedCredential =
                loadedVault.credentials().get(0);

        // Verify that the credential UUID has been preserved.
        assertEquals(
                originalCredential.id(),
                loadedCredential.id(),
                "The credential identifier should remain unchanged."
        );

        // Verify that the encrypted bytes have been preserved exactly.
        assertArrayEquals(
                originalCredential.encryptedData(),
                loadedCredential.encryptedData(),
                "The encrypted credential data should remain unchanged."
        );
    }

    /**
     * Verifies that loading a vault file that does not exist
     * causes an IOException to be thrown.
     *
     * The test uses a path inside the temporary directory
     * without creating the corresponding file.
     *
     * @throws IOException expected when the vault file cannot be found
     */
    @Test
    void shouldThrowIOExceptionWhenLoadingNonExistentVaultFile() {

        // Arrange

        // Define a path for a vault file that has not been created.
        Path nonExistentVaultPath =
                temporaryDirectory.resolve("non-existent-vault.json");

        // Create a storage instance pointing to the non-existent file.
        VaultFileStorage storage =
                new VaultFileStorage(nonExistentVaultPath, jsonMapper);

        // Act & Assert

        // Verify that attempting to load the missing file throws IOException.
        assertThrows(
                IOException.class,
                storage::load,
                "Loading a non-existent vault file should throw IOException."
        );
    }

    /**
     * Verifies that loading a vault file containing invalid JSON
     * causes an IllegalArgumentException to be thrown.
     *
     * The test writes malformed JSON directly to the vault file
     * and then attempts to load it.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenLoadingInvalidJson() throws IOException {

        // Arrange

        // Define invalid JSON content that cannot be deserialized into a VaultFile.
        String invalidJson = "{ invalid json content }";

        // Write the invalid JSON directly to the vault file.
        // Files.writeString creates the file if it does not already exist.
        Files.writeString(vaultFilePath, invalidJson);

        // Act & Assert

        // Verify that loading the invalid JSON causes an IllegalArgumentException.
        assertThrows(
                IllegalArgumentException.class,
                vaultFileStorage::load,
                "Loading invalid JSON should throw IllegalArgumentException."
        );
    }

    /**
     * Verifies that a vault file containing no credentials
     * can be loaded successfully.
     *
     * The test saves a valid vault with an empty credential list
     * and verifies that the loaded vault also contains no credentials.
     *
     * @throws IOException if an error occurs while saving or loading the vault file
     */
    @Test
    void shouldLoadVaultFileWithEmptyCredentials() throws IOException {

        // Arrange

        // Create a valid salt containing exactly 16 bytes.
        byte[] salt = new byte[16];
        Arrays.fill(salt, (byte) 1);

        // Create a valid vault with no encrypted credentials.
        VaultFile emptyVault = new VaultFile(
                1,
                salt,
                List.of()
        );

        // Act

        // Save the empty vault to disk.
        vaultFileStorage.save(emptyVault);

        // Load the vault from disk.
        VaultFile loadedVault = vaultFileStorage.load();

        // Assert

        // Verify that the vault format version was preserved.
        assertEquals(
                emptyVault.formatVersion(),
                loadedVault.formatVersion(),
                "The vault format version should remain unchanged."
        );

        // Verify that the salt was correctly restored.
        assertArrayEquals(
                emptyVault.salt(),
                loadedVault.salt(),
                "The vault salt should remain unchanged."
        );

        // Verify that the loaded vault contains no credentials.
        assertTrue(
                loadedVault.credentials().isEmpty(),
                "The loaded vault should contain an empty credential list."
        );
    }


    /**
     * Verifies that a vault containing multiple encrypted credentials
     * can be loaded correctly from disk.
     *
     * The test saves a vault with multiple credentials and verifies
     * that their identifiers, order and encrypted data are preserved.
     *
     * @throws IOException if an error occurs while saving or loading the vault file
     */
    @Test
    void shouldLoadVaultFileWithMultipleCredentials() throws IOException {

        // Arrange

        // Create a 16-byte salt with a predictable value.
        byte[] salt = new byte[16];
        Arrays.fill(salt, (byte) 1);

        // Create the first encrypted credential.
        UUID firstCredentialId = UUID.randomUUID();
        byte[] firstEncryptedData = new byte[]{10, 20, 30};

        EncryptedCredentialData firstCredential =
                new EncryptedCredentialData(firstCredentialId, firstEncryptedData);

        // Create the second encrypted credential.
        UUID secondCredentialId = UUID.randomUUID();
        byte[] secondEncryptedData = new byte[]{40, 50, 60};

        EncryptedCredentialData secondCredential =
                new EncryptedCredentialData(secondCredentialId, secondEncryptedData);

        // Create a vault containing both encrypted credentials.
        VaultFile originalVault = new VaultFile(
                1,
                salt,
                List.of(firstCredential, secondCredential)
        );

        // Act

        // Save the vault to disk.
        vaultFileStorage.save(originalVault);

        // Load the vault from disk.
        VaultFile loadedVault = vaultFileStorage.load();

        // Assert

        // Verify that both credentials were restored.
        assertEquals(
                2,
                loadedVault.credentials().size(),
                "The loaded vault should contain two credentials."
        );

        // Verify that the original credential order was preserved.
        assertEquals(
                firstCredentialId,
                loadedVault.credentials().get(0).id(),
                "The first credential should retain its original position."
        );

        assertEquals(
                secondCredentialId,
                loadedVault.credentials().get(1).id(),
                "The second credential should retain its original position."
        );

        // Verify that the encrypted data of the first credential was preserved.
        assertArrayEquals(
                firstEncryptedData,
                loadedVault.credentials().get(0).encryptedData(),
                "The first credential encrypted data should remain unchanged."
        );

        // Verify that the encrypted data of the second credential was preserved.
        assertArrayEquals(
                secondEncryptedData,
                loadedVault.credentials().get(1).encryptedData(),
                "The second credential encrypted data should remain unchanged."
        );
    }

    /**
     * Verifies that exists() returns false when the configured vault file
     * has not yet been created on the file system.
     *
     * <p>This test ensures that the storage component correctly identifies
     * an uninitialized vault location.</p>
     *
     * <p>The test uses a temporary directory provided by JUnit. The directory
     * exists, but the vault file itself is deliberately not created.</p>
     *
     * <p>This scenario represents the initial state of the application,
     * when a user has not created a vault yet.</p>
     *
     * <p>Expected behavior:
     * <ul>
     *     <li>The storage component is created successfully.</li>
     *     <li>The configured vault file does not exist.</li>
     *     <li>The exists() method returns false.</li>
     * </ul>
     * </p>
     */
    @Test
    void shouldReturnFalseWhenVaultFileDoesNotExist() throws IOException {

        // Arrange

        // Create a temporary directory managed by JUnit.
        // JUnit automatically removes this directory after the test finishes.
        Path temporaryDirectory = Files.createTempDirectory("vault-test-");

        // Define a vault file location inside the temporary directory.
        // We deliberately do not create the file.
        Path vaultPath = temporaryDirectory.resolve("vault.json");

        // Create the JSON mapper required by VaultFileStorage.
        ObjectMapper objectMapper = new ObjectMapper();
        VaultJsonMapper vaultJsonMapper = new VaultJsonMapper(objectMapper);

        // Create the storage component using the non-existing vault path.
        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(vaultPath, vaultJsonMapper);

        // Act

        // Ask the storage component whether the configured vault file exists.
        boolean vaultExists = vaultFileStorage.exists();

        // Assert

        // Verify that the method correctly reports that the file does not exist.
        assertFalse(vaultExists);
    }


    /**
     * Verifies that exists() returns true when the configured vault file
     * is present on the file system.
     *
     * <p>This test ensures that the storage component correctly identifies
     * an already created vault file.</p>
     *
     * <p>A temporary directory is used to isolate the test from the
     * application's real data. A file is created at the configured vault
     * location before exists() is invoked.</p>
     *
     * <p>Expected behavior:
     * <ul>
     *     <li>The temporary directory is created.</li>
     *     <li>The vault file is created inside that directory.</li>
     *     <li>The storage component recognizes that the file exists.</li>
     * </ul>
     * </p>
     */
    @Test
    void shouldReturnTrueWhenVaultFileExists() throws IOException {

        // Arrange

        // Create a temporary directory managed by JUnit.
        Path temporaryDirectory = Files.createTempDirectory("vault-test-");

        // Define the location of the vault file.
        Path vaultPath = temporaryDirectory.resolve("vault.json");

        // Create an empty file at the configured vault location.
        Files.createFile(vaultPath);

        // Create the JSON mapper required by VaultFileStorage.
        ObjectMapper objectMapper = new ObjectMapper();
        VaultJsonMapper vaultJsonMapper = new VaultJsonMapper(objectMapper);

        // Create the storage component using the existing file path.
        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(vaultPath, vaultJsonMapper);

        // Act

        // Check whether the configured vault file exists.
        boolean vaultExists = vaultFileStorage.exists();

        // Assert

        // Verify that the storage component reports the file as existing.
        assertTrue(vaultExists);
    }

    /**
     * Verifies that deleting an existing vault removes its file
     * from persistent storage.
     *
     * <p>This test ensures that the delete operation correctly
     * removes the vault file and that the storage reports its
     * absence afterwards.</p>
     *
     * <h2>Arrange</h2>
     *
     * <p>Create a valid vault and save it to the configured
     * temporary file location.</p>
     *
     * <h2>Act</h2>
     *
     * <p>Invoke the delete operation on the storage component.</p>
     *
     * <h2>Assert</h2>
     *
     * <p>Verify that the vault file no longer exists.</p>
     *
     * @throws IOException if an error occurs while saving or deleting the vault
     */
    @Test
    void shouldDeleteExistingVault() throws IOException {

        // Arrange

        // Create a valid vault with a 16-byte salt and no credentials.
        // The empty credential list represents a newly initialized vault.
        VaultFile vaultFile = new VaultFile(
                1,
                new byte[]{
                        1, 2, 3, 4, 5, 6, 7, 8,
                        9, 10, 11, 12, 13, 14, 15, 16
                },
                List.of()
        );

        // Save the vault to create the file that will be deleted.
        vaultFileStorage.save(vaultFile);

        // Verify that the vault file exists before deletion.
        assertTrue(
                vaultFileStorage.exists(),
                "The vault file should exist before deletion."
        );

        // Act

        // Delete the existing vault file.
        vaultFileStorage.delete();

        // Assert

        // Verify that the storage no longer detects the vault file.
        assertFalse(
                vaultFileStorage.exists(),
                "The vault file should not exist after deletion."
        );
    }


    /**
     * Verifies that delete() does not throw an exception when
     * the vault file does not exist.
     *
     * <p>The storage implementation uses Files.deleteIfExists(),
     * which allows deletion to be requested safely even when
     * the target file is already absent.</p>
     *
     * <p>Arrange: use the storage instance initialized in setUp().
     * No vault file has been created.</p>
     *
     * <p>Act: invoke delete() on the storage implementation.</p>
     *
     * <p>Assert: verify that no exception is thrown and that
     * the vault file remains absent.</p>
     *
     * @throws IOException if an unexpected I/O error occurs
     */
    @Test
    void shouldNotThrowExceptionWhenDeletingNonExistingVault()
            throws IOException {

        // Arrange
        // setUp() initialized the storage with a path inside
        // an empty temporary directory.
        // No vault file exists at this location.

        // Act
        // Attempt to delete the vault file even though it is absent.
        vaultFileStorage.delete();

        // Assert
        // Verify that the vault file remains absent.
        assertFalse(
                vaultFileStorage.exists(),
                "The vault file should remain absent after deletion."
        );
    }


    /**
     * Verifies that createEmptyVault() creates a valid empty vault file.
     *
     * <p>The newly created vault must contain the supplied salt,
     * use format version 1 and start with an empty credential list.</p>
     *
     * @throws IOException if an error occurs while creating or loading the vault
     */
    @Test
    void shouldCreateEmptyVaultWithSuppliedSalt() throws IOException {

        // Arrange

        // Create a non-zero 16-byte salt for predictable test data.
        byte[] salt = new byte[16];
        Arrays.fill(salt, (byte) 7);

        // Act

        // Create and persist the initial empty vault.
        vaultFileStorage.createEmptyVault(salt);

        // Load the persisted vault to inspect its contents.
        VaultFile loadedVault = vaultFileStorage.load();

        // Assert

        // Verify that the vault file was created.
        assertTrue(
                vaultFileStorage.exists(),
                "The vault file should exist after creating an empty vault."
        );

        // Verify that the initial format version is correct.
        assertEquals(
                1,
                loadedVault.formatVersion(),
                "The initial vault format version should be 1."
        );

        // Verify that the supplied salt was preserved.
        assertArrayEquals(
                salt,
                loadedVault.salt(),
                "The created vault should contain the supplied salt."
        );

        // Verify that the new vault contains no credentials.
        assertTrue(
                loadedVault.credentials().isEmpty(),
                "A newly created vault should contain no credentials."
        );
    }

    /**
     * Verifies that createEmptyVault() does not overwrite an existing vault.
     *
     * @throws IOException if an error occurs while creating or reading the vault
     */
    @Test
    void shouldNotOverwriteExistingVaultWhenCreatingEmptyVault() throws IOException {

        // Arrange

        // Create an initial vault with a known salt.
        byte[] originalSalt = new byte[16];
        Arrays.fill(originalSalt, (byte) 3);

        vaultFileStorage.createEmptyVault(originalSalt);

        // Keep a copy of the original file contents.
        String originalContent = Files.readString(vaultFilePath);

        // Prepare a different salt for the attempted second creation.
        byte[] newSalt = new byte[16];
        Arrays.fill(newSalt, (byte) 7);

        // Act & Assert

        // Creating another vault at the same location must fail.
        assertThrows(
                IOException.class,
                () -> vaultFileStorage.createEmptyVault(newSalt),
                "Creating a vault should fail when a vault already exists."
        );

        // Verify that the original file contents remain unchanged.
        assertEquals(
                originalContent,
                Files.readString(vaultFilePath),
                "The existing vault file should not be overwritten."
        );
    }



}
