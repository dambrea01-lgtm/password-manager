
package com.passwordmanager.infrastructure.persistence;

// Import ArrayList to create a mutable list in the test that will be used
// to verify that the repository does not expose its internal collection.
import java.util.ArrayList;

// Import List to work with collections of Credential objects through
// the List interface instead of depending on a specific implementation.
import java.util.List;
import java.util.UUID;

// Import JUnit's @Test annotation to identify methods that represent
// individual test cases.
import org.junit.jupiter.api.Test;

// Import assertEquals to compare expected and actual values.
// Import assertNotEquals to verify that two values are different.
// Import assertThrows to verify that an operation throws an expected exception.
// Import assertTrue to verify that a condition is true.
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Import the Credential domain model used by the repository.
// Tests create Credential instances to verify storage and retrieval behavior.
import com.passwordmanager.domain.model.Credential;

/**
 * Unit tests for {@link InMemoryCredentialRepository}.
 *
 * <p>This test class verifies that the in-memory repository correctly
 * implements the persistence operations defined by
 * {@link com.passwordmanager.domain.repository.CredentialRepository}.</p>
 *
 * <p>The tests cover empty repository behavior, credential storage,
 * insertion order, null validation, and protection of the repository's
 * internal collection.</p>
 *
 * <p>Each test follows the Arrange, Act, Assert (AAA) pattern:</p>
 *
 * <ul>
 *     <li><strong>Arrange:</strong> Prepare the objects and initial conditions.</li>
 *     <li><strong>Act:</strong> Execute the operation being tested.</li>
 *     <li><strong>Assert:</strong> Verify that the result matches expectations.</li>
 * </ul>
 *
 * <p>Only fictitious test data is used. No real credentials or passwords
 * should be included in unit tests.</p>
 *
 * @author Miguel Brea
 * @version 1.0
 *
 * @see InMemoryCredentialRepository
 * @see Credential
 */
class InMemoryCredentialRepositoryTest {

    /**
     * Verifies that a newly created repository returns an empty list.
     *
     * <p>A repository without previously stored credentials must return
     * an empty collection rather than null.</p>
     */
    @Test
    void shouldReturnEmptyListWhenRepositoryIsNew() {

        // Arrange:
        // Create a new repository.
        // Its internal collection is initialized as an empty ArrayList.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        // Act:
        // Retrieve all credentials currently stored in the repository.
        List<Credential> result = repository.findAll();

        // Assert:
        // Verify that the returned collection contains no elements.
        assertTrue(result.isEmpty());

        // Verify that the repository returns an empty list,
        // not a null reference.
        assertNotEquals(null, result);
    }

    /**
     * Verifies that the repository correctly stores one credential.
     *
     * <p>After saving a credential, retrieving all credentials must
     * return a collection containing that same object.</p>
     */
    @Test
    void shouldStoreCredentialWhenCredentialIsValid() {

        // Arrange:
        // Create a new repository and a fictitious credential.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        Credential credential = new Credential(
                "Example Service",
                "test-user",
                "fake-password-123",
                "Fictitious test credential"
        );

        // Act:
        // Store the credential in the repository.
        repository.save(credential);

        // Retrieve the stored credentials.
        List<Credential> result = repository.findAll();

        // Assert:
        // Verify that exactly one credential has been stored.
        assertEquals(1, result.size());

        // Verify that the stored object is the same instance
        // that was originally passed to save().
        assertEquals(credential, result.get(0));
    }

    /**
     * Verifies that the repository can store multiple credentials.
     *
     * <p>Saving multiple credentials must preserve all previously
     * stored elements.</p>
     */
    @Test
    void shouldStoreMultipleCredentialsWhenCredentialsAreValid() {

        // Arrange:
        // Create a repository and two fictitious credentials.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        Credential firstCredential = new Credential(
                "Example Service One",
                "first-user",
                "fake-password-one",
                "First fictitious credential"
        );

        Credential secondCredential = new Credential(
                "Example Service Two",
                "second-user",
                "fake-password-two",
                "Second fictitious credential"
        );

        // Act:
        // Store both credentials in the repository.
        repository.save(firstCredential);
        repository.save(secondCredential);

        // Retrieve all stored credentials.
        List<Credential> result = repository.findAll();

        // Assert:
        // Verify that both credentials are present.
        assertEquals(2, result.size());

        // Verify that the first credential was stored.
        assertEquals(firstCredential, result.get(0));

        // Verify that the second credential was stored.
        assertEquals(secondCredential, result.get(1));
    }

    /**
     * Verifies that credentials are returned in insertion order.
     *
     * <p>The repository uses an ArrayList, which preserves the order
     * in which elements are added.</p>
     */
    @Test
    void shouldPreserveInsertionOrderWhenMultipleCredentialsExist() {

        // Arrange:
        // Create a repository and three fictitious credentials.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        Credential firstCredential = new Credential(
                "Service A",
                "user-a",
                "fake-password-a",
                null
        );

        Credential secondCredential = new Credential(
                "Service B",
                "user-b",
                "fake-password-b",
                null
        );

        Credential thirdCredential = new Credential(
                "Service C",
                "user-c",
                "fake-password-c",
                null
        );

        // Act:
        // Store the credentials in a specific order.
        repository.save(firstCredential);
        repository.save(secondCredential);
        repository.save(thirdCredential);

        // Retrieve all credentials.
        List<Credential> result = repository.findAll();

        // Assert:
        // Verify that the returned list preserves the insertion order.
        assertEquals(firstCredential, result.get(0));
        assertEquals(secondCredential, result.get(1));
        assertEquals(thirdCredential, result.get(2));
    }

    /**
     * Verifies that save() rejects a null credential.
     *
     * <p>The repository must not allow null elements to enter its
     * internal collection.</p>
     */
    @Test
    void shouldRejectNullCredentialWhenSaving() {

        // Arrange:
        // Create a new repository.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        // Act and Assert:
        // Execute save(null) and verify that it throws NullPointerException.
        // assertThrows() also returns the exception, allowing us to inspect it.
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> repository.save(null)
        );

        // Verify that the exception contains the expected message.
        assertEquals(
                "Credential must not be null.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that the list returned by findAll() is unmodifiable.
     *
     * <p>Callers must not be able to add or remove elements from
     * the returned collection.</p>
     */
    @Test
    void shouldReturnUnmodifiableListWhenCredentialsExist() {

        // Arrange:
        // Create a repository and store one fictitious credential.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        Credential credential = new Credential(
                "Example Service",
                "test-user",
                "fake-password-123",
                null
        );

        repository.save(credential);

        // Act:
        // Retrieve the collection returned by findAll().
        List<Credential> result = repository.findAll();

        // Assert:
        // Attempt to add another element to the returned list.
        // List.copyOf() produces an unmodifiable list, so this operation
        // must throw UnsupportedOperationException.
        assertThrows(
                UnsupportedOperationException.class,
                () -> result.add(credential)
        );

        // Verify that the repository still contains exactly one credential.
        assertEquals(1, repository.findAll().size());
    }

    /**
     * Verifies that findAll() returns an independent snapshot.
     *
     * <p>When a list is retrieved, it must represent the repository's
     * contents at that moment. Saving another credential afterwards
     * must not change the previously returned list.</p>
     */
    @Test
    void shouldReturnIndependentSnapshotWhenRepositoryChanges() {

        // Arrange:
        // Create a repository and store the first fictitious credential.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        Credential firstCredential = new Credential(
                "Example Service One",
                "first-user",
                "fake-password-one",
                null
        );

        Credential secondCredential = new Credential(
                "Example Service Two",
                "second-user",
                "fake-password-two",
                null
        );

        repository.save(firstCredential);

        // Act:
        // Retrieve a snapshot while the repository contains one credential.
        List<Credential> previousSnapshot = repository.findAll();

        // Store another credential after obtaining the snapshot.
        repository.save(secondCredential);

        // Retrieve the repository's current contents.
        List<Credential> currentSnapshot = repository.findAll();

        // Assert:
        // The previous snapshot must still contain only the first credential.
        assertEquals(1, previousSnapshot.size());
        assertEquals(firstCredential, previousSnapshot.get(0));

        // The new snapshot must contain both credentials.
        assertEquals(2, currentSnapshot.size());
        assertEquals(firstCredential, currentSnapshot.get(0));
        assertEquals(secondCredential, currentSnapshot.get(1));
    }


    /**
     * Verifies that findById() returns a credential when its UUID exists.
     *
     * <p>The repository must return the credential associated with
     * the requested unique identifier.</p>
     */
    @Test
    void shouldReturnCredentialWhenIdExists() {

        // Arrange:
        // Create a repository and a fictitious credential.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        Credential credential = new Credential(
                "Example Service",
                "test-user",
                "fake-password-123",
                null
        );

        repository.save(credential);

        // Act:
        // Search for the credential using its actual UUID.
        var result = repository.findById(credential.getId());

        // Assert:
        // Verify that the Optional contains the expected credential.
        assertTrue(result.isPresent());
        assertEquals(credential, result.get());
    }

    /**
     * Verifies that findById() returns an empty Optional
     * when the requested UUID does not exist.
     */
    @Test
    void shouldReturnEmptyOptionalWhenIdDoesNotExist() {

        // Arrange:
        // Create a new repository without stored credentials.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        // Generate a UUID that does not belong to any stored credential.
        UUID nonExistingId = UUID.randomUUID();

        // Act:
        // Search for a credential using the non-existing UUID.
        var result = repository.findById(nonExistingId);

        // Assert:
        // Verify that no credential was found.
        assertTrue(result.isEmpty());
    }

    /**
     * Verifies that deleteById() removes a credential
     * when the requested UUID exists in the repository.
     *
     * <p>After deletion, the credential must no longer be
     * available through findById().</p>
     */
    @Test
    void shouldDeleteCredentialWhenIdExists() {

        // Arrange:
        // Create a repository and store a fictitious credential.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        Credential credential = new Credential(
                "Example Service",
                "test-user",
                "fake-password-123",
                null
        );

        repository.save(credential);

        // Act:
        // Delete the credential using its unique identifier.
        repository.deleteById(credential.getId());

        // Assert:
        // Verify that the credential is no longer present.
        assertTrue(repository.findById(credential.getId()).isEmpty());
        assertTrue(repository.findAll().isEmpty());
    }

    /**
     * Verifies that deleteById() does not modify the repository
     * when the requested UUID does not exist.
     *
     * <p>Existing credentials must remain unchanged.</p>
     */
    @Test
    void shouldNotModifyRepositoryWhenDeletingNonExistingId() {

        // Arrange:
        // Create a repository and store a fictitious credential.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        Credential credential = new Credential(
                "Example Service",
                "test-user",
                "fake-password-123",
                null
        );

        repository.save(credential);

        // Generate a UUID that does not belong to the stored credential.
        UUID nonExistingId = UUID.randomUUID();

        // Act:
        // Attempt to delete a credential that does not exist.
        repository.deleteById(nonExistingId);

        // Assert:
        // Verify that the original credential remains unchanged.
        assertEquals(1, repository.findAll().size());
        assertTrue(repository.findById(credential.getId()).isPresent());
    }

    /**
     * Verifies that findById() rejects a null UUID.
     *
     * <p>A null identifier is invalid because the repository
     * requires a valid UUID to search for a credential.</p>
     */
    @Test
    void shouldThrowNullPointerExceptionWhenSearchingWithNullId() {

        // Arrange:
        // Create an empty repository.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        // Act and Assert:
        // Verify that searching with a null UUID throws an exception.
        assertThrows(
                NullPointerException.class,
                () -> repository.findById(null)
        );
    }

    /**
     * Verifies that deleteById() rejects a null UUID.
     *
     * <p>A null identifier is invalid because the repository
     * requires a valid UUID to identify the credential to delete.</p>
     */
    @Test
    void shouldThrowNullPointerExceptionWhenDeletingWithNullId() {

        // Arrange:
        // Create an empty repository.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        // Act and Assert:
        // Verify that deleting with a null UUID throws an exception.
        assertThrows(
                NullPointerException.class,
                () -> repository.deleteById(null)
        );
    }

    /**
     * Verifies that deleting a credential preserves the insertion
     * order of all remaining credentials.
     *
     * <p>Removing one credential must not change the relative
     * positions of the other stored credentials.</p>
     */
    @Test
    void shouldPreserveInsertionOrderAfterDeletingCredential() {

        // Arrange:
        // Create a repository and three fictitious credentials.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        Credential firstCredential = new Credential(
                "First Service",
                "first-user",
                "fake-password-123",
                null
        );

        Credential secondCredential = new Credential(
                "Second Service",
                "second-user",
                "fake-password-456",
                null
        );

        Credential thirdCredential = new Credential(
                "Third Service",
                "third-user",
                "fake-password-789",
                null
        );

        // Store the credentials in a specific insertion order.
        repository.save(firstCredential);
        repository.save(secondCredential);
        repository.save(thirdCredential);

        // Act:
        // Delete the second credential.
        repository.deleteById(secondCredential.getId());

        // Assert:
        // Verify that the remaining credentials retain their original order.
        List<Credential> remainingCredentials = repository.findAll();

        assertEquals(2, remainingCredentials.size());
        assertEquals(firstCredential, remainingCredentials.get(0));
        assertEquals(thirdCredential, remainingCredentials.get(1));
    }

    /**
     * Verifies that save() updates an existing credential
     * when another credential with the same UUID is provided.
     *
     * <p>The repository must replace the existing credential
     * instead of adding a duplicate entry.</p>
     *
     * <p>The original UUID and creation timestamp must be preserved.</p>
     */
    @Test
    void shouldUpdateExistingCredentialWhenSameIdIsSaved() {

        // Arrange:
        // Create a repository and an initial fictitious credential.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        Credential originalCredential = new Credential(
                "Example Service",
                "original-user",
                "fake-password-123",
                "Original notes"
        );

        repository.save(originalCredential);

        // Create an updated credential using the original UUID
        // and creation timestamp.
        Credential updatedCredential = new Credential(
                originalCredential.getId(),
                "Updated Service",
                "updated-user",
                "fake-password-456",
                "Updated notes",
                originalCredential.getCreatedAt()
        );

        // Act:
        // Save the updated credential using the same UUID.
        repository.save(updatedCredential);

        // Assert:
        // Verify that the repository contains only one credential.
        List<Credential> storedCredentials = repository.findAll();

        assertEquals(1, storedCredentials.size());

        // Verify that the stored credential contains the updated information.
        Credential storedCredential = storedCredentials.get(0);

        assertEquals(originalCredential.getId(), storedCredential.getId());
        assertEquals("Updated Service", storedCredential.getService());
        assertEquals("updated-user", storedCredential.getUsername());
        assertEquals("fake-password-456", storedCredential.getPassword());
        assertEquals("Updated notes", storedCredential.getNotes());

        // Verify that the original creation timestamp was preserved.
        assertEquals(
                originalCredential.getCreatedAt(),
                storedCredential.getCreatedAt()
        );
    }


    /**
     * Verifies that updating an existing credential preserves
     * its original position in the repository.
     *
     * <p>Replacing a credential must not move it to the end
     * of the internal collection.</p>
     */
    @Test
    void shouldPreserveInsertionOrderWhenUpdatingCredential() {

        // Arrange:
        // Create a repository and three fictitious credentials.
        InMemoryCredentialRepository repository =
                new InMemoryCredentialRepository();

        Credential firstCredential = new Credential(
                "First Service",
                "first-user",
                "fake-password-123",
                null
        );

        Credential secondCredential = new Credential(
                "Second Service",
                "second-user",
                "fake-password-456",
                null
        );

        Credential thirdCredential = new Credential(
                "Third Service",
                "third-user",
                "fake-password-789",
                null
        );

        // Store all credentials in their original insertion order.
        repository.save(firstCredential);
        repository.save(secondCredential);
        repository.save(thirdCredential);

        // Create an updated version of the second credential.
        // Its UUID and creation timestamp remain unchanged.
        Credential updatedCredential = new Credential(
                secondCredential.getId(),
                "Updated Second Service",
                "updated-second-user",
                "fake-password-updated",
                "Updated notes",
                secondCredential.getCreatedAt()
        );

        // Act:
        // Save the updated credential.
        repository.save(updatedCredential);

        // Assert:
        // Verify that the repository still contains three credentials.
        List<Credential> storedCredentials = repository.findAll();

        assertEquals(3, storedCredentials.size());

        // Verify that the original insertion order is preserved.
        assertEquals(firstCredential, storedCredentials.get(0));
        assertEquals(updatedCredential, storedCredentials.get(1));
        assertEquals(thirdCredential, storedCredentials.get(2));
    }

}
