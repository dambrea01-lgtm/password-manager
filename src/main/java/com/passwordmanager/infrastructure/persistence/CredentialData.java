
package com.passwordmanager.infrastructure.persistence;

// Import UUID to preserve the unique identifier of each credential.
import java.util.UUID;

// Import LocalDateTime to preserve the original creation date and time.
import java.time.LocalDateTime;

/**
 * Represents the persistence-oriented data structure of a credential.
 *
 * <p>This class acts as an intermediate representation between the domain
 * model ({@link com.passwordmanager.domain.model.Credential}) and the JSON
 * serialization process performed by Jackson.</p>
 *
 * <p>It contains the same information as a domain Credential, but its
 * responsibility is different: it allows the persistence layer to convert
 * credential information into JSON before encrypting it, and reconstruct
 * that information after decryption.</p>
 *
 * <p><strong>Security note:</strong> instances of this class contain
 * sensitive information, including passwords, in readable form. They
 * must only be used temporarily in memory during the encryption and
 * decryption process. Their contents must never be written directly
 * to the vault file.</p>
 */
public class CredentialData {

    /**
     * Unique identifier of the credential.
     *
     * <p>The identifier allows the application to recognize the same
     * credential across different application sessions.</p>
     */
    private UUID id;

    /**
     * Name of the service associated with the credential.
     *
     * <p>Examples include a website, application, or online platform.</p>
     */
    private String service;

    /**
     * Username or account identifier used to access the service.
     */
    private String username;

    /**
     * Password associated with the service account.
     *
     * <p>This value is sensitive and must only exist in readable form
     * temporarily while processing the credential.</p>
     */
    private String password;

    /**
     * Optional additional information associated with the credential.
     *
     * <p>This field may be null or empty if the user has not provided
     * any additional information.</p>
     */
    private String notes;

    /**
     * Original date and time when the credential was created.
     *
     * <p>Preserving this value ensures that restoring a credential
     * does not replace its original creation date with the current time.</p>
     */
    private LocalDateTime createdAt;

    /**
     * Creates an empty CredentialData instance.
     *
     * <p>This constructor is required by the Jackson deserialization
     * process when reconstructing an object from JSON.</p>
     *
     * <p>The fields are populated after construction through setter
     * methods, which will be implemented in the next step.</p>
     */
    public CredentialData() {
        // Jackson uses this constructor to instantiate the object
        // before assigning the values read from the JSON representation.
    }


    /**
     * Returns the unique identifier of this credential.
     *
     * @return the credential UUID
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the unique identifier of this credential.
     *
     * <p>Jackson uses this setter when assigning the identifier
     * obtained from the JSON representation.</p>
     *
     * @param id the unique identifier to assign
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Returns the name of the service associated with this credential.
     *
     * @return the service name
     */
    public String getService() {
        return service;
    }

    /**
     * Sets the service name associated with this credential.
     *
     * @param service the service name to assign
     */
    public void setService(String service) {
        this.service = service;
    }

    /**
     * Returns the username associated with this credential.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username associated with this credential.
     *
     * @param username the username to assign
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the password associated with this credential.
     *
     * <p>The returned value is sensitive and must only be used
     * when required by the encryption or reconstruction process.</p>
     *
     * @return the password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the password associated with this credential.
     *
     * @param password the password to assign
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the optional notes associated with this credential.
     *
     * @return the credential notes, or null if no notes exist
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets the optional notes associated with this credential.
     *
     * @param notes the notes to assign, or null if no notes are provided
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * Returns the original creation date and time of this credential.
     *
     * @return the original creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the original creation date and time of this credential.
     *
     * @param createdAt the creation timestamp to assign
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    /**
     * Creates a CredentialData instance from an existing domain Credential.
     *
     * <p>This method transfers all credential information from the domain
     * model to the persistence representation. Preserving every field
     * ensures that no information is lost during the serialization,
     * encryption, storage, decryption, and reconstruction processes.</p>
     *
     * <p>The original identifier and creation timestamp are preserved.
     * This is important because converting a credential must not generate
     * a new identity or replace its original creation date.</p>
     *
     * <p>The returned object contains sensitive information in readable
     * form. It must be serialized and encrypted before being persisted.</p>
     *
     * @param credential the domain credential to convert
     * @return a new CredentialData containing the same credential information
     * @throws IllegalArgumentException if the provided credential is null
     */
    public static CredentialData fromCredential(
            com.passwordmanager.domain.model.Credential credential
    ) {

        // Validate the input before attempting to access its fields.
        if (credential == null) {
            throw new IllegalArgumentException(
                    "Credential must not be null."
            );
        }

        // Create an empty persistence object using its no-argument constructor.
        CredentialData credentialData = new CredentialData();

        // Copy the original identifier without generating a new UUID.
        credentialData.setId(credential.getId());

        // Copy the service name from the domain object.
        credentialData.setService(credential.getService());

        // Copy the username from the domain object.
        credentialData.setUsername(credential.getUsername());

        // Copy the password from the domain object.
        credentialData.setPassword(credential.getPassword());

        // Preserve the optional notes, including null values.
        credentialData.setNotes(credential.getNotes());

        // Preserve the original creation timestamp.
        credentialData.setCreatedAt(credential.getCreatedAt());

        // Return the completed persistence representation.
        return credentialData;
    }


    /**
     * Reconstructs a domain Credential from this persistence representation.
     *
     * <p>This method converts the data stored in this object back into
     * the domain model. It is intended to be used after the encrypted
     * credential data has been decrypted and deserialized.</p>
     *
     * <p>The constructor that receives the original UUID and creation
     * timestamp is used to ensure that the restored credential preserves
     * its original identity and creation date.</p>
     *
     * <p>The Credential constructor also performs domain validation.
     * Consequently, invalid required fields or missing original metadata
     * are rejected instead of creating an invalid domain object.</p>
     *
     * @return a reconstructed domain Credential containing the original data
     * @throws IllegalArgumentException if required credential data is
     * invalid or if the original identifier or creation timestamp is null
     */
    public com.passwordmanager.domain.model.Credential toCredential() {

        // Create a domain object using the constructor designed for restoration.
        // This preserves the original UUID and creation timestamp.
        return new com.passwordmanager.domain.model.Credential(
                id,
                service,
                username,
                password,
                notes,
                createdAt
        );
    }



}
