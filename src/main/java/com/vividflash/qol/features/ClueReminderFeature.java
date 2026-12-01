/*
 * Copyright (c) 2026, vividflash
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.vividflash.qol.features;

import com.vividflash.qol.QolConfig;
import java.util.Arrays;
import java.util.Locale;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.game.ItemManager;

// Reminder (not a blocker): once you hold at least the configured number of clues of a single
// tier, posts a one-time chat nudge to go do them. Held = clue scrolls (1 each) plus scroll boxes
// (by stack quantity), summed over the inventory and the last seen bank. The bank is only readable
// while open, so its counts are remembered until logout. Fires once per tier; re-arms when that
// tier's held count drops back below the threshold, but only once the bank has been seen, so an
// unknown bank never re-arms. Tier detection is name-based ("Clue scroll (tier)", "Scroll box
// (tier)") so no clue item IDs are baked in.
@Slf4j
@Singleton
public class ClueReminderFeature implements Feature
{
    private enum Tier
    {
        BEGINNER("beginner"),
        EASY("easy"),
        MEDIUM("medium"),
        HARD("hard"),
        ELITE("elite"),
        MASTER("master");

        private final String keyword;

        Tier(String keyword)
        {
            this.keyword = keyword;
        }
    }

    private static final Tier[] TIERS = Tier.values();
    private static final String CLUE_PREFIX = "clue scroll";
    private static final String BOX_PREFIX = "scroll box";

    private final boolean[] reminded = new boolean[TIERS.length];
    private final int[] invCounts = new int[TIERS.length];
    private final int[] bankCounts = new int[TIERS.length];
    private final int[] scratch = new int[TIERS.length];
    private boolean bankSeen;
    // A deposit or withdrawal changes the inventory and the bank in two events; evaluating at tick
    // end sees both, so the dip between them neither re-arms nor re-posts the reminder.
    private boolean evaluatePending;
    private final Runnable evaluateTask = this::evaluateAtTickEnd;

    @Inject
    private Client client;

    @Inject
    private ClientThread clientThread;

    @Inject
    private ItemManager itemManager;

    @Inject
    private EventBus eventBus;

    @Inject
    private QolConfig config;

    @Override
    public void startUp()
    {
        Arrays.fill(reminded, false);
        if (log.isDebugEnabled())
        {
            log.debug("[config] enabled={} threshold={}", config.clueReminder(), config.clueReminderThreshold());
        }
        eventBus.register(this);
    }

    @Override
    public void shutDown()
    {
        eventBus.unregister(this);
        Arrays.fill(reminded, false);
        Arrays.fill(invCounts, 0);
        clearBank();
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        if (event.getGameState() == GameState.LOGIN_SCREEN)
        {
            clearBank();
        }
    }

    @Subscribe
    public void onItemContainerChanged(ItemContainerChanged event)
    {
        int containerId = event.getContainerId();
        boolean bank = containerId == InventoryID.BANK;
        if ((!bank && containerId != InventoryID.INV) || !config.clueReminder())
        {
            return;
        }

        countClues(event.getItemContainer(), bank);
        int[] target = bank ? bankCounts : invCounts;
        boolean changed = !Arrays.equals(scratch, target) || (bank && !bankSeen);
        if (bank)
        {
            bankSeen = true;
        }
        if (!changed)
        {
            return;
        }
        if (log.isDebugEnabled())
        {
            for (int i = 0; i < TIERS.length; i++)
            {
                if (scratch[i] != target[i])
                {
                    log.debug("[clue] {} count changed: tier={} {} -> {}",
                        bank ? "bank" : "inventory", TIERS[i], target[i], scratch[i]);
                }
            }
        }
        System.arraycopy(scratch, 0, target, 0, TIERS.length);
        if (!evaluatePending)
        {
            evaluatePending = true;
            clientThread.invokeAtTickEnd(evaluateTask);
        }
    }

    private void evaluateAtTickEnd()
    {
        evaluatePending = false;
        if (config.clueReminder())
        {
            evaluate();
        }
    }

    private void evaluate()
    {
        int threshold = config.clueReminderThreshold();
        for (int i = 0; i < TIERS.length; i++)
        {
            Tier tier = TIERS[i];
            int count = invCounts[i] + bankCounts[i];

            if (count >= threshold && !reminded[i])
            {
                client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
                    "[Clues] You have " + count + " " + tier.keyword
                        + " clues (scrolls and scroll boxes, bank included), maybe knock some out.", null);
                if (log.isDebugEnabled())
                {
                    log.debug("[clue] reminder posted: tier={} count={} threshold={}", tier, count, threshold);
                }
                reminded[i] = true;
            }
            else if (count < threshold && reminded[i] && bankSeen)
            {
                if (log.isDebugEnabled())
                {
                    log.debug("[clue] reminder re-armed: tier={} count={} threshold={}", tier, count, threshold);
                }
                reminded[i] = false;
            }
        }
    }

    private void clearBank()
    {
        Arrays.fill(bankCounts, 0);
        bankSeen = false;
    }

    // Fills scratch with per-tier counts for the container. Bank placeholders are skipped so their
    // quantity never counts.
    private void countClues(ItemContainer container, boolean bank)
    {
        Arrays.fill(scratch, 0);
        if (container == null)
        {
            return;
        }
        for (Item item : container.getItems())
        {
            int id = item.getId();
            if (id < 0)
            {
                continue;
            }
            ItemComposition comp = itemManager.getItemComposition(id);
            String name = comp.getName();
            if (name == null)
            {
                continue;
            }
            boolean box = name.regionMatches(true, 0, BOX_PREFIX, 0, BOX_PREFIX.length());
            if (!box && !name.regionMatches(true, 0, CLUE_PREFIX, 0, CLUE_PREFIX.length()))
            {
                continue;
            }
            if (bank && comp.getPlaceholderTemplateId() != -1)
            {
                continue;
            }
            String lower = name.toLowerCase(Locale.ROOT);
            for (int i = 0; i < TIERS.length; i++)
            {
                if (lower.contains(TIERS[i].keyword))
                {
                    scratch[i] += box ? item.getQuantity() : 1;
                    break;
                }
            }
        }
    }
}
