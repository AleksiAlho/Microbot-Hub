package net.runelite.client.plugins.microbot.ultracomposter;

import com.google.inject.Provides;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.microbot.PluginConstants;

import javax.inject.Inject;
import java.awt.*;

@PluginDescriptor(
        name = PluginDescriptor.Basm + "Ultracomposter",
        description = "Craft and bank ultracompost",
        tags = {"crafting", "flipping", "microbot"},
        version = UltracomposterPlugin.version,
        minClientVersion = "2.0.13",
        cardUrl = "",
        iconUrl = "",
        enabledByDefault = PluginConstants.DEFAULT_ENABLED,
        isExternal = PluginConstants.IS_EXTERNAL
)

@Slf4j
public class UltracomposterPlugin extends Plugin {
    public final static String version = "1.0.1";

    @Inject
    private UltracomposterConfig config;

    @Provides
    UltracomposterConfig provideConfig(ConfigManager configManager) {
        return configManager.getConfig(UltracomposterConfig.class);
    }

    private UltracomposterScript script;

    @Override
    protected void startUp() throws AWTException {
        script = new UltracomposterScript();
        script.run(config);
    }

    protected void shutDown() {
        script.shutdown();
    }
}
