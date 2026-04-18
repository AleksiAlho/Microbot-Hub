package net.runelite.client.plugins.microbot.highalch;

import com.google.inject.Provides;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.microbot.PluginConstants;

import javax.inject.Inject;
import java.awt.*;
import java.util.Objects;

@PluginDescriptor(
        name = PluginDescriptor.Basm + "HighAlch",
        description = "High alch an item from your bank",
        tags = {"magic", "high alch", "ha", "microbot"},
        version = HighAlchPlugin.version,
        minClientVersion = "2.0.13",
        cardUrl = "",
        iconUrl = "",
        enabledByDefault = PluginConstants.DEFAULT_ENABLED,
        isExternal = PluginConstants.IS_EXTERNAL
)

@Slf4j
public class HighAlchPlugin extends Plugin {
    public final static String version = "1.0.0";

    @Inject
    private HighAlchConfig config;

    @Provides
    HighAlchConfig provideConfig(ConfigManager configManager) {
        return configManager.getConfig(HighAlchConfig.class);
    }

    private HighAlchScript script;

    @Override
    protected void startUp() throws AWTException {
        script = new HighAlchScript();
        script.run(config);
    }

    protected void shutdown() {
        script.shutdown();
    }
}
