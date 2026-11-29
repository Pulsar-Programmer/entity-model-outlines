package net.nosam08.entityoutlines.config;

import java.util.ArrayList;
import java.util.List;
import main.walksy.lib.api.config.value.WLColor;

public class EntityOutlinesConfig {
    public static final List<String> HARD_TO_SEE_PRESET = List.of(
        "minecraft:item_frame",
        "minecraft:glow_item_frame",
        "minecraft:painting",
        "minecraft:leash_knot",
        "minecraft:armor_stand",
        "minecraft:end_crystal",
        "minecraft:interaction",
        "minecraft:wind_charge",
        "minecraft:ender_pearl",
        "#minecraft:arrows"
    );

    /** Master toggle for Entity Outlines. */
    public boolean enabled = true;

    /** Whether to highlight the targeted entity's 3D model. */
    public boolean highlightModel = true;

    /** Color used for the entity model outline. */
    public WLColor outlineColor = new WLColor(0, 220, 255, 255);

    /** Line thickness for the entity model outline. */
    public double outlineLineWidth = 2.0;

    /** Whether the entity list acts as a blacklist or whitelist. */
    public FilterMode entityFilterMode = FilterMode.BLACKLIST;

    /** Entity IDs (e.g. minecraft:armor_stand) and entity tags (e.g. #minecraft:skeletons). */
    public List<String> entityFilterList = new ArrayList<>();

    /** Whether to render custom entity hitboxes for targeted entities. */
    public boolean highlightHitbox = false;

    /** Color used for custom entity hitboxes. */
    public WLColor hitboxColor = new WLColor(255, 255, 255, 255);

    /** Line thickness for custom entity hitboxes. */
    public double hitboxLineWidth = 2.0;

    /** Hides vanilla F3+B eye height box and look direction vector. */
    public boolean hideVanillaDebugExtras = false;
}
