1.0.1+26.4.1
- Port the 26.3 release to Minecraft 26.4.1 with Fabric Loader 0.20.1 and Fabric API 0.169.3.
- Install the accompanying WalksyLib 2.0.10 build for 26.4.1 to configure outlines and hitboxes.

1.0.1+26.3
- Keep entity models visible and outlined, including primed TNT, TNT minecart cargo, item frames, and falling blocks.
- Outline the Ender Dragon and highlight the targeted body part's hitbox.
- Honor custom hitbox opacity and show hitboxes for targetable invisible entities.
- Highlight arrows in reach when no vanilla entity is targeted, with block occlusion and entity filtering.

1.0.0+26.3
- Initial release of Entity Outlines for Minecraft 26.3 (Fabric)
- WalksyLib configuration screen with Mod Menu integration
- Entity model glow outlines when targeted in reach (or for all visible entities) with custom color support
- Entity ID and `#namespace:tag` filtering with Whitelist and Blacklist modes
- Optional custom entity hitbox rendering (color, line width, targeted-only, and vanilla debug eye-line/look-vector toggle)
- Particle manager to suppress explosion particles or filter specific particle types
