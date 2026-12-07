
package com.passwordmanager.domain.repository;

import com.passwordmanager.domain.model.Credential;

/**
 * Defines the contract for managing credential persistence.
 *
 * <p>This interface establishes the operations that the application
 * requires to store credentials without depending on a specific
 * storage technology or implementation.</p>
 *
 * <p>It belongs to the domain layer because it represents a
 * repository abstraction required by the business logic. The domain
 * defines what operations are available, while the infrastructure
 * layer provides the concrete implementation.</p>
 *
 * <p>For example, the repository could eventually be implemented
 * using a local file, a relational database, or another storage
 * mechanism. These implementation details must remain outside
 * the domain layer.</p>
 *
 * <p>This abstraction supports the Dependency Inversion Principle
 * (DIP), allowing higher-level application logic to depend on
 * an interface rather than a concrete storage implementation.</p>
 *
 * @author Miguel Brea
 * @version 1.0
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
     * @param credential the credential to be stored
     */
    void save(Credential credential);
}
