
package com.passwordmanager.infrastructure.persistence;

// Import ArrayList to create a mutable list in the test that will be used
// to verify that the repository does not expose its internal collection.
import java.util.ArrayList;

// Import List to work with collections of Credential objects through
// the List interface instead of depending on a specific implementation.
import java.util.List;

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
}
