
package com.passwordmanager.infrastructure.persistence;

// ArrayList is a resizable implementation of the List interface.
// It allows us to add credentials dynamically as the application runs.
import java.util.ArrayList;

// List defines the collection abstraction used by this repository.
// Programming against List instead of ArrayList reduces coupling
// to a specific collection implementation.
import java.util.List;

// Objects provides utility methods for validating object references.
// We use requireNonNull() to reject null credentials before storing them.
import java.util.Objects;

// Import the domain entity managed by this repository.
// The infrastructure layer implements the repository contract
// using the Credential model defined in the domain layer.
import com.passwordmanager.domain.model.Credential;

// Import the domain repository interface.
// This class implements the contract defined by the domain layer.
import com.passwordmanager.domain.repository.CredentialRepository;

/**
 * In-memory implementation of the {@link CredentialRepository} interface.
 *
 * <p>This repository stores credentials in an {@link ArrayList} while
 * the application is running. It provides a concrete implementation
 * of the persistence operations defined by the domain layer.</p>
 *
 * <p>Because the credentials are stored only in memory, all stored data
 * is lost when the application terminates. This implementation is
 * therefore intended for initial development, testing, and temporary
 * storage rather than permanent persistence.</p>
 *
 * <p>The class uses the Dependency Inversion Principle (DIP): application
 * services depend on the {@link CredentialRepository} abstraction,
 * while this infrastructure class provides one possible implementation.</p>
 *
 * <p>The {@link #findAll()} method returns an unmodifiable snapshot of
 * the repository's collection. This prevents callers from directly
 * adding or removing elements from the repository's internal list.</p>
 *
 * <p><strong>Thread safety:</strong> This implementation is not
 * thread-safe. It is designed for the current single-threaded
 * application workflow.</p>
 *
 * @author Miguel Brea
 * @version 1.0
 *
 * @see Credential
 * @see CredentialRepository
 */
public class InMemoryCredentialRepository implements CredentialRepository {

    /**
     * Internal collection containing the credentials managed by this repository.
     *
     * <p>The field is declared using the {@link List} interface rather
     * than the {@link ArrayList} implementation. This follows the
     * principle of programming to an interface.</p>
     *
     * <p>The collection is initialized immediately so that repository
     * operations can safely use it without checking whether it is null.</p>
     */
    private final List<Credential> credentials = new ArrayList<>();

    /**
     * Stores a credential in the repository.
     *
     * <p>The credential is appended to the internal collection.
     * Since an {@link ArrayList} preserves insertion order, credentials
     * are retrieved in the same order in which they were added.</p>
     *
     * <p>Null values are rejected to prevent invalid elements from
     * entering the repository.</p>
     *
     * @param credential the credential to be stored
     *
     * @throws NullPointerException if the provided credential is null
     */
    @Override
    public void save(Credential credential) {

        // Validate the reference before storing it.
        // requireNonNull() throws NullPointerException if credential is null.
        Objects.requireNonNull(
                credential,
                "Credential must not be null."
        );

        // Add the validated credential to the end of the internal list.
        credentials.add(credential);
    }

    /**
     * Retrieves all credentials currently stored in the repository.
     *
     * <p>The method returns an unmodifiable snapshot created with
     * {@link List#copyOf(java.util.Collection)}. This means callers
     * can read and iterate over the returned collection, but cannot
     * add or remove elements from that returned list.</p>
     *
     * <p>Creating a copy also prevents modifications to the returned
     * collection from affecting the repository's internal collection.</p>
     *
     * <p>If no credentials have been stored, an empty list is returned.
     * The method never returns null.</p>
     *
     * @return an unmodifiable snapshot containing all stored credentials;
     *         an empty list if the repository contains no credentials
     */
    @Override
    public List<Credential> findAll() {

        // List.copyOf() creates an unmodifiable list containing
        // the elements currently present in the internal collection.
        // The returned list is separate from the repository's own list.
        return List.copyOf(credentials);
    }
}
