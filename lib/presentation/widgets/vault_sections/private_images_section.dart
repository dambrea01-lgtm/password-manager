import 'dart:convert';
import 'dart:io';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:password_manager/application/services/vault_scope.dart';
import 'package:password_manager/domain/entities/vault_image.dart';
import 'package:password_manager/infrastructure/persistence/file_permissions.dart';
import 'package:password_manager/infrastructure/security/encrypted_file_codec.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/felink_mascot.dart';
import 'package:password_manager/presentation/widgets/image_file_picker.dart';
import 'package:password_manager/presentation/widgets/password_text_field.dart';

/// Encrypted private image gallery section inside an unlocked Felink vault.
///
/// All images and thumbnails are stored encrypted with AES-256-GCM on disk and
/// decrypted only in memory while viewing inside the unlocked vault.
/// External export produces strictly encrypted `.flkimg` files (never viewable
/// as raw photos outside Felink), and `.flkimg` files can be imported back to
/// reconstruct images inside the encrypted gallery.
class PrivateImagesSection extends StatefulWidget {
  /// Creates a [PrivateImagesSection].
  const PrivateImagesSection({
    super.key,
    required this.vaultScope,
    required this.encryptedFileCodec,
    required this.messageProvider,
    required this.imageFilePicker,
    required this.defaultExportDirectory,
    required this.onImagesChanged,
    required this.onSendToSteganography,
  });

  final VaultScope vaultScope;
  final FelinkEncryptedFileCodec encryptedFileCodec;
  final MessageProvider messageProvider;
  final ImageFilePicker imageFilePicker;
  final String defaultExportDirectory;
  final ValueChanged<int> onImagesChanged;
  final void Function(VaultImage image, Uint8List decryptedBytes)
      onSendToSteganography;

  @override
  State<PrivateImagesSection> createState() => _PrivateImagesSectionState();
}

class _PrivateImagesSectionState extends State<PrivateImagesSection> {
  final TextEditingController _searchController = TextEditingController();
  final Map<String, Uint8List> _thumbnailCache = <String, Uint8List>{};

  List<VaultImage> _images = const <VaultImage>[];
  bool _isLoading = true;
  bool _isBusy = false;
  String _searchQuery = '';

  @override
  void initState() {
    super.initState();
    _loadImages();
  }

  @override
  void dispose() {
    _wipeThumbnails();
    _searchController.dispose();
    super.dispose();
  }

  void _wipeThumbnails() {
    for (final Uint8List bytes in _thumbnailCache.values) {
      bytes.fillRange(0, bytes.length, 0);
    }
    _thumbnailCache.clear();
  }

  Future<void> _loadImages() async {
    if (!widget.vaultScope.vaultSession.isUnlocked) {
      if (!mounted) return;
      setState(() {
        _images = const <VaultImage>[];
        _isLoading = false;
      });
      return;
    }

    setState(() {
      _isLoading = true;
    });

    try {
      final List<VaultImage> images =
          await widget.vaultScope.findAllVaultImages.execute();
      images.sort((a, b) => b.createdAt.compareTo(a.createdAt));

      final Map<String, Uint8List> loadedThumbs = <String, Uint8List>{};
      for (final VaultImage item in images) {
        final Uint8List? thumb =
            await widget.vaultScope.loadVaultImageBytes.loadThumbnail(item.id);
        if (thumb != null) {
          loadedThumbs[item.id] = thumb;
        }
      }

      if (!mounted) {
        for (final Uint8List bytes in loadedThumbs.values) {
          bytes.fillRange(0, bytes.length, 0);
        }
        return;
      }

      _wipeThumbnails();
      _thumbnailCache.addAll(loadedThumbs);

      setState(() {
        _images = images;
        _isLoading = false;
      });
      widget.onImagesChanged(images.length);
    } catch (_) {
      if (!mounted) return;
      setState(() {
        _images = const <VaultImage>[];
        _isLoading = false;
      });
    }
  }

  List<VaultImage> get _filteredImages {
    final String query = _searchQuery.trim().toLowerCase();
    if (query.isEmpty) {
      return _images;
    }
    return _images.where((VaultImage image) {
      final bool matchesTitle = image.title.toLowerCase().contains(query);
      final bool matchesNotes =
          (image.notes ?? '').toLowerCase().contains(query);
      return matchesTitle || matchesNotes;
    }).toList();
  }

  Future<void> _handleImportPlainImage() async {
    if (_isBusy) return;
    final MessageProvider messages = widget.messageProvider;

    try {
      final PickedImageFile? picked =
          await widget.imageFilePicker.pickImageToOpen();
      if (picked == null || !mounted) {
        return;
      }

      final String defaultTitle = _titleFromFileName(picked.fileName);
      final ({String title, String? notes, bool stripExif})? details =
          await showDialog<({String title, String? notes, bool stripExif})>(
        context: context,
        builder: (_) => _ImageMetadataDialog(
          dialogTitle: messages.getMessage('images.import_dialog_title'),
          initialTitle: defaultTitle,
          initialNotes: '',
          confirmLabel: messages.getMessage('images.import_button'),
          showStripExifOption: true,
          messages: messages,
        ),
      );

      if (details == null || !mounted) {
        return;
      }

      setState(() => _isBusy = true);

      await widget.vaultScope.importVaultImage.execute(
        title: details.title,
        originalFileName: picked.fileName,
        imageBytes: picked.bytes,
        notes: details.notes,
        stripExifMetadata: details.stripExif,
      );

      await _loadImages();

      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(messages.getMessage('images.import_success')),
          backgroundColor: AppTheme.successGreen,
        ),
      );
    } catch (_) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(messages.getMessage('images.import_error')),
          backgroundColor: AppTheme.dangerRed,
        ),
      );
    } finally {
      if (mounted) {
        setState(() => _isBusy = false);
      }
    }
  }

  Future<void> _handleImportEncryptedFlkimg() async {
    if (_isBusy) return;
    final MessageProvider messages = widget.messageProvider;

    try {
      final PickedImageFile? picked =
          await widget.imageFilePicker.pickCustomFileToOpen(
        label: 'Felink Encrypted Image (*.flkimg)',
        extensions: const <String>['flkimg'],
      );
      if (picked == null || !mounted) {
        return;
      }

      final String rawContent = utf8.decode(picked.bytes, allowMalformed: true);
      if (!widget.encryptedFileCodec.hasValidEnvelope(
        rawContent,
        expectedFormatTag: FelinkEncryptedFileCodec.imageFormatTag,
      )) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(messages.getMessage('images.flkimg_invalid')),
            backgroundColor: AppTheme.dangerRed,
          ),
        );
        return;
      }

      final String? passphrase = await showDialog<String>(
        context: context,
        builder: (_) => _PassphrasePromptDialog(
          title: messages.getMessage('images.import_flkimg_title'),
          description: messages.getMessage('images.import_flkimg_message'),
          fieldLabel: messages.getMessage('images.import_master_password_label'),
          fieldHint: messages.getMessage('images.import_master_password_hint'),
          emptyError: messages.getMessage('images.flkimg_empty_passphrase'),
          confirmLabel: messages.getMessage('images.import_encrypted_button'),
          messages: messages,
        ),
      );

      if (passphrase == null || !mounted) {
        return;
      }

      setState(() => _isBusy = true);

      final DecodedFelinkImageFile decoded =
          await widget.encryptedFileCodec.decodeEncryptedImage(
        rawContent: rawContent,
        passphrase: passphrase,
      );

      try {
        await widget.vaultScope.importVaultImage.execute(
          title: decoded.title,
          originalFileName: decoded.originalFileName,
          imageBytes: decoded.imageBytes,
          notes: decoded.notes,
        );
      } finally {
        decoded.imageBytes.fillRange(0, decoded.imageBytes.length, 0);
      }

      await _loadImages();

      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(messages.getMessage('images.import_flkimg_success')),
          backgroundColor: AppTheme.successGreen,
        ),
      );
    } on EncryptedFileException catch (error) {
      if (!mounted) return;
      final String msg = error.code == 'wrong_passphrase'
          ? messages.getMessage('images.flkimg_wrong_passphrase')
          : messages.getMessage('images.flkimg_invalid');
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(msg),
          backgroundColor: AppTheme.dangerRed,
        ),
      );
    } catch (_) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(messages.getMessage('images.flkimg_invalid')),
          backgroundColor: AppTheme.dangerRed,
        ),
      );
    } finally {
      if (mounted) {
        setState(() => _isBusy = false);
      }
    }
  }

  Future<void> _openImageViewer(VaultImage image) async {
    final MessageProvider messages = widget.messageProvider;
    final List<VaultImage> galleryList = _filteredImages;
    final int initialIndex =
        galleryList.indexWhere((VaultImage item) => item.id == image.id);
    if (initialIndex < 0 || !mounted) {
      return;
    }

    final Uint8List? initialBytes =
        await widget.vaultScope.loadVaultImageBytes.loadFull(image.id);
    if (initialBytes == null || !mounted) {
      return;
    }

    final bool? shouldReload = await showDialog<bool>(
      context: context,
      builder: (BuildContext dialogContext) => _EncryptedImageViewerDialog(
        images: galleryList,
        initialIndex: initialIndex,
        initialBytes: initialBytes,
        loadFullBytes: (String id) =>
            widget.vaultScope.loadVaultImageBytes.loadFull(id),
        messages: messages,
        onEdit: (VaultImage currentImage) async {
          final ({String title, String? notes, bool stripExif})? updated =
              await showDialog<({String title, String? notes, bool stripExif})>(
            context: dialogContext,
            builder: (_) => _ImageMetadataDialog(
              dialogTitle: messages.getMessage('images.edit_title'),
              initialTitle: currentImage.title,
              initialNotes: currentImage.notes ?? '',
              confirmLabel: messages.getMessage('edit_vault.save_button'),
              showStripExifOption: false,
              messages: messages,
            ),
          );
          if (updated == null) return null;
          final VaultImage newMeta = currentImage.copyWith(
            title: updated.title,
            notes: updated.notes,
            clearNotes: updated.notes == null,
          );
          await widget.vaultScope.updateVaultImage.execute(newMeta);
          if (mounted) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(
                content: Text(messages.getMessage('images.update_success')),
                backgroundColor: AppTheme.successGreen,
              ),
            );
          }
          return newMeta;
        },
        onExportEncrypted: (VaultImage currentImage, Uint8List bytes) =>
            _handleExportEncryptedFlkimg(currentImage, bytes),
        onDelete: (VaultImage currentImage) => _handleDeleteImage(currentImage),
        onSendToStego: (VaultImage currentImage, Uint8List bytes) {
          final Uint8List copyForStego = Uint8List.fromList(bytes);
          Navigator.of(dialogContext).pop(false);
          widget.onSendToSteganography(currentImage, copyForStego);
        },
      ),
    );

    if (shouldReload == true && mounted) {
      await _loadImages();
    }
  }

  Future<void> _handleExportEncryptedFlkimg(
    VaultImage image,
    Uint8List decryptedBytes,
  ) async {
    final MessageProvider messages = widget.messageProvider;

    final String? targetPath = await widget.imageFilePicker.pickImageSavePath(
      suggestedFileName: '${_sanitizeFileName(image.title)}.flkimg',
      extension: 'flkimg',
      initialDirectory: widget.defaultExportDirectory,
    );

    if (targetPath == null || !mounted) {
      return;
    }

    // Bind the exported .flkimg directly to this vault's active master key
    // and KDF salt so importing it later always requires this vault's exact
    // master password.
    Uint8List? vaultSalt;
    try {
      final vaultKey = widget.vaultScope.vaultSession.getMasterKey();
      vaultSalt = widget.vaultScope.vaultSession.getVaultSalt();

      final String encryptedEnvelope =
          await widget.encryptedFileCodec.encodeVaultBoundImage(
        title: image.title,
        originalFileName: image.originalFileName,
        mimeType: image.mimeType,
        imageBytes: decryptedBytes,
        vaultMasterKey: vaultKey,
        vaultSalt: vaultSalt,
        notes: image.notes,
      );

      final File outFile = File(targetPath);
      await outFile.absolute.parent.create(recursive: true);
      await outFile.writeAsString(encryptedEnvelope, flush: true);
      await FilePermissions.restrictToOwner(outFile);

      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            messages
                .getMessage('images.export_success')
                .replaceAll('{path}', outFile.path),
          ),
          backgroundColor: AppTheme.successGreen,
        ),
      );
    } catch (_) {
      if (!mounted) return;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(messages.getMessage('images.export_error')),
          backgroundColor: AppTheme.dangerRed,
        ),
      );
    } finally {
      vaultSalt?.fillRange(0, vaultSalt.length, 0);
    }
  }

  Future<bool> _handleDeleteImage(VaultImage image) async {
    final MessageProvider messages = widget.messageProvider;

    final bool? confirmed = await showDialog<bool>(
      context: context,
      builder: (BuildContext ctx) => AlertDialog(
        title: Text(
          messages.getMessage('images.delete_confirm_title'),
          style: const TextStyle(
            fontSize: 18,
            fontWeight: FontWeight.bold,
            color: AppTheme.navyText,
          ),
        ),
        content: Text(
          messages
              .getMessage('images.delete_confirm_message')
              .replaceAll('{title}', image.title),
          style: const TextStyle(color: AppTheme.secondaryText, height: 1.4),
        ),
        actions: [
          OutlinedButton(
            onPressed: () => Navigator.of(ctx).pop(false),
            child: Text(messages.getMessage('common.cancel')),
          ),
          ElevatedButton(
            key: const Key('confirm_delete_vault_image'),
            style: ElevatedButton.styleFrom(
              backgroundColor: AppTheme.dangerRed,
              foregroundColor: Colors.white,
            ),
            onPressed: () => Navigator.of(ctx).pop(true),
            child: Text(messages.getMessage('common.ok')),
          ),
        ],
      ),
    );

    if (confirmed != true) {
      return false;
    }

    try {
      await widget.vaultScope.deleteVaultImage.execute(image.id);
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(messages.getMessage('images.delete_success')),
            backgroundColor: AppTheme.successGreen,
          ),
        );
      }
      return true;
    } catch (_) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(messages.getMessage('images.delete_error')),
            backgroundColor: AppTheme.dangerRed,
          ),
        );
      }
      return false;
    }
  }

  String _formatCount(MessageProvider messages, int shown, int total) {
    if (_searchQuery.trim().isNotEmpty) {
      return messages
          .getMessage('images.count_filtered')
          .replaceAll('{shown}', '$shown')
          .replaceAll('{total}', '$total');
    }
    if (total == 1) {
      return messages.getMessage('images.count_single');
    }
    return messages
        .getMessage('images.count_plural')
        .replaceAll('{count}', '$total');
  }

  @override
  Widget build(BuildContext context) {
    final MessageProvider messages = widget.messageProvider;
    final List<VaultImage> visible = _filteredImages;

    return Padding(
      padding: const EdgeInsets.all(16),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 940),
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
              children: [
                Row(
                  crossAxisAlignment: CrossAxisAlignment.center,
                  children: [
                    FelinkMascot(
                      pose: FelinkMascotPose.images,
                      size: 56,
                      showBackdrop: false,
                      tooltip: messages.getMessage('sections.mascot_tooltip'),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Wrap(
                            crossAxisAlignment: WrapCrossAlignment.center,
                            spacing: 8,
                            runSpacing: 4,
                            children: [
                              Text(
                                messages.getMessage('images.title'),
                                style: const TextStyle(
                                  fontSize: 17.5,
                                  fontWeight: FontWeight.w800,
                                  color: AppTheme.navyText,
                                ),
                              ),
                              if (!_isLoading && _images.isNotEmpty)
                                Container(
                                  padding: const EdgeInsets.symmetric(
                                    horizontal: 9,
                                    vertical: 3,
                                  ),
                                  decoration: BoxDecoration(
                                    color: AppTheme.secondaryBlueFill,
                                    borderRadius: BorderRadius.circular(12),
                                  ),
                                  child: Text(
                                    _formatCount(
                                      messages,
                                      visible.length,
                                      _images.length,
                                    ),
                                    key: const Key('vault_images_count'),
                                    style: const TextStyle(
                                      fontSize: 12,
                                      fontWeight: FontWeight.w700,
                                      color: AppTheme.primaryBlue,
                                    ),
                                  ),
                                ),
                            ],
                          ),
                          const SizedBox(height: 2),
                          Text(
                            messages.getMessage('images.subtitle'),
                            style: const TextStyle(
                              fontSize: 12.5,
                              color: AppTheme.secondaryText,
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                Wrap(
                  spacing: 10,
                  runSpacing: 8,
                  children: [
                    ElevatedButton.icon(
                      key: const Key('images_import_button'),
                      onPressed: _isBusy ? null : _handleImportPlainImage,
                      icon: _isBusy
                          ? const SizedBox(
                              width: 16,
                              height: 16,
                              child: CircularProgressIndicator(
                                strokeWidth: 2,
                                color: Colors.white,
                              ),
                            )
                          : const Icon(
                              Icons.add_photo_alternate_outlined,
                              size: 18,
                            ),
                      label: Text(messages.getMessage('images.import_button')),
                    ),
                    OutlinedButton.icon(
                      key: const Key('images_import_flkimg_button'),
                      onPressed: _isBusy ? null : _handleImportEncryptedFlkimg,
                      icon: const Icon(Icons.enhanced_encryption_outlined,
                          size: 17),
                      label: Text(
                        messages.getMessage('images.import_encrypted_button'),
                      ),
                    ),
                  ],
                ),
                if (!_isLoading && _images.isNotEmpty) ...[
                  const SizedBox(height: 12),
                  TextField(
                    key: const Key('images_search_field'),
                    controller: _searchController,
                    decoration: InputDecoration(
                      hintText: messages.getMessage('images.search_hint'),
                      prefixIcon: const Icon(
                        Icons.search,
                        color: AppTheme.secondaryText,
                        size: 20,
                      ),
                      suffixIcon: _searchQuery.isEmpty
                          ? null
                          : IconButton(
                              icon: const Icon(Icons.clear, size: 18),
                              onPressed: () {
                                _searchController.clear();
                                setState(() {
                                  _searchQuery = '';
                                });
                              },
                            ),
                      isDense: true,
                    ),
                    onChanged: (String value) {
                      setState(() {
                        _searchQuery = value;
                      });
                    },
                  ),
                ],
                const SizedBox(height: 14),
                Expanded(child: _buildBody(messages, visible)),
              ],
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildBody(MessageProvider messages, List<VaultImage> visible) {
    if (_isLoading) {
      return const Center(child: CircularProgressIndicator());
    }

    if (_images.isEmpty) {
      return Center(
        child: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              const FelinkMascot(
                pose: FelinkMascotPose.sleep,
                size: 102,
              ),
              const SizedBox(height: 10),
              Text(
                messages.getMessage('images.empty_title'),
                key: const Key('images_empty_title'),
                style: const TextStyle(
                  fontSize: 16,
                  fontWeight: FontWeight.bold,
                  color: AppTheme.navyText,
                ),
              ),
              const SizedBox(height: 6),
              ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 420),
                child: Text(
                  messages.getMessage('images.empty_message'),
                  textAlign: TextAlign.center,
                  style: const TextStyle(
                    fontSize: 13.5,
                    color: AppTheme.secondaryText,
                    height: 1.4,
                  ),
                ),
              ),
            ],
          ),
        ),
      );
    }

    if (visible.isEmpty) {
      return Center(
        child: Text(
          messages.getMessage('images.no_matches'),
          style: const TextStyle(color: AppTheme.secondaryText),
        ),
      );
    }

    return LayoutBuilder(
      builder: (context, constraints) {
        final int crossAxisCount = constraints.maxWidth >= 760
            ? 4
            : constraints.maxWidth >= 520
                ? 3
                : 2;

        return GridView.builder(
          itemCount: visible.length,
          gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: crossAxisCount,
            crossAxisSpacing: 12,
            mainAxisSpacing: 12,
            mainAxisExtent: 214,
          ),
          itemBuilder: (context, index) {
            final VaultImage item = visible[index];
            final Uint8List? thumbBytes = _thumbnailCache[item.id];

            return Material(
              color: AppTheme.background,
              borderRadius: BorderRadius.circular(14),
              child: InkWell(
                key: Key('vault_image_card_${item.id}'),
                borderRadius: BorderRadius.circular(14),
                onTap: () => _openImageViewer(item),
                child: Container(
                  decoration: BoxDecoration(
                    borderRadius: BorderRadius.circular(14),
                    border: Border.all(color: AppTheme.border),
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      Expanded(
                        child: Stack(
                          fit: StackFit.expand,
                          children: [
                            ClipRRect(
                              borderRadius: const BorderRadius.vertical(
                                top: Radius.circular(13),
                              ),
                              child: thumbBytes != null
                                  ? Image.memory(
                                      thumbBytes,
                                      fit: BoxFit.cover,
                                    )
                                  : const Center(
                                      child: Icon(
                                        Icons.lock_outline,
                                        color: AppTheme.primaryBlue,
                                        size: 32,
                                      ),
                                    ),
                            ),
                            Positioned(
                              top: 6,
                              left: 6,
                              child: Container(
                                padding: const EdgeInsets.all(4),
                                decoration: BoxDecoration(
                                  color:
                                      AppTheme.navyText.withValues(alpha: 0.72),
                                  borderRadius: BorderRadius.circular(7),
                                ),
                                child: const Icon(
                                  Icons.lock_rounded,
                                  size: 12,
                                  color: Colors.white,
                                ),
                              ),
                            ),
                            if (item.hasHiddenMessage)
                              Positioned(
                                top: 6,
                                right: 6,
                                child: Container(
                                  padding: const EdgeInsets.symmetric(
                                    horizontal: 7,
                                    vertical: 3,
                                  ),
                                  decoration: BoxDecoration(
                                    color: AppTheme.primaryBlue
                                        .withValues(alpha: 0.92),
                                    borderRadius: BorderRadius.circular(8),
                                  ),
                                  child: Row(
                                    mainAxisSize: MainAxisSize.min,
                                    children: [
                                      const Icon(
                                        Icons.visibility_off_outlined,
                                        size: 12,
                                        color: Colors.white,
                                      ),
                                      const SizedBox(width: 4),
                                      Text(
                                        messages
                                            .getMessage('images.stego_badge'),
                                        style: const TextStyle(
                                          fontSize: 10,
                                          fontWeight: FontWeight.w600,
                                          color: Colors.white,
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                              ),
                          ],
                        ),
                      ),
                      Padding(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 10,
                          vertical: 8,
                        ),
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              item.title,
                              maxLines: 1,
                              overflow: TextOverflow.ellipsis,
                              style: const TextStyle(
                                fontSize: 13.5,
                                fontWeight: FontWeight.w700,
                                color: AppTheme.navyText,
                              ),
                            ),
                            const SizedBox(height: 2),
                            Text(
                              '${item.width}×${item.height}  •  ${_formatBytes(item.byteSize)}',
                              style: const TextStyle(
                                fontSize: 11,
                                color: AppTheme.mutedText,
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
          },
        );
      },
    );
  }

  static String _titleFromFileName(String fileName) {
    final int dot = fileName.lastIndexOf('.');
    final String base = dot > 0 ? fileName.substring(0, dot) : fileName;
    final String trimmed = base.trim();
    if (trimmed.isEmpty) {
      return 'Private Image';
    }
    return trimmed.length > VaultImage.maxTitleLength
        ? trimmed.substring(0, VaultImage.maxTitleLength)
        : trimmed;
  }

  static String _sanitizeFileName(String name) {
    final String cleaned = name
        .trim()
        .replaceAll(RegExp(r'[^a-zA-Z0-9_\-]+'), '_')
        .replaceAll(RegExp(r'_+'), '_');
    return cleaned.isEmpty ? 'felink_image' : cleaned;
  }

  static String _formatBytes(int bytes) {
    if (bytes < 1024) return '$bytes B';
    if (bytes < 1024 * 1024) return '${(bytes / 1024).toStringAsFixed(1)} KB';
    return '${(bytes / (1024 * 1024)).toStringAsFixed(1)} MB';
  }
}

class _PassphrasePromptDialog extends StatefulWidget {
  const _PassphrasePromptDialog({
    required this.title,
    required this.description,
    required this.fieldLabel,
    required this.fieldHint,
    required this.emptyError,
    required this.confirmLabel,
    required this.messages,
  });

  final String title;
  final String description;
  final String fieldLabel;
  final String fieldHint;
  final String emptyError;
  final String confirmLabel;
  final MessageProvider messages;

  @override
  State<_PassphrasePromptDialog> createState() =>
      _PassphrasePromptDialogState();
}

class _PassphrasePromptDialogState extends State<_PassphrasePromptDialog> {
  final TextEditingController _controller = TextEditingController();
  String? _error;

  @override
  void dispose() {
    _controller.clear();
    _controller.dispose();
    super.dispose();
  }

  void _submit() {
    final String value = _controller.text.trim();
    if (value.isEmpty) {
      setState(() => _error = widget.emptyError);
      return;
    }
    Navigator.of(context).pop(value);
  }

  @override
  Widget build(BuildContext context) {
    return Dialog(
      insetPadding: const EdgeInsets.symmetric(horizontal: 20, vertical: 24),
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 440),
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                widget.title,
                style: const TextStyle(
                  fontSize: 18,
                  fontWeight: FontWeight.w800,
                  color: AppTheme.navyText,
                ),
              ),
              const SizedBox(height: 8),
              Text(
                widget.description,
                style: const TextStyle(
                  fontSize: 13.5,
                  color: AppTheme.secondaryText,
                  height: 1.4,
                ),
              ),
              const SizedBox(height: 16),
              Text(
                widget.fieldLabel,
                style: const TextStyle(
                  fontSize: 13,
                  fontWeight: FontWeight.bold,
                  color: AppTheme.navyText,
                ),
              ),
              const SizedBox(height: 6),
              PasswordTextField(
                key: const Key('flkimg_passphrase_input'),
                controller: _controller,
                hintText: widget.fieldHint,
                toggleTooltip:
                    widget.messages.getMessage('stego.passphrase_tooltip'),
                onSubmitted: (_) => _submit(),
              ),
              if (_error != null) ...[
                const SizedBox(height: 8),
                Text(
                  _error!,
                  style: const TextStyle(
                    fontSize: 12.5,
                    color: AppTheme.dangerRed,
                  ),
                ),
              ],
              const SizedBox(height: 20),
              Row(
                children: [
                  Expanded(
                    child: OutlinedButton(
                      style: OutlinedButton.styleFrom(
                        minimumSize: const Size(0, 44),
                      ),
                      onPressed: () => Navigator.of(context).pop(null),
                      child: Text(widget.messages.getMessage('common.cancel')),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: ElevatedButton(
                      key: const Key('flkimg_passphrase_confirm'),
                      style: ElevatedButton.styleFrom(
                        minimumSize: const Size(0, 44),
                      ),
                      onPressed: _submit,
                      child: Text(
                        widget.confirmLabel,
                        overflow: TextOverflow.ellipsis,
                      ),
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _ImageMetadataDialog extends StatefulWidget {
  const _ImageMetadataDialog({
    required this.dialogTitle,
    required this.initialTitle,
    required this.initialNotes,
    required this.confirmLabel,
    required this.showStripExifOption,
    required this.messages,
  });

  final String dialogTitle;
  final String initialTitle;
  final String initialNotes;
  final String confirmLabel;
  final bool showStripExifOption;
  final MessageProvider messages;

  @override
  State<_ImageMetadataDialog> createState() => _ImageMetadataDialogState();
}

class _ImageMetadataDialogState extends State<_ImageMetadataDialog> {
  late final TextEditingController _titleController;
  late final TextEditingController _notesController;
  bool _stripExif = true;
  String? _error;

  @override
  void initState() {
    super.initState();
    _titleController = TextEditingController(text: widget.initialTitle);
    _notesController = TextEditingController(text: widget.initialNotes);
  }

  @override
  void dispose() {
    _titleController.dispose();
    _notesController.dispose();
    super.dispose();
  }

  void _submit() {
    final String title = _titleController.text.trim();
    if (title.isEmpty) {
      setState(() {
        _error = widget.messages.getMessage('images.empty_title_error');
      });
      return;
    }
    final String notes = _notesController.text.trim();
    Navigator.of(context).pop((
      title: title,
      notes: notes.isEmpty ? null : notes,
      stripExif: _stripExif,
    ));
  }

  @override
  Widget build(BuildContext context) {
    final MessageProvider messages = widget.messages;

    return Dialog(
      insetPadding: const EdgeInsets.symmetric(horizontal: 20, vertical: 24),
      child: ConstrainedBox(
        constraints: const BoxConstraints(maxWidth: 440),
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                widget.dialogTitle,
                style: const TextStyle(
                  fontSize: 18,
                  fontWeight: FontWeight.bold,
                  color: AppTheme.navyText,
                ),
              ),
              const SizedBox(height: 16),
              Text(
                messages.getMessage('images.title_label'),
                style: const TextStyle(
                  fontSize: 13,
                  fontWeight: FontWeight.bold,
                  color: AppTheme.navyText,
                ),
              ),
              const SizedBox(height: 6),
              TextField(
                key: const Key('image_metadata_title_input'),
                controller: _titleController,
                maxLength: VaultImage.maxTitleLength,
                decoration: InputDecoration(
                  fillColor: AppTheme.surface,
                  counterText: '',
                  hintText: messages.getMessage('images.title_hint'),
                ),
              ),
              const SizedBox(height: 14),
              Text(
                messages.getMessage('images.notes_label'),
                style: const TextStyle(
                  fontSize: 13,
                  fontWeight: FontWeight.bold,
                  color: AppTheme.navyText,
                ),
              ),
              const SizedBox(height: 6),
              TextField(
                key: const Key('image_metadata_notes_input'),
                controller: _notesController,
                maxLines: 3,
                decoration: InputDecoration(
                  fillColor: AppTheme.surface,
                  hintText: messages.getMessage('images.notes_hint'),
                ),
              ),
              if (widget.showStripExifOption) ...[
                const SizedBox(height: 12),
                Container(
                  decoration: BoxDecoration(
                    color: AppTheme.secondaryBlueFill,
                    borderRadius: BorderRadius.circular(12),
                    border: Border.all(color: AppTheme.secondaryBlueBorder),
                  ),
                  child: CheckboxListTile(
                    key: const Key('image_strip_exif_checkbox'),
                    value: _stripExif,
                    activeColor: AppTheme.primaryBlue,
                    dense: true,
                    controlAffinity: ListTileControlAffinity.leading,
                    title: Text(
                      messages.getMessage('images.strip_exif_label'),
                      style: const TextStyle(
                        fontSize: 13,
                        fontWeight: FontWeight.w700,
                        color: AppTheme.navyText,
                      ),
                    ),
                    subtitle: Text(
                      messages.getMessage('images.strip_exif_subtitle'),
                      style: const TextStyle(
                        fontSize: 11.5,
                        color: AppTheme.secondaryText,
                        height: 1.3,
                      ),
                    ),
                    onChanged: (bool? value) {
                      setState(() => _stripExif = value ?? true);
                    },
                  ),
                ),
              ],
              if (_error != null) ...[
                const SizedBox(height: 8),
                Text(
                  _error!,
                  style: const TextStyle(
                    fontSize: 12.5,
                    color: AppTheme.dangerRed,
                  ),
                ),
              ],
              const SizedBox(height: 20),
              Row(
                children: [
                  Expanded(
                    child: OutlinedButton(
                      style: OutlinedButton.styleFrom(
                        minimumSize: const Size(0, 44),
                      ),
                      onPressed: () => Navigator.of(context).pop(null),
                      child: Text(messages.getMessage('common.cancel')),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: ElevatedButton(
                      key: const Key('image_metadata_confirm_button'),
                      style: ElevatedButton.styleFrom(
                        minimumSize: const Size(0, 44),
                      ),
                      onPressed: _submit,
                      child: Text(widget.confirmLabel),
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}

/// Interactive encrypted image viewer with carousel navigation (Previous/Next
/// buttons and keyboard arrow keys) that decrypts each photo on demand and
/// wipes plaintext image buffers when switching images or closing.
class _EncryptedImageViewerDialog extends StatefulWidget {
  const _EncryptedImageViewerDialog({
    required this.images,
    required this.initialIndex,
    required this.initialBytes,
    required this.loadFullBytes,
    required this.messages,
    required this.onEdit,
    required this.onExportEncrypted,
    required this.onDelete,
    required this.onSendToStego,
  });

  final List<VaultImage> images;
  final int initialIndex;
  final Uint8List initialBytes;
  final Future<Uint8List?> Function(String id) loadFullBytes;
  final MessageProvider messages;
  final Future<VaultImage?> Function(VaultImage image) onEdit;
  final Future<void> Function(VaultImage image, Uint8List bytes)
      onExportEncrypted;
  final Future<bool> Function(VaultImage image) onDelete;
  final void Function(VaultImage image, Uint8List bytes) onSendToStego;

  @override
  State<_EncryptedImageViewerDialog> createState() =>
      _EncryptedImageViewerDialogState();
}

class _EncryptedImageViewerDialogState
    extends State<_EncryptedImageViewerDialog> {
  late List<VaultImage> _images;
  late int _currentIndex;
  Uint8List? _currentBytes;
  bool _isLoadingImage = false;
  bool _changedAny = false;

  @override
  void initState() {
    super.initState();
    _images = List<VaultImage>.from(widget.images);
    _currentIndex = widget.initialIndex;
    _currentBytes = widget.initialBytes;
  }

  @override
  void dispose() {
    _wipeCurrentBytes();
    super.dispose();
  }

  void _wipeCurrentBytes() {
    final Uint8List? bytes = _currentBytes;
    if (bytes != null) {
      bytes.fillRange(0, bytes.length, 0);
      _currentBytes = null;
    }
  }

  Future<void> _navigateToIndex(int targetIndex) async {
    if (_isLoadingImage ||
        targetIndex < 0 ||
        targetIndex >= _images.length ||
        targetIndex == _currentIndex) {
      return;
    }

    setState(() => _isLoadingImage = true);

    final Uint8List? loaded =
        await widget.loadFullBytes(_images[targetIndex].id);
    if (!mounted) {
      loaded?.fillRange(0, loaded.length, 0);
      return;
    }

    if (loaded != null) {
      _wipeCurrentBytes();
      setState(() {
        _currentIndex = targetIndex;
        _currentBytes = loaded;
        _isLoadingImage = false;
      });
    } else {
      setState(() => _isLoadingImage = false);
    }
  }

  Future<void> _handleDeleteCurrent() async {
    final VaultImage current = _images[_currentIndex];
    final bool deleted = await widget.onDelete(current);
    if (!deleted || !mounted) return;

    _changedAny = true;
    _images.removeAt(_currentIndex);
    if (_images.isEmpty) {
      Navigator.of(context).pop(true);
      return;
    }

    final int nextIndex =
        _currentIndex >= _images.length ? _images.length - 1 : _currentIndex;
    setState(() => _isLoadingImage = true);
    final Uint8List? loaded = await widget.loadFullBytes(_images[nextIndex].id);
    if (!mounted) {
      loaded?.fillRange(0, loaded.length, 0);
      return;
    }

    _wipeCurrentBytes();
    setState(() {
      _currentIndex = nextIndex;
      _currentBytes = loaded;
      _isLoadingImage = false;
    });
  }

  @override
  Widget build(BuildContext context) {
    final VaultImage image = _images[_currentIndex];
    final Uint8List? bytes = _currentBytes;
    final MessageProvider messages = widget.messages;
    final bool hasMultiple = _images.length > 1;
    final bool canGoPrev = _currentIndex > 0;
    final bool canGoNext = _currentIndex < _images.length - 1;

    return CallbackShortcuts(
      bindings: <ShortcutActivator, VoidCallback>{
        const SingleActivator(LogicalKeyboardKey.arrowLeft): () {
          if (canGoPrev) _navigateToIndex(_currentIndex - 1);
        },
        const SingleActivator(LogicalKeyboardKey.arrowRight): () {
          if (canGoNext) _navigateToIndex(_currentIndex + 1);
        },
      },
      child: Focus(
        autofocus: true,
        child: Dialog(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 780, maxHeight: 700),
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Row(
                    children: [
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Wrap(
                              crossAxisAlignment: WrapCrossAlignment.center,
                              spacing: 8,
                              children: [
                                Text(
                                  image.title,
                                  key: const Key('viewer_image_title'),
                                  style: const TextStyle(
                                    fontSize: 18,
                                    fontWeight: FontWeight.bold,
                                    color: AppTheme.navyText,
                                  ),
                                ),
                                if (hasMultiple)
                                  Container(
                                    key: const Key('viewer_carousel_counter'),
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 8,
                                      vertical: 2.5,
                                    ),
                                    decoration: BoxDecoration(
                                      color: AppTheme.secondaryBlueFill,
                                      borderRadius: BorderRadius.circular(10),
                                    ),
                                    child: Text(
                                      '${_currentIndex + 1} / ${_images.length}',
                                      style: const TextStyle(
                                        fontSize: 12,
                                        fontWeight: FontWeight.w700,
                                        color: AppTheme.primaryBlue,
                                      ),
                                    ),
                                  ),
                              ],
                            ),
                            const SizedBox(height: 2),
                            Text(
                              '${image.originalFileName}  •  ${image.width}×${image.height}',
                              style: const TextStyle(
                                fontSize: 12,
                                color: AppTheme.secondaryText,
                              ),
                            ),
                          ],
                        ),
                      ),
                      IconButton(
                        icon: const Icon(Icons.close),
                        onPressed: () => Navigator.of(context).pop(_changedAny),
                      ),
                    ],
                  ),
                  if (image.notes != null && image.notes!.isNotEmpty) ...[
                    const SizedBox(height: 8),
                    Text(
                      image.notes!,
                      style: const TextStyle(
                        fontSize: 13,
                        color: AppTheme.secondaryText,
                      ),
                    ),
                  ],
                  const SizedBox(height: 12),
                  Expanded(
                    child: Stack(
                      children: [
                        Container(
                          width: double.infinity,
                          height: double.infinity,
                          decoration: BoxDecoration(
                            color: AppTheme.background,
                            borderRadius: BorderRadius.circular(12),
                            border: Border.all(color: AppTheme.border),
                          ),
                          child: ClipRRect(
                            borderRadius: BorderRadius.circular(11),
                            child: _isLoadingImage || bytes == null
                                ? const Center(
                                    child: CircularProgressIndicator(),
                                  )
                                : InteractiveViewer(
                                    minScale: 0.5,
                                    maxScale: 4.0,
                                    child: Center(
                                      child: Image.memory(
                                        bytes,
                                        fit: BoxFit.contain,
                                      ),
                                    ),
                                  ),
                          ),
                        ),
                        if (hasMultiple && canGoPrev)
                          Positioned(
                            left: 10,
                            top: 0,
                            bottom: 0,
                            child: Center(
                              child: Tooltip(
                                message: messages.getMessage(
                                  'images.viewer_prev_tooltip',
                                ),
                                child: Material(
                                  color: AppTheme.navyText
                                      .withValues(alpha: 0.72),
                                  shape: const CircleBorder(),
                                  child: IconButton(
                                    key: const Key('viewer_prev_image_button'),
                                    icon: const Icon(
                                      Icons.chevron_left_rounded,
                                      color: Colors.white,
                                      size: 26,
                                    ),
                                    onPressed: _isLoadingImage
                                        ? null
                                        : () =>
                                            _navigateToIndex(_currentIndex - 1),
                                  ),
                                ),
                              ),
                            ),
                          ),
                        if (hasMultiple && canGoNext)
                          Positioned(
                            right: 10,
                            top: 0,
                            bottom: 0,
                            child: Center(
                              child: Tooltip(
                                message: messages.getMessage(
                                  'images.viewer_next_tooltip',
                                ),
                                child: Material(
                                  color: AppTheme.navyText
                                      .withValues(alpha: 0.72),
                                  shape: const CircleBorder(),
                                  child: IconButton(
                                    key: const Key('viewer_next_image_button'),
                                    icon: const Icon(
                                      Icons.chevron_right_rounded,
                                      color: Colors.white,
                                      size: 26,
                                    ),
                                    onPressed: _isLoadingImage
                                        ? null
                                        : () =>
                                            _navigateToIndex(_currentIndex + 1),
                                  ),
                                ),
                              ),
                            ),
                          ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 14),
                  Wrap(
                    alignment: WrapAlignment.end,
                    spacing: 8,
                    runSpacing: 8,
                    children: [
                      OutlinedButton.icon(
                        key: const Key('viewer_send_to_stego_button'),
                        onPressed: bytes == null
                            ? null
                            : () => widget.onSendToStego(image, bytes),
                        icon: const Icon(Icons.search_outlined, size: 17),
                        label: Text(messages.getMessage('images.stego_action')),
                      ),
                      OutlinedButton.icon(
                        key: const Key('viewer_edit_image_button'),
                        onPressed: () async {
                          final VaultImage? updated =
                              await widget.onEdit(image);
                          if (updated != null && mounted) {
                            setState(() {
                              _images[_currentIndex] = updated;
                              _changedAny = true;
                            });
                          }
                        },
                        icon: const Icon(Icons.edit_outlined, size: 17),
                        label: Text(messages.getMessage('images.edit_button')),
                      ),
                      ElevatedButton.icon(
                        key: const Key('viewer_export_image_button'),
                        onPressed: bytes == null
                            ? null
                            : () => widget.onExportEncrypted(image, bytes),
                        icon: const Icon(
                          Icons.enhanced_encryption_outlined,
                          size: 17,
                        ),
                        label:
                            Text(messages.getMessage('images.export_button')),
                      ),
                      OutlinedButton.icon(
                        key: const Key('viewer_delete_image_button'),
                        style: AppTheme.dangerButtonStyle(),
                        onPressed: _handleDeleteCurrent,
                        icon: const Icon(Icons.delete_outline, size: 17),
                        label:
                            Text(messages.getMessage('images.delete_button')),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}
