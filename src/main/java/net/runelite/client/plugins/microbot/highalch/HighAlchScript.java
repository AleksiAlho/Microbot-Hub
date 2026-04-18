package net.runelite.client.plugins.microbot.highalch;

import lombok.AllArgsConstructor;
import net.runelite.api.Skill;
import net.runelite.client.plugins.microbot.Microbot;
import net.runelite.client.plugins.microbot.Script;
import net.runelite.client.plugins.microbot.util.antiban.Rs2Antiban;
import net.runelite.client.plugins.microbot.util.antiban.Rs2AntibanSettings;
import net.runelite.client.plugins.microbot.util.antiban.enums.Activity;
import net.runelite.client.plugins.microbot.util.bank.Rs2Bank;
import net.runelite.client.plugins.microbot.util.inventory.Rs2Inventory;
import net.runelite.client.plugins.microbot.util.inventory.Rs2ItemModel;
import net.runelite.client.plugins.microbot.util.magic.Rs2Magic;
import net.runelite.client.plugins.microbot.util.magic.Rs2Spells;
import net.runelite.client.plugins.microbot.util.player.Rs2Player;
import net.runelite.client.plugins.skillcalculator.skills.MagicAction;

import javax.inject.Inject;
import java.awt.event.KeyEvent;
import java.util.concurrent.TimeUnit;

public class HighAlchScript extends Script {

    public boolean run(HighAlchConfig config) {
        Rs2Antiban.resetAntibanSettings();
        Rs2AntibanSettings.naturalMouse = true;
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
        Rs2Antiban.setActivity(Activity.HIGH_ALCHING_PROFITABLE_FREE_TO_PLAY_ITEMS);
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

    private Rs2ItemModel getItemFromBank(final HighAlchConfig config) {
        Rs2Bank.openBank(Microbot.getRs2NpcCache().query().withName("Banker").nearest().getNpc());
        sleepUntil(() -> Rs2Bank.isOpen(), 3000);
        Rs2ItemModel haItem = Rs2Bank.findBankItem(config.highAlchItem());
        if (haItem == null) {
            Microbot.showMessage("Could not find " + config.highAlchItem() + " in bank");
            shutdown();
            return null;
        }
        Rs2Bank.setWithdrawAsNote();
        Rs2Bank.withdrawAll(haItem.getName());
        Rs2Inventory.waitForInventoryChanges(3000);
        Rs2Bank.closeBank();
        return haItem;
    }

    public void execute(final HighAlchConfig config) {
        Rs2ItemModel haItem = Rs2Inventory.get(config.highAlchItem());
        if (haItem == null) {
            // Script will shutdown if we fail to get the item from bank
            haItem = getItemFromBank(config);
        }

        if (!Rs2Magic.canCast(MagicAction.HIGH_LEVEL_ALCHEMY)) {
            Microbot.showMessage("Can not cast High Level Alchemy spell");
            shutdown();
            return;
        }

        if (Microbot.getClient().getRealSkillLevel(Skill.MAGIC) < 55) {
            Microbot.showMessage("Magic level is too low to use High Alchemy");
            shutdown();
            return;
        }

        // Without the check above, alch() would cast low alch instead, which we don't want
        Rs2Magic.alch(haItem);

        if(!Microbot.isPluginEnabled(HighAlchPlugin.class)) {
            shutdown();
        }
    }

    @Override
    public void shutdown() {
        Rs2Antiban.resetAntibanSettings();
        super.shutdown();
    }
}
