import 'package:flutter/material.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/felink_mascot.dart';

/// Hub overview displayed immediately upon opening or creating a Felink vault.
///
/// Renders protection modules in a clean **2-per-row** grid featuring each
/// section's live animated Felink mascot. Vault-level actions (export, edit,
/// exit) live in the dedicated Felink bottom footer bar.
class VaultOverviewSection extends StatelessWidget {
  /// Creates a [VaultOverviewSection].
  const VaultOverviewSection({
    super.key,
    required this.credentialsCount,
    required this.imagesCount,
    required this.messageProvider,
    required this.onOpenCredentials,
    required this.onOpenImages,
    required this.onOpenSteganography,
  });

  /// Number of credentials stored in the currently unlocked vault.
  final int credentialsCount;

  /// Number of encrypted private images stored in the currently unlocked vault.
  final int imagesCount;

  /// Localized string provider for section titles and descriptions.
  final MessageProvider messageProvider;

  /// Callback opening the Credentials management section.
  final VoidCallback onOpenCredentials;

  /// Callback opening the Private Encrypted Images section.
  final VoidCallback onOpenImages;

  /// Callback opening the Hidden Messages (steganography & `.flkmsg`) section.
  final VoidCallback onOpenSteganography;

  @override
  Widget build(BuildContext context) {
    final MessageProvider messages = messageProvider;

    return SingleChildScrollView(
      padding: const EdgeInsets.all(20),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 840),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(
                messages.getMessage('sections.overview_subtitle'),
                style: const TextStyle(
                  fontSize: 13.5,
                  color: AppTheme.secondaryText,
                  height: 1.4,
                ),
              ),
              const SizedBox(height: 16),
              LayoutBuilder(
                builder: (context, constraints) {
                  final bool compact = constraints.maxWidth < 480;
                  final double spacing = compact ? 12 : 16;
                  final double cardWidth = (constraints.maxWidth - spacing) / 2;

                  final List<Widget> cards = [
                    _ModuleCard(
                      cardKey: const Key('overview_card_credentials'),
                      pose: FelinkMascotPose.credentials,
                      title: messages.getMessage('sections.credentials'),
                      description:
                          messages.getMessage('sections.credentials_desc'),
                      badgeText: credentialsCount == 1
                          ? messages.getMessage('vault.count_single')
                          : messages
                              .getMessage('vault.count_plural')
                              .replaceAll('{count}', '$credentialsCount'),
                      compact: compact,
                      onTap: onOpenCredentials,
                    ),
                    _ModuleCard(
                      cardKey: const Key('overview_card_images'),
                      pose: FelinkMascotPose.images,
                      title: messages.getMessage('sections.images'),
                      description: messages.getMessage('sections.images_desc'),
                      badgeText: imagesCount == 1
                          ? messages.getMessage('images.count_single')
                          : messages
                              .getMessage('images.count_plural')
                              .replaceAll('{count}', '$imagesCount'),
                      compact: compact,
                      onTap: onOpenImages,
                    ),
                    _ModuleCard(
                      cardKey: const Key('overview_card_stego'),
                      pose: FelinkMascotPose.stego,
                      title: messages.getMessage('sections.stego'),
                      description: messages.getMessage('sections.stego_desc'),
                      badgeText: '.flkmsg · PNG LSB',
                      compact: compact,
                      onTap: onOpenSteganography,
                    ),
                  ];

                  final List<Widget> rows = <Widget>[];
                  for (int i = 0; i < cards.length; i += 2) {
                    rows.add(
                      IntrinsicHeight(
                        child: Row(
                          crossAxisAlignment: CrossAxisAlignment.stretch,
                          children: [
                            SizedBox(width: cardWidth, child: cards[i]),
                            SizedBox(width: spacing),
                            if (i + 1 < cards.length)
                              SizedBox(width: cardWidth, child: cards[i + 1])
                            else
                              SizedBox(width: cardWidth),
                          ],
                        ),
                      ),
                    );
                    if (i + 2 < cards.length) {
                      rows.add(SizedBox(height: spacing));
                    }
                  }

                  return Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: rows,
                  );
                },
              ),
              const SizedBox(height: 18),
              Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 14,
                  vertical: 11,
                ),
                decoration: BoxDecoration(
                  color: AppTheme.surface,
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(color: AppTheme.border),
                ),
                child: Row(
                  children: [
                    const Icon(
                      Icons.auto_awesome_outlined,
                      color: AppTheme.accentOrange,
                      size: 19,
                    ),
                    const SizedBox(width: 10),
                    Expanded(
                      child: Text(
                        messages.getMessage('sections.coming_soon_hint'),
                        style: const TextStyle(
                          fontSize: 12.5,
                          color: AppTheme.secondaryText,
                        ),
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
}

class _ModuleCard extends StatefulWidget {
  const _ModuleCard({
    required this.cardKey,
    required this.pose,
    required this.title,
    required this.description,
    required this.badgeText,
    required this.compact,
    required this.onTap,
  });

  final Key cardKey;
  final FelinkMascotPose pose;
  final String title;
  final String description;
  final String badgeText;
  final bool compact;
  final VoidCallback onTap;

  @override
  State<_ModuleCard> createState() => _ModuleCardState();
}

class _ModuleCardState extends State<_ModuleCard> {
  bool _hovered = false;

  @override
  Widget build(BuildContext context) {
    return MouseRegion(
      cursor: SystemMouseCursors.click,
      onEnter: (_) => setState(() => _hovered = true),
      onExit: (_) => setState(() => _hovered = false),
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 180),
        decoration: BoxDecoration(
          color: AppTheme.surface,
          borderRadius: BorderRadius.circular(18),
          border: Border.all(
            color: _hovered
                ? AppTheme.primaryBlue.withValues(alpha: 0.55)
                : AppTheme.cardBorder,
            width: _hovered ? 1.5 : 1.0,
          ),
          boxShadow: [
            BoxShadow(
              color: (_hovered ? AppTheme.primaryBlue : AppTheme.navyText)
                  .withValues(alpha: _hovered ? 0.11 : 0.05),
              blurRadius: _hovered ? 18 : 10,
              offset: Offset(0, _hovered ? 6 : 3),
            ),
          ],
        ),
        child: Material(
          color: Colors.transparent,
          borderRadius: BorderRadius.circular(18),
          child: InkWell(
            key: widget.cardKey,
            borderRadius: BorderRadius.circular(18),
            onTap: widget.onTap,
            child: Padding(
              padding: EdgeInsets.all(widget.compact ? 14 : 18),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Center(
                    child: FelinkMascot(
                      pose: widget.pose,
                      size: widget.compact ? 78 : 96,
                      interactive: false,
                    ),
                  ),
                  SizedBox(height: widget.compact ? 8 : 12),
                  Text(
                    widget.title,
                    textAlign: TextAlign.center,
                    maxLines: 2,
                    overflow: TextOverflow.ellipsis,
                    style: TextStyle(
                      fontSize: widget.compact ? 14.5 : 16.5,
                      fontWeight: FontWeight.w800,
                      color: AppTheme.navyText,
                    ),
                  ),
                  const SizedBox(height: 6),
                  Center(
                    child: Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 9,
                        vertical: 3,
                      ),
                      decoration: BoxDecoration(
                        color: AppTheme.secondaryBlueFill,
                        borderRadius: BorderRadius.circular(10),
                      ),
                      child: Text(
                        widget.badgeText,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                        style: const TextStyle(
                          fontSize: 11,
                          fontWeight: FontWeight.w700,
                          color: AppTheme.primaryBlue,
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(height: 8),
                  Expanded(
                    child: Text(
                      widget.description,
                      textAlign: TextAlign.center,
                      style: TextStyle(
                        fontSize: widget.compact ? 11.5 : 12.5,
                        color: AppTheme.secondaryText,
                        height: 1.38,
                      ),
                    ),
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
