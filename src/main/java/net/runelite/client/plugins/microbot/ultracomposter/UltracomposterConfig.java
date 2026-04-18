package net.runelite.client.plugins.microbot.ultracomposter;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("ultracomposter")
public interface UltracomposterConfig extends Config {
    @ConfigItem(
            keyName = "instructions",
            name = "Instructions",
            description = "How to use plugin",
            position = 0
    )
    default String Instructions() {
        return "Go near a bank where you you have volcanic ash and supercompost, and enable the script.";
    }
}
