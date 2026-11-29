package net.nosam08.entityoutlines.config;

import java.util.ArrayList;
import java.util.List;
import main.walksy.lib.api.WalksyLibConfig;
import main.walksy.lib.api.config.Config;
import main.walksy.lib.api.config.PathUtils;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.api.config.option.OptionGroup;
import main.walksy.lib.api.config.option.Options;
import net.nosam08.entityoutlines.EntityOutlinesClient;

public class EntityOutlinesConfigDefinition implements WalksyLibConfig {

    @Override
    public Config define() {
        final EntityOutlinesConfig def = new EntityOutlinesConfig();
        final EntityOutlinesConfig cfg = EntityOutlinesClient.CONFIG;

        final OptionGroup general = OptionGroup.builder("General")
            .option(Options.ofBoolean("Enable Entity Outlines",
                () -> cfg.enabled, def.enabled, v -> cfg.enabled = v)
                .description("Master toggle for Entity Outlines.")
                .build())
            .option(Options.ofBoolean("Highlight Entity Model",
                () -> cfg.highlightModel, def.highlightModel, v -> cfg.highlightModel = v)
                .description("Highlights the targeted entity's 3D model (not the hitbox).")
                .build())
            .option(Options.ofColor("Model Outline Color",
                () -> cfg.outlineColor, def.outlineColor.copy(), v -> cfg.outlineColor = v)
                .description("Color of the entity model outline.")
                .build())
            .option(Options.ofNumber("Model Outline Thickness",
                () -> cfg.outlineLineWidth, def.outlineLineWidth, v -> cfg.outlineLineWidth = v)
                .range(0.5, 10.0, 0.5)
                .description("Line thickness for the entity model outline.")
                .build())
            .build();

        final OptionGroup entityFilter = OptionGroup.builder("Entity Filter")
            .option(Options.ofEnum("Entity Filter Mode",
                () -> cfg.entityFilterMode, def.entityFilterMode, v -> cfg.entityFilterMode = v, FilterMode.class)
                .description("BLACKLIST highlights all entities except those in the list. WHITELIST only highlights entities matching the list.")
                .build())
            .option(Options.ofSelectionList("Filtered Entities & Tags",
                () -> cfg.entityFilterList, new ArrayList<>(def.entityFilterList), v -> cfg.entityFilterList = new ArrayList<>(v),
                EntityFilterEntries.INSTANCE)
                .description("Entity IDs (e.g. minecraft:armor_stand) and entity tags (e.g. #minecraft:skeletons).")
                .noSpaces()
                .build())
            .option(Options.ofButton("Prefill Hard-to-See Entities", () -> applyEntityPreset(cfg, EntityOutlinesConfig.HARD_TO_SEE_PRESET))
                .description("Populates the list with hard-to-see entities (item frames, armor stands, paintings, leash knots, end crystals, arrows, etc.).")
                .build())
            .option(Options.ofButton("Clear Entity Filter List", () -> applyEntityPreset(cfg, List.of()))
                .description("Clears all entities and tags from the filter list.")
                .build())
            .build();

        final OptionGroup hitbox = OptionGroup.builder("Hitbox")
            .option(Options.ofBoolean("Highlight Entity Hitbox",
                () -> cfg.highlightHitbox, def.highlightHitbox, v -> cfg.highlightHitbox = v)
                .description("Renders custom hitboxes for the targeted entity without needing F3+B.")
                .build())
            .option(Options.ofColor("Hitbox Color",
                () -> cfg.hitboxColor, def.hitboxColor.copy(), v -> cfg.hitboxColor = v)
                .description("Color of custom entity hitboxes.")
                .build())
            .option(Options.ofNumber("Hitbox Line Width",
                () -> cfg.hitboxLineWidth, def.hitboxLineWidth, v -> cfg.hitboxLineWidth = v)
                .range(0.5, 10.0, 0.5)
                .description("Line thickness for custom entity hitboxes.")
                .build())
            .option(Options.ofBoolean("Hide Vanilla Eye & Look Lines",
                () -> cfg.hideVanillaDebugExtras, def.hideVanillaDebugExtras, v -> cfg.hideVanillaDebugExtras = v)
                .description("Hides the red eye-height box and blue look-direction vector in vanilla F3+B hitboxes.")
                .build())
            .build();

        final OptionGroup keybinds = OptionGroup.builder("Keybinds")
            .option(Options.ofKeybind("Toggle Entity Outlines", EntityOutlinesClient.TOGGLE_KEY)
                .description("Keybind to toggle Entity Outlines on or off.")
                .build())
            .option(Options.ofKeybind("Toggle Hitbox Highlight", EntityOutlinesClient.TOGGLE_HITBOX_KEY)
                .description("Keybind to toggle custom hitbox rendering on or off.")
                .build())
            .option(Options.ofKeybind("Open Entity Outlines Config", EntityOutlinesClient.OPEN_CONFIG_KEY)
                .description("Keybind to open the Entity Outlines config menu.")
                .build())
            .build();

        return Config.builder()
            .path(PathUtils.ofConfigDir("entityoutlines"))
            .category(Category.builder("General").group(general).build())
            .category(Category.builder("Entity Filter").group(entityFilter).build())
            .category(Category.builder("Hitbox").group(hitbox).build())
            .category(Category.builder("Keybinds").group(keybinds).build())
            .build();
    }

    private static void applyEntityPreset(EntityOutlinesConfig cfg, List<String> preset) {
        cfg.entityFilterList.clear();
        cfg.entityFilterList.addAll(preset);
        saveConfig();
    }

    private static void saveConfig() {
        Config walkConfig = EntityOutlinesClient.getConfig();
        if (walkConfig != null) {
            walkConfig.saveAndNotify();
        }
    }
}
