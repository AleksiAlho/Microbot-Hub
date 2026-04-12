package net.runelite.client.plugins.microbot.beerrunner;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("beerrunner")
public interface BeerRunnerConfig extends Config {
    @ConfigItem(
            keyName = "instructions",
            name = "Instructions",
            description = "How to use plugin",
            position = 0
    )
    default String Instructions() {
        return "Go to The Windbreaker shop or bank in Quetzacalli Gorge, start script.";
    }
}
