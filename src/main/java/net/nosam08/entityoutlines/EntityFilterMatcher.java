package net.nosam08.entityoutlines;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.nosam08.entityoutlines.config.FilterMode;

/**
 * Matches {@link Entity} instances against configured entity IDs and {@code #namespace:tag} entries.
 */
public final class EntityFilterMatcher {
    private List<String> lastEntries = List.of();
    private Set<ResourceLocation> entityIds = Set.of();
    private Set<TagKey<EntityType<?>>> tagKeys = Set.of();

    public void updateIfNeeded(List<String> entries) {
        if (entries == null) {
            entries = List.of();
        }
        if (entries.equals(lastEntries)) {
            return;
        }
        Set<ResourceLocation> nextIds = new HashSet<>();
        Set<TagKey<EntityType<?>>> nextTags = new HashSet<>();
        for (String raw : entries) {
            if (raw == null) {
                continue;
            }
            String trimmed = raw.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.startsWith("#")) {
                ResourceLocation id = ResourceLocation.tryParse(trimmed.substring(1).trim());
                if (id != null) {
                    nextTags.add(TagKey.create(Registries.ENTITY_TYPE, id));
                }
            } else {
                ResourceLocation id = ResourceLocation.tryParse(trimmed);
                if (id != null) {
                    nextIds.add(id);
                }
            }
        }
        this.lastEntries = List.copyOf(entries);
        this.entityIds = nextIds;
        this.tagKeys = nextTags;
    }

    public boolean matches(Entity entity) {
        if (entity == null) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (entityIds.contains(id)) {
            return true;
        }
        for (TagKey<EntityType<?>> tag : tagKeys) {
            if (entity.getType().is(tag)) {
                return true;
            }
        }
        return false;
    }

    public boolean shouldHighlight(Entity entity, FilterMode mode) {
        if (entity == null) {
            return false;
        }
        boolean matched = matches(entity);
        return mode == FilterMode.WHITELIST ? matched : !matched;
    }
}
