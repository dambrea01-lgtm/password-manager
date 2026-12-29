
package com.passwordmanager.config;

import com.passwordmanager.application.service.CreateCredentialService;
import com.passwordmanager.application.service.DeleteCredentialService;
import com.passwordmanager.application.service.FindAllCredentialsService;
import com.passwordmanager.application.service.FindCredentialByIdService;
import com.passwordmanager.application.service.UpdateCredentialService;
import com.passwordmanager.application.service.VaultService;
import com.passwordmanager.application.service.VaultSession;

/**
 * Container holding the application's shared dependencies.
 *
 * <p>This record centralizes the services required by the presentation
 * layer and ensures that the same VaultSession is shared throughout
 * the application.</p>
 *
 * @param vaultService service responsible for vault operations
 * @param vaultSession shared session containing the unlocked master key
 * @param createCredentialService service for creating credentials
 * @param deleteCredentialService service for deleting credentials
 * @param findAllCredentialsService service for retrieving all credentials
 * @param findCredentialByIdService service for retrieving one credential
 * @param updateCredentialService service for updating credentials
 */
public record ApplicationDependencies(
        VaultService vaultService,
        VaultSession vaultSession,
        CreateCredentialService createCredentialService,
        DeleteCredentialService deleteCredentialService,
        FindAllCredentialsService findAllCredentialsService,
        FindCredentialByIdService findCredentialByIdService,
        UpdateCredentialService updateCredentialService
) {
}
