package net.runelite.client.plugins.microbot.beerrunner;

import lombok.AllArgsConstructor;
import net.runelite.api.GameObject;
import net.runelite.client.plugins.microbot.Microbot;
import net.runelite.client.plugins.microbot.Script;
import net.runelite.client.plugins.microbot.api.npc.Rs2NpcCache;
import net.runelite.client.plugins.microbot.api.npc.models.Rs2NpcModel;
import net.runelite.client.plugins.microbot.api.tileitem.models.Rs2TileItemModel;
import net.runelite.client.plugins.microbot.api.tileobject.Rs2TileObjectQueryable;
import net.runelite.client.plugins.microbot.util.antiban.Rs2Antiban;
import net.runelite.client.plugins.microbot.util.antiban.Rs2AntibanSettings;
import net.runelite.client.plugins.microbot.util.antiban.enums.Activity;
import net.runelite.client.plugins.microbot.util.bank.Rs2Bank;
import net.runelite.client.plugins.microbot.util.coords.Rs2WorldArea;
import net.runelite.client.plugins.microbot.util.coords.Rs2WorldPoint;
import net.runelite.client.plugins.microbot.util.gameobject.Rs2GameObject;
import net.runelite.client.plugins.microbot.util.gameobject.Rs2ObjectModel;
import net.runelite.client.plugins.microbot.util.inventory.Rs2Inventory;
import net.runelite.client.plugins.microbot.util.npc.Rs2NpcManager;
import net.runelite.client.plugins.microbot.util.npc.Rs2NpcStats;
import net.runelite.client.plugins.microbot.util.shop.Rs2Shop;
import net.runelite.client.plugins.microbot.util.walker.Rs2Walker;
import net.runelite.client.plugins.microbot.util.widget.Rs2Widget;
import net.runelite.client.plugins.microbot.util.world.Rs2WorldUtil;

import javax.inject.Inject;
import java.util.concurrent.TimeUnit;

@AllArgsConstructor(onConstructor_ = @Inject)
public class BeerRunnerScript extends Script {

    public boolean run(BeerRunnerConfig config) {
        Microbot.enableAutoRunOn = true;
        Rs2Antiban.resetAntibanSettings();
        Rs2AntibanSettings.naturalMouse = true;
        Rs2AntibanSettings.microBreakActive = true;
        Rs2AntibanSettings.usePlayStyle = true;
        Rs2AntibanSettings.simulateFatigue = true;
        Rs2AntibanSettings.simulateAttentionSpan = true;
        Rs2AntibanSettings.behavioralVariability = true;
        Rs2AntibanSettings.nonLinearIntervals = true;
        Rs2AntibanSettings.moveMouseOffScreen = true;
        Rs2AntibanSettings.contextualVariability = true;
        Rs2AntibanSettings.dynamicIntensity = true;
        Rs2AntibanSettings.moveMouseRandomly = true;
        Rs2AntibanSettings.devDebug = false;
        Rs2Antiban.setActivity(Activity.BUYING_BEER_TANKARDS);
        Rs2AntibanSettings.microBreakDurationLow = 3;
        Rs2AntibanSettings.microBreakDurationHigh = 15;
        Rs2AntibanSettings.actionCooldownChance = 0.4;
        Rs2AntibanSettings.microBreakChance = 0.15;
        Rs2AntibanSettings.moveMouseRandomlyChance = 0.1;

        mainScheduledFuture = scheduledExecutorService.scheduleWithFixedDelay(() -> {
            try {
                if (!Microbot.isLoggedIn()) return;
                if (!super.run()) return;
                if (Rs2AntibanSettings.actionCooldownActive) return;

                execute(config);
            } catch (Exception e) {
                Microbot.logStackTrace(this.getClass().getSimpleName(), e);
            }
        }, 0, 100, TimeUnit.MILLISECONDS);
        return true;
    }

    private void execute(final BeerRunnerConfig config)
    {
        // Main logic here

        /*Rs2NpcModel npcModel = Microbot.getRs2NpcCache().query().withId(14020).nearest();
        npcModel.click("Trade");*/

        if(!Rs2Inventory.isFull()) {
            Rs2Walker.walkTo(1499, 3226, 0); // Walk closer to shop
            Rs2Shop.openShop("Bartender", true);
            for (int i = 0; i < 3; i++) {

                boolean ret = Rs2Shop.buyItem("Beer", "10");
                if (!ret) break;
                Rs2Inventory.waitForInventoryChanges(3000);
            }
            Rs2Shop.closeShop();
        }

        Rs2Walker.walkTo(1519, 3228, 0); // Walk closer to bank
        Rs2Bank.openBank(Microbot.getRs2NpcCache().query().withName("Banker").nearest().getNpc()); // Open bank
        Rs2Bank.depositAllExcept(995); // Deposit inv, except for coins
        Rs2Bank.closeBank();

        Rs2Antiban.takeMicroBreakByChance();
    }

    @Override
    public void shutdown() {
        Rs2Antiban.resetAntibanSettings();
        super.shutdown();
    }
}
