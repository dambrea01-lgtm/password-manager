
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

// Optional represents a value that may or may not be present.
// It is used by findById() when a credential cannot be found.
import java.util.Optional;

// UUID represents the unique identifier assigned to each credential.
import java.util.UUID;

// Import the domain entity managed by this repository.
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
 * therefore intended for development, testing, and temporary storage
 * rather than permanent persistence.</p>
 *
 * <p>The class follows the Dependency Inversion Principle (DIP):
 * application services depend on the {@link CredentialRepository}
 * abstraction, while this infrastructure class provides one possible
 * implementation.</p>
 *
 * <p>The {@link #findAll()} method returns an unmodifiable snapshot.
 * This prevents callers from directly modifying the repository's
 * internal collection.</p>
 *
 * <p><strong>Thread safety:</strong> This implementation is not
 * thread-safe. It is designed for the current single-threaded
 * application workflow.</p>
 *
 * @author Miguel Brea
 * @version 1.1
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
     * <p>If a credential with the same UUID already exists, it is replaced
     * while preserving its original position in the collection.</p>
     *
     * <p>If the credential is new, it is appended to the collection.
     * This prevents multiple entries with the same identifier.</p>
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

        // Search for an existing credential with the same unique identifier.
        for (int i = 0; i < credentials.size(); i++) {

            // Compare UUIDs instead of object references.
            // Two different Credential objects can represent the same
            // logical credential if they share the same identifier.
            if (credentials.get(i).getId().equals(credential.getId())) {

                // Replace the existing credential at its current position.
                // This preserves the original insertion order.
                credentials.set(i, credential);

                // Stop searching because the matching entry was replaced.
                return;
            }
        }

        // No credential with this UUID exists.
        // Append the new credential to the end of the collection.
        credentials.add(credential);
    }

    /**
     * Retrieves all credentials currently stored in the repository.
     *
     * <p>The method returns an unmodifiable snapshot created with
     * {@link List#copyOf(java.util.Collection)}. Callers can read and
     * iterate over the returned collection but cannot modify it.</p>
     *
     * <p>If no credentials have been stored, an empty list is returned.
     * The method never returns null.</p>
     *
     * @return an unmodifiable snapshot containing all stored credentials
     */
    @Override
    public List<Credential> findAll() {

        // List.copyOf() creates an unmodifiable list containing
        // the elements currently present in the internal collection.
        // The returned list is separate from the repository's own list.
        return List.copyOf(credentials);
    }

    /**
     * Searches for a credential using its unique identifier.
     *
     * <p>If a credential with the specified UUID exists, it is returned
     * inside an Optional. Otherwise, Optional.empty() is returned.</p>
     *
     * @param id the UUID of the credential to find
     * @return an Optional containing the credential if found,
     *         or an empty Optional otherwise
     *
     * @throws NullPointerException if the provided UUID is null
     */
    @Override
    public Optional<Credential> findById(UUID id) {

        // Reject null identifiers before performing the search.
        Objects.requireNonNull(
                id,
                "Credential ID must not be null."
        );

        // Iterate through the stored credentials until a matching UUID
        // is found.
        for (Credential credential : credentials) {

            // Compare the requested UUID with the credential's UUID.
            if (credential.getId().equals(id)) {

                // Return the matching credential wrapped in an Optional.
                return Optional.of(credential);
            }
        }

        // No credential with the requested UUID was found.
        return Optional.empty();
    }

    /**
     * Deletes a credential using its unique identifier.
     *
     * <p>If a credential with the specified UUID exists, it is removed.
     * If no matching credential exists, the repository remains unchanged.</p>
     *
     * @param id the UUID of the credential to delete
     *
     * @throws NullPointerException if the provided UUID is null
     */
    @Override
    public void deleteById(UUID id) {

        // Reject null identifiers to avoid ambiguous deletion requests.
        Objects.requireNonNull(
                id,
                "Credential ID must not be null."
        );

        // Remove every entry matching the UUID.
        // This also cleans up any duplicate identifiers that might have
        // existed in the collection before the current implementation.
        credentials.removeIf(
                credential -> credential.getId().equals(id)
        );
    }
}
