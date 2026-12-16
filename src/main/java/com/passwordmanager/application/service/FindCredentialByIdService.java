
package com.passwordmanager.application.service;

import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.repository.CredentialRepository;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Application service responsible for finding a credential by its unique identifier.
 *
 * <p>This service coordinates the retrieval of a credential by delegating
 * the search operation to the {@link CredentialRepository}.</p>
 *
 * <p>The service does not implement the search logic itself. That responsibility
 * belongs to the repository implementation.</p>
 */
public class FindCredentialByIdService {

    /**
     * Repository used to retrieve credentials.
     */
    private final CredentialRepository repository;

    /**
     * Creates a new service with the required credential repository.
     *
     * @param repository the repository used to search for credentials
     * @throws IllegalArgumentException if the repository is null
     */
    public FindCredentialByIdService(CredentialRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "CredentialRepository cannot be null."
            );
        }

        this.repository = repository;
    }

    /**
     * Finds a credential using its unique identifier.
     *
     * @param id the unique identifier of the credential
     * @return an Optional containing the credential if it exists,
     *         or an empty Optional otherwise
     * @throws IllegalArgumentException if the identifier is null
     */
    public Optional<Credential> execute(UUID id) {

        // Validate the identifier before accessing the repository.
        if (id == null) {
            throw new IllegalArgumentException(
                    "Credential ID cannot be null."
            );
        }

        // Delegate the search operation to the repository.
        return repository.findById(id);
    }
}
