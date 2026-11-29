package net.nosam08.entityoutlines.config;

import main.walksy.lib.api.WalksyLibApi;
import main.walksy.lib.api.config.Config;
import net.nosam08.entityoutlines.EntityOutlinesClient;

public class EntityOutlinesWalksyApi implements WalksyLibApi {

    @Override
    public Config define() {
        return new EntityOutlinesConfigDefinition().define();
    }

    @Override
    public Config getConfig() {
        Config config = getOrCreateConfig();
        EntityOutlinesClient.setConfig(config);
        return config;
    }
}
