
package com.passwordmanager;

import com.passwordmanager.presentation.console.Language;
import com.passwordmanager.presentation.console.LanguageSelector;
import com.passwordmanager.presentation.console.MessageProvider;

import java.util.Scanner;

/**
 * Main entry point of the Password Manager application.
 */
public class Main {

    /**
     * Starts the Password Manager application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        // Create the scanner used to read console input.
        Scanner scanner = new Scanner(System.in);

        // Create the language selector using the shared scanner.
        LanguageSelector languageSelector =
                new LanguageSelector(scanner);

        // Ask the user to select the application language.
        Language selectedLanguage =
                languageSelector.selectLanguage();

        // Create the message provider using the selected language.
        MessageProvider messageProvider =
                new MessageProvider(selectedLanguage);

        // Display the welcome message in the selected language.
        System.out.println();
        System.out.println(messageProvider.getMessage("welcome"));

        // Close the scanner when the application finishes.
        scanner.close();
    }
}
