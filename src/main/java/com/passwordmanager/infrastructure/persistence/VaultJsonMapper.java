
package com.passwordmanager.infrastructure.persistence;

// Import Jackson's ObjectMapper class.
// ObjectMapper is responsible for converting Java objects into JSON
// and converting JSON back into Java objects.
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Converts vault data between Java objects and JSON representations.
 *
 * <p>This class centralizes the JSON serialization and deserialization
 * operations required by the vault persistence layer.</p>
 *
 * <p>ObjectMapper is provided through constructor dependency injection.
 * This allows the application to configure Jackson externally and makes
 * this class easier to test.</p>
 *
 * <p>The mapper will handle VaultFile objects. It does not perform
 * encryption or decryption. Those responsibilities belong to the
 * security infrastructure.</p>
 */
public class VaultJsonMapper {

    /**
     * Jackson component responsible for JSON conversion.
     *
     * <p>The field is final because the mapper dependency must be assigned
     * during object construction and must not be replaced afterwards.</p>
     */
    private final ObjectMapper objectMapper;

    /**
     * Creates a VaultJsonMapper using the provided Jackson ObjectMapper.
     *
     * @param objectMapper the configured Jackson ObjectMapper used for
     *                     JSON serialization and deserialization
     * @throws IllegalArgumentException if objectMapper is null
     */
    public VaultJsonMapper(ObjectMapper objectMapper) {

        // Validate the dependency before storing it.
        // A mapper without an ObjectMapper cannot perform JSON operations.
        if (objectMapper == null) {
            throw new IllegalArgumentException(
                    "ObjectMapper must not be null."
            );
        }

        // Store the validated dependency.
        // The application can configure this ObjectMapper before injecting it.
        this.objectMapper = objectMapper;
    }


    /**
     * Converts a VaultFile object into its JSON representation.
     *
     * <p>Jackson serializes the VaultFile fields, including its format
     * version, salt and encrypted credential data.</p>
     *
     * <p>Byte arrays are represented by Jackson as Base64-encoded JSON
     * strings by default. This allows binary data to be stored in JSON
     * without manually converting it.</p>
     *
     * @param vaultFile the vault data object to serialize
     * @return the JSON representation of the supplied vault
     * @throws IllegalArgumentException if vaultFile is null
     * @throws IllegalStateException if Jackson cannot serialize the object
     */
    public String toJson(VaultFile vaultFile) {

        // Validate the input before passing it to Jackson.
        // This provides a clear application-level error for null input.
        if (vaultFile == null) {
            throw new IllegalArgumentException(
                    "VaultFile must not be null."
            );
        }

        try {

            // ObjectMapper.writeValueAsString() converts a Java object
            // into a JSON string.
            //
            // The method can throw JsonProcessingException if Jackson
            // encounters a problem during serialization.
            return objectMapper.writeValueAsString(vaultFile);

        } catch (com.fasterxml.jackson.core.JsonProcessingException exception) {

            // Convert Jackson's checked exception into an unchecked
            // exception that describes the failed application operation.
            throw new IllegalStateException(
                    "Failed to serialize vault data to JSON.",
                    exception
            );
        }
    }




}
