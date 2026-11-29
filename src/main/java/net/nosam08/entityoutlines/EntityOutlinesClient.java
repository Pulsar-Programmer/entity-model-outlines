package net.nosam08.entityoutlines;

import com.mojang.blaze3d.platform.InputConstants;
import main.walksy.lib.api.config.Config;
import main.walksy.lib.api.config.value.WLKeyMapping;
import main.walksy.lib.core.gui.WalksyLibPanelScreen;
import main.walksy.lib.core.platform.WLClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.nosam08.entityoutlines.config.EntityOutlinesConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EntityOutlinesClient implements ClientModInitializer {
    public static final String MOD_ID = "entityoutlines";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final EntityOutlinesConfig CONFIG = new EntityOutlinesConfig();

    public static final WLKeyMapping TOGGLE_KEY = WLKeyMapping.create(
        "Toggle Entity Outlines",
        InputConstants.UNKNOWN.getValue(),
        "Entity Outlines"
    );

    public static final WLKeyMapping TOGGLE_HITBOX_KEY = WLKeyMapping.create(
        "Toggle Hitbox Highlight",
        InputConstants.UNKNOWN.getValue(),
        "Entity Outlines"
    );

    public static final WLKeyMapping OPEN_CONFIG_KEY = WLKeyMapping.create(
        "Open Entity Outlines Config",
        InputConstants.UNKNOWN.getValue(),
        "Entity Outlines"
    );

    private static Config walksyConfig;
    private static final EntityFilterMatcher ENTITY_MATCHER = new EntityFilterMatcher();

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        LOGGER.info("Entity Outlines initialized.");
    }

    private void onClientTick(Minecraft client) {
        while (TOGGLE_KEY.consumeClick()) {
            CONFIG.enabled = !CONFIG.enabled;
            saveConfig();
            if (client.player != null) {
                client.player.displayClientMessage(
                    Component.literal("Entity Outlines: " + (CONFIG.enabled ? "Enabled" : "Disabled")), true
                );
            }
        }
        while (TOGGLE_HITBOX_KEY.consumeClick()) {
            CONFIG.highlightHitbox = !CONFIG.highlightHitbox;
            saveConfig();
            if (client.player != null) {
                client.player.displayClientMessage(
                    Component.literal("Entity Hitboxes: " + (CONFIG.highlightHitbox ? "Enabled" : "Disabled")), true
                );
            }
        }
        while (OPEN_CONFIG_KEY.consumeClick()) {
            WLClient.setScreen(new WalksyLibPanelScreen(WLClient.screen(), "Entity Outlines").preselect(MOD_ID));
        }
    }

    public static boolean shouldHighlightModel(Minecraft client, Entity entity) {
        if (!CONFIG.enabled || !CONFIG.highlightModel || entity == null) {
            return false;
        }
        if (isFirstPersonCameraEntity(client, entity) || client.crosshairPickEntity != entity) {
            return false;
        }
        ENTITY_MATCHER.updateIfNeeded(CONFIG.entityFilterList);
        return ENTITY_MATCHER.shouldHighlight(entity, CONFIG.entityFilterMode);
    }

    public static boolean shouldHighlightHitbox(Minecraft client, Entity entity) {
        if (!CONFIG.enabled || !CONFIG.highlightHitbox || entity == null) {
            return false;
        }
        if (isFirstPersonCameraEntity(client, entity) || client.crosshairPickEntity != entity) {
            return false;
        }
        ENTITY_MATCHER.updateIfNeeded(CONFIG.entityFilterList);
        return ENTITY_MATCHER.shouldHighlight(entity, CONFIG.entityFilterMode);
    }

    private static boolean isFirstPersonCameraEntity(Minecraft client, Entity entity) {
        return entity == client.getCameraEntity() && client.options.getCameraType().isFirstPerson();
    }

    private static void saveConfig() {
        if (walksyConfig != null) {
            walksyConfig.saveAndNotify();
        }
    }

    public static Config getConfig() {
        return walksyConfig;
    }

    public static void setConfig(Config config) {
        walksyConfig = config;
    }
}
