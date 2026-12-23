package com.passwordmanager.application.service;

import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.repository.CredentialRepository;

import java.util.Objects;
import java.util.UUID;

/**
 * Application service responsible for updating existing credentials.
 *
 * <p>This service retrieves an existing credential, reconstructs it
 * with the updated information and saves it through the repository.</p>
 *
 * <p>The original UUID and creation timestamp are preserved so that
 * updating a credential does not change its identity or creation date.</p>
 *
 * <p>If the requested credential does not exist, the operation is
 * rejected instead of creating a new credential.</p>
 */
public class UpdateCredentialService {

    private final CredentialRepository repository;

    /**
     * Creates a new service using the specified credential repository.
     *
     * @param repository the repository used to retrieve and update credentials
     * @throws IllegalArgumentException if the repository is null
     */
    public UpdateCredentialService(CredentialRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "CredentialRepository cannot be null."
            );
        }

        this.repository = repository;
    }

    /**
     * Updates an existing credential using its UUID.
     *
     * <p>The original UUID and creation timestamp are preserved.
     * The repository is only updated if the credential already exists.</p>
     *
     * @param id the UUID identifying the credential to update
     * @param service the updated service name
     * @param username the updated username
     * @param password the updated password
     * @param notes the updated notes
     * @return the updated credential
     * @throws IllegalArgumentException if the ID is null or the credential
     *         does not exist
     */
    public Credential execute(
            UUID id,
            String service,
            String username,
            String password,
            String notes
    ) {

        // Validate the identifier before accessing the repository.
        if (id == null) {
            throw new IllegalArgumentException(
                    "Credential ID cannot be null."
            );
        }

        // Retrieve the existing credential to preserve its identity
        // and original creation timestamp.
        Credential existingCredential = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Credential not found: " + id
                ));

        // Reconstruct the credential with the updated information.
        // The original UUID and creation timestamp remain unchanged.
        Credential updatedCredential = new Credential(
                existingCredential.getId(),
                service,
                username,
                password,
                notes,
                existingCredential.getCreatedAt()
        );

        // Save the updated credential.
        // The repository recognizes the existing UUID and replaces
        // the corresponding credential instead of adding a new one.
        repository.save(updatedCredential);

        return updatedCredential;
    }
}