/// Complete English message catalog migrated from `messages_en.properties`.
const Map<String, String> englishMessages = {
  // General application messages
  'welcome': 'Welcome to Password Manager!',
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
  'main.title': 'Password Manager',
  'main.subtitle': 'Securely manage your passwords and credentials.',
  'main.welcome': 'Welcome to Password Manager',
  'main.vaults_title': 'Your Vaults',
  'main.create_button': 'Create Vault',
  'main.unlock_button': 'Open Vault',
  'main.edit_button': 'Edit Vault',
  'main.delete_button': 'Delete Vault',
  'main.language_prompt': 'Language',
  'main.vault_found': 'Select a vault to open, edit, or delete, or create a new one.',
  'main.vault_not_found': 'No vaults found. Create a new vault to get started.',
  'main.footer': 'Password Manager  |  v0.3.0',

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
};

/// Complete Spanish message catalog migrated from `messages_es.properties`.
const Map<String, String> spanishMessages = {
  // General application messages
  'welcome': '¡Bienvenido a Password Manager!',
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
  'main.title': 'Gestor de contraseñas',
  'main.subtitle':
      'Gestiona tus contraseñas y credenciales de forma segura.',
  'main.welcome': 'Bienvenido a Gestor de contraseñas',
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
  'main.footer': 'Gestor de contraseñas  |  v0.3.0',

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
};
