package com.passwordmanager.domain.repository;

// Imports from the Java standard library.
// List represents an ordered collection of elements and allows the repository
// to return multiple Credential objects without exposing its storage mechanism.
import java.util.List;

// Imports the domain model managed by this repository.
// The repository depends on the domain entity, not on an infrastructure class.
import com.passwordmanager.domain.model.Credential;

/**
 * Defines the contract for managing credential persistence.
 *
 * <p>This interface establishes the operations that the application
 * requires to store and retrieve credentials without depending on a
 * specific storage technology or implementation.</p>
 *
 * <p>It belongs to the domain layer because it represents a
 * repository abstraction required by the business logic. The domain
 * defines what operations are available, while the infrastructure
 * layer provides the concrete implementation.</p>
 *
 * <p>For example, the repository could eventually be implemented
 * using an in-memory collection, a local encrypted file, a relational
 * database, or another storage mechanism. These implementation details
 * must remain outside the domain layer.</p>
 *
 * <p>This abstraction supports the Dependency Inversion Principle
 * (DIP), allowing higher-level application logic to depend on
 * an interface rather than a concrete storage implementation.</p>
 *
 * @author Miguel Brea
 * @version 1.1
 *
 * @see Credential
 */
public interface CredentialRepository {

    /**
     * Stores a credential using the repository implementation.
     *
     * <p>The implementation is responsible for handling the
     * persistence operation. This interface does not specify
     * how or where the credential is stored.</p>
     *
     * <p>For example, an in-memory implementation could store the
     * credential in a collection, while a file-based implementation
     * could serialize and persist it to an encrypted file.</p>
     *
     * @param credential the credential to be stored
     */
    void save(Credential credential);

    /**
     * Retrieves all credentials currently managed by the repository.
     *
     * <p>The implementation is responsible for obtaining the credentials
     * from its underlying storage mechanism. The calling code does not
     * need to know whether the data comes from memory, a file, or a
     * database.</p>
     *
     * <p>If the repository does not contain any credentials, the
     * implementation must return an empty list rather than {@code null}.
     * This allows callers to iterate over the result without performing
     * an additional null check.</p>
     *
     * <p>The returned list represents the credentials available through
     * the repository at the time of the operation. The specific storage
     * and collection-management details are left to the implementation.</p>
     *
     * @return a list containing all credentials currently stored;
     *         an empty list if no credentials are available
     */
    List<Credential> findAll();
}