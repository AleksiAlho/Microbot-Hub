package net.runelite.client.plugins.microbot.thievingstalls.model;

import lombok.AllArgsConstructor;
import net.runelite.client.plugins.microbot.thievingstalls.StallThievingConfig;

import javax.inject.Inject;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor(onConstructor_ = @Inject)
public class DropInventoryStrategy implements IInventoryStrategy {
    private BotApi botApi;
    private final StallThievingConfig config;

    @Override
    public void execute(final IStallThievingSpot stallThievingSpot) {
        if (!botApi.isInventoryFull())
        {
            return;
        }

        int[] toDrop = Arrays.stream(stallThievingSpot.getItemIdsToDrop()).mapToInt(i -> i).toArray();
        if (!config.neverDrop().isEmpty()) {
            List<Integer> neverDropIds = Arrays.stream(config.neverDrop().split("\\s*,\\s*"))
                    .filter(s -> !s.isEmpty())
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());

            toDrop = Arrays.stream(toDrop)
                    .filter(id -> !neverDropIds.contains(id))
                    .toArray();
        }

        botApi.dropAll(toDrop);
    }
}
