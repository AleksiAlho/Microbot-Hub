package net.runelite.client.plugins.microbot.ultracomposter;

import lombok.AllArgsConstructor;
import net.runelite.client.plugins.microbot.Microbot;
import net.runelite.client.plugins.microbot.Script;
import net.runelite.client.plugins.microbot.util.antiban.Rs2Antiban;
import net.runelite.client.plugins.microbot.util.antiban.Rs2AntibanSettings;
import net.runelite.client.plugins.microbot.util.antiban.enums.Activity;
import net.runelite.client.plugins.microbot.util.bank.Rs2Bank;
import net.runelite.client.plugins.microbot.util.dialogues.Rs2Dialogue;
import net.runelite.client.plugins.microbot.util.inventory.Rs2Inventory;
import net.runelite.client.plugins.microbot.util.keyboard.Rs2Keyboard;
import net.runelite.client.plugins.microbot.util.player.Rs2Player;

import javax.inject.Inject;
import java.awt.event.KeyEvent;
import java.util.concurrent.TimeUnit;

@AllArgsConstructor(onConstructor_ = @Inject)
public class UltracomposterScript extends Script {
    static int Ash = 21622;
    static int Supercompost = 6034;
    static int Ultracompost = 21483;

    public boolean run(UltracomposterConfig config) {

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
        Rs2AntibanSettings.microBreakDurationLow = 2;
        Rs2AntibanSettings.microBreakDurationHigh = 5;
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

    private void execute(final UltracomposterConfig config)
    {
        // Main logic here

        // Bank and refill
        Rs2Bank.openBank(Microbot.getRs2NpcCache().query().withName("Banker").nearest().getNpc());
        sleepUntil(() -> Rs2Bank.isOpen(), 3000);
        if(Rs2Inventory.hasItem(Ultracompost)) {
            Rs2Bank.depositAll(Ultracompost);
        }
        Rs2Inventory.waitForInventoryChanges(3000);
        Rs2Bank.withdrawAll(Ash);
        Rs2Bank.withdrawAll(Supercompost);
        Rs2Inventory.waitForInventoryChanges(3000);
        Rs2Bank.closeBank();

        // Start crafting
        Rs2Inventory.combine(Ash, Supercompost);
        Rs2Dialogue.clickCombinationOption("All", true); // Shouldn't be required as it's often the default
        sleepUntil(() -> Rs2Dialogue.hasCombinationDialogue(), 3000);
        Rs2Keyboard.keyPress(KeyEvent.VK_SPACE);
        sleepUntil(() -> !Rs2Inventory.hasItem(Supercompost), 40000);

        Rs2Antiban.takeMicroBreakByChance();
    }

    @Override
    public void shutdown() {
        Rs2Antiban.resetAntibanSettings();
        super.shutdown();
    }
}
