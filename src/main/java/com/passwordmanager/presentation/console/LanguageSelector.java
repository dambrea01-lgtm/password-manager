
package com.passwordmanager.presentation.console;

import com.passwordmanager.domain.model.Language;

import java.util.Scanner;

/**
 * Handles the language selection process in the console application.
 *
 * <p>This class displays the available languages and reads the
 * user's selection from the console.</p>
 */
public class LanguageSelector {

    /**
     * Scanner used to read console input.
     */
    private final Scanner scanner;

    /**
     * Creates a language selector using the specified scanner.
     *
     * @param scanner the scanner used to read user input
     */
    public LanguageSelector(Scanner scanner) {

        if (scanner == null) {
            throw new IllegalArgumentException(
                    "Scanner must not be null."
            );
        }

        this.scanner = scanner;
    }

    /**
     * Displays the language selection menu and returns the selected language.
     *
     * <p>The user can select English or Spanish by entering the
     * corresponding menu option. Invalid inputs are rejected.</p>
     *
     * @return the language selected by the user
     */
    public Language selectLanguage() {

        while (true) {

            System.out.println("==============================");
            System.out.println("       PASSWORD MANAGER");
            System.out.println("==============================");
            System.out.println("Select your language / Selecciona tu idioma");
            System.out.println("[1] English");
            System.out.println("[2] Español");
            System.out.println("==============================");
            System.out.print("Select an option: ");

            String option = scanner.nextLine().trim();

            switch (option) {

                case "1":
                    return Language.ENGLISH;

                case "2":
                    return Language.SPANISH;

                default:
                    System.out.println(
                            "Invalid option / Opción no válida."
                    );
                    System.out.println();
            }
        }
    }
}
