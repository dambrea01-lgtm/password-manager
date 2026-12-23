
package com.passwordmanager.infrastructure.security;

// Import used to generate cryptographically strong random numbers.
import java.security.SecureRandom;

// Import used to store the selected character categories.
import java.util.ArrayList;

// Import used to randomly rearrange the generated password characters.
import java.util.Collections;

// Import used to manage the password characters before building the result.
import java.util.List;

// Import used to validate that the injected dependency is not null.
import java.util.Objects;

// Import that defines the application-level password generation contract.
import com.passwordmanager.application.port.MasterPasswordGenerator;

/**
 * Generates cryptographically strong random passwords.
 *
 * <p>This class belongs to the infrastructure layer and provides the
 * concrete implementation of the {@link MasterPasswordGenerator}
 * application port.</p>
 *
 * <p>It generates passwords that can be used as master passwords when
 * creating a new vault. The caller can choose which character categories
 * should be included: uppercase letters, lowercase letters, digits
 * and symbols.</p>
 *
 * <p>The generator guarantees that at least one character from every
 * selected category will be present in the generated password.</p>
 *
 * <p>{@link SecureRandom} is used instead of {@link java.util.Random}
 * because password generation requires a cryptographically strong
 * source of randomness.</p>
 *
 * <p>The SecureRandom dependency is injected through the constructor.
 * This improves testability and avoids creating a new random generator
 * every time a password is requested.</p>
 */
public class PasswordGenerator implements MasterPasswordGenerator {

    /**
     * Defines the minimum permitted length for generated master passwords.
     *
     * <p>A minimum length of 16 characters is required to encourage
     * the generation of sufficiently long master passwords.</p>
     */
    private static final int MIN_PASSWORD_LENGTH = 16;

    /**
     * Contains all uppercase English letters available for password generation.
     */
    private static final String UPPERCASE_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    /**
     * Contains all lowercase English letters available for password generation.
     */
    private static final String LOWERCASE_CHARACTERS =
            "abcdefghijklmnopqrstuvwxyz";

    /**
     * Contains all decimal digits available for password generation.
     */
    private static final String DIGIT_CHARACTERS =
            "0123456789";

    /**
     * Contains the symbols that can be included in generated passwords.
     */
    private static final String SYMBOL_CHARACTERS =
            "!@#$%^&*()-_=+[]{};:,.?";

    /**
     * Provides the cryptographically strong random values required
     * to select and shuffle password characters.
     */
    private final SecureRandom secureRandom;

    /**
     * Creates a new password generator using the supplied SecureRandom instance.
     *
     * <p>Dependency injection allows the random number generator to be
     * controlled during unit testing and keeps the class independent
     * from the creation of its random source.</p>
     *
     * @param secureRandom the cryptographically strong random number generator
     * @throws NullPointerException if secureRandom is null
     */
    public PasswordGenerator(SecureRandom secureRandom) {

        // Validate the injected dependency to prevent the generator
        // from being created without a valid source of randomness.
        this.secureRandom = Objects.requireNonNull(
                secureRandom,
                "SecureRandom must not be null."
        );
    }

    /**
     * Generates a random password using the requested character categories.
     *
     * <p>The generated password will contain at least one character
     * from every selected category. The remaining positions will be
     * filled using the combined character pool of all selected categories.</p>
     *
     * <p>After generating the required characters, the method shuffles
     * their positions to avoid leaving the guaranteed characters
     * in predictable positions.</p>
     *
     * @param length the requested password length
     * @param includeUppercase whether uppercase letters should be included
     * @param includeLowercase whether lowercase letters should be included
     * @param includeDigits whether decimal digits should be included
     * @param includeSymbols whether symbols should be included
     * @return the generated random password
     * @throws IllegalArgumentException if the requested length is below
     *         the minimum, no character category is selected, or the length
     *         cannot accommodate all selected categories
     */
    @Override
    public String generate(
            int length,
            boolean includeUppercase,
            boolean includeLowercase,
            boolean includeDigits,
            boolean includeSymbols
    ) {

        // Validate the requested password length before performing
        // any random character generation.
        if (length < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                    "Password length must be at least "
                            + MIN_PASSWORD_LENGTH + " characters."
            );
        }

        // Create a collection that will contain only the character
        // categories explicitly selected by the caller.
        List<String> selectedCharacterSets = new ArrayList<>();

        // Add uppercase letters when this category is enabled.
        if (includeUppercase) {
            selectedCharacterSets.add(UPPERCASE_CHARACTERS);
        }

        // Add lowercase letters when this category is enabled.
        if (includeLowercase) {
            selectedCharacterSets.add(LOWERCASE_CHARACTERS);
        }

        // Add decimal digits when this category is enabled.
        if (includeDigits) {
            selectedCharacterSets.add(DIGIT_CHARACTERS);
        }

        // Add symbols when this category is enabled.
        if (includeSymbols) {
            selectedCharacterSets.add(SYMBOL_CHARACTERS);
        }

        // Reject configurations that do not select any character category.
        // Without at least one category, there would be no valid characters
        // available to generate the password.
        if (selectedCharacterSets.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one character category must be selected."
            );
        }

        // Every selected category requires at least one position
        // in the resulting password.
        if (length < selectedCharacterSets.size()) {
            throw new IllegalArgumentException(
                    "Password length is too short for the selected categories."
            );
        }

        // Store the individual characters temporarily in a list.
        // A list is used because its elements can be rearranged later.
        List<Character> passwordCharacters = new ArrayList<>();

        // Guarantee that every selected category contributes
        // at least one character to the generated password.
        for (String characterSet : selectedCharacterSets) {

            // Select one random character from the current category.
            // This ensures that the category cannot be missing
            // from the final password.
            int randomIndex = secureRandom.nextInt(characterSet.length());

            passwordCharacters.add(characterSet.charAt(randomIndex));
        }

        // Build a combined pool containing all characters from
        // the categories selected by the caller.
        StringBuilder allCharacters = new StringBuilder();

        for (String characterSet : selectedCharacterSets) {

            // Append the current category to the combined character pool.
            // Characters from unselected categories are never included.
            allCharacters.append(characterSet);
        }

        // Continue generating random characters until the requested
        // password length has been reached.
        while (passwordCharacters.size() < length) {

            // Select a random position from the combined character pool.
            int randomIndex = secureRandom.nextInt(allCharacters.length());

            // Add the selected character to the password.
            passwordCharacters.add(allCharacters.charAt(randomIndex));
        }

        // Randomly rearrange all generated characters.
        // This prevents the guaranteed category characters from
        // remaining in the predictable positions where they were added.
        Collections.shuffle(passwordCharacters, secureRandom);

        // Create the final password using the requested initial capacity.
        StringBuilder password = new StringBuilder(length);

        // Convert the shuffled list of characters into a single String.
        for (Character character : passwordCharacters) {
            password.append(character);
        }

        // Return the completed password.
        return password.toString();
    }
}
