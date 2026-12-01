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

import com.vividflash.qol.ClueDisplay;
import com.vividflash.qol.QolConfig;
import com.vividflash.qol.QolPlugin;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Locale;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBox;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;

// An overlay panel with how many clues of each enabled tier you have, as "1|0|4|1|0|1" in tier
// order (beginner to master, toggled-off tiers left out): clue scrolls (1 each) plus scroll boxes
// (by stack quantity), summed over the inventory and the bank. The bank is only readable while
// open, so its per-tier counts are stored in the RS profile config and loaded once the profile is
// known after login. The panel hides while every enabled tier is 0, and a tier's number turns red
// at the threshold. Tier detection is name-based ("Clue scroll (tier)", "Scroll box (tier)").
// The Display setting swaps the panel for one RuneLite info box per tier (its scroll box icon, the
// tier total as text, the inventory and bank split as tooltip); only one display is registered.
@Slf4j
@Singleton
public class ClueCountFeature implements Feature
{
    private enum Tier
    {
        BEGINNER("beginner", "Beginner", ItemID.LEAGUE_CLUE_BOX_BEGINNER),
        EASY("easy", "Easy", ItemID.LEAGUE_CLUE_BOX_EASY),
        MEDIUM("medium", "Medium", ItemID.LEAGUE_CLUE_BOX_MEDIUM),
        HARD("hard", "Hard", ItemID.LEAGUE_CLUE_BOX_HARD),
        ELITE("elite", "Elite", ItemID.LEAGUE_CLUE_BOX_ELITE),
        MASTER("master", "Master", ItemID.LEAGUE_CLUE_BOX_MASTER);

        private final String keyword;
        private final String label;
        // The tier's scroll box, used as its info box icon.
        private final int boxItemId;

        Tier(String keyword, String label, int boxItemId)
        {
            this.keyword = keyword;
            this.label = label;
            this.boxItemId = boxItemId;
        }
    }

    private static final Tier[] TIERS = Tier.values();
    private static final String CLUE_PREFIX = "clue scroll";
    private static final String BOX_PREFIX = "scroll box";
    // RS profile key, not part of QolConfig: comma separated bank counts in Tier order.
    private static final String BANK_COUNTS_KEY = "clueBankCounts";
    private static final String[] TOGGLE_KEYS = {
        "clueBeginner", "clueEasy", "clueMedium", "clueHard", "clueElite", "clueMaster"
    };
    private static final String THRESHOLD_KEY = "clueRedThreshold";
    private static final String DISPLAY_KEY = "clueDisplay";

    private final int[] invCounts = new int[TIERS.length];
    private final int[] bankCounts = new int[TIERS.length];
    private final int[] scratch = new int[TIERS.length];
    private final boolean[] enabled = new boolean[TIERS.length];
    private boolean panelShown;
    private final ClueBox[] boxes = new ClueBox[TIERS.length];
    private ClueDisplay display;
    // The display whose overlay or boxes are currently registered, so a switch removes the old one.
    private ClueDisplay activeDisplay;
    private final StringBuilder tagged = new StringBuilder();
    private final StringBuilder plain = new StringBuilder();
    private int threshold;
    // Bit per tier at or above the red threshold, last logged; -1 until the first refresh logs.
    private int lastRedMask = -1;
    private boolean profileLoaded;
    private boolean bankDirty;
    // A deposit or withdrawal changes the inventory and the bank in two events; refreshing at tick
    // end sees both, so the panel does not flicker between them.
    private boolean refreshPending;
    // Tasks queued on the client thread before shutDown must not re-show the panel after it.
    private volatile boolean active;
    private final Runnable refreshTask = this::refreshAtTickEnd;

    @Inject
    private Client client;

    @Inject
    private ClientThread clientThread;

    @Inject
    private ItemManager itemManager;

    @Inject
    private OverlayManager overlayManager;

    @Inject
    private InfoBoxManager infoBoxManager;

    @Inject
    private QolPlugin plugin;

    @Inject
    private ClueCountOverlay overlay;

    @Inject
    private ConfigManager configManager;

    @Inject
    private EventBus eventBus;

    @Inject
    private QolConfig config;

    @Override
    public void startUp()
    {
        readConfig();
        lastRedMask = -1;
        active = true;
        eventBus.register(this);
        clientThread.invoke(() ->
        {
            if (!active)
            {
                return;
            }
            applyDisplay();
            if (client.getGameState() == GameState.LOGGED_IN)
            {
                loadBankCounts();
                recountInventory();
                refresh();
            }
        });
    }

    @Override
    public void shutDown()
    {
        active = false;
        eventBus.unregister(this);
        overlayManager.remove(overlay);
        hidePanel();
        removeAllBoxes();
        activeDisplay = null;
        Arrays.fill(invCounts, 0);
        Arrays.fill(bankCounts, 0);
        profileLoaded = false;
        bankDirty = false;
    }

    private void readConfig()
    {
        enabled[0] = config.clueBeginner();
        enabled[1] = config.clueEasy();
        enabled[2] = config.clueMedium();
        enabled[3] = config.clueHard();
        enabled[4] = config.clueElite();
        enabled[5] = config.clueMaster();
        threshold = config.clueRedThreshold();
        display = config.clueDisplay();
        if (log.isDebugEnabled())
        {
            log.debug("[config] clue display={} tiers enabled={} redThreshold={}",
                display, Arrays.toString(enabled), threshold);
        }
    }

    private boolean anyEnabled()
    {
        for (boolean on : enabled)
        {
            if (on)
            {
                return true;
            }
        }
        return false;
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged event)
    {
        if (!QolConfig.GROUP.equals(event.getGroup()))
        {
            return;
        }
        String key = event.getKey();
        if (!THRESHOLD_KEY.equals(key) && !DISPLAY_KEY.equals(key) && !Arrays.asList(TOGGLE_KEYS).contains(key))
        {
            return;
        }
        readConfig();
        clientThread.invoke(() ->
        {
            if (!active)
            {
                return;
            }
            applyDisplay();
            // Counting is skipped while every tier is off, so the inventory may be stale.
            if (client.getGameState() == GameState.LOGGED_IN)
            {
                recountInventory();
            }
            refresh();
        });
    }

    @Subscribe
    public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
    {
        loadBankCounts();
        scheduleRefresh();
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event)
    {
        GameState state = event.getGameState();
        if (state == GameState.LOGIN_SCREEN)
        {
            Arrays.fill(invCounts, 0);
            Arrays.fill(bankCounts, 0);
            profileLoaded = false;
            hidePanel();
            removeAllBoxes();
        }
        else if (state == GameState.LOGGED_IN && !profileLoaded)
        {
            // Same account logging back in: the profile did not change, so no profile event follows.
            loadBankCounts();
            scheduleRefresh();
        }
    }

    @Subscribe
    public void onItemContainerChanged(ItemContainerChanged event)
    {
        int containerId = event.getContainerId();
        boolean bank = containerId == InventoryID.BANK;
        if ((!bank && containerId != InventoryID.INV) || !anyEnabled())
        {
            return;
        }

        countClues(event.getItemContainer(), bank);
        int[] target = bank ? bankCounts : invCounts;
        if (Arrays.equals(scratch, target))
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
        if (bank)
        {
            bankDirty = true;
        }
        scheduleRefresh();
    }

    private void scheduleRefresh()
    {
        if (!refreshPending)
        {
            refreshPending = true;
            clientThread.invokeAtTickEnd(refreshTask);
        }
    }

    private void refreshAtTickEnd()
    {
        refreshPending = false;
        if (!active)
        {
            return;
        }
        if (bankDirty)
        {
            bankDirty = false;
            saveBankCounts();
        }
        refresh();
    }

    private void loadBankCounts()
    {
        Arrays.fill(bankCounts, 0);
        bankDirty = false;
        if (configManager.getRSProfileKey() == null)
        {
            profileLoaded = false;
            return;
        }
        String stored = configManager.getRSProfileConfiguration(QolConfig.GROUP, BANK_COUNTS_KEY);
        if (stored != null)
        {
            String[] parts = stored.split(",");
            for (int i = 0; i < TIERS.length && i < parts.length; i++)
            {
                try
                {
                    bankCounts[i] = Math.max(0, Integer.parseInt(parts[i].trim()));
                }
                catch (NumberFormatException e)
                {
                    bankCounts[i] = 0;
                }
            }
        }
        profileLoaded = true;
        if (log.isDebugEnabled())
        {
            log.debug("[clue] bank counts loaded from profile: {}", Arrays.toString(bankCounts));
        }
    }

    private void saveBankCounts()
    {
        if (configManager.getRSProfileKey() == null)
        {
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < TIERS.length; i++)
        {
            if (i > 0)
            {
                sb.append(',');
            }
            sb.append(bankCounts[i]);
        }
        configManager.setRSProfileConfiguration(QolConfig.GROUP, BANK_COUNTS_KEY, sb.toString());
        if (log.isDebugEnabled())
        {
            log.debug("[clue] bank counts saved to profile: {}", sb);
        }
    }

    private void recountInventory()
    {
        countClues(client.getItemContainer(InventoryID.INV), false);
        System.arraycopy(scratch, 0, invCounts, 0, TIERS.length);
    }

    // Registers the chosen display and removes the other one. Client thread.
    private void applyDisplay()
    {
        if (display == activeDisplay)
        {
            return;
        }
        if (display == ClueDisplay.OVERLAY)
        {
            removeAllBoxes();
            overlayManager.add(overlay);
        }
        else
        {
            hidePanel();
            overlayManager.remove(overlay);
        }
        activeDisplay = display;
    }

    private void refresh()
    {
        if (log.isDebugEnabled())
        {
            logRedTiers();
        }
        if (activeDisplay == ClueDisplay.INFO_BOXES)
        {
            refreshBoxes();
        }
        else if (activeDisplay == ClueDisplay.OVERLAY)
        {
            refreshPanel();
        }
    }

    // Logs the enabled tiers whose total is at or above the red threshold, when that set changes.
    private void logRedTiers()
    {
        int mask = 0;
        for (int i = 0; i < TIERS.length; i++)
        {
            if (enabled[i] && invCounts[i] + bankCounts[i] >= threshold)
            {
                mask |= 1 << i;
            }
        }
        if (mask == lastRedMask)
        {
            return;
        }
        lastRedMask = mask;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < TIERS.length; i++)
        {
            if ((mask & (1 << i)) != 0)
            {
                sb.append(sb.length() == 0 ? "" : ",").append(TIERS[i]);
            }
        }
        log.debug("[clue] red tiers=[{}]", sb);
    }

    // Shows, updates or hides the panel to match the enabled tiers' totals. Runs on the client
    // thread, like the overlay render, so the panel content needs no locking.
    private void refreshPanel()
    {
        tagged.setLength(0);
        plain.setLength(0);
        boolean anyHeld = false;
        for (int i = 0; i < TIERS.length; i++)
        {
            if (!enabled[i])
            {
                continue;
            }
            int total = invCounts[i] + bankCounts[i];
            anyHeld |= total > 0;
            if (plain.length() > 0)
            {
                plain.append('|');
                tagged.append('|');
            }
            plain.append(total);
            if (total >= threshold)
            {
                tagged.append("<col=ff0000>").append(total).append("<col=ffffff>");
            }
            else
            {
                tagged.append(total);
            }
        }
        if (!anyHeld)
        {
            hidePanel();
            return;
        }
        overlay.show(tagged.toString(), plain.toString());
        if (log.isDebugEnabled())
        {
            log.debug("[clue] panel {}: text={}", panelShown ? "updated" : "shown", plain);
        }
        panelShown = true;
    }

    // Adds, updates or removes each tier's info box to match its total and toggle. Client thread.
    private void refreshBoxes()
    {
        for (int i = 0; i < TIERS.length; i++)
        {
            Tier tier = TIERS[i];
            int total = invCounts[i] + bankCounts[i];
            if (!enabled[i] || total <= 0)
            {
                removeBox(i);
                continue;
            }
            ClueBox box = boxes[i];
            if (box == null)
            {
                // Created on first use, after login, so the icon is not a blank pre-login image.
                box = new ClueBox(itemManager.getImage(tier.boxItemId), plugin);
                boxes[i] = box;
            }
            box.text = Integer.toString(total);
            box.color = total >= threshold ? Color.RED : Color.WHITE;
            box.setTooltip(tier.label + " clues: " + invCounts[i] + " in inventory, " + bankCounts[i] + " in bank");
            if (!box.shown)
            {
                infoBoxManager.addInfoBox(box);
                box.shown = true;
                if (log.isDebugEnabled())
                {
                    log.debug("[clue] box added: tier={} total={}", tier, total);
                }
            }
        }
    }

    private void removeBox(int i)
    {
        ClueBox box = boxes[i];
        if (box != null && box.shown)
        {
            infoBoxManager.removeInfoBox(box);
            box.shown = false;
            if (log.isDebugEnabled())
            {
                log.debug("[clue] box removed: tier={}", TIERS[i]);
            }
        }
    }

    private void removeAllBoxes()
    {
        for (int i = 0; i < TIERS.length; i++)
        {
            removeBox(i);
        }
    }

    private void hidePanel()
    {
        if (panelShown)
        {
            overlay.hide();
            panelShown = false;
            if (log.isDebugEnabled())
            {
                log.debug("[clue] panel hidden");
            }
        }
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

    private static final class ClueBox extends InfoBox
    {
        private volatile String text = "";
        private volatile Color color = Color.WHITE;
        private boolean shown;

        ClueBox(BufferedImage image, Plugin plugin)
        {
            super(image, plugin);
        }

        @Override
        public String getText()
        {
            return text;
        }

        @Override
        public Color getTextColor()
        {
            return color;
        }
    }
}
