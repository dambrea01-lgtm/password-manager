
package com.passwordmanager.presentation.javafx.controller;

import com.passwordmanager.application.service.VaultSession;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.Objects;

/**
 * Controller responsible for managing the password space screen.
 *
 * <p>This controller represents the main workspace displayed after
 * the user successfully creates and unlocks a password vault.</p>
 *
 * <p>The controller receives the shared vault session created by
 * the application factory. It does not create or manage a separate
 * session.</p>
 */
public class VaultController {

    @FXML
    private Label titleLabel;

    @FXML
    private Label statusLabel;

    /**
     * Shared session containing the unlocked vault state.
     */
    private VaultSession vaultSession;

    /**
     * Configures the shared vault session.
     *
     * @param vaultSession application-wide vault session
     * @throws NullPointerException if the supplied session is null
     */
    public void setVaultSession(VaultSession vaultSession) {
        this.vaultSession = Objects.requireNonNull(
                vaultSession,
                "Vault session must not be null."
        );

        updateScreen();
    }

    /**
     * Initializes the controller after its FXML components are loaded.
     */
    @FXML
    private void initialize() {
        if (titleLabel != null) {
            titleLabel.setText("My Password Space");
        }

        updateScreen();
    }

    /**
     * Updates the screen according to the current vault session.
     */
    private void updateScreen() {
        if (statusLabel == null) {
            return;
        }

        if (vaultSession != null && vaultSession.isUnlocked()) {
            statusLabel.setText("Your password space is unlocked.");
        } else {
            statusLabel.setText("Your password space is locked.");
        }
    }
}
