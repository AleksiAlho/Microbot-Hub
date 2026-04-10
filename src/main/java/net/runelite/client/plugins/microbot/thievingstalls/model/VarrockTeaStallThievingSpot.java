package net.runelite.client.plugins.microbot.thievingstalls.model;

import lombok.AllArgsConstructor;
import net.runelite.api.GameObject;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.plugins.microbot.thievingstalls.StallThievingConfig;
import net.runelite.client.plugins.microbot.thievingstalls.constants.StallLoot;
import net.runelite.client.plugins.microbot.util.bank.Rs2Bank;

import javax.inject.Inject;
import java.util.Arrays;

@AllArgsConstructor(onConstructor_ = @Inject)
public class VarrockTeaStallThievingSpot implements IStallThievingSpot {

    private static WorldPoint SAFESPOT = new WorldPoint(3270, 3412, 0);
    private static final int STALL_ID = 635;

    private final StallThievingConfig config;

    private BotApi botApi;

    @Override
    public void thieve() {
        if (!botApi.walkTo(SAFESPOT))
        {
            return;
        }

        final GameObject stall = botApi.getGameObject(STALL_ID, new WorldPoint(3269, 3410, 0));
        if (stall == null)
        {
            return;
        }

        botApi.steal(stall);
        botApi.sleepUntilNextTick();
    }

    @Override
    public void bank() {
        Rs2Bank.walkToBankAndUseBank();

        if (config.depositInv()) {
            Rs2Bank.depositAll();
        }else {
            for (int itemId : Arrays.stream(StallLoot.TEA.getItemIds()).mapToInt(i -> i).toArray()) {
                Rs2Bank.depositAll(itemId);
            }
        }

        Rs2Bank.closeBank();
    }

    @Override
    public Integer[] getItemIdsToDrop() {
        return StallLoot.TEA.getItemIds();
    }

}
