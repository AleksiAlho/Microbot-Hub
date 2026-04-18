package net.runelite.client.plugins.microbot.highalch;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("highalch")
public interface HighAlchConfig extends Config {
    @ConfigItem(
            keyName = "instructions",
            name = "Instructions",
            description = "How to use plugin",
            position = 0
    )
    default String Instructions() {
        return "Write the name of an item you want to use HA on, and make sure you have some in your bank.";
    }

    @ConfigItem(
            keyName = "highAlchItem",
            name = "High Alch Item",
            description = "The item to high alch",
            position = 1
    )
    default String highAlchItem() {
        return "Dragon med helm";
    }
}
