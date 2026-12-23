
package com.passwordmanager.application.service;

import com.passwordmanager.domain.repository.CredentialRepository;

import java.util.UUID;

/**
 * Application service responsible for deleting credentials.
 *
 * <p>This service implements the credential deletion use case
 * and delegates the persistence operation to the
 * {@link CredentialRepository} abstraction.</p>
 *
 * <p>The application layer does not need to know how credentials
 * are stored or how the deletion is technically performed.
 * These responsibilities belong to the infrastructure layer.</p>
 *
 * <p>The service follows the Dependency Inversion Principle
 * by depending on the domain repository interface rather than
 * on a concrete persistence implementation.</p>
 *
 * <p>Input validation is performed before delegating the deletion
 * request to the repository, ensuring that invalid identifiers
 * are rejected at the application layer.</p>
 *
 * @see CredentialRepository
 */
public class DeleteCredentialService {

    /**
     * Repository used to perform credential deletion.
     *
     * <p>The repository is injected through the constructor
     * and stored as a final dependency to prevent reassignment.</p>
     */
    private final CredentialRepository repository;

    /**
     * Creates a new service with the required repository dependency.
     *
     * <p>Constructor injection makes the service independent
     * of concrete repository implementations and facilitates
     * unit testing.</p>
     *
     * @param repository the repository used to delete credentials
     * @throws IllegalArgumentException if the repository is null
     */
    public DeleteCredentialService(CredentialRepository repository) {

        // Validate the required dependency before assigning it.
        if (repository == null) {
            throw new IllegalArgumentException(
                    "CredentialRepository cannot be null."
            );
        }

        // Store the validated repository dependency.
        this.repository = repository;
    }

    /**
     * Deletes a credential identified by its UUID.
     *
     * <p>The method first validates the supplied identifier.
     * If it is valid, the deletion request is delegated to
     * the repository.</p>
     *
     * <p>The service does not directly manipulate storage
     * or determine how the credential is physically removed.
     * Those responsibilities belong to the repository implementation.</p>
     *
     * @param id the UUID of the credential to delete
     * @throws IllegalArgumentException if the identifier is null
     */
    public void execute(UUID id) {

        // Reject null identifiers before accessing the repository.
        if (id == null) {
            throw new IllegalArgumentException(
                    "Credential ID cannot be null."
            );
        }

        // Delegate the deletion operation to the repository.
        repository.deleteById(id);
    }
}
