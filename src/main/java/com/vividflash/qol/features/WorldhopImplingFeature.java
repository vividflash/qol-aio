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
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatLineBuffer;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.MessageNode;
import net.runelite.api.NPC;
import net.runelite.api.WorldType;
import net.runelite.api.WorldView;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetUtil;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.util.Text;

// Blocks the world-switcher (via its menu click) while a configured impling type is in the loaded
// scene, so you don't hop away and lose a catch. Impling presence is detected by NPC name against
// the configured list.
@Slf4j
@Singleton
public class WorldhopImplingFeature implements Feature
{
    private List<Pattern> implingPatterns = List.of();

    @Inject
    private Client client;

    @Inject
    private EventBus eventBus;

    @Inject
    private ChatMessageManager chatMessageManager;

    @Inject
    private QolConfig config;

    @Override
    public void startUp()
    {
        reload();
        if (log.isDebugEnabled())
        {
            log.debug("[config] implings={} block={} nearbyMessage={} types={} patterns={} showBlockMessages={}",
                config.implingsEnabled(), config.worldhopImplingGuard(), config.implingNearbyMessage(),
                config.worldhopImplingTypes(), implingPatterns.size(), config.showBlockMessages());
        }
        eventBus.register(this);
    }

    @Override
    public void shutDown()
    {
        eventBus.unregister(this);
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged event)
    {
        if (QolConfig.GROUP.equals(event.getGroup()) && "worldhopImplingTypes".equals(event.getKey()))
        {
            reload();
        }
    }

    // RuneLite's World Hopper (hotkeys, side panel, ::hop, Hop-to) hops by calling client code
    // directly, so no menu click reaches us. It does cancel its own pending hop when the game says
    // this line; its hop only fires on a tick with the switcher open, so posting the line first on
    // those ticks (higher priority runs first) cancels it. The line is removed from the chat box.
    static final String CORE_HOP_RESET = "Please finish what you're doing before using the World Switcher.";

    // World Hopper prints this line for every hop request (its "Show world hop message", on by
    // default), so the block line answers each request; the block itself runs without it.
    private static final String CORE_HOP_LINE = "Quick-hopping to World";

    @Subscribe(priority = 1)
    public void onGameTick(GameTick event)
    {
        if (implingPatterns.isEmpty() || client.getWidget(InterfaceID.Worldswitcher.BUTTONS) == null
            || !blockOn() || findGuardedImpling() == null)
        {
            return;
        }

        MessageNode node = client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", CORE_HOP_RESET, null);
        ChatLineBuffer buffer = client.getChatLineMap().get(ChatMessageType.GAMEMESSAGE.getType());
        if (node != null && buffer != null)
        {
            buffer.removeMessageNode(node);
            client.refreshChat();
        }
    }

    @Subscribe
    public void onChatMessage(ChatMessage event)
    {
        if (implingPatterns.isEmpty() || !Text.removeTags(event.getMessage()).startsWith(CORE_HOP_LINE)
            || !blockOn())
        {
            return;
        }
        NPC impling = findGuardedImpling();
        if (impling == null)
        {
            return;
        }
        if (log.isDebugEnabled())
        {
            log.debug("[impling] World hop blocked: {} nearby (World Hopper)", impling.getName());
        }
        if (config.showBlockMessages())
        {
            client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
                "World hop blocked: " + impling.getName() + " nearby.", null);
        }
    }

    private boolean blockOn()
    {
        return config.implingsEnabled() && config.worldhopImplingGuard();
    }

    // One line per listed impling that spawns into the scene; a region load re-spawns them, so
    // arriving on a world with one around says so again.
    @Subscribe
    public void onNpcSpawned(NpcSpawned event)
    {
        NPC npc = event.getNpc();
        if (implingPatterns.isEmpty() || !matches(npc) || !config.implingsEnabled()
            || !config.implingNearbyMessage())
        {
            return;
        }
        if (log.isDebugEnabled())
        {
            log.debug("[impling] nearby message: {}", npc.getName());
        }
        // Same wording and highlight colour as RuneLite's Implings notifier line.
        chatMessageManager.queue(QueuedMessage.builder()
            .type(ChatMessageType.GAMEMESSAGE)
            .runeLiteFormattedMessage(new ChatMessageBuilder()
                .append(ChatColorType.HIGHLIGHT)
                .append(npc.getName() + " is in the area")
                .build())
            .build());
    }

    @Subscribe
    public void onMenuOptionClicked(MenuOptionClicked event)
    {
        // The widget-group test comes before the setting, so ordinary clicks
        // return without a config read.
        if (implingPatterns.isEmpty() || !isWorldHopOption(event) || !blockOn())
        {
            return;
        }

        NPC impling = findGuardedImpling();
        if (log.isDebugEnabled() && impling == null)
        {
            log.debug("[impling] World hop allowed: no listed impling nearby");
        }
        if (impling != null)
        {
            event.consume();
            if (log.isDebugEnabled())
            {
                log.debug("[impling] World hop blocked: {} nearby (switcher {})", impling.getName(), event.getMenuOption());
            }
            if (config.showBlockMessages())
            {
                client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
                    "World hop blocked: " + impling.getName() + " nearby.", null);
            }
        }
    }

    private boolean isWorldHopOption(MenuOptionClicked event)
    {
        int group = WidgetUtil.componentToInterface(event.getParam1());
        if (group != InterfaceID.WORLDSWITCHER && group != InterfaceID.LOGOUT)
        {
            return false;
        }

        String option = Text.removeTags(event.getMenuOption()).toLowerCase(Locale.ROOT);
        // World-switcher list entries use "Switch"; the logout panel uses similar wording.
        boolean hop = option.equals("switch") || option.startsWith("switch to") || option.contains("hop-to")
            || option.contains("world-hop");
        if (log.isDebugEnabled())
        {
            log.debug("[impling] switcher click option={} target={} action={} hop={}",
                event.getMenuOption(), event.getMenuTarget(), event.getMenuAction(), hop);
        }
        return hop;
    }

    // Never on a PvP world: a hop there can be the way out of a fight.
    private NPC findGuardedImpling()
    {
        if (WorldType.isPvpWorld(client.getWorldType()))
        {
            return null;
        }
        WorldView worldView = client.getTopLevelWorldView();
        if (worldView == null)
        {
            return null;
        }

        for (NPC npc : worldView.npcs())
        {
            if (matches(npc))
            {
                return npc;
            }
        }
        return null;
    }

    private boolean matches(NPC npc)
    {
        String name = npc.getName();
        if (name == null)
        {
            return false;
        }
        String lower = name.toLowerCase(Locale.ROOT);
        for (Pattern p : implingPatterns)
        {
            if (p.matcher(lower).matches())
            {
                return true;
            }
        }
        return false;
    }

    private void reload()
    {
        implingPatterns = MenuText.globList(config.worldhopImplingTypes());
    }
}
