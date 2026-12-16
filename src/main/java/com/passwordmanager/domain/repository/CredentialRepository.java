
package com.passwordmanager.domain.repository;

// Imports from the Java standard library.
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Import the domain model managed by this repository.
import com.passwordmanager.domain.model.Credential;

/**
 * Defines the contract for managing credential persistence.
 *
 * <p>This interface establishes the operations that the application
 * requires to store, retrieve, search, and delete credentials without
 * depending on a specific storage technology or implementation.</p>
 *
 * <p>It belongs to the domain layer because it represents a
 * repository abstraction required by the business logic. The domain
 * defines what operations are available, while the infrastructure
 * layer provides the concrete implementation.</p>
 *
 * <p>This abstraction supports the Dependency Inversion Principle
 * (DIP), allowing higher-level application logic to depend on
 * an interface rather than a concrete storage implementation.</p>
 *
 * @author Miguel Brea
 * @version 1.2
 *
 * @see Credential
 */
public interface CredentialRepository {

    /**
     * Stores a credential using the repository implementation.
     *
     * <p>If a credential with the same identifier already exists,
     * the implementation may update the existing credential.</p>
     *
     * @param credential the credential to be stored
     */
    void save(Credential credential);

    /**
     * Retrieves all credentials currently managed by the repository.
     *
     * <p>If no credentials are available, an empty list must be returned
     * rather than {@code null}.</p>
     *
     * @return a list containing all stored credentials;
     *         an empty list if none are available
     */
    List<Credential> findAll();

    /**
     * Retrieves a credential using its unique identifier.
     *
     * <p>If no credential matches the supplied identifier,
     * an empty Optional is returned.</p>
     *
     * @param id the unique identifier of the credential
     * @return an Optional containing the credential if found;
     *         otherwise an empty Optional
     */
    Optional<Credential> findById(UUID id);

    /**
     * Deletes a credential using its unique identifier.
     *
     * <p>If no credential matches the supplied identifier,
     * the operation does not modify the repository.</p>
     *
     * @param id the unique identifier of the credential to delete
     */
    void deleteById(UUID id);
}
