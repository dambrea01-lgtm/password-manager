
package com.passwordmanager.application.port;

/**
 * Defines the application-level contract for generating master passwords.
 *
 * <p>This interface belongs to the application layer and prevents
 * application services from depending directly on infrastructure
 * implementations.</p>
 *
 * <p>Implementations are responsible for generating passwords according
 * to the requested length and selected character categories.</p>
 */
public interface MasterPasswordGenerator {

    /**
     * Generates a master password using the requested character categories.
     *
     * <p>The implementation must guarantee at least one character
     * from every selected category.</p>
     *
     * @param length the requested password length
     * @param includeUppercase whether uppercase letters should be included
     * @param includeLowercase whether lowercase letters should be included
     * @param includeDigits whether decimal digits should be included
     * @param includeSymbols whether special symbols should be included
     * @return the generated master password
     * @throws IllegalArgumentException if the length is below the minimum
     *                                  or no character category is selected
     */
    String generate(
            int length,
            boolean includeUppercase,
            boolean includeLowercase,
            boolean includeDigits,
            boolean includeSymbols
    );
}

