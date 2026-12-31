/// Complete English message catalog migrated from `messages_en.properties`.
const Map<String, String> englishMessages = {
  // General application messages
  'welcome': 'Welcome to Felink!',
  'select_language': 'Select your language:',
  'english': 'English',
  'spanish': 'Español',
  'invalid_option': 'Invalid option. Please try again.',
  'exit': 'Goodbye!',

  // Common UI controls
  'common.ok': 'OK',
  'common.cancel': 'Cancel',
  'common.close': 'Close',
  'common.copy': 'Copy',
  'common.copied': 'Password copied to clipboard.',
  'common.copied_auto_clear':
      'Password copied to clipboard (auto-clears in 30s).',
  'common.loading': 'Loading...',
  'common.generate_password': 'Generate',

  // Security messages
  'security.inactivity_locked': 'Session locked due to inactivity.',
  'security.too_many_attempts':
      'Too many failed attempts. Please wait {seconds}s before trying again.',

  // Main menu messages
  'main_menu_title': 'MAIN MENU',
  'create_vault': 'Create my password space',
  'unlock_vault': 'Open my password space',
  'delete_vault': 'Delete my password space',
  'generate_password': 'Generate password',
  'main.exit_button': 'Exit',

  // Main screen messages
  'main.title': 'Felink',
  'main.subtitle': 'Your secrets, under its protection.',
  'main.welcome': 'Welcome to Felink',
  'main.vaults_title': 'Your Vaults',
  'main.create_button': 'Create Vault',
  'main.unlock_button': 'Open Vault',
  'main.edit_button': 'Edit Vault',
  'main.delete_button': 'Delete Vault',
  'main.language_prompt': 'Language',
  'main.vault_found': 'Select a vault to open, edit, or delete, or create a new one.',
  'main.vault_not_found': 'No vaults found. Create a new vault to get started.',
  'main.footer': 'Felink  |  v0.4.0  |  GNU GPLv3',

  // Create vault screen messages
  'create_vault.title': 'Create New Vault',
  'create_vault.description':
      'Choose a name and a strong master password to protect your vault.',
  'create_vault.vault_name': 'Vault Name',
  'create_vault.vault_name_prompt': 'e.g. Personal, Work, Family',
  'create_vault.empty_name': 'Please enter a name for the vault.',
  'create_vault.duplicate_name': 'A vault with this name already exists.',
  'create_vault.requirements_title': 'PASSWORD REQUIREMENTS',
  'create_vault.create_button': 'Create Vault',
  'create_vault.cancel_button': 'Cancel',
  'create_vault.master_password': 'Master Password',
  'create_vault.confirm_password': 'Confirm Master Password',
  'create_vault.master_password_tooltip': 'Show or hide master password.',
  'create_vault.confirm_password_tooltip':
      'Show or hide confirmation password.',
  'create_vault.requirement_length': 'At least 16 characters',
  'create_vault.requirement_uppercase': 'At least one uppercase letter (A-Z)',
  'create_vault.requirement_lowercase': 'At least one lowercase letter (a-z)',
  'create_vault.requirement_digit': 'At least one digit (0-9)',
  'create_vault.requirement_symbol': 'At least one symbol',
  'create_vault.requirement_whitespace':
      'No whitespace at the beginning or end',
  'create_vault.empty_fields': 'Please complete both password fields.',
  'create_vault.password_mismatch': 'The passwords do not match.',
  'create_vault.success': 'Vault created successfully.',
  'create_vault.service_error': 'Application service is not initialized.',
  'create_vault.persistence_error':
      'Unable to create the vault. Please try again.',

  // Edit vault screen messages
  'edit_vault.title': 'Edit Vault',
  'edit_vault.description':
      'Authenticate with your current master password to rename the vault or change its master password.',
  'edit_vault.current_password': 'Current Master Password',
  'edit_vault.current_password_prompt': 'Enter current master password',
  'edit_vault.new_password': 'New Master Password (optional)',
  'edit_vault.new_password_prompt': 'Leave blank to keep the current password',
  'edit_vault.confirm_new_password': 'Confirm New Master Password',
  'edit_vault.confirm_new_password_prompt': 'Confirm the new master password',
  'edit_vault.save_button': 'Save Changes',
  'edit_vault.cancel_button': 'Cancel',
  'edit_vault.empty_current_password':
      'Please enter your current master password.',
  'edit_vault.incorrect_password':
      'Incorrect master password. Please try again.',
  'edit_vault.password_mismatch': 'The new passwords do not match.',
  'edit_vault.success': 'Vault updated successfully.',
  'edit_vault.persistence_error':
      'Unable to update the vault. Please try again.',

  // Unlock vault screen messages
  'unlock_vault.title': 'Open Vault',
  'unlock_vault.description': 'Enter your master password to continue.',
  'unlock_vault.master_password': 'Master Password',
  'unlock_vault.password_prompt': 'Enter your master password',
  'unlock_vault.password_tooltip': 'Show or hide master password.',
  'unlock_vault.unlock_button': 'Unlock Vault',
  'unlock_vault.cancel_button': 'Back to Main Menu',
  'unlock_vault.incorrect_password':
      'Incorrect master password. Please try again.',
  'unlock_vault.empty_password': 'Please enter your master password.',
  'unlock_vault.service_error': 'Application service is not initialized.',
  'unlock_vault.persistence_error':
      'Unable to open the vault. Please try again.',
  'unlock_vault.general_error':
      'An unexpected error occurred. Please try again.',
  'unlock_vault.success': 'Vault opened successfully.',

  // Password space menu messages
  'password_space_menu_title': 'PASSWORD SPACE MENU',
  'view_saved_passwords': 'View saved passwords',
  'add_new_password': 'Add a new password',
  'edit_saved_password': 'Edit a saved password',
  'delete_saved_password': 'Delete a saved password',
  'back_to_main_menu': 'Back to main menu',

  // Password generator messages
  'password_length': 'Enter password length:',
  'include_uppercase': 'Include uppercase letters? (y/n):',
  'include_lowercase': 'Include lowercase letters? (y/n):',
  'include_digits': 'Include digits? (y/n):',
  'include_symbols': 'Include symbols? (y/n):',
  'generated_password': 'Generated password:',
  'password_generation_error': 'Password generation failed.',
  'invalid_password_length':
      'Invalid length. Enter a number greater than or equal to 16.',
  'invalid_yes_no': 'Invalid answer. Enter y or n.',
  'no_character_categories': 'Select at least one character category.',

  // Master password requirements
  'master_password_min_length':
      'Master password must contain at least 16 characters.',
  'master_password_uppercase':
      'Master password must contain at least one uppercase letter (A-Z).',
  'master_password_lowercase':
      'Master password must contain at least one lowercase letter (a-z).',
  'master_password_digit':
      'Master password must contain at least one digit (0-9).',
  'master_password_symbol':
      'Master password must contain at least one symbol (e.g. @, _, !, #, \$, %, &, *).',
  'master_password_no_edge_whitespace':
      'Master password must not start or end with whitespace.',

  // Master password menu
  'master_password_menu_title': 'CREATE YOUR MASTER PASSWORD',
  'generate_master_password': 'Generate a master password automatically',
  'create_master_password': 'Create my own master password',
  'return_to_main_menu': 'Return to the main menu',
  'master_password_menu_option': 'Select an option:',

  // Manual master password creation
  'enter_master_password': 'Enter your master password:',
  'confirm_master_password': 'Confirm your master password:',
  'master_password_mismatch': 'The passwords do not match. Please try again.',
  'master_password_requirements': 'Master password requirements:',
  'master_password_invalid':
      'The master password does not meet the requirements:',
  'master_password_validation_success': 'Master password accepted.',
  'master_password_created':
      'Master password created. Press Enter to continue.',
  'master_password_generated':
      'Automatic password generated. Copy it to a safe place and press Enter to continue.',

  // Password space unlocking
  'enter_master_password_to_unlock':
      'Enter your master password to open your password space:',
  'vault_unlocked': 'Password space opened successfully.',
  'incorrect_master_password': 'Incorrect master password. Please try again.',
  'vault_not_found': 'No password space was found.',

  // Language selection
  'change_language': 'Change language',
  'select_option': 'Select an option:',
  'press_enter_to_continue': 'Press Enter to return to the main menu.',

  // Saved credentials display messages
  'saved_credentials_title': 'SAVED PASSWORDS',
  'no_saved_credentials': 'No saved passwords found.',
  'credential_service': 'Service',
  'credential_username': 'Username',
  'credential_notes': 'Notes',
  'hidden_password': 'Hidden',

  // New credential input messages
  'credential_enter_service': 'Enter service name:',
  'credential_enter_username': 'Enter username:',
  'credential_enter_password': 'Enter password:',
  'credential_enter_notes': 'Enter notes (optional):',

  // Credential creation result messages
  'credential_created': 'Credential saved successfully.',
  'credential_creation_error': 'Could not save the credential.',

  // Individual password viewing messages
  'view_password_option': 'View a password',
  'back_to_credentials': 'Back to password space menu',
  'enter_credential_number': 'Enter the credential number:',
  'credential_not_found': 'Credential not found.',
  'revealed_password': 'Password',
  'press_enter_to_return': 'Press Enter to return.',

  // Credential editing messages
  'edit_password_prompt': 'Do you want to change the password? (Y/N)',
  'edit_notes_prompt': 'Do you want to change the description? (Y/N)',
  'credential_enter_new_password': 'Enter the new password:',
  'credential_enter_new_notes': 'Enter the new description:',
  'credential_updated': 'Credential updated successfully.',
  'credential_update_error': 'Could not update the credential.',

  // Credential deletion messages
  'confirm_credential_deletion':
      'Are you sure you want to delete this credential? (Y/N)',
  'credential_deleted': 'Credential deleted successfully.',
  'credential_deletion_cancelled': 'Credential deletion cancelled.',
  'credential_deletion_error': 'Could not delete the credential.',

  // Password space deletion messages
  'confirm_vault_deletion':
      'Are you sure you want to permanently delete your entire password space and all your saved passwords? (Y/N)',
  'vault_deletion_cancelled': 'Password space deletion cancelled.',
  'vault_deleted':
      'Your password space has been deleted successfully. You can create a new one whenever you want.',

  // Delete vault screen messages
  'delete_vault.title': 'Delete Vault',
  'delete_vault.description':
      'Enter your master password to permanently delete this vault.',
  'delete_vault.password_prompt': 'Enter your master password',
  'delete_vault.password_tooltip': 'Show or hide master password.',
  'delete_vault.delete_button': 'Delete Vault',
  'delete_vault.cancel_button': 'Back to Main Menu',
  'delete_vault.empty_password': 'Please enter your master password.',
  'delete_vault.incorrect_password':
      'Incorrect master password. Please try again.',
  'delete_vault.general_error':
      'An unexpected error occurred. Please try again.',
  'delete_vault.persistence_error':
      'Unable to delete the vault. Please try again.',
  'delete_vault.service_error': 'Application service is not initialized.',
  'delete_vault.success': 'Vault deleted successfully.',
  'delete_vault.confirmation_title': 'Confirm Vault Deletion',
  'delete_vault.confirmation_header': 'Permanent deletion warning',
  'delete_vault.confirmation_message':
      'Are you sure you want to permanently delete this vault and all its saved passwords?',
  'delete_vault.confirmation_yes': 'Yes',
  'delete_vault.confirmation_no': 'No',
  'delete_vault.warning_title': 'Permanent deletion',
  'delete_vault.warning_description':
      'This operation cannot be undone. Make sure you understand the consequences before continuing.',
  'delete_vault.forgot_password_button':
      'Forgot master password? Delete by confirming vault name',
  'delete_vault.force_title': 'Delete Vault Without Password',
  'delete_vault.force_message':
      'If you forgot your master password, type the exact vault name "{name}" to permanently delete it and all its credentials.',
  'delete_vault.force_input_hint': 'Type exact vault name',
  'delete_vault.force_name_mismatch':
      'The entered name does not match the vault name.',

  // Password space screen messages
  'vault.default_name': 'Default Vault',
  'vault.title': 'My Password Space',
  'vault.credentials_title': 'Saved Credentials',
  'vault.empty_message': 'No credentials saved yet.',
  'vault.username': 'Username',
  'vault.notes': 'Description',
  'vault.add_button': 'Add Credential',
  'vault.edit_button': 'Edit Credential',
  'vault.delete_button': 'Delete Credential',
  'vault.view_password_button': 'View Password',
  'vault.back_button': 'Back to Main Menu',

  // Create credential screen messages
  'create_credential.title': 'Add Credential',
  'create_credential.description':
      'Enter the details of the credential you want to save.',
  'create_credential.service': 'Service',
  'create_credential.username': 'Username',
  'create_credential.password': 'Password',
  'create_credential.notes': 'Description',
  'create_credential.service_prompt': 'Enter the service name',
  'create_credential.username_prompt': 'Enter the username',
  'create_credential.password_prompt': 'Enter the password',
  'create_credential.notes_prompt': 'Enter an optional description',
  'create_credential.save_button': 'Save Credential',
  'create_credential.cancel_button': 'Cancel',
  'create_credential.empty_fields':
      'Please complete the service, username and password fields.',
  'create_credential.success': 'Credential saved successfully.',
  'create_credential.service_error': 'Application service is not initialized.',
  'create_credential.persistence_error':
      'Unable to save the credential. Please try again.',

  // Edit credential screen messages
  'edit_credential.title': 'Edit Credential',
  'edit_credential.description':
      'Update the information associated with this account.',
  'edit_credential.password_prompt':
      'Leave blank to keep the current password.',
  'edit_credential.password_tooltip': 'Show or hide password.',
  'edit_credential.save_button': 'Save Changes',
  'edit_credential.success': 'Credential updated successfully.',
  'edit_credential.service_error': 'Application service is not initialized.',
  'edit_credential.credential_error': 'No credential has been selected.',
  'edit_credential.persistence_error':
      'Unable to update the credential. Please try again.',

  // Credential password dialog
  'vault.password_dialog_title': 'Credential Password',
  'vault.password_dialog_header': 'Saved password',

  // Credential deletion dialog
  'vault.delete_confirmation_title': 'Delete Credential',
  'vault.delete_confirmation_header':
      'Are you sure you want to delete this credential?',
  'vault.delete_confirmation_content': 'This action cannot be undone.',
  'vault.delete_success': 'Credential deleted successfully.',
  'vault.delete_error': 'Unable to delete the credential. Please try again.',

  // Search, sort, and quick copy in vault
  'vault.search_hint': 'Search by service, username, or description...',
  'vault.no_matches': 'No credentials match your search.',
  'vault.sort_newest': 'Newest first',
  'vault.sort_az': 'Service (A-Z)',
  'vault.sort_za': 'Service (Z-A)',
  'vault.count_single': '1 credential',
  'vault.count_plural': '{count} credentials',
  'vault.count_filtered': '{shown} of {total} credentials',
  'vault.copy_username_tooltip': 'Copy username',
  'vault.copy_password_tooltip': 'Copy password (auto-clears in 30s)',
  'vault.view_password_tooltip': 'View password',
  'vault.username_copied': 'Username copied to clipboard.',
  'vault.reused_badge': 'Reused',
  'vault.health_all_good': 'All passwords are strong and unique.',
  'vault.health_banner_prefix': 'Password health:',
  'vault.health_warning_reused': '{count} reused',
  'vault.health_warning_weak': '{count} weak',

  // Password strength indicator
  'password_strength.label': 'Strength',
  'password_strength.weak': 'Weak',
  'password_strength.medium': 'Medium',
  'password_strength.strong': 'Strong',

  // Configurable password generator dialog
  'generator.title': 'Password Generator',
  'generator.length': 'Length: {length}',
  'generator.uppercase': 'Uppercase (A-Z)',
  'generator.lowercase': 'Lowercase (a-z)',
  'generator.digits': 'Numbers (0-9)',
  'generator.symbols': 'Symbols (!@#\$...)',
  'generator.regenerate': 'Regenerate',
  'generator.use_password': 'Use Password',

  // Encrypted vault backup export/import
  'backup.export_button': 'Export Backup',
  'backup.import_button': 'Import Backup',
  'backup.browse_button': 'Browse...',
  'backup.export_title': 'Export Encrypted Backup',
  'backup.export_description':
      'Verify your master password and choose where to save an encrypted copy of "{name}". Your master password is never written to the file.',
  'backup.export_description_unlocked':
      'Choose where to save an encrypted backup copy of "{name}". All credentials and images stay encrypted with AES-256-GCM and your master password is never stored in the file.',
  'backup.master_password_label': 'Master Password',
  'backup.master_password_prompt': 'Enter master password to authorize export',
  'backup.empty_password': 'Please enter your master password.',
  'backup.incorrect_password': 'Incorrect master password. Please try again.',
  'backup.file_path_label': 'Backup file location',
  'backup.file_path_hint': 'Choose destination .pmvault.json file',
  'backup.select_file_error': 'Please choose a destination file.',
  'backup.export_success': 'Encrypted backup saved to: {path}',
  'backup.export_error': 'Unable to export the encrypted backup.',
  'backup.import_title': 'Import Encrypted Backup',
  'backup.import_description':
      'Choose a previously exported .pmvault.json encrypted vault file to import as a new vault.',
  'backup.import_path_hint': 'Choose a .pmvault.json backup file',
  'backup.select_import_file_error': 'Please select a backup file to import.',
  'backup.import_name_label': 'Vault Name (optional)',
  'backup.import_name_hint': 'Leave blank to use the original backup name',
  'backup.import_success': 'Vault "{name}" imported successfully.',
  'backup.import_not_found': 'Backup file not found at the specified path.',
  'backup.import_invalid': 'The selected file is not a valid encrypted backup.',
  'backup.import_error': 'Unable to import the vault backup.',

  // Vault modular sections (Felink v0.4.0)
  'sections.overview': 'Overview',
  'sections.credentials': 'Credentials',
  'sections.images': 'Private Images',
  'sections.stego': 'Hidden Messages',
  'sections.backups': 'Encrypted Backups',
  'sections.menu_tooltip': 'Open sections menu',
  'sections.back_to_overview': 'Overview',
  'sections.overview_subtitle':
      'Choose a protection module inside your unlocked Felink vault.',
  'sections.credentials_desc':
      'Encrypted logins, search, strong password generator, and quick-copy.',
  'sections.images_desc':
      'AES-256-GCM encrypted private photos invisible without your master key.',
  'sections.stego_desc':
      'Hide secret text in PNG pixels and reveal messages from received images.',
  'sections.backups_desc':
      'Export a fully encrypted .pmvault.json copy authorized with your master password.',
  'sections.open_module': 'Open Section',
  'sections.coming_soon_hint':
      'More Felink modules (documents, private journal, contacts) will join this hub in upcoming versions.',
  'sections.mascot_tooltip': 'Tap Felink! Guarding your secrets.',
  'main.pillar_encryption': 'AES-256-GCM',
  'main.pillar_local': '100% Local & Private',
  'main.pillar_gpl': 'Free Software GPLv3',
  'main.welcome_badge': 'PERSONAL CYBERSECURITY',

  // Encrypted private images module
  'images.title': 'Private Encrypted Images',
  'images.subtitle':
      'Every photo and thumbnail is encrypted with AES-256-GCM using your vault key.',
  'images.import_button': 'Add Image',
  'images.import_encrypted_button': 'Import .flkimg',
  'images.search_hint': 'Search private images by title or notes...',
  'images.empty_title': 'No encrypted images yet',
  'images.empty_message':
      'Add personal photos here or import a .flkimg encrypted file. Everything is stored encrypted on disk and only visible inside your unlocked vault.',
  'images.no_matches': 'No private images match your search.',
  'images.count_single': '1 image',
  'images.count_plural': '{count} images',
  'images.count_filtered': '{shown} of {total} images',
  'images.import_dialog_title': 'Encrypt & Add Private Image',
  'images.title_label': 'Image Title',
  'images.title_hint': 'e.g. ID Card, Family Photo, Secret Note',
  'images.notes_label': 'Notes (optional)',
  'images.notes_hint': 'Add optional private notes',
  'images.strip_exif_label': 'Remove EXIF & GPS location metadata',
  'images.strip_exif_subtitle':
      'Recommended: strips camera details and GPS coordinates before encrypting.',
  'images.viewer_prev_tooltip': 'Previous image',
  'images.viewer_next_tooltip': 'Next image',
  'images.empty_title_error': 'Please enter a title for the image.',
  'images.import_success': 'Image encrypted and saved to your vault.',
  'images.import_error':
      'Unable to import this image. Please choose a valid PNG, JPG, or WebP file.',
  'images.view_title': 'Encrypted Image Viewer',
  'images.edit_button': 'Edit Details',
  'images.export_button': 'Export Encrypted (.flkimg)',
  'images.delete_button': 'Delete Image',
  'images.stego_action': 'Hide Message',
  'images.stego_badge': 'Hidden Message',
  'images.export_confirm_title': 'Export Encrypted Image (.flkimg)',
  'images.export_confirm_message':
      'This image will be encrypted with this vault\'s master key into a portable .flkimg file that cannot be opened as a photo outside Felink.',
  'images.export_passphrase_label': 'Encryption Passphrase',
  'images.export_passphrase_hint': 'Enter a secret key to lock this file',
  'images.import_master_password_label': 'Originating Vault Master Password',
  'images.import_master_password_hint':
      'Master password of the vault that encrypted this image',
  'images.import_flkimg_title': 'Import Encrypted Image (.flkimg)',
  'images.import_flkimg_message':
      'Enter the master password of the vault that encrypted this .flkimg image to decrypt and restore it into your gallery.',
  'images.import_flkimg_success':
      'Encrypted image decrypted and restored into your private gallery.',
  'images.flkimg_wrong_passphrase':
      'Incorrect master password. It must match the master password of the vault that encrypted this image.',
  'images.flkimg_invalid':
      'The selected file is not a valid Felink .flkimg encrypted image.',
  'images.flkimg_empty_passphrase':
      'Please enter the master password of the vault that encrypted this image.',
  'images.export_success':
      'Encrypted .flkimg file (locked with this vault\'s master key) saved to: {path}',
  'images.export_error': 'Unable to export the encrypted image file.',
  'images.edit_title': 'Edit Image Details',
  'images.update_success': 'Image details updated.',
  'images.delete_confirm_title': 'Delete Encrypted Image',
  'images.delete_confirm_message':
      'Are you sure you want to permanently delete "{title}" from this vault? This cannot be undone.',
  'images.delete_success': 'Encrypted image deleted.',
  'images.delete_error': 'Unable to delete the image.',

  // Pixel steganography module (Hidden Messages in Images)
  'stego.title': 'Hidden Messages',
  'stego.subtitle':
      'Choose how you want to protect or read your secret text.',
  'stego.tab_hide': 'Hide in Photo',
  'stego.tab_reveal': 'Read from Photo',
  'stego.source_label': 'Cover Image',
  'stego.pick_device_image': 'From Device',
  'stego.pick_vault_image': 'From Private Images',
  'stego.no_image_selected': 'Choose an image to hide or read a secret message.',
  'stego.capacity_label': 'Pixel capacity: up to {bytes} bytes ({dims})',
  'stego.usage_bytes': '{used} / {max} bytes used',
  'stego.step_pick_image': 'Choose cover image',
  'stego.step_write_message': 'Write your secret message',
  'stego.step_secret_key_optional': 'Protect with secret key (recommended)',
  'stego.step_secret_key_required': 'Set a secret encryption key',
  'stego.step_pick_png_inspect': 'Select the PNG image to inspect',
  'stego.step_pick_flkmsg': 'Select the .flkmsg file',
  'stego.step_enter_key': 'Enter the secret key',
  'stego.security_badge_encrypted': 'AES-256-GCM + PBKDF2 encryption active',
  'stego.security_badge_plain':
      'Hidden only (no key) — add a secret key for cryptographic security',
  'stego.message_label': 'Secret Message',
  'stego.message_hint': 'Write the secret message here...',
  'stego.passphrase_label': 'Secret Key (recommended)',
  'stego.passphrase_hint':
      'Encrypts the hidden message with AES-256-GCM',
  'stego.passphrase_tooltip': 'Show or hide secret key.',
  'stego.png_warning':
      'Tip: Always share the resulting PNG as a File / Document (not as a compressed photo) in WhatsApp or Telegram so pixel bits stay intact.',
  'stego.embed_and_export': 'Hide & Export PNG',
  'stego.embed_and_save_vault': 'Hide & Save in Vault',
  'stego.embed_export_success':
      'Hidden message embedded and exported as PNG to: {path}',
  'stego.embed_vault_success':
      'Hidden message embedded and encrypted inside your Private Images.',
  'stego.reveal_pick_label': 'Image to Inspect (.png)',
  'stego.reveal_button': 'Reveal Hidden Message',
  'stego.detected_plain': 'Felink hidden message detected (no key required).',
  'stego.detected_encrypted':
      'Encrypted Felink hidden message detected. Enter the secret key to decrypt.',
  'stego.not_detected':
      'No Felink hidden message detected in this image.',
  'stego.revealed_label': 'Recovered Secret Message',
  'stego.copy_message': 'Copy Message',
  'stego.clear_result': 'Clear',
  'stego.generate_key_tooltip': 'Generate strong secret key',
  'stego.copy_key_tooltip': 'Copy secret key (auto-clears in 30s)',
  'stego.key_copied': 'Secret key copied to clipboard (auto-clears in 30s).',
  'stego.integrity_verified':
      'Integrity verified: hidden message is intact and readable in the generated PNG.',
  'stego.message_copied': 'Hidden message copied (auto-clears in 30s).',
  'stego.error_empty_message': 'Please enter a message to hide.',
  'stego.error_no_image': 'Please select an image first.',
  'stego.error_too_large':
      'The message is too large for this image. Choose a larger image or shorten the message.',
  'stego.error_passphrase_required':
      'This hidden message is encrypted. Please enter the secret key.',
  'stego.error_wrong_passphrase':
      'Incorrect secret key. Unable to decrypt the hidden message.',
  'stego.error_no_message_found':
      'No valid Felink hidden message was found in this image.',
  'stego.error_corrupted':
      'The hidden message data appears corrupted (it may have been recompressed as JPEG).',
  'stego.error_generic': 'Unable to process the image.',
  'stego.choose_vault_image_title': 'Select a Private Image from Vault',
  'stego.no_vault_images': 'There are no private images in this vault yet.',
  'stego.mode_file': 'Secret File (.flkmsg)',
  'stego.mode_file_desc': 'Create or open a key-locked encrypted text file.',
  'stego.mode_pixels': 'Text in Image (PNG)',
  'stego.mode_pixels_desc':
      'Hide or read secret text inside a PNG photo\'s pixels.',
  'stego.file_create_tab': 'Create File',
  'stego.file_read_tab': 'Open File',
  'stego.file_create_desc':
      'Encrypt a secret text message with AES-256-GCM into a portable .flkmsg file that can only be read inside Felink.',
  'stego.file_export_button': 'Encrypt & Export .flkmsg',
  'stego.file_export_success': 'Encrypted message file saved to: {path}',
  'stego.file_import_button': 'Import .flkmsg File',
  'stego.file_decrypt_button': 'Decrypt Message',
  'stego.file_selected_label': 'Selected file: {name}',
  'stego.file_no_file': 'Select a .flkmsg encrypted message file to read.',
  'stego.file_invalid': 'The selected file is not a valid Felink .flkmsg file.',
  'stego.file_wrong_passphrase':
      'Incorrect secret key. Unable to decrypt this .flkmsg file.',
  'stego.file_empty_passphrase':
      'Please enter a secret key to encrypt or decrypt the file.',

  // Vault bottom footer bar & exit confirmation (Felink v0.4.0)
  'footer.home': 'Home',
  'footer.export': 'Export Vault',
  'footer.edit': 'Edit Vault',
  'footer.exit': 'Main Menu',
  'vault.exit_confirm_title': 'Exit Vault',
  'vault.exit_confirm_message':
      'Do you want to exit your vault and return to the main menu?',
  'vault.exit_confirm_yes': 'Yes',
  'vault.exit_confirm_no': 'No',

  // Kitten vault avatars, splash screen, and floating bubble login (Felink v0.4.0)
  'avatar.picker_label': 'Choose your Felink vault avatar',
  'avatar.shield': 'Guardian',
  'avatar.key': 'Golden Key',
  'avatar.cyber': 'Cyber Cool',
  'avatar.hero': 'Super Felink',
  'avatar.detective': 'Detective',
  'avatar.hacker': 'Tech Cat',
  'avatar.king': 'Vault King',
  'avatar.cloud': 'Cloud Guard',
  'splash.tagline': 'Your secrets, under its protection.',
  'splash.loading': 'Preparing your encrypted vaults...',
  'main.replay_splash': 'Replay Splash',
  'main.bubbles_hint': 'Tap a floating bubble vault to select it (double-tap to open).',
  'main.selected_badge': 'Selected',
  'main.empty_bubble_title': 'No floating vaults yet',
  'main.empty_bubble_subtitle':
      'Create your first encrypted Felink vault and pick a kitten guardian!',
};

/// Complete Spanish message catalog migrated from `messages_es.properties`.
const Map<String, String> spanishMessages = {
  // General application messages
  'welcome': '¡Bienvenido a Felink!',
  'select_language': 'Selecciona tu idioma:',
  'english': 'English',
  'spanish': 'Español',
  'invalid_option': 'Opción no válida. Inténtalo de nuevo.',
  'exit': '¡Hasta pronto!',

  // Common UI controls
  'common.ok': 'Aceptar',
  'common.cancel': 'Cancelar',
  'common.close': 'Cerrar',
  'common.copy': 'Copiar',
  'common.copied': 'Contraseña copiada al portapapeles.',
  'common.copied_auto_clear':
      'Contraseña copiada al portapapeles (se borrará en 30 s).',
  'common.loading': 'Cargando...',
  'common.generate_password': 'Generar',

  // Security messages
  'security.inactivity_locked': 'La sesión se ha bloqueado por inactividad.',
  'security.too_many_attempts':
      'Demasiados intentos fallidos. Espera {seconds} s antes de volver a intentarlo.',

  // Main menu messages
  'main_menu_title': 'MENÚ PRINCIPAL',
  'create_vault': 'Crear mi espacio de contraseñas',
  'unlock_vault': 'Abrir mi espacio de contraseñas',
  'delete_vault': 'Eliminar mi espacio de contraseñas',
  'generate_password': 'Generar contraseña',
  'main.exit_button': 'Salir',

  // Main screen messages
  'main.title': 'Felink',
  'main.subtitle': 'Tus secretos, bajo su protección.',
  'main.welcome': 'Bienvenido a Felink',
  'main.vaults_title': 'Tus bóvedas',
  'main.create_button': 'Crear bóveda',
  'main.unlock_button': 'Abrir bóveda',
  'main.edit_button': 'Editar bóveda',
  'main.delete_button': 'Eliminar bóveda',
  'main.language_prompt': 'Idioma',
  'main.vault_found':
      'Selecciona una bóveda para abrirla, editarla o eliminarla, o crea una nueva.',
  'main.vault_not_found':
      'No hay ninguna bóveda creada. Crea una nueva bóveda para comenzar.',
  'main.footer': 'Felink  |  v0.4.0  |  GNU GPLv3',

  // Create vault screen messages
  'create_vault.title': 'Crear nueva bóveda',
  'create_vault.description':
      'Elige un nombre y una contraseña maestra segura para proteger tu bóveda.',
  'create_vault.vault_name': 'Nombre de la bóveda',
  'create_vault.vault_name_prompt': 'Ej. Personal, Trabajo, Familia',
  'create_vault.empty_name': 'Introduce un nombre para la bóveda.',
  'create_vault.duplicate_name': 'Ya existe una bóveda con ese nombre.',
  'create_vault.requirements_title': 'REQUISITOS DE CONTRASEÑA',
  'create_vault.create_button': 'Crear bóveda',
  'create_vault.cancel_button': 'Cancelar',
  'create_vault.master_password': 'Contraseña maestra',
  'create_vault.confirm_password': 'Confirmar contraseña maestra',
  'create_vault.master_password_tooltip':
      'Mostrar u ocultar la contraseña maestra.',
  'create_vault.confirm_password_tooltip':
      'Mostrar u ocultar la contraseña de confirmación.',
  'create_vault.requirement_length': 'Al menos 16 caracteres',
  'create_vault.requirement_uppercase': 'Al menos una letra mayúscula (A-Z)',
  'create_vault.requirement_lowercase': 'Al menos una letra minúscula (a-z)',
  'create_vault.requirement_digit': 'Al menos un número (0-9)',
  'create_vault.requirement_symbol': 'Al menos un símbolo',
  'create_vault.requirement_whitespace':
      'Sin espacios al principio ni al final',
  'create_vault.empty_fields': 'Completa ambos campos de contraseña.',
  'create_vault.password_mismatch': 'Las contraseñas no coinciden.',
  'create_vault.success': 'Bóveda creada correctamente.',
  'create_vault.service_error':
      'El servicio de la aplicación no está inicializado.',
  'create_vault.persistence_error':
      'No se pudo crear la bóveda. Inténtalo de nuevo.',

  // Edit vault screen messages
  'edit_vault.title': 'Editar bóveda',
  'edit_vault.description':
      'Introduce tu contraseña maestra actual para cambiar el nombre o la contraseña maestra de la bóveda.',
  'edit_vault.current_password': 'Contraseña maestra actual',
  'edit_vault.current_password_prompt': 'Introduce la contraseña maestra actual',
  'edit_vault.new_password': 'Nueva contraseña maestra (opcional)',
  'edit_vault.new_password_prompt':
      'Déjalo vacío para conservar la contraseña actual',
  'edit_vault.confirm_new_password': 'Confirmar nueva contraseña maestra',
  'edit_vault.confirm_new_password_prompt':
      'Confirma la nueva contraseña maestra',
  'edit_vault.save_button': 'Guardar cambios',
  'edit_vault.cancel_button': 'Cancelar',
  'edit_vault.empty_current_password':
      'Introduce tu contraseña maestra actual.',
  'edit_vault.incorrect_password':
      'Contraseña maestra incorrecta. Inténtalo de nuevo.',
  'edit_vault.password_mismatch': 'Las nuevas contraseñas no coinciden.',
  'edit_vault.success': 'Bóveda actualizada correctamente.',
  'edit_vault.persistence_error':
      'No se pudo actualizar la bóveda. Inténtalo de nuevo.',

  // Unlock vault screen messages
  'unlock_vault.title': 'Abrir bóveda',
  'unlock_vault.description': 'Introduce tu contraseña maestra para continuar.',
  'unlock_vault.master_password': 'Contraseña maestra',
  'unlock_vault.password_prompt': 'Introduce tu contraseña maestra',
  'unlock_vault.password_tooltip': 'Mostrar u ocultar la contraseña maestra.',
  'unlock_vault.unlock_button': 'Abrir bóveda',
  'unlock_vault.cancel_button': 'Volver al menú principal',
  'unlock_vault.incorrect_password':
      'Contraseña maestra incorrecta. Inténtalo de nuevo.',
  'unlock_vault.empty_password': 'Introduce tu contraseña maestra.',
  'unlock_vault.service_error':
      'El servicio de la aplicación no está inicializado.',
  'unlock_vault.persistence_error':
      'No se pudo abrir la bóveda. Inténtalo de nuevo.',
  'unlock_vault.general_error':
      'Se ha producido un error inesperado. Inténtalo de nuevo.',
  'unlock_vault.success': 'Bóveda abierta correctamente.',

  // Password space menu messages
  'password_space_menu_title': 'MENÚ DEL ESPACIO DE CONTRASEÑAS',
  'view_saved_passwords': 'Ver contraseñas guardadas',
  'add_new_password': 'Añadir una contraseña',
  'edit_saved_password': 'Modificar una contraseña',
  'delete_saved_password': 'Eliminar una contraseña',
  'back_to_main_menu': 'Volver al menú principal',

  // Password generator messages
  'password_length': 'Introduce la longitud de la contraseña:',
  'include_uppercase': '¿Incluir letras mayúsculas? (s/n):',
  'include_lowercase': '¿Incluir letras minúsculas? (s/n):',
  'include_digits': '¿Incluir números? (s/n):',
  'include_symbols': '¿Incluir símbolos? (s/n):',
  'generated_password': 'Contraseña generada:',
  'password_generation_error': 'No se pudo generar la contraseña.',
  'invalid_password_length':
      'Longitud no válida. Introduce un número igual o superior a 16.',
  'invalid_yes_no': 'Respuesta no válida. Introduce s o n.',
  'no_character_categories': 'Selecciona al menos una categoría de caracteres.',

  // Master password requirements
  'master_password_min_length':
      'La contraseña maestra debe tener al menos 16 caracteres.',
  'master_password_uppercase':
      'Debe contener al menos una letra mayúscula (A-Z).',
  'master_password_lowercase':
      'Debe contener al menos una letra minúscula (a-z).',
  'master_password_digit': 'Debe contener al menos un número (0-9).',
  'master_password_symbol':
      'Debe contener al menos un símbolo (por ejemplo: @, _, !, #, \$, %, &, *).',
  'master_password_no_edge_whitespace':
      'La contraseña maestra no debe comenzar ni terminar con espacios.',

  // Master password menu
  'master_password_menu_title': 'CREA TU CONTRASEÑA MAESTRA',
  'generate_master_password':
      'Generar una contraseña maestra automáticamente',
  'create_master_password': 'Crear mi propia contraseña maestra',
  'return_to_main_menu': 'Volver al menú principal',
  'master_password_menu_option': 'Selecciona una opción:',

  // Manual master password creation
  'enter_master_password': 'Introduce tu contraseña maestra:',
  'confirm_master_password': 'Confirma tu contraseña maestra:',
  'master_password_mismatch':
      'Las contraseñas no coinciden. Inténtalo de nuevo.',
  'master_password_requirements': 'Requisitos de la contraseña maestra:',
  'master_password_invalid':
      'La contraseña maestra no cumple los requisitos:',
  'master_password_validation_success': 'Contraseña maestra aceptada.',
  'master_password_created':
      'Contraseña maestra creada. Pulsa Enter para continuar.',
  'master_password_generated':
      'Contraseña automática generada. Cópiala en algún lugar seguro y pulsa Enter para continuar.',

  // Password space unlocking
  'enter_master_password_to_unlock':
      'Introduce tu contraseña maestra para abrir tu espacio de contraseñas:',
  'vault_unlocked': 'Espacio de contraseñas abierto correctamente.',
  'incorrect_master_password':
      'Contraseña maestra incorrecta. Inténtalo de nuevo.',
  'vault_not_found': 'No se encontró ningún espacio de contraseñas.',

  // Language selection
  'change_language': 'Cambiar idioma',
  'select_option': 'Selecciona una opción:',
  'press_enter_to_continue': 'Pulsa Enter para volver al menú principal.',

  // Saved credentials display messages
  'saved_credentials_title': 'CONTRASEÑAS GUARDADAS',
  'no_saved_credentials': 'No hay contraseñas guardadas.',
  'credential_service': 'Servicio',
  'credential_username': 'Usuario',
  'credential_notes': 'Notas',
  'hidden_password': 'Oculta',

  // New credential input messages
  'credential_enter_service': 'Introduce el nombre del servicio:',
  'credential_enter_username': 'Introduce el nombre de usuario:',
  'credential_enter_password': 'Introduce la contraseña:',
  'credential_enter_notes': 'Introduce notas (opcional):',

  // Credential creation result messages
  'credential_created': 'Credencial guardada correctamente.',
  'credential_creation_error': 'No se pudo guardar la credencial.',

  // Individual password viewing messages
  'view_password_option': 'Ver una contraseña',
  'back_to_credentials': 'Volver al menú del espacio de contraseñas',
  'enter_credential_number': 'Introduce el número de la credencial:',
  'credential_not_found': 'No se encontró la credencial.',
  'revealed_password': 'Contraseña',
  'press_enter_to_return': 'Pulsa Enter para volver.',

  // Credential editing messages
  'edit_password_prompt': '¿Quieres cambiar la contraseña? (S/N)',
  'edit_notes_prompt': '¿Quieres cambiar la descripción? (S/N)',
  'credential_enter_new_password': 'Introduce la nueva contraseña:',
  'credential_enter_new_notes': 'Introduce la nueva descripción:',
  'credential_updated': 'Credencial actualizada correctamente.',
  'credential_update_error': 'No se pudo actualizar la credencial.',

  // Credential deletion messages
  'confirm_credential_deletion':
      '¿Estás seguro de que quieres eliminar esta credencial? (S/N)',
  'credential_deleted': 'Credencial eliminada correctamente.',
  'credential_deletion_cancelled': 'Eliminación de credencial cancelada.',
  'credential_deletion_error': 'No se pudo eliminar la credencial.',

  // Password space deletion messages
  'confirm_vault_deletion':
      '¿Estás seguro de que quieres eliminar permanentemente tu espacio de contraseñas y todas las contraseñas guardadas? (S/N)',
  'vault_deletion_cancelled':
      'Eliminación del espacio de contraseñas cancelada.',
  'vault_deleted':
      'Tu espacio de contraseñas se ha eliminado correctamente. Ya puedes crear otro cuando quieras.',

  // Delete vault screen messages
  'delete_vault.title': 'Eliminar bóveda',
  'delete_vault.description':
      'Introduce tu contraseña maestra para eliminar permanentemente esta bóveda.',
  'delete_vault.password_prompt': 'Introduce tu contraseña maestra',
  'delete_vault.password_tooltip': 'Mostrar u ocultar la contraseña maestra.',
  'delete_vault.delete_button': 'Eliminar bóveda',
  'delete_vault.cancel_button': 'Volver al menú principal',
  'delete_vault.empty_password': 'Introduce tu contraseña maestra.',
  'delete_vault.incorrect_password':
      'Contraseña maestra incorrecta. Inténtalo de nuevo.',
  'delete_vault.general_error':
      'Se ha producido un error inesperado. Inténtalo de nuevo.',
  'delete_vault.persistence_error':
      'No se pudo eliminar la bóveda. Inténtalo de nuevo.',
  'delete_vault.service_error':
      'El servicio de la aplicación no está inicializado.',
  'delete_vault.success': 'Bóveda eliminada correctamente.',
  'delete_vault.confirmation_title': 'Confirmar eliminación de la bóveda',
  'delete_vault.confirmation_header': 'Advertencia: eliminación permanente',
  'delete_vault.confirmation_message':
      '¿Estás seguro de que quieres eliminar permanentemente esta bóveda y todas sus contraseñas guardadas?',
  'delete_vault.confirmation_yes': 'Sí',
  'delete_vault.confirmation_no': 'No',
  'delete_vault.warning_title': 'Eliminación permanente',
  'delete_vault.warning_description':
      'Esta operación no se puede deshacer. Asegúrate de entender las consecuencias antes de continuar.',
  'delete_vault.forgot_password_button':
      '¿Olvidaste la contraseña maestra? Eliminar confirmando el nombre',
  'delete_vault.force_title': 'Eliminar bóveda sin contraseña',
  'delete_vault.force_message':
      'Si olvidaste tu contraseña maestra, escribe el nombre exacto de la bóveda "{name}" para eliminarla permanentemente junto con todas sus credenciales.',
  'delete_vault.force_input_hint': 'Escribe el nombre exacto de la bóveda',
  'delete_vault.force_name_mismatch':
      'El nombre introducido no coincide con el nombre de la bóveda.',

  // Password space screen messages
  'vault.default_name': 'Bóveda predeterminada',
  'vault.title': 'Mi espacio de contraseñas',
  'vault.credentials_title': 'Credenciales guardadas',
  'vault.empty_message': 'Todavía no hay credenciales guardadas.',
  'vault.username': 'Usuario',
  'vault.notes': 'Descripción',
  'vault.add_button': 'Añadir credencial',
  'vault.edit_button': 'Editar credencial',
  'vault.delete_button': 'Eliminar credencial',
  'vault.view_password_button': 'Ver contraseña',
  'vault.back_button': 'Volver al menú principal',

  // Create credential screen messages
  'create_credential.title': 'Añadir credencial',
  'create_credential.description':
      'Introduce los datos de la credencial que quieres guardar.',
  'create_credential.service': 'Servicio',
  'create_credential.username': 'Usuario',
  'create_credential.password': 'Contraseña',
  'create_credential.notes': 'Descripción',
  'create_credential.service_prompt': 'Introduce el nombre del servicio',
  'create_credential.username_prompt': 'Introduce el nombre de usuario',
  'create_credential.password_prompt': 'Introduce la contraseña',
  'create_credential.notes_prompt': 'Introduce una descripción opcional',
  'create_credential.save_button': 'Guardar credencial',
  'create_credential.cancel_button': 'Cancelar',
  'create_credential.empty_fields':
      'Completa los campos de servicio, usuario y contraseña.',
  'create_credential.success': 'Credencial guardada correctamente.',
  'create_credential.service_error':
      'El servicio de la aplicación no está inicializado.',
  'create_credential.persistence_error':
      'No se pudo guardar la credencial. Inténtalo de nuevo.',

  // Edit credential screen messages
  'edit_credential.title': 'Editar credencial',
  'edit_credential.description':
      'Actualiza la información asociada a esta cuenta.',
  'edit_credential.password_prompt':
      'Déjalo vacío para conservar la contraseña actual.',
  'edit_credential.password_tooltip': 'Mostrar u ocultar contraseña.',
  'edit_credential.save_button': 'Guardar cambios',
  'edit_credential.success': 'Credencial actualizada correctamente.',
  'edit_credential.service_error':
      'El servicio de la aplicación no está inicializado.',
  'edit_credential.credential_error':
      'No se ha seleccionado ninguna credencial.',
  'edit_credential.persistence_error':
      'No se pudo actualizar la credencial. Inténtalo de nuevo.',

  // Credential password dialog
  'vault.password_dialog_title': 'Contraseña de la credencial',
  'vault.password_dialog_header': 'Contraseña guardada',

  // Credential deletion dialog
  'vault.delete_confirmation_title': 'Eliminar credencial',
  'vault.delete_confirmation_header':
      '¿Estás seguro de que quieres eliminar esta credencial?',
  'vault.delete_confirmation_content': 'Esta acción no se puede deshacer.',
  'vault.delete_success': 'Credencial eliminada correctamente.',
  'vault.delete_error':
      'No se pudo eliminar la credencial. Inténtalo de nuevo.',

  // Search, sort, and quick copy in vault
  'vault.search_hint': 'Buscar por servicio, usuario o descripción...',
  'vault.no_matches': 'Ninguna credencial coincide con tu búsqueda.',
  'vault.sort_newest': 'Más recientes',
  'vault.sort_az': 'Servicio (A-Z)',
  'vault.sort_za': 'Servicio (Z-A)',
  'vault.count_single': '1 credencial',
  'vault.count_plural': '{count} credenciales',
  'vault.count_filtered': '{shown} de {total} credenciales',
  'vault.copy_username_tooltip': 'Copiar usuario',
  'vault.copy_password_tooltip': 'Copiar contraseña (se borra en 30 s)',
  'vault.view_password_tooltip': 'Ver contraseña',
  'vault.username_copied': 'Usuario copiado al portapapeles.',
  'vault.reused_badge': 'Repetida',
  'vault.health_all_good': 'Todas tus contraseñas son fuertes y únicas.',
  'vault.health_banner_prefix': 'Salud de contraseñas:',
  'vault.health_warning_reused': '{count} repetidas',
  'vault.health_warning_weak': '{count} débiles',

  // Password strength indicator
  'password_strength.label': 'Fortaleza',
  'password_strength.weak': 'Débil',
  'password_strength.medium': 'Media',
  'password_strength.strong': 'Fuerte',

  // Configurable password generator dialog
  'generator.title': 'Generador de contraseñas',
  'generator.length': 'Longitud: {length}',
  'generator.uppercase': 'Mayúsculas (A-Z)',
  'generator.lowercase': 'Minúsculas (a-z)',
  'generator.digits': 'Números (0-9)',
  'generator.symbols': 'Símbolos (!@#\$...)',
  'generator.regenerate': 'Regenerar',
  'generator.use_password': 'Usar contraseña',

  // Encrypted vault backup export/import
  'backup.export_button': 'Exportar copia',
  'backup.import_button': 'Importar copia',
  'backup.browse_button': 'Examinar...',
  'backup.export_title': 'Exportar copia de seguridad cifrada',
  'backup.export_description':
      'Confirma tu contraseña maestra y elige dónde guardar la copia cifrada de "{name}". Tu contraseña maestra nunca se guarda en el archivo.',
  'backup.export_description_unlocked':
      'Elige dónde guardar la copia de seguridad cifrada de "{name}". Todas tus credenciales e imágenes permanecerán cifradas con AES-256-GCM y tu contraseña maestra nunca se guardará en el archivo.',
  'backup.master_password_label': 'Contraseña maestra',
  'backup.master_password_prompt':
      'Introduce la contraseña maestra para autorizar la exportación',
  'backup.empty_password': 'Introduce tu contraseña maestra.',
  'backup.incorrect_password':
      'Contraseña maestra incorrecta. Inténtalo de nuevo.',
  'backup.file_path_label': 'Ubicación del archivo de copia',
  'backup.file_path_hint': 'Elige la ubicación del archivo .pmvault.json',
  'backup.select_file_error': 'Selecciona un archivo de destino.',
  'backup.export_success': 'Copia cifrada guardada en: {path}',
  'backup.export_error': 'No se pudo exportar la copia cifrada.',
  'backup.import_title': 'Importar copia de seguridad cifrada',
  'backup.import_description':
      'Selecciona un archivo .pmvault.json exportado previamente para importarlo como una nueva bóveda.',
  'backup.import_path_hint': 'Elige un archivo de copia .pmvault.json',
  'backup.select_import_file_error':
      'Selecciona un archivo de copia para importar.',
  'backup.import_name_label': 'Nombre de la bóveda (opcional)',
  'backup.import_name_hint':
      'Déjalo vacío para conservar el nombre original de la copia',
  'backup.import_success': 'Bóveda "{name}" importada correctamente.',
  'backup.import_not_found':
      'No se encontró ningún archivo de copia en la ruta indicada.',
  'backup.import_invalid':
      'El archivo seleccionado no es una copia cifrada válida.',
  'backup.import_error': 'No se pudo importar la copia de la bóveda.',

  // Vault modular sections (Felink v0.4.0)
  'sections.overview': 'Inicio',
  'sections.credentials': 'Credenciales',
  'sections.images': 'Imágenes privadas',
  'sections.stego': 'Mensajes ocultos',
  'sections.backups': 'Copias cifradas',
  'sections.menu_tooltip': 'Abrir menú de secciones',
  'sections.back_to_overview': 'Inicio',
  'sections.overview_subtitle':
      'Elige un módulo de protección dentro de tu bóveda Felink.',
  'sections.credentials_desc':
      'Contraseñas cifradas, búsqueda al instante, generador y copia rápida.',
  'sections.images_desc':
      'Fotos privadas cifradas con AES-256-GCM invisibles sin tu clave maestra.',
  'sections.stego_desc':
      'Esconde mensajes secretos en píxeles PNG y descifra los que recibas.',
  'sections.backups_desc':
      'Exporta una copia .pmvault.json totalmente cifrada autorizada con tu clave maestra.',
  'sections.open_module': 'Abrir sección',
  'sections.coming_soon_hint':
      'Más módulos de Felink (documentos, diario privado, contactos) se unirán a este espacio en futuras versiones.',
  'sections.mascot_tooltip': '¡Toca a Felink! Protegiendo tus secretos.',
  'main.pillar_encryption': 'AES-256-GCM',
  'main.pillar_local': '100 % Local y Privado',
  'main.pillar_gpl': 'Software Libre GPLv3',
  'main.welcome_badge': 'CIBERSEGURIDAD PERSONAL',

  // Encrypted private images module
  'images.title': 'Imágenes privadas cifradas',
  'images.subtitle':
      'Cada foto y miniatura se cifra con AES-256-GCM usando la clave maestra de tu bóveda.',
  'images.import_button': 'Añadir imagen',
  'images.import_encrypted_button': 'Importar .flkimg',
  'images.search_hint': 'Buscar imágenes privadas por título o notas...',
  'images.empty_title': 'Todavía no hay imágenes cifradas',
  'images.empty_message':
      'Añade fotos personales o importa un archivo cifrado .flkimg. Todo se guarda cifrado en disco y solo es visible dentro de tu bóveda.',
  'images.no_matches': 'Ninguna imagen privada coincide con tu búsqueda.',
  'images.count_single': '1 imagen',
  'images.count_plural': '{count} imágenes',
  'images.count_filtered': '{shown} de {total} imágenes',
  'images.import_dialog_title': 'Cifrar y añadir imagen privada',
  'images.title_label': 'Título de la imagen',
  'images.title_hint': 'Ej. DNI, Foto familiar, Nota privada',
  'images.notes_label': 'Notas (opcional)',
  'images.notes_hint': 'Añade una descripción privada opcional',
  'images.strip_exif_label': 'Eliminar metadatos EXIF y ubicación GPS',
  'images.strip_exif_subtitle':
      'Recomendado: borra datos de cámara y coordenadas GPS antes de cifrar.',
  'images.viewer_prev_tooltip': 'Imagen anterior',
  'images.viewer_next_tooltip': 'Imagen siguiente',
  'images.empty_title_error': 'Introduce un título para la imagen.',
  'images.import_success': 'Imagen cifrada y guardada en tu bóveda.',
  'images.import_error':
      'No se pudo importar la imagen. Elige un archivo PNG, JPG o WebP válido.',
  'images.view_title': 'Visor de imagen cifrada',
  'images.edit_button': 'Editar datos',
  'images.export_button': 'Exportar cifrada (.flkimg)',
  'images.delete_button': 'Eliminar imagen',
  'images.stego_action': 'Ocultar mensaje',
  'images.stego_badge': 'Mensaje oculto',
  'images.export_confirm_title': 'Exportar imagen cifrada (.flkimg)',
  'images.export_confirm_message':
      'Esta imagen se cifrará con la clave maestra de tu bóveda en un archivo .flkimg que no podrá abrirse como foto fuera de Felink.',
  'images.export_passphrase_label': 'Clave secreta de cifrado',
  'images.export_passphrase_hint': 'Introduce una clave para proteger este archivo',
  'images.import_master_password_label': 'Clave maestra de la bóveda origen',
  'images.import_master_password_hint':
      'Contraseña maestra de la bóveda que cifró esta imagen',
  'images.import_flkimg_title': 'Importar imagen cifrada (.flkimg)',
  'images.import_flkimg_message':
      'Introduce la contraseña maestra de la bóveda que cifró esta imagen .flkimg para descifrarla y restaurarla en tu galería.',
  'images.import_flkimg_success':
      'Imagen cifrada descifrada y restaurada en tu galería privada.',
  'images.flkimg_wrong_passphrase':
      'Contraseña maestra incorrecta. Debe coincidir con la clave maestra de la bóveda que cifró esta imagen.',
  'images.flkimg_invalid':
      'El archivo seleccionado no es una imagen cifrada .flkimg válida.',
  'images.flkimg_empty_passphrase':
      'Introduce la contraseña maestra de la bóveda que cifró esta imagen.',
  'images.export_success':
      'Imagen cifrada .flkimg (protegida con la clave maestra de esta bóveda) guardada en: {path}',
  'images.export_error': 'No se pudo exportar el archivo cifrado.',
  'images.edit_title': 'Editar datos de la imagen',
  'images.update_success': 'Datos de la imagen actualizados.',
  'images.delete_confirm_title': 'Eliminar imagen cifrada',
  'images.delete_confirm_message':
      '¿Seguro que quieres eliminar permanentemente "{title}" de esta bóveda? Esta acción no se puede deshacer.',
  'images.delete_success': 'Imagen cifrada eliminada.',
  'images.delete_error': 'No se pudo eliminar la imagen.',

  // Pixel steganography module (Hidden Messages in Images)
  'stego.title': 'Mensajes ocultos',
  'stego.subtitle':
      'Elige cómo quieres proteger o descifrar tu mensaje secreto.',
  'stego.tab_hide': 'Ocultar en foto',
  'stego.tab_reveal': 'Leer de foto',
  'stego.source_label': 'Imagen portadora',
  'stego.pick_device_image': 'Desde dispositivo',
  'stego.pick_vault_image': 'Desde imágenes privadas',
  'stego.no_image_selected':
      'Elige una imagen para ocultar o leer un mensaje secreto.',
  'stego.capacity_label': 'Capacidad en píxeles: hasta {bytes} bytes ({dims})',
  'stego.usage_bytes': '{used} / {max} bytes usados',
  'stego.step_pick_image': 'Elige la imagen base',
  'stego.step_write_message': 'Escribe tu mensaje secreto',
  'stego.step_secret_key_optional': 'Protege con clave secreta (recomendado)',
  'stego.step_secret_key_required': 'Define una clave secreta',
  'stego.step_pick_png_inspect': 'Selecciona la imagen PNG a analizar',
  'stego.step_pick_flkmsg': 'Selecciona el archivo .flkmsg',
  'stego.step_enter_key': 'Introduce la clave secreta',
  'stego.security_badge_encrypted': 'Cifrado AES-256-GCM + PBKDF2 activado',
  'stego.security_badge_plain':
      'Solo oculto (sin clave) — añade una clave para cifrarlo de verdad',
  'stego.message_label': 'Mensaje secreto',
  'stego.message_hint': 'Escribe tu mensaje secreto aquí...',
  'stego.passphrase_label': 'Clave secreta (recomendada)',
  'stego.passphrase_hint':
      'Cifra el mensaje oculto con AES-256-GCM',
  'stego.passphrase_tooltip': 'Mostrar u ocultar la clave secreta.',
  'stego.png_warning':
      'Consejo: comparte siempre el PNG resultante como Archivo / Documento (no como foto comprimida) en WhatsApp o Telegram para conservar los píxeles intactos.',
  'stego.embed_and_export': 'Ocultar y exportar PNG',
  'stego.embed_and_save_vault': 'Ocultar y guardar en bóveda',
  'stego.embed_export_success':
      'Mensaje oculto incrustado y exportado en PNG en: {path}',
  'stego.embed_vault_success':
      'Mensaje oculto incrustado y cifrado en tus Imágenes privadas.',
  'stego.reveal_pick_label': 'Imagen a inspeccionar (.png)',
  'stego.reveal_button': 'Descifrar mensaje oculto',
  'stego.detected_plain':
      'Se detectó un mensaje oculto de Felink (sin clave adicional).',
  'stego.detected_encrypted':
      'Se detectó un mensaje oculto cifrado de Felink. Introduce la clave secreta para leerlo.',
  'stego.not_detected':
      'No se detectó ningún mensaje oculto de Felink en esta imagen.',
  'stego.revealed_label': 'Mensaje secreto recuperado',
  'stego.copy_message': 'Copiar mensaje',
  'stego.clear_result': 'Limpiar',
  'stego.generate_key_tooltip': 'Generar clave secreta fuerte',
  'stego.copy_key_tooltip': 'Copiar clave secreta (se borra en 30 s)',
  'stego.key_copied':
      'Clave secreta copiada al portapapeles (se borra en 30 s).',
  'stego.integrity_verified':
      'Integridad verificada: el mensaje oculto está intacto y legible en el PNG generado.',
  'stego.message_copied': 'Mensaje oculto copiado (se borra en 30 s).',
  'stego.error_empty_message': 'Escribe un mensaje para ocultar.',
  'stego.error_no_image': 'Selecciona primero una imagen.',
  'stego.error_too_large':
      'El mensaje es demasiado largo para esta imagen. Elige una imagen más grande o acorta el mensaje.',
  'stego.error_passphrase_required':
      'Este mensaje oculto está cifrado. Introduce la clave secreta.',
  'stego.error_wrong_passphrase':
      'Clave secreta incorrecta. No se pudo descifrar el mensaje oculto.',
  'stego.error_no_message_found':
      'No se encontró ningún mensaje oculto de Felink en esta imagen.',
  'stego.error_corrupted':
      'Los datos del mensaje oculto están dañados (puede que la imagen fuera recomprimida a JPEG).',
  'stego.error_generic': 'No se pudo procesar la imagen.',
  'stego.choose_vault_image_title': 'Seleccionar imagen privada de la bóveda',
  'stego.no_vault_images': 'Todavía no hay imágenes privadas en esta bóveda.',
  'stego.mode_file': 'Archivo secreto (.flkmsg)',
  'stego.mode_file_desc':
      'Crea o abre un archivo de texto cifrado con clave.',
  'stego.mode_pixels': 'Texto en imagen (PNG)',
  'stego.mode_pixels_desc':
      'Esconde o lee texto dentro de los píxeles de una foto PNG.',
  'stego.file_create_tab': 'Crear archivo',
  'stego.file_read_tab': 'Abrir archivo',
  'stego.file_create_desc':
      'Cifra un mensaje de texto secreto con AES-256-GCM en un archivo portátil .flkmsg que solo puede leerse dentro de Felink.',
  'stego.file_export_button': 'Cifrar y exportar .flkmsg',
  'stego.file_export_success': 'Archivo de mensaje cifrado guardado en: {path}',
  'stego.file_import_button': 'Importar archivo .flkmsg',
  'stego.file_decrypt_button': 'Descifrar mensaje',
  'stego.file_selected_label': 'Archivo seleccionado: {name}',
  'stego.file_no_file':
      'Selecciona un archivo cifrado .flkmsg para leer su mensaje.',
  'stego.file_invalid':
      'El archivo seleccionado no es un archivo .flkmsg válido de Felink.',
  'stego.file_wrong_passphrase':
      'Clave secreta incorrecta. No se pudo descifrar el archivo .flkmsg.',
  'stego.file_empty_passphrase':
      'Introduce una clave secreta para cifrar o descifrar el archivo.',

  // Vault bottom footer bar & exit confirmation (Felink v0.4.0)
  'footer.home': 'Inicio',
  'footer.export': 'Exportar bóveda',
  'footer.edit': 'Editar bóveda',
  'footer.exit': 'Menú principal',
  'vault.exit_confirm_title': 'Salir de la bóveda',
  'vault.exit_confirm_message':
      '¿Quieres salir de tu bóveda hacia el menú principal?',
  'vault.exit_confirm_yes': 'Sí',
  'vault.exit_confirm_no': 'No',

  // Kitten vault avatars, splash screen, and floating bubble login (Felink v0.4.0)
  'avatar.picker_label': 'Elige el gatito avatar de tu bóveda',
  'avatar.shield': 'Guardián',
  'avatar.key': 'Llave Dorada',
  'avatar.cyber': 'Cyber Cool',
  'avatar.hero': 'Super Felink',
  'avatar.detective': 'Detective',
  'avatar.hacker': 'Gato Tech',
  'avatar.king': 'Rey Bóveda',
  'avatar.cloud': 'Nube Segura',
  'splash.tagline': 'Tus secretos, bajo su protección.',
  'splash.loading': 'Preparando tus bóvedas cifradas...',
  'main.replay_splash': 'Ver Splash',
  'main.bubbles_hint':
      'Toca una bóveda flotante para seleccionarla (doble toque para abrir).',
  'main.selected_badge': 'Seleccionada',
  'main.empty_bubble_title': 'Todavía no hay bóvedas flotando',
  'main.empty_bubble_subtitle':
      '¡Crea tu primera bóveda cifrada de Felink y elige tu gatito guardián!',
};
