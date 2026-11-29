package net.nosam08.entityoutlines.config;

import java.util.ArrayList;
import java.util.List;
import main.walksy.lib.api.config.value.ListEntries;
import main.walksy.lib.api.config.value.ListIcon;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

/**
 * Provides entity type IDs and entity type tags ({@code #namespace:tag}) for WalksyLib's
 * selection list picker, while still allowing custom entries.
 */
public final class EntityFilterEntries implements ListEntries {
    public static final EntityFilterEntries INSTANCE = new EntityFilterEntries();

    private final ListEntries entities = ListEntries.entities();

    private EntityFilterEntries() {
    }

    @Override
    public List<String> values() {
        List<String> combined = new ArrayList<>();
        BuiltInRegistries.ENTITY_TYPE.getTags()
            .filter(named -> named.size() > 0)
            .map(named -> "#" + named.key().location())
            .sorted()
            .forEach(combined::add);
        combined.addAll(entities.values());
        return combined;
    }

    @Override
    public String label(String value) {
        if (value != null && value.startsWith("#")) {
            return "Tag: " + value;
        }
        return entities.label(value);
    }

    @Override
    public ListIcon icon(String value) {
        if (value != null && value.startsWith("#")) {
            ResourceLocation id = ResourceLocation.tryParse(value.substring(1).trim());
            if (id != null) {
                TagKey<EntityType<?>> tagKey = TagKey.create(Registries.ENTITY_TYPE, id);
                for (Holder<EntityType<?>> holder : BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(tagKey)) {
                    ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(holder.value());
                    return entities.icon(entityId.toString());
                }
            }
            return null;
        }
        return entities.icon(value);
    }

    @Override
    public boolean allowsCustom() {
        return true;
    }
}
