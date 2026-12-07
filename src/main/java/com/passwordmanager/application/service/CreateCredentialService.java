package com.passwordmanager.application.service;

import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.repository.CredentialRepository;

/**
 * Handles the application use case for creating credentials.
 *
 * <p>This service coordinates the creation and storage of a
 * credential. It receives the required information, creates
 * a Credential domain object and delegates its persistence
 * to the CredentialRepository interface.</p>
 *
 * <p>The service depends on the repository abstraction rather
 * than a concrete implementation. This follows the Dependency
 * Inversion Principle and keeps application logic independent
 * of storage technology.</p>
 *
 * @author Miguel Brea
 * @version 1.0
 * @see Credential
 * @see CredentialRepository
 */
public class CreateCredentialService {

    private final CredentialRepository repository;

    /**
     * Creates the service with the required repository dependency.
     *
     * @param repository the repository used to store credentials
     * @throws IllegalArgumentException if the repository is null
     */
    public CreateCredentialService(CredentialRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException(
                    "CredentialRepository cannot be null."
            );
        }

        this.repository = repository;
    }

    /**
     * Creates a new credential and delegates its persistence
     * to the configured repository.
     *
     * <p>This method represents the application use case for
     * creating a credential. It coordinates the interaction
     * between the application layer, the domain entity and
     * the repository abstraction.</p>
     *
     * <p>The creation process consists of the following steps:</p>
     *
     * <ol>
     *     <li>
     *         <b>Credential creation:</b>
     *         A new {@link Credential} object is instantiated
     *         using the information provided as parameters.
     *         During construction, the domain entity validates
     *         the required fields, generates its unique identifier
     *         and assigns its creation date.
     *     </li>
     *
     *     <li>
     *         <b>Persistence delegation:</b>
     *         The newly created credential is passed to
     *         {@link CredentialRepository#save(Credential)}
     *         so that the configured repository implementation
     *         can handle its storage.
     *     </li>
     *
     *     <li>
     *         <b>Result return:</b>
     *         After the repository operation completes successfully,
     *         the newly created credential is returned to the caller.
     *     </li>
     * </ol>
     *
     * <p>This method depends on the {@link CredentialRepository}
     * abstraction rather than a concrete storage implementation.
     * Therefore, the application logic remains independent of
     * the persistence technology being used.</p>
     *
     * <p>If credential validation fails, the constructor throws
     * an {@link IllegalArgumentException}. If the repository
     * encounters a persistence error, the exception raised by
     * its implementation is propagated to the caller.</p>
     *
     * @param service the name of the platform or service associated
     *                with the account; must not be null or blank
     * @param username the username associated with the account;
     *                 must not be null or blank
     * @param password the password associated with the account;
     *                 must not be null or blank
     * @param notes optional additional information about the
     *              credential; may be null or empty
     *
     * @return the newly created credential after the repository
     *         operation completes successfully
     *
     * @throws IllegalArgumentException if any required field
     *                                  is null, empty or blank
     *
     * @see Credential
     * @see CredentialRepository
     */
    public Credential execute(
            String service,
            String username,
            String password,
            String notes
    ) {
        Credential credential = new Credential(
                service,
                username,
                password,
                notes
        );

        repository.save(credential);

        return credential;
    }
}
