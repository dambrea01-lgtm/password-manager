package com.passwordmanager.application.service;

import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.repository.CredentialRepository;

import java.util.List;

/**
 * Application service responsible for retrieving all stored credentials.
 *
 * <p>This service delegates credential retrieval to the
 * {@link CredentialRepository}, keeping persistence details outside
 * the application layer.</p>
 *
 * <p>The returned list is provided by the repository. The service does
 * not modify or otherwise transform the retrieved credentials.</p>
 */
public class FindAllCredentialsService {

    private final CredentialRepository repository;

    /**
     * Creates a new service using the specified credential repository.
     *
     * @param repository the repository used to retrieve credentials
     * @throws IllegalArgumentException if the repository is null
     */
    public FindAllCredentialsService(CredentialRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "CredentialRepository cannot be null."
            );
        }

        this.repository = repository;
    }

    /**
     * Retrieves all credentials stored in the repository.
     *
     * @return a list containing all stored credentials;
     *         an empty list if no credentials exist
     */
    public List<Credential> execute() {
        return repository.findAll();
    }
}