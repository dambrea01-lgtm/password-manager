import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';

import 'package:flutter/material.dart';
import 'package:password_manager/application/services/master_password_service.dart';
import 'package:password_manager/application/services/vault_scope.dart';
import 'package:password_manager/domain/entities/vault_image.dart';
import 'package:password_manager/infrastructure/persistence/file_permissions.dart';
import 'package:password_manager/infrastructure/security/encrypted_file_codec.dart';
import 'package:password_manager/infrastructure/security/pixel_steganography_service.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/security/secure_clipboard_service.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/felink_mascot.dart';
import 'package:password_manager/presentation/widgets/image_file_picker.dart';
import 'package:password_manager/presentation/widgets/password_generator_dialog.dart';
import 'package:password_manager/presentation/widgets/password_text_field.dart';

/// Supported privacy channels within the Hidden Messages module.
enum _HiddenTextChannel {
  encryptedFile,
  imagePixels,
}

/// Direction of the operation inside the selected channel.
enum _ActionDirection {
  create,
  read,
}

/// Hidden messages workspace inside an unlocked Felink vault.
///
/// Organizes secret messaging into two clearly color-coded channels with
/// numbered step cards and full text wrapping (zero truncated labels on small
/// screens):
/// 1. **Text in Image (PNG — Tech Blue):** embed secret text inside lossless
///    PNG RGB least-significant bits (with recommended PBKDF2 + AES-256-GCM
///    encryption) and inspect/decrypt received PNG images.
/// 2. **Secret File (`.flkmsg` — Felink Orange):** encrypt text into a
///    portable AES-256-GCM `.flkmsg` file or open and decrypt received files.
class SteganographySection extends StatefulWidget {
  /// Creates a [SteganographySection].
  const SteganographySection({
    super.key,
    required this.vaultScope,
    required this.steganographyService,
    required this.encryptedFileCodec,
    required this.messageProvider,
    required this.imageFilePicker,
    required this.clipboardService,
    required this.defaultExportDirectory,
    required this.onVaultImagesChanged,
    this.masterPasswordService,
    this.initialCoverBytes,
    this.initialCoverName,
  });

  /// Active unlocked vault scope used to read/save private gallery images.
  final VaultScope vaultScope;

  /// Service that embeds and extracts hidden messages from PNG pixels.
  final PixelSteganographyService steganographyService;

  /// Codec that encrypts and decrypts portable `.flkmsg` files.
  final FelinkEncryptedFileCodec encryptedFileCodec;

  /// Optional password service powering the integrated strong-key generator.
  final MasterPasswordService? masterPasswordService;

  /// Localized string provider for EN/ES labels and errors.
  final MessageProvider messageProvider;

  /// Platform-abstracted file picker for images and `.flkmsg` files.
  final ImageFilePicker imageFilePicker;

  /// Auto-clearing clipboard service for copying recovered secrets.
  final SecureClipboardService clipboardService;

  /// Default directory suggested when exporting PNG or `.flkmsg` files.
  final String defaultExportDirectory;

  /// Callback notified when a stego PNG is saved into Private Images.
  final VoidCallback onVaultImagesChanged;

  /// Optional pre-loaded cover image bytes forwarded from Private Images.
  final Uint8List? initialCoverBytes;

  /// Original file name of [initialCoverBytes], if provided.
  final String? initialCoverName;

  @override
  State<SteganographySection> createState() => _SteganographySectionState();
}

class _SteganographySectionState extends State<SteganographySection> {
  // Visual accent colors for clear distinction between channels and actions.
  static const Color _pixelAccent = AppTheme.primaryBlue;
  static const Color _pixelSoftBg = Color(0xFFEFF6FF);
  static const Color _pixelBorder = Color(0xFFBFDBFE);
  static const Color _revealTeal = Color(0xFF0D9488);

  static const Color _fileAccent = AppTheme.accentOrange;
  static const Color _fileSoftBg = Color(0xFFFFF7ED);
  static const Color _fileBorder = Color(0xFFFED7AA);
  static const Color _decryptIndigo = Color(0xFF4F46E5);

  // Channel & action switches.
  _HiddenTextChannel _channel = _HiddenTextChannel.imagePixels;
  _ActionDirection _direction = _ActionDirection.create;

  // Encrypted .flkmsg file controllers/state.
  final TextEditingController _fileMessageController = TextEditingController();
  final TextEditingController _fileCreatePassphraseController =
      TextEditingController();
  final TextEditingController _fileReadPassphraseController =
      TextEditingController();
  String? _loadedFlkmsgRaw;
  String? _loadedFlkmsgName;
  String? _decryptedFileMessage;
  bool _isWorkingFile = false;
  String? _fileError;

  // Image pixel steganography controllers/state.
  final TextEditingController _pixelMessageController = TextEditingController();
  final TextEditingController _hidePassphraseController =
      TextEditingController();
  final TextEditingController _revealPassphraseController =
      TextEditingController();

  Uint8List? _coverBytes;
  String? _coverName;
  int _coverWidth = 0;
  int _coverHeight = 0;
  bool _isEmbedding = false;
  bool _lastEmbedVerified = false;
  String? _hideStatusError;

  Uint8List? _inspectBytes;
  String? _inspectName;
  StegoInspectionResult? _inspection;
  String? _revealedMessage;
  bool _isRevealing = false;
  String? _revealStatusError;

  @override
  void initState() {
    super.initState();
    if (widget.initialCoverBytes != null && widget.initialCoverName != null) {
      _channel = _HiddenTextChannel.imagePixels;
      _direction = _ActionDirection.create;
      _setCoverImage(widget.initialCoverBytes!, widget.initialCoverName!);
    }
  }

  @override
  void didUpdateWidget(covariant SteganographySection oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.initialCoverBytes != null &&
        widget.initialCoverBytes != oldWidget.initialCoverBytes &&
        widget.initialCoverName != null) {
      _channel = _HiddenTextChannel.imagePixels;
      _direction = _ActionDirection.create;
      _setCoverImage(widget.initialCoverBytes!, widget.initialCoverName!);
    }
  }

  @override
  void dispose() {
    // Clear sensitive input controllers before releasing them.
    _fileMessageController.clear();
    _fileCreatePassphraseController.clear();
    _fileReadPassphraseController.clear();
    _pixelMessageController.clear();
    _hidePassphraseController.clear();
    _revealPassphraseController.clear();
    _fileMessageController.dispose();
    _fileCreatePassphraseController.dispose();
    _fileReadPassphraseController.dispose();
    _pixelMessageController.dispose();
    _hidePassphraseController.dispose();
    _revealPassphraseController.dispose();
    super.dispose();
  }

  // ---------------------------------------------------------------------------
  // Channel A: Encrypted .flkmsg secret text file operations
  // ---------------------------------------------------------------------------

  Future<void> _handleExportEncryptedTextFile() async {
    final MessageProvider messages = widget.messageProvider;
    final String text = _fileMessageController.text;
    final String passphrase = _fileCreatePassphraseController.text;

    if (text.trim().isEmpty) {
      setState(
        () => _fileError = messages.getMessage('stego.error_empty_message'),
      );
      return;
    }
    if (passphrase.trim().isEmpty) {
      setState(
        () => _fileError = messages.getMessage('stego.file_empty_passphrase'),
      );
      return;
    }

    setState(() {
      _isWorkingFile = true;
      _fileError = null;
    });

    try {
      final String? savePath = await widget.imageFilePicker.pickImageSavePath(
        suggestedFileName: 'felink-secret.flkmsg',
        extension: 'flkmsg',
        initialDirectory: widget.defaultExportDirectory,
      );
      if (savePath == null || !mounted) {
        return;
      }

      final String encryptedEnvelope =
          await widget.encryptedFileCodec.encodeEncryptedMessage(
        message: text,
        passphrase: passphrase,
      );

      final File outFile = File(savePath);
      await outFile.absolute.parent.create(recursive: true);
      await outFile.writeAsString(encryptedEnvelope, flush: true);
      await FilePermissions.restrictToOwner(outFile);

      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            messages
                .getMessage('stego.file_export_success')
                .replaceAll('{path}', outFile.path),
          ),
          backgroundColor: AppTheme.successGreen,
        ),
      );
    } on EncryptedFileException catch (error) {
      if (!mounted) return;
      setState(() => _fileError = _localizeFileError(error.code));
    } catch (_) {
      if (!mounted) return;
      setState(() => _fileError = messages.getMessage('stego.error_generic'));
    } finally {
      if (mounted) {
        setState(() => _isWorkingFile = false);
      }
    }
  }

  Future<void> _handleImportFlkmsgFile() async {
    final MessageProvider messages = widget.messageProvider;
    final PickedImageFile? picked =
        await widget.imageFilePicker.pickCustomFileToOpen(
      label: 'Felink Encrypted Message (*.flkmsg)',
      extensions: const <String>['flkmsg'],
    );
    if (picked == null || !mounted) return;

    final String raw = utf8.decode(picked.bytes, allowMalformed: true);
    if (!widget.encryptedFileCodec.hasValidEnvelope(
      raw,
      expectedFormatTag: FelinkEncryptedFileCodec.messageFormatTag,
    )) {
      setState(() {
        _loadedFlkmsgRaw = null;
        _loadedFlkmsgName = null;
        _decryptedFileMessage = null;
        _fileError = messages.getMessage('stego.file_invalid');
      });
      return;
    }

    setState(() {
      _loadedFlkmsgRaw = raw;
      _loadedFlkmsgName = picked.fileName;
      _decryptedFileMessage = null;
      _fileError = null;
    });
  }

  Future<void> _handleDecryptFlkmsgFile() async {
    final MessageProvider messages = widget.messageProvider;
    final String? raw = _loadedFlkmsgRaw;
    if (raw == null) {
      setState(() => _fileError = messages.getMessage('stego.file_no_file'));
      return;
    }

    final String passphrase = _fileReadPassphraseController.text;
    if (passphrase.trim().isEmpty) {
      setState(
        () => _fileError = messages.getMessage('stego.file_empty_passphrase'),
      );
      return;
    }

    setState(() {
      _isWorkingFile = true;
      _fileError = null;
      _decryptedFileMessage = null;
    });

    try {
      final DecodedFelinkMessageFile decoded =
          await widget.encryptedFileCodec.decodeEncryptedMessage(
        rawContent: raw,
        passphrase: passphrase,
      );
      if (!mounted) return;
      setState(() {
        _decryptedFileMessage = decoded.message;
      });
    } on EncryptedFileException catch (error) {
      if (!mounted) return;
      setState(() => _fileError = _localizeFileError(error.code));
    } catch (_) {
      if (!mounted) return;
      setState(() => _fileError = messages.getMessage('stego.file_invalid'));
    } finally {
      if (mounted) {
        setState(() => _isWorkingFile = false);
      }
    }
  }

  String _localizeFileError(String code) {
    final MessageProvider m = widget.messageProvider;
    switch (code) {
      case 'empty_message':
        return m.getMessage('stego.error_empty_message');
      case 'empty_passphrase':
        return m.getMessage('stego.file_empty_passphrase');
      case 'wrong_passphrase':
        return m.getMessage('stego.file_wrong_passphrase');
      default:
        return m.getMessage('stego.file_invalid');
    }
  }

  // ---------------------------------------------------------------------------
  // Channel B: Image pixel steganography operations
  // ---------------------------------------------------------------------------

  void _setCoverImage(Uint8List bytes, String name) {
    try {
      final StegoInspectionResult info =
          widget.steganographyService.inspectImage(bytes);
      setState(() {
        _coverBytes = bytes;
        _coverName = name;
        _coverWidth = info.imageWidth;
        _coverHeight = info.imageHeight;
        _hideStatusError = null;
      });
    } on SteganographyException catch (error) {
      setState(() {
        _hideStatusError = _localizeStegoError(error.code);
      });
    }
  }

  void _setInspectImage(Uint8List bytes, String name) {
    try {
      final StegoInspectionResult info =
          widget.steganographyService.inspectImage(bytes);
      setState(() {
        _inspectBytes = bytes;
        _inspectName = name;
        _inspection = info;
        _revealedMessage = null;
        _revealStatusError = null;
      });
    } on SteganographyException catch (error) {
      setState(() {
        _inspectBytes = null;
        _inspectName = null;
        _inspection = null;
        _revealedMessage = null;
        _revealStatusError = _localizeStegoError(error.code);
      });
    }
  }

  Future<void> _pickImageFromDevice({required bool forReveal}) async {
    final PickedImageFile? picked =
        await widget.imageFilePicker.pickImageToOpen(pngOnly: forReveal);
    if (picked == null || !mounted) {
      return;
    }
    if (forReveal) {
      _setInspectImage(picked.bytes, picked.fileName);
    } else {
      _setCoverImage(picked.bytes, picked.fileName);
    }
  }

  Future<void> _pickImageFromVault({required bool forReveal}) async {
    final MessageProvider messages = widget.messageProvider;
    final List<VaultImage> images =
        await widget.vaultScope.findAllVaultImages.execute();
    if (!mounted) return;

    if (images.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(messages.getMessage('stego.no_vault_images')),
          backgroundColor: AppTheme.navyText,
        ),
      );
      return;
    }

    final VaultImage? chosen = await showDialog<VaultImage>(
      context: context,
      builder: (BuildContext ctx) => AlertDialog(
        title: Text(
          messages.getMessage('stego.choose_vault_image_title'),
          style: const TextStyle(
            fontSize: 17,
            fontWeight: FontWeight.bold,
            color: AppTheme.navyText,
          ),
        ),
        content: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 420, maxHeight: 340),
          child: SizedBox(
            width: double.maxFinite,
            child: ListView.separated(
              shrinkWrap: true,
              itemCount: images.length,
              separatorBuilder: (_, _) => const Divider(height: 1),
              itemBuilder: (_, index) {
                final VaultImage item = images[index];
                return ListTile(
                  key: Key('stego_vault_option_${item.id}'),
                  leading: const Icon(
                    Icons.photo_outlined,
                    color: AppTheme.primaryBlue,
                  ),
                  title: Text(item.title),
                  subtitle: Text('${item.width}×${item.height}'),
                  onTap: () => Navigator.of(ctx).pop(item),
                );
              },
            ),
          ),
        ),
        actions: [
          OutlinedButton(
            onPressed: () => Navigator.of(ctx).pop(null),
            child: Text(messages.getMessage('common.cancel')),
          ),
        ],
      ),
    );

    if (chosen == null || !mounted) return;

    final Uint8List? bytes =
        await widget.vaultScope.loadVaultImageBytes.loadFull(chosen.id);
    if (bytes == null || !mounted) return;

    if (forReveal) {
      _setInspectImage(bytes, chosen.originalFileName);
    } else {
      _setCoverImage(bytes, chosen.originalFileName);
    }
  }

  Future<void> _handleEmbed({required bool saveToVault}) async {
    final MessageProvider messages = widget.messageProvider;

    if (_coverBytes == null) {
      setState(() {
        _hideStatusError = messages.getMessage('stego.error_no_image');
      });
      return;
    }

    final String message = _pixelMessageController.text;
    if (message.isEmpty) {
      setState(() {
        _hideStatusError = messages.getMessage('stego.error_empty_message');
      });
      return;
    }

    setState(() {
      _isEmbedding = true;
      _hideStatusError = null;
      _lastEmbedVerified = false;
    });

    try {
      final String passphrase = _hidePassphraseController.text;
      final bool expectedEncrypted = passphrase.trim().isNotEmpty;
      final Uint8List stegoPng =
          await widget.steganographyService.embedMessage(
        sourceImageBytes: _coverBytes!,
        message: message,
        passphrase: expectedEncrypted ? passphrase : null,
      );

      // Post-embed integrity check: re-inspect the generated PNG bytes to
      // guarantee the FLK1 header and CRC-32 checksum are intact before saving.
      final StegoInspectionResult verification =
          widget.steganographyService.inspectImage(stegoPng);
      if (!verification.hasMessage ||
          verification.isEncrypted != expectedEncrypted) {
        throw const SteganographyException(
          'corrupted_payload',
          'Post-embed integrity verification failed.',
        );
      }

      final String baseName = _stripExtension(_coverName ?? 'felink_secret');
      final String suggestedName = '${baseName}_felink.png';

      if (saveToVault) {
        await widget.vaultScope.importVaultImage.execute(
          title: '$baseName (Felink PNG)',
          originalFileName: suggestedName,
          imageBytes: stegoPng,
          hasHiddenMessage: true,
        );
        widget.onVaultImagesChanged();
        if (!mounted) return;
        setState(() => _lastEmbedVerified = true);
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(messages.getMessage('stego.embed_vault_success')),
            backgroundColor: AppTheme.successGreen,
          ),
        );
      } else {
        final String? savePath = await widget.imageFilePicker.pickImageSavePath(
          suggestedFileName: suggestedName,
          extension: 'png',
          initialDirectory: widget.defaultExportDirectory,
        );
        if (savePath == null || !mounted) {
          return;
        }
        final File outFile = File(savePath);
        await outFile.absolute.parent.create(recursive: true);
        await outFile.writeAsBytes(stegoPng, flush: true);

        if (!mounted) return;
        setState(() => _lastEmbedVerified = true);
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(
              messages
                  .getMessage('stego.embed_export_success')
                  .replaceAll('{path}', outFile.path),
            ),
            backgroundColor: AppTheme.successGreen,
          ),
        );
      }
    } on SteganographyException catch (error) {
      if (!mounted) return;
      setState(() {
        _hideStatusError = _localizeStegoError(error.code);
      });
    } catch (_) {
      if (!mounted) return;
      setState(() {
        _hideStatusError = messages.getMessage('stego.error_generic');
      });
    } finally {
      if (mounted) {
        setState(() {
          _isEmbedding = false;
        });
      }
    }
  }

  Future<void> _handleReveal() async {
    final MessageProvider messages = widget.messageProvider;

    if (_inspectBytes == null) {
      setState(() {
        _revealStatusError = messages.getMessage('stego.error_no_image');
      });
      return;
    }

    setState(() {
      _isRevealing = true;
      _revealStatusError = null;
      _revealedMessage = null;
    });

    try {
      final String passphrase = _revealPassphraseController.text;
      final String extracted =
          await widget.steganographyService.extractMessage(
        imageBytes: _inspectBytes!,
        passphrase: passphrase.trim().isEmpty ? null : passphrase,
      );

      if (!mounted) return;
      setState(() {
        _revealedMessage = extracted;
      });
    } on SteganographyException catch (error) {
      if (!mounted) return;
      setState(() {
        _revealStatusError = _localizeStegoError(error.code);
      });
    } catch (_) {
      if (!mounted) return;
      setState(() {
        _revealStatusError = messages.getMessage('stego.error_generic');
      });
    } finally {
      if (mounted) {
        setState(() {
          _isRevealing = false;
        });
      }
    }
  }

  Future<void> _copySensitiveMessage(String? text) async {
    if (text == null || text.isEmpty) return;
    await widget.clipboardService.copySensitiveText(text);
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(widget.messageProvider.getMessage('stego.message_copied')),
        duration: const Duration(seconds: 3),
      ),
    );
  }

  Future<void> _generateSecretKeyInto(TextEditingController controller) async {
    final MasterPasswordService? service = widget.masterPasswordService;
    if (service == null) return;

    final String? generated = await showPasswordGeneratorDialog(
      context: context,
      masterPasswordService: service,
      messageProvider: widget.messageProvider,
    );
    if (generated != null && mounted) {
      setState(() {
        controller.text = generated;
        _lastEmbedVerified = false;
      });
    }
  }

  Future<void> _copySecretKeyFrom(TextEditingController controller) async {
    final String key = controller.text.trim();
    if (key.isEmpty) return;
    await widget.clipboardService.copySensitiveText(key);
    if (!mounted) return;
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(widget.messageProvider.getMessage('stego.key_copied')),
        duration: const Duration(seconds: 3),
      ),
    );
  }

  void _clearDecryptedFileResult() {
    _fileReadPassphraseController.clear();
    setState(() {
      _decryptedFileMessage = null;
      _fileError = null;
    });
  }

  void _clearRevealedPixelResult() {
    _revealPassphraseController.clear();
    setState(() {
      _revealedMessage = null;
      _revealStatusError = null;
    });
  }

  String _localizeStegoError(String code) {
    final MessageProvider m = widget.messageProvider;
    switch (code) {
      case 'empty_message':
        return m.getMessage('stego.error_empty_message');
      case 'message_too_large':
        return m.getMessage('stego.error_too_large');
      case 'passphrase_required':
        return m.getMessage('stego.error_passphrase_required');
      case 'wrong_passphrase':
        return m.getMessage('stego.error_wrong_passphrase');
      case 'no_message_found':
        return m.getMessage('stego.error_no_message_found');
      case 'corrupted_payload':
        return m.getMessage('stego.error_corrupted');
      default:
        return m.getMessage('stego.error_generic');
    }
  }

  static String _stripExtension(String name) {
    final int dot = name.lastIndexOf('.');
    return dot > 0 ? name.substring(0, dot) : name;
  }

  // ---------------------------------------------------------------------------
  // Build: Vibrant, responsive, zero-truncation workspace
  // ---------------------------------------------------------------------------

  @override
  Widget build(BuildContext context) {
    final MessageProvider messages = widget.messageProvider;
    final bool isPixels = _channel == _HiddenTextChannel.imagePixels;
    final Color activeChannelColor = isPixels ? _pixelAccent : _fileAccent;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 900),
          child: Container(
            width: double.infinity,
            padding: const EdgeInsets.all(18),
            decoration: BoxDecoration(
              color: AppTheme.surface,
              borderRadius: BorderRadius.circular(18),
              border: Border.all(color: AppTheme.border),
              boxShadow: [
                BoxShadow(
                  color: AppTheme.navyText.withValues(alpha: 0.05),
                  blurRadius: 12,
                  offset: const Offset(0, 4),
                ),
              ],
            ),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              mainAxisSize: MainAxisSize.min,
              children: [
                // Header banner with articulated Felink detective mascot.
                Row(
                  crossAxisAlignment: CrossAxisAlignment.center,
                  children: [
                    FelinkMascot(
                      pose: FelinkMascotPose.stego,
                      size: 60,
                      showBackdrop: false,
                      tooltip: messages.getMessage('sections.mascot_tooltip'),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            messages.getMessage('stego.title'),
                            style: const TextStyle(
                              fontSize: 18.5,
                              fontWeight: FontWeight.w800,
                              color: AppTheme.navyText,
                            ),
                          ),
                          const SizedBox(height: 3),
                          Text(
                            messages.getMessage('stego.subtitle'),
                            style: const TextStyle(
                              fontSize: 13,
                              color: AppTheme.secondaryText,
                              height: 1.35,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 16),

                // Responsive Channel Selector (stacks cleanly on narrow screens
                // so zero words are ever truncated).
                LayoutBuilder(
                  builder: (context, constraints) {
                    final Widget pixelsCard = _buildChannelCard(
                      cardKey: const Key('stego_channel_pixels'),
                      selected: isPixels,
                      accentColor: _pixelAccent,
                      softBg: _pixelSoftBg,
                      borderColor: _pixelBorder,
                      icon: Icons.auto_fix_high_rounded,
                      title: messages.getMessage('stego.mode_pixels'),
                      subtitle: messages.getMessage('stego.mode_pixels_desc'),
                      onTap: () => setState(() {
                        _channel = _HiddenTextChannel.imagePixels;
                      }),
                    );

                    final Widget fileCard = _buildChannelCard(
                      cardKey: const Key('stego_channel_file'),
                      selected: !isPixels,
                      accentColor: _fileAccent,
                      softBg: _fileSoftBg,
                      borderColor: _fileBorder,
                      icon: Icons.enhanced_encryption_rounded,
                      title: messages.getMessage('stego.mode_file'),
                      subtitle: messages.getMessage('stego.mode_file_desc'),
                      onTap: () => setState(() {
                        _channel = _HiddenTextChannel.encryptedFile;
                      }),
                    );

                    if (constraints.maxWidth >= 500) {
                      return IntrinsicHeight(
                        child: Row(
                          crossAxisAlignment: CrossAxisAlignment.stretch,
                          children: [
                            Expanded(child: pixelsCard),
                            const SizedBox(width: 12),
                            Expanded(child: fileCard),
                          ],
                        ),
                      );
                    }

                    return Column(
                      crossAxisAlignment: CrossAxisAlignment.stretch,
                      children: [
                        pixelsCard,
                        const SizedBox(height: 10),
                        fileCard,
                      ],
                    );
                  },
                ),
                const SizedBox(height: 14),

                // Color-coded Action Switcher (full wrapping, zero ellipsis).
                Container(
                  key: const Key('stego_mode_selector'),
                  padding: const EdgeInsets.all(5),
                  decoration: BoxDecoration(
                    color: AppTheme.background,
                    borderRadius: BorderRadius.circular(14),
                    border: Border.all(
                      color: activeChannelColor.withValues(alpha: 0.25),
                    ),
                  ),
                  child: Row(
                    children: [
                      Expanded(
                        child: _buildDirectionButton(
                          buttonKey: const Key('stego_action_create'),
                          direction: _ActionDirection.create,
                          activeColor: isPixels ? _pixelAccent : _fileAccent,
                          icon: isPixels
                              ? Icons.visibility_off_rounded
                              : Icons.note_add_rounded,
                          label: isPixels
                              ? messages.getMessage('stego.tab_hide')
                              : messages.getMessage('stego.file_create_tab'),
                        ),
                      ),
                      const SizedBox(width: 6),
                      Expanded(
                        child: _buildDirectionButton(
                          buttonKey: const Key('stego_action_read'),
                          direction: _ActionDirection.read,
                          activeColor: isPixels ? _revealTeal : _decryptIndigo,
                          icon: isPixels
                              ? Icons.manage_search_rounded
                              : Icons.lock_open_rounded,
                          label: isPixels
                              ? messages.getMessage('stego.tab_reveal')
                              : messages.getMessage('stego.file_read_tab'),
                        ),
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: 16),

                // Active workflow body with smooth transition.
                AnimatedSwitcher(
                  duration: const Duration(milliseconds: 200),
                  child: KeyedSubtree(
                    key: ValueKey<String>('${_channel.name}_${_direction.name}'),
                    child: isPixels
                        ? (_direction == _ActionDirection.create
                            ? _buildHideInPixelsForm(messages)
                            : _buildRevealFromPixelsForm(messages))
                        : (_direction == _ActionDirection.create
                            ? _buildCreateEncryptedFileForm(messages)
                            : _buildReadEncryptedFileForm(messages)),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  /// Rich, color-coded channel card displaying full wrapped title & subtitle.
  Widget _buildChannelCard({
    required Key cardKey,
    required bool selected,
    required Color accentColor,
    required Color softBg,
    required Color borderColor,
    required IconData icon,
    required String title,
    required String subtitle,
    required VoidCallback onTap,
  }) {
    return Material(
      color: selected ? softBg : AppTheme.background,
      borderRadius: BorderRadius.circular(14),
      child: InkWell(
        key: cardKey,
        borderRadius: BorderRadius.circular(14),
        onTap: onTap,
        child: AnimatedContainer(
          duration: const Duration(milliseconds: 180),
          padding: const EdgeInsets.all(13),
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(14),
            border: Border.all(
              color: selected ? accentColor : AppTheme.border,
              width: selected ? 1.8 : 1.0,
            ),
            boxShadow: selected
                ? [
                    BoxShadow(
                      color: accentColor.withValues(alpha: 0.12),
                      blurRadius: 10,
                      offset: const Offset(0, 3),
                    ),
                  ]
                : null,
          ),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Container(
                padding: const EdgeInsets.all(9),
                decoration: BoxDecoration(
                  color: selected ? accentColor : borderColor.withValues(alpha: 0.45),
                  borderRadius: BorderRadius.circular(11),
                ),
                child: Icon(
                  icon,
                  size: 20,
                  color: selected ? Colors.white : accentColor,
                ),
              ),
              const SizedBox(width: 11),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        Expanded(
                          child: Text(
                            title,
                            softWrap: true,
                            style: TextStyle(
                              fontSize: 14,
                              fontWeight: FontWeight.w800,
                              color: selected ? accentColor : AppTheme.navyText,
                            ),
                          ),
                        ),
                        if (selected)
                          Icon(
                            Icons.check_circle_rounded,
                            size: 17,
                            color: accentColor,
                          ),
                      ],
                    ),
                    const SizedBox(height: 3),
                    Text(
                      subtitle,
                      softWrap: true,
                      style: const TextStyle(
                        fontSize: 12,
                        color: AppTheme.secondaryText,
                        height: 1.35,
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  /// Vibrant action tab button that wraps cleanly without ellipsis.
  Widget _buildDirectionButton({
    required Key buttonKey,
    required _ActionDirection direction,
    required Color activeColor,
    required IconData icon,
    required String label,
  }) {
    final bool selected = _direction == direction;
    return Material(
      color: selected ? activeColor : Colors.transparent,
      borderRadius: BorderRadius.circular(10),
      child: InkWell(
        key: buttonKey,
        borderRadius: BorderRadius.circular(10),
        onTap: () => setState(() => _direction = direction),
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 11),
          child: Row(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Icon(
                icon,
                size: 18,
                color: selected ? Colors.white : activeColor,
              ),
              const SizedBox(width: 7),
              Flexible(
                child: Text(
                  label,
                  softWrap: true,
                  textAlign: TextAlign.center,
                  style: TextStyle(
                    fontSize: 13,
                    fontWeight: FontWeight.w700,
                    color: selected ? Colors.white : AppTheme.navyText,
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  /// Numbered visual step container that keeps multi-step flows clear and tidy.
  Widget _buildStepCard({
    required int stepNumber,
    required Color accentColor,
    required IconData icon,
    required String title,
    required Widget child,
  }) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: AppTheme.background,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: accentColor.withValues(alpha: 0.22)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              Container(
                width: 26,
                height: 26,
                decoration: BoxDecoration(
                  color: accentColor,
                  shape: BoxShape.circle,
                ),
                child: Center(
                  child: Text(
                    '$stepNumber',
                    style: const TextStyle(
                      fontSize: 12.5,
                      fontWeight: FontWeight.w800,
                      color: Colors.white,
                    ),
                  ),
                ),
              ),
              const SizedBox(width: 9),
              Icon(icon, size: 18, color: accentColor),
              const SizedBox(width: 7),
              Expanded(
                child: Text(
                  title,
                  softWrap: true,
                  style: const TextStyle(
                    fontSize: 14,
                    fontWeight: FontWeight.w800,
                    color: AppTheme.navyText,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 11),
          child,
        ],
      ),
    );
  }

  // ---------------------------------------------------------------------------
  // Forms: Encrypted .flkmsg secret file
  // ---------------------------------------------------------------------------

  Widget _buildCreateEncryptedFileForm(MessageProvider messages) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        _buildStepCard(
          stepNumber: 1,
          accentColor: _fileAccent,
          icon: Icons.edit_note_rounded,
          title: messages.getMessage('stego.step_write_message'),
          child: TextField(
            key: const Key('flkmsg_message_input'),
            controller: _fileMessageController,
            enabled: !_isWorkingFile,
            maxLines: 4,
            decoration: InputDecoration(
              fillColor: AppTheme.surface,
              hintText: messages.getMessage('stego.message_hint'),
            ),
          ),
        ),
        const SizedBox(height: 12),
        _buildStepCard(
          stepNumber: 2,
          accentColor: _fileAccent,
          icon: Icons.vpn_key_rounded,
          title: messages.getMessage('stego.step_secret_key_required'),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              _buildSecretKeyInputRow(
                messages: messages,
                controller: _fileCreatePassphraseController,
                fieldKey: const Key('flkmsg_create_passphrase_input'),
                generateKey: const Key('flkmsg_generate_key_button'),
                copyKey: const Key('flkmsg_copy_key_button'),
                enabled: !_isWorkingFile,
                accentColor: _fileAccent,
              ),
              const SizedBox(height: 9),
              _buildSecurityStatusPill(
                isEncrypted: true,
                text: messages.getMessage('stego.security_badge_encrypted'),
              ),
            ],
          ),
        ),
        if (_fileError != null) ...[
          const SizedBox(height: 10),
          _buildErrorBanner(_fileError!, key: const Key('flkmsg_error')),
        ],
        const SizedBox(height: 16),
        Align(
          alignment: Alignment.centerRight,
          child: ElevatedButton.icon(
            key: const Key('flkmsg_export_button'),
            style: ElevatedButton.styleFrom(
              backgroundColor: _fileAccent,
              foregroundColor: Colors.white,
            ),
            onPressed: _isWorkingFile ? null : _handleExportEncryptedTextFile,
            icon: _isWorkingFile
                ? const SizedBox(
                    width: 16,
                    height: 16,
                    child: CircularProgressIndicator(
                      strokeWidth: 2,
                      color: Colors.white,
                    ),
                  )
                : const Icon(Icons.enhanced_encryption_outlined, size: 18),
            label: Text(messages.getMessage('stego.file_export_button')),
          ),
        ),
      ],
    );
  }

  Widget _buildReadEncryptedFileForm(MessageProvider messages) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        _buildStepCard(
          stepNumber: 1,
          accentColor: _decryptIndigo,
          icon: Icons.folder_open_rounded,
          title: messages.getMessage('stego.step_pick_flkmsg'),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Wrap(
                spacing: 10,
                runSpacing: 8,
                children: [
                  OutlinedButton.icon(
                    key: const Key('flkmsg_import_button'),
                    onPressed: _isWorkingFile ? null : _handleImportFlkmsgFile,
                    icon: const Icon(Icons.upload_file_rounded, size: 18),
                    label: Text(messages.getMessage('stego.file_import_button')),
                  ),
                ],
              ),
              const SizedBox(height: 10),
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: AppTheme.surface,
                  borderRadius: BorderRadius.circular(10),
                  border: Border.all(
                    color: _loadedFlkmsgName != null
                        ? _decryptIndigo.withValues(alpha: 0.45)
                        : AppTheme.border,
                  ),
                ),
                child: Row(
                  children: [
                    Icon(
                      _loadedFlkmsgName != null
                          ? Icons.verified_user_outlined
                          : Icons.description_outlined,
                      size: 18,
                      color: _loadedFlkmsgName != null
                          ? _decryptIndigo
                          : AppTheme.mutedText,
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(
                        _loadedFlkmsgName != null
                            ? messages
                                .getMessage('stego.file_selected_label')
                                .replaceAll('{name}', _loadedFlkmsgName!)
                            : messages.getMessage('stego.file_no_file'),
                        softWrap: true,
                        style: TextStyle(
                          fontSize: 13,
                          fontWeight: _loadedFlkmsgName != null
                              ? FontWeight.w600
                              : FontWeight.normal,
                          color: _loadedFlkmsgName != null
                              ? AppTheme.navyText
                              : AppTheme.secondaryText,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
        ),
        if (_loadedFlkmsgRaw != null) ...[
          const SizedBox(height: 12),
          _buildStepCard(
            stepNumber: 2,
            accentColor: _decryptIndigo,
            icon: Icons.vpn_key_rounded,
            title: messages.getMessage('stego.step_enter_key'),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                PasswordTextField(
                  key: const Key('flkmsg_read_passphrase_input'),
                  controller: _fileReadPassphraseController,
                  hintText: messages.getMessage('stego.passphrase_hint'),
                  toggleTooltip:
                      messages.getMessage('stego.passphrase_tooltip'),
                  enabled: !_isWorkingFile,
                ),
                const SizedBox(height: 12),
                Align(
                  alignment: Alignment.centerRight,
                  child: ElevatedButton.icon(
                    key: const Key('flkmsg_decrypt_button'),
                    style: ElevatedButton.styleFrom(
                      backgroundColor: _decryptIndigo,
                      foregroundColor: Colors.white,
                    ),
                    onPressed: _isWorkingFile ? null : _handleDecryptFlkmsgFile,
                    icon: _isWorkingFile
                        ? const SizedBox(
                            width: 16,
                            height: 16,
                            child: CircularProgressIndicator(
                              strokeWidth: 2,
                              color: Colors.white,
                            ),
                          )
                        : const Icon(Icons.lock_open_rounded, size: 18),
                    label: Text(messages.getMessage('stego.file_decrypt_button')),
                  ),
                ),
              ],
            ),
          ),
        ],
        if (_fileError != null) ...[
          const SizedBox(height: 10),
          _buildErrorBanner(_fileError!, key: const Key('flkmsg_error')),
        ],
        if (_decryptedFileMessage != null) ...[
          const SizedBox(height: 14),
          _buildRecoveredMessageBox(
            messages: messages,
            accentColor: _decryptIndigo,
            messageText: _decryptedFileMessage!,
            textKey: const Key('flkmsg_decrypted_message'),
            copyKey: const Key('flkmsg_copy_button'),
            clearKey: const Key('flkmsg_clear_result_button'),
            onClear: _clearDecryptedFileResult,
          ),
        ],
      ],
    );
  }

  // ---------------------------------------------------------------------------
  // Forms: Pixel Steganography (PNG LSB + AES-256-GCM)
  // ---------------------------------------------------------------------------

  Widget _buildHideInPixelsForm(MessageProvider messages) {
    final bool hasPassphrase = _hidePassphraseController.text.trim().isNotEmpty;
    final int maxBytes = _coverWidth > 0 && _coverHeight > 0
        ? widget.steganographyService.maxMessageBytesForDimensions(
            width: _coverWidth,
            height: _coverHeight,
            encrypted: hasPassphrase,
          )
        : 0;
    final int usedBytes = utf8.encode(_pixelMessageController.text).length;
    final double ratio =
        maxBytes > 0 ? (usedBytes / maxBytes).clamp(0.0, 1.0) : 0.0;
    final bool exceedsCapacity = maxBytes > 0 && usedBytes > maxBytes;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        // Step 1: Pick cover image
        _buildStepCard(
          stepNumber: 1,
          accentColor: _pixelAccent,
          icon: Icons.add_photo_alternate_rounded,
          title: messages.getMessage('stego.step_pick_image'),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Wrap(
                spacing: 10,
                runSpacing: 8,
                children: [
                  OutlinedButton.icon(
                    key: const Key('stego_hide_pick_device'),
                    onPressed: _isEmbedding
                        ? null
                        : () => _pickImageFromDevice(forReveal: false),
                    icon: const Icon(Icons.folder_open_outlined, size: 18),
                    label: Text(messages.getMessage('stego.pick_device_image')),
                  ),
                  OutlinedButton.icon(
                    key: const Key('stego_hide_pick_vault'),
                    onPressed: _isEmbedding
                        ? null
                        : () => _pickImageFromVault(forReveal: false),
                    icon: const Icon(Icons.photo_library_outlined, size: 18),
                    label: Text(messages.getMessage('stego.pick_vault_image')),
                  ),
                ],
              ),
              const SizedBox(height: 11),
              if (_coverBytes != null)
                Container(
                  padding: const EdgeInsets.all(11),
                  decoration: BoxDecoration(
                    color: AppTheme.surface,
                    borderRadius: BorderRadius.circular(12),
                    border: Border.all(color: _pixelBorder),
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      Row(
                        children: [
                          ClipRRect(
                            borderRadius: BorderRadius.circular(8),
                            child: Image.memory(
                              _coverBytes!,
                              width: 60,
                              height: 60,
                              fit: BoxFit.cover,
                            ),
                          ),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  _coverName ?? '',
                                  softWrap: true,
                                  style: const TextStyle(
                                    fontWeight: FontWeight.w700,
                                    color: AppTheme.navyText,
                                  ),
                                ),
                                const SizedBox(height: 3),
                                Text(
                                  messages
                                      .getMessage('stego.capacity_label')
                                      .replaceAll('{bytes}', '$maxBytes')
                                      .replaceAll(
                                        '{dims}',
                                        '$_coverWidth×$_coverHeight',
                                      ),
                                  key: const Key('stego_capacity_text'),
                                  softWrap: true,
                                  style: TextStyle(
                                    fontSize: 12,
                                    color: exceedsCapacity
                                        ? AppTheme.dangerRed
                                        : AppTheme.secondaryText,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                      const SizedBox(height: 8),
                      ClipRRect(
                        borderRadius: BorderRadius.circular(6),
                        child: LinearProgressIndicator(
                          value: ratio,
                          minHeight: 6,
                          backgroundColor: _pixelSoftBg,
                          valueColor: AlwaysStoppedAnimation<Color>(
                            exceedsCapacity
                                ? AppTheme.dangerRed
                                : _pixelAccent,
                          ),
                        ),
                      ),
                      const SizedBox(height: 4),
                      Text(
                        messages
                            .getMessage('stego.usage_bytes')
                            .replaceAll('{used}', '$usedBytes')
                            .replaceAll('{max}', '$maxBytes'),
                        style: TextStyle(
                          fontSize: 11.5,
                          fontWeight: FontWeight.w600,
                          color: exceedsCapacity
                              ? AppTheme.dangerRed
                              : AppTheme.mutedText,
                        ),
                      ),
                    ],
                  ),
                )
              else
                Container(
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(
                    color: AppTheme.surface,
                    borderRadius: BorderRadius.circular(10),
                    border: Border.all(color: AppTheme.border),
                  ),
                  child: Text(
                    messages.getMessage('stego.no_image_selected'),
                    softWrap: true,
                    style: const TextStyle(
                      fontSize: 13,
                      color: AppTheme.secondaryText,
                    ),
                  ),
                ),
            ],
          ),
        ),
        const SizedBox(height: 12),

        // Step 2: Secret message
        _buildStepCard(
          stepNumber: 2,
          accentColor: _pixelAccent,
          icon: Icons.edit_note_rounded,
          title: messages.getMessage('stego.step_write_message'),
          child: TextField(
            key: const Key('stego_message_input'),
            controller: _pixelMessageController,
            enabled: !_isEmbedding,
            maxLines: 4,
            onChanged: (_) => setState(() {}),
            decoration: InputDecoration(
              fillColor: AppTheme.surface,
              hintText: messages.getMessage('stego.message_hint'),
            ),
          ),
        ),
        const SizedBox(height: 12),

        // Step 3: Optional (recommended) AES-256-GCM passphrase
        _buildStepCard(
          stepNumber: 3,
          accentColor: _pixelAccent,
          icon: Icons.shield_rounded,
          title: messages.getMessage('stego.step_secret_key_optional'),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              _buildSecretKeyInputRow(
                messages: messages,
                controller: _hidePassphraseController,
                fieldKey: const Key('stego_hide_passphrase_input'),
                generateKey: const Key('stego_generate_key_button'),
                copyKey: const Key('stego_copy_key_button'),
                enabled: !_isEmbedding,
                accentColor: _pixelAccent,
              ),
              const SizedBox(height: 9),
              _buildSecurityStatusPill(
                isEncrypted: hasPassphrase,
                text: hasPassphrase
                    ? messages.getMessage('stego.security_badge_encrypted')
                    : messages.getMessage('stego.security_badge_plain'),
              ),
            ],
          ),
        ),
        const SizedBox(height: 12),

        if (_lastEmbedVerified) ...[
          Container(
            key: const Key('stego_verified_banner'),
            padding: const EdgeInsets.all(12),
            decoration: BoxDecoration(
              color: const Color(0xFFECFDF5),
              borderRadius: BorderRadius.circular(12),
              border: Border.all(color: const Color(0xFFA7F3D0)),
            ),
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Icon(
                  Icons.verified_rounded,
                  color: AppTheme.successGreen,
                  size: 19,
                ),
                const SizedBox(width: 9),
                Expanded(
                  child: Text(
                    messages.getMessage('stego.integrity_verified'),
                    softWrap: true,
                    style: const TextStyle(
                      fontSize: 12.5,
                      fontWeight: FontWeight.w700,
                      color: AppTheme.successGreen,
                      height: 1.35,
                    ),
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 12),
        ],

        // Lossless PNG sharing tip
        Container(
          padding: const EdgeInsets.all(12),
          decoration: BoxDecoration(
            color: AppTheme.accentOrangeSoft,
            borderRadius: BorderRadius.circular(12),
            border: Border.all(color: AppTheme.accentOrangeBorder),
          ),
          child: Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const Icon(
                Icons.tips_and_updates_outlined,
                color: AppTheme.accentOrange,
                size: 19,
              ),
              const SizedBox(width: 9),
              Expanded(
                child: Text(
                  messages.getMessage('stego.png_warning'),
                  softWrap: true,
                  style: const TextStyle(
                    fontSize: 12.5,
                    color: AppTheme.selectedOrangeText,
                    height: 1.35,
                  ),
                ),
              ),
            ],
          ),
        ),
        if (_hideStatusError != null) ...[
          const SizedBox(height: 12),
          _buildErrorBanner(
            _hideStatusError!,
            key: const Key('stego_hide_error'),
          ),
        ],
        const SizedBox(height: 16),
        Wrap(
          alignment: WrapAlignment.end,
          spacing: 10,
          runSpacing: 10,
          children: [
            OutlinedButton.icon(
              key: const Key('stego_embed_save_vault_button'),
              onPressed: _isEmbedding
                  ? null
                  : () => _handleEmbed(saveToVault: true),
              icon: const Icon(Icons.lock_outline, size: 18),
              label: Text(messages.getMessage('stego.embed_and_save_vault')),
            ),
            ElevatedButton.icon(
              key: const Key('stego_embed_export_button'),
              onPressed: _isEmbedding
                  ? null
                  : () => _handleEmbed(saveToVault: false),
              icon: _isEmbedding
                  ? const SizedBox(
                      width: 16,
                      height: 16,
                      child: CircularProgressIndicator(
                        strokeWidth: 2,
                        color: Colors.white,
                      ),
                    )
                  : const Icon(Icons.file_upload_outlined, size: 18),
              label: Text(messages.getMessage('stego.embed_and_export')),
            ),
          ],
        ),
      ],
    );
  }

  Widget _buildRevealFromPixelsForm(MessageProvider messages) {
    final StegoInspectionResult? inspection = _inspection;

    return Column(
      crossAxisAlignment: CrossAxisAlignment.stretch,
      children: [
        _buildStepCard(
          stepNumber: 1,
          accentColor: _revealTeal,
          icon: Icons.image_search_rounded,
          title: messages.getMessage('stego.step_pick_png_inspect'),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Wrap(
                spacing: 10,
                runSpacing: 8,
                children: [
                  OutlinedButton.icon(
                    key: const Key('stego_reveal_pick_device'),
                    onPressed: _isRevealing
                        ? null
                        : () => _pickImageFromDevice(forReveal: true),
                    icon: const Icon(Icons.folder_open_outlined, size: 18),
                    label: Text(messages.getMessage('stego.pick_device_image')),
                  ),
                  OutlinedButton.icon(
                    key: const Key('stego_reveal_pick_vault'),
                    onPressed: _isRevealing
                        ? null
                        : () => _pickImageFromVault(forReveal: true),
                    icon: const Icon(Icons.photo_library_outlined, size: 18),
                    label: Text(messages.getMessage('stego.pick_vault_image')),
                  ),
                ],
              ),
              const SizedBox(height: 11),
              if (_inspectBytes != null && inspection != null)
                Container(
                  padding: const EdgeInsets.all(11),
                  decoration: BoxDecoration(
                    color: AppTheme.surface,
                    borderRadius: BorderRadius.circular(12),
                    border: Border.all(
                      color: !inspection.hasMessage
                          ? AppTheme.border
                          : inspection.isEncrypted
                              ? _pixelAccent
                              : AppTheme.successGreen,
                    ),
                  ),
                  child: Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      ClipRRect(
                        borderRadius: BorderRadius.circular(8),
                        child: Image.memory(
                          _inspectBytes!,
                          width: 60,
                          height: 60,
                          fit: BoxFit.cover,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              _inspectName ?? '',
                              softWrap: true,
                              style: const TextStyle(
                                fontWeight: FontWeight.w700,
                                color: AppTheme.navyText,
                              ),
                            ),
                            const SizedBox(height: 4),
                            Text(
                              !inspection.hasMessage
                                  ? messages.getMessage('stego.not_detected')
                                  : inspection.isEncrypted
                                      ? messages.getMessage(
                                          'stego.detected_encrypted',
                                        )
                                      : messages.getMessage(
                                          'stego.detected_plain',
                                        ),
                              key: const Key('stego_inspection_status'),
                              softWrap: true,
                              style: TextStyle(
                                fontSize: 12.5,
                                fontWeight: FontWeight.w600,
                                color: !inspection.hasMessage
                                    ? AppTheme.secondaryText
                                    : inspection.isEncrypted
                                        ? _pixelAccent
                                        : AppTheme.successGreen,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                  ),
                )
              else
                Container(
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(
                    color: AppTheme.surface,
                    borderRadius: BorderRadius.circular(10),
                    border: Border.all(color: AppTheme.border),
                  ),
                  child: Text(
                    messages.getMessage('stego.no_image_selected'),
                    softWrap: true,
                    style: const TextStyle(
                      fontSize: 13,
                      color: AppTheme.secondaryText,
                    ),
                  ),
                ),
            ],
          ),
        ),
        if (_inspectBytes != null && inspection != null) ...[
          if (inspection.hasMessage && inspection.isEncrypted) ...[
            const SizedBox(height: 12),
            _buildStepCard(
              stepNumber: 2,
              accentColor: _revealTeal,
              icon: Icons.vpn_key_rounded,
              title: messages.getMessage('stego.step_enter_key'),
              child: PasswordTextField(
                key: const Key('stego_reveal_passphrase_input'),
                controller: _revealPassphraseController,
                hintText: messages.getMessage('stego.passphrase_hint'),
                toggleTooltip: messages.getMessage('stego.passphrase_tooltip'),
                enabled: !_isRevealing,
              ),
            ),
          ],
          const SizedBox(height: 14),
          Align(
            alignment: Alignment.centerRight,
            child: ElevatedButton.icon(
              key: const Key('stego_reveal_button'),
              style: ElevatedButton.styleFrom(
                backgroundColor: _revealTeal,
                foregroundColor: Colors.white,
              ),
              onPressed: _isRevealing ? null : _handleReveal,
              icon: _isRevealing
                  ? const SizedBox(
                      width: 16,
                      height: 16,
                      child: CircularProgressIndicator(
                        strokeWidth: 2,
                        color: Colors.white,
                      ),
                    )
                  : const Icon(Icons.lock_open_rounded, size: 18),
              label: Text(messages.getMessage('stego.reveal_button')),
            ),
          ),
        ],
        if (_revealStatusError != null) ...[
          const SizedBox(height: 12),
          _buildErrorBanner(
            _revealStatusError!,
            key: const Key('stego_reveal_error'),
          ),
        ],
        if (_revealedMessage != null) ...[
          const SizedBox(height: 14),
          _buildRecoveredMessageBox(
            messages: messages,
            accentColor: _revealTeal,
            messageText: _revealedMessage!,
            textKey: const Key('stego_revealed_message'),
            copyKey: const Key('stego_copy_message_button'),
            clearKey: const Key('stego_clear_result_button'),
            onClear: _clearRevealedPixelResult,
          ),
        ],
      ],
    );
  }

  // ---------------------------------------------------------------------------
  // Shared status badges and recovered secret output card
  // ---------------------------------------------------------------------------

  Widget _buildSecurityStatusPill({
    required bool isEncrypted,
    required String text,
  }) {
    final Color fg = isEncrypted ? AppTheme.successGreen : AppTheme.selectedOrangeText;
    final Color bg = isEncrypted
        ? const Color(0xFFECFDF5)
        : AppTheme.accentOrangeSoft;
    final Color border = isEncrypted
        ? const Color(0xFFA7F3D0)
        : AppTheme.accentOrangeBorder;

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 7),
      decoration: BoxDecoration(
        color: bg,
        borderRadius: BorderRadius.circular(10),
        border: Border.all(color: border),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(
            isEncrypted
                ? Icons.verified_user_rounded
                : Icons.warning_amber_rounded,
            size: 16,
            color: fg,
          ),
          const SizedBox(width: 7),
          Expanded(
            child: Text(
              text,
              softWrap: true,
              style: TextStyle(
                fontSize: 12,
                fontWeight: FontWeight.w600,
                color: fg,
                height: 1.3,
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildErrorBanner(String message, {required Key key}) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
      decoration: BoxDecoration(
        color: AppTheme.dangerLightFill,
        borderRadius: BorderRadius.circular(10),
        border: Border.all(color: AppTheme.dangerBorder),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Icon(
            Icons.error_outline_rounded,
            size: 18,
            color: AppTheme.dangerRed,
          ),
          const SizedBox(width: 8),
          Expanded(
            child: Text(
              message,
              key: key,
              softWrap: true,
              style: const TextStyle(
                fontSize: 13,
                fontWeight: FontWeight.w600,
                color: AppTheme.dangerRed,
              ),
            ),
          ),
        ],
      ),
    );
  }

  /// Password input row paired with optional strong-key generator wand and
  /// secure clipboard copy action for sharing keys over an out-of-band channel.
  Widget _buildSecretKeyInputRow({
    required MessageProvider messages,
    required TextEditingController controller,
    required Key fieldKey,
    required Key generateKey,
    required Key copyKey,
    required bool enabled,
    required Color accentColor,
  }) {
    final bool hasKey = controller.text.trim().isNotEmpty;
    return Row(
      crossAxisAlignment: CrossAxisAlignment.center,
      children: [
        Expanded(
          child: PasswordTextField(
            key: fieldKey,
            controller: controller,
            hintText: messages.getMessage('stego.passphrase_hint'),
            toggleTooltip: messages.getMessage('stego.passphrase_tooltip'),
            enabled: enabled,
            onChanged: (_) => setState(() {
              _lastEmbedVerified = false;
            }),
          ),
        ),
        if (widget.masterPasswordService != null) ...[
          const SizedBox(width: 6),
          Tooltip(
            message: messages.getMessage('stego.generate_key_tooltip'),
            child: IconButton.outlined(
              key: generateKey,
              style: IconButton.styleFrom(
                foregroundColor: accentColor,
                side: BorderSide(color: accentColor.withValues(alpha: 0.45)),
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(10),
                ),
              ),
              onPressed: enabled ? () => _generateSecretKeyInto(controller) : null,
              icon: const Icon(Icons.auto_fix_high_rounded, size: 19),
            ),
          ),
        ],
        const SizedBox(width: 4),
        Tooltip(
          message: messages.getMessage('stego.copy_key_tooltip'),
          child: IconButton.outlined(
            key: copyKey,
            style: IconButton.styleFrom(
              foregroundColor: AppTheme.navyText,
              side: const BorderSide(color: AppTheme.border),
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(10),
              ),
            ),
            onPressed:
                enabled && hasKey ? () => _copySecretKeyFrom(controller) : null,
            icon: const Icon(Icons.copy_rounded, size: 18),
          ),
        ),
      ],
    );
  }

  Widget _buildRecoveredMessageBox({
    required MessageProvider messages,
    required Color accentColor,
    required String messageText,
    required Key textKey,
    required Key copyKey,
    required Key clearKey,
    required VoidCallback onClear,
  }) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: accentColor.withValues(alpha: 0.08),
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: accentColor.withValues(alpha: 0.35)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            children: [
              Icon(Icons.mark_email_read_rounded, size: 18, color: accentColor),
              const SizedBox(width: 7),
              Expanded(
                child: Text(
                  messages.getMessage('stego.revealed_label'),
                  softWrap: true,
                  style: TextStyle(
                    fontSize: 13.5,
                    fontWeight: FontWeight.w800,
                    color: accentColor,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 10),
          Container(
            padding: const EdgeInsets.all(12),
            decoration: BoxDecoration(
              color: AppTheme.surface,
              borderRadius: BorderRadius.circular(10),
              border: Border.all(color: AppTheme.border),
            ),
            child: SelectableText(
              messageText,
              key: textKey,
              style: const TextStyle(
                fontSize: 14.5,
                fontWeight: FontWeight.w600,
                color: AppTheme.navyText,
                height: 1.4,
              ),
            ),
          ),
          const SizedBox(height: 10),
          Wrap(
            alignment: WrapAlignment.end,
            spacing: 8,
            runSpacing: 8,
            children: [
              OutlinedButton.icon(
                key: clearKey,
                onPressed: onClear,
                icon: const Icon(Icons.cleaning_services_outlined, size: 16),
                label: Text(messages.getMessage('stego.clear_result')),
              ),
              OutlinedButton.icon(
                key: copyKey,
                onPressed: () => _copySensitiveMessage(messageText),
                icon: const Icon(Icons.copy_rounded, size: 16),
                label: Text(messages.getMessage('stego.copy_message')),
              ),
            ],
          ),
        ],
      ),
    );
  }
}
