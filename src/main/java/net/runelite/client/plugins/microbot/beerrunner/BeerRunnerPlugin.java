package net.runelite.client.plugins.microbot.beerrunner;

import com.google.inject.Provides;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.microbot.PluginConstants;
import net.runelite.client.ui.overlay.OverlayManager;

import javax.inject.Inject;
import java.awt.*;

@PluginDescriptor(
        name = PluginDescriptor.Basm + "Beer Runner",
        description = "Buy beer at cheap and bank it",
        tags = {"collecting", "flipping", "microbot"},
        version = BeerRunnerPlugin.version,
        minClientVersion = "2.0.13",
        cardUrl = "",
        iconUrl = "",
        enabledByDefault = PluginConstants.DEFAULT_ENABLED,
        isExternal = PluginConstants.IS_EXTERNAL
)

@Slf4j
public class BeerRunnerPlugin extends Plugin {
    public final static String version = "1.0.0";

    @Inject
    private BeerRunnerConfig config;
    @Provides
    BeerRunnerConfig provideConfig(ConfigManager configManager) {
        return configManager.getConfig(BeerRunnerConfig.class);
    }

    private BeerRunnerScript script;

    @Override
    protected void startUp() throws AWTException {
        script = new BeerRunnerScript();
        script.run(config);
    }

    protected void shutDown() {
        script.shutdown();
    }
}
