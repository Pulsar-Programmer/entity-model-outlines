<img src="https://raw.githubusercontent.com/Pulsar-Programmer/entity-model-outlines/main/src/main/resources/assets/entityoutlines/icon.png" width="64" height="64" alt="">

# Entity Outlines

A client-side Fabric mod that highlights the entity under your crosshair. Customize model outlines and hitboxes with **WalksyLib** and **Mod Menu**.

## Minecraft 26.4.1

Install both JARs from the [26.4.1 release](https://github.com/Pulsar-Programmer/entity-model-outlines/releases/tag/v1.0.1%2B26.4.1) with Fabric API 0.169.3 and Fabric Loader 0.20.1 or newer. The included WalksyLib build targets 26.4.1. For development, place that library in `run/mods` before running `./gradlew runClient`.

## Features

- **Entity Model Outlines**: Draws the targeted entity’s model edges with configurable color and thickness. WalksyLib also provides rainbow and pulse colors.
- **Whitelist / Blacklist Entity & Tag Filtering**: Filter by entity ID (e.g. `minecraft:armor_stand`, `minecraft:item_frame`) or entity tag (e.g. `#minecraft:skeletons`), with a one-click preset for hard-to-see entities.
- **Customizable Hitboxes**: Optionally render entity hitboxes with custom color, line width, and an option to hide vanilla F3+B eye height / look vector debug lines.
- **Keybinds**: Toggle Entity Outlines, toggle Hitbox highlighting, or open the WalksyLib config screen directly.

## Screenshots

![Model outline](https://raw.githubusercontent.com/Pulsar-Programmer/entity-model-outlines/main/assets/gallery/model-outline.png)

![Custom hitbox](https://raw.githubusercontent.com/Pulsar-Programmer/entity-model-outlines/main/assets/gallery/custom-hitbox.png)

![Mod configuration](https://raw.githubusercontent.com/Pulsar-Programmer/entity-model-outlines/main/assets/gallery/mod-configuration.png)
