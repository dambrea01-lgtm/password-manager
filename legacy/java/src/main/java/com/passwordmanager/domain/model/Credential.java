package com.passwordmanager.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a user credential stored in the password manager.
 *
 * <p>A credential contains the information required to identify
 * an account and access a particular service.</p>
 *
 * <p>Each credential has a unique identifier generated using UUID.
 * UUID is used to distinguish credentials without depending on
 * sequential numeric identifiers.</p>
 *
 * <p>The fields are declared as private to enforce encapsulation
 * and final to prevent their values from being reassigned after
 * the object has been constructed.</p>
 *
 * <p>Field descriptions:</p>
 * <ul>
 *     <li>{@code id}: Unique identifier of the credential.</li>
 *     <li>{@code service}: Name of the platform or service.</li>
 *     <li>{@code username}: Username associated with the account.</li>
 *     <li>{@code password}: Password associated with the account.</li>
 *     <li>{@code notes}: Additional information about the credential.</li>
 *     <li>{@code createdAt}: Date and time when the credential was created.</li>
 * </ul>
 *
 * @author Miguel Brea
 * @version 1.0
 */
public class Credential{

    private final UUID id;
    private final String service;
    private final String username;
    private final String password;
    private final String notes;
    private final LocalDateTime createdAt;

    /**
     * Creates a new credential with the provided information.
     *
     * <p>Before initializing the credential, the constructor
     * validates the required fields: service, username, and
     * password.</p>
     *
     * <p>The private {@code validateRequiredField()} method is
     * called for each required field to ensure that its value
     * is not null, empty, or composed only of whitespace
     * characters. This prevents invalid or meaningless data
     * from being stored in a credential.</p>
     *
     * <p>The credential ID is generated automatically using
     * {@link UUID#randomUUID()}, which creates a random UUID
     * to uniquely identify the credential.</p>
     *
     * <p>The creation date is assigned using
     * {@link LocalDateTime#now()}, which retrieves the current
     * date and time from the system clock.</p>
     *
     * <p>These values are generated internally to avoid requiring
     * the user to provide an identifier or creation date.
     * Notes are optional and may be null or empty.</p>
     *
     * @param service the name of the platform or service
     * @param username the username associated with the account
     * @param password the password associated with the account
     * @param notes additional information about the credential
     * @throws IllegalArgumentException if service, username,
     * or password is null, empty, or contains only whitespace
     */
    public Credential(String service, String username, String password, String notes){

        validateRequiredField(service, "Service");
        validateRequiredField(username, "Username");
        validateRequiredField(password, "Password");

        this.id = UUID.randomUUID();
        this.service = service.trim();
        this.username = username.trim();
        this.password = password;
        this.notes = notes;
        this.createdAt = LocalDateTime.now();

    }


    /**
     * Reconstructs an existing credential using its original information.
     *
     * <p>Unlike the standard constructor, this constructor does not generate
     * a new UUID or creation timestamp. Instead, it receives the identifier
     * and creation date that were previously stored with the credential.</p>
     *
     * <p>This constructor is intended for persistence operations, especially
     * when restoring credentials from an encrypted vault. Preserving the
     * original UUID ensures that the credential retains its identity, while
     * preserving the original timestamp prevents its creation date from
     * being incorrectly reset during restoration.</p>
     *
     * <p>The required text fields are validated using the same private
     * validation method as the standard constructor. This ensures that
     * credentials reconstructed from persistence follow the same domain
     * rules as newly created credentials.</p>
     *
     * <p>All fields remain immutable after construction because they are
     * declared as {@code final}. This constructor therefore restores
     * an existing credential without compromising encapsulation.</p>
     *
     * @param id the original unique identifier of the credential
     * @param service the name of the platform or service
     * @param username the username associated with the account
     * @param password the password associated with the account
     * @param notes additional information about the credential
     * @param createdAt the original date and time when the credential
     *                   was created
     * @throws IllegalArgumentException if id or createdAt is null,
     * or if service, username, or password is null, empty, or contains
     * only whitespace characters
     */
    public Credential(
            UUID id,
            String service,
            String username,
            String password,
            String notes,
            LocalDateTime createdAt
    ) {

        // Validate the original identifier before assigning it.
        if (id == null) {
            throw new IllegalArgumentException(
                    "Credential ID must not be null."
            );
        }

        // Validate the required service name.
        validateRequiredField(service, "Service");

        // Validate the required username.
        validateRequiredField(username, "Username");

        // Validate the required password.
        validateRequiredField(password, "Password");

        // Validate the original creation timestamp.
        if (createdAt == null) {
            throw new IllegalArgumentException(
                    "Credential creation date must not be null."
            );
        }

        // Preserve the original UUID instead of generating a new one.
        this.id = id;

        // Remove leading and trailing whitespace from the service name.
        this.service = service.trim();

        // Remove leading and trailing whitespace from the username.
        this.username = username.trim();

        // Preserve the original password without modifying its contents.
        this.password = password;

        // Preserve the optional notes, including null values.
        this.notes = notes;

        // Preserve the original creation date instead of using LocalDateTime.now().
        this.createdAt = createdAt;
    }


    /**
     * Validates a required text field.
     *
     * <p>A value is considered invalid if it is null, empty,
     * or contains only whitespace characters.</p>
     *
     * <p>The {@link String#isBlank()} method is used instead of
     * {@link String#isEmpty()} because isBlank() detects strings
     * containing only whitespace characters, such as spaces,
     * tabs, or line breaks. This prevents values that appear
     * empty from being accepted as valid input.</p>
     *
     * <p>The null check is performed before calling isBlank()
     * to prevent a {@link NullPointerException}.</p>
     *
     * @param value the text value to validate
     * @param fieldName the name of the field being validated
     * @throws IllegalArgumentException if the value is null,
     * empty, or contains only whitespace characters
     */
    private void validateRequiredField(String value, String fieldName){

        if(value == null || value.isBlank()){
            throw new IllegalArgumentException(
                    fieldName + " cannot be null or blank."
            );
        }

    }

    /**
     * Returns the unique identifier of this credential.
     *
     * <p>The identifier is generated automatically when the
     * credential is created and cannot be changed afterwards.</p>
     *
     * @return the unique credential identifier
     */
    public UUID getId(){
        return id;
    }

    /**
     * Returns the name of the service associated with this credential.
     *
     * @return the service name
     */
    public String getService(){
        return service;
    }

    /**
     * Returns the username associated with this credential.
     *
     * @return the account username
     */
    public String getUsername(){
        return username;
    }

    /**
     * Returns the password associated with this credential.
     *
     * @return the account password
     */
    public String getPassword(){
        return password;
    }

    /**
     * Returns the additional notes associated with this credential.
     *
     * @return the credential notes, which may be null or empty
     */
    public String getNotes(){
        return notes;
    }

    /**
     * Returns the date and time when this credential was created.
     *
     * @return the credential creation date and time
     */
    public LocalDateTime getCreatedAt(){
        return createdAt;
    }

}