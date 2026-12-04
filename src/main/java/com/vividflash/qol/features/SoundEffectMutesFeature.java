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
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.WorldType;
import net.runelite.api.events.AreaSoundEffectPlayed;
import net.runelite.api.events.SoundEffectPlayed;
import net.runelite.api.gameval.SoundEffectID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;

// Mutes categories of repetitive/annoying sound effects, grouped using SoundEffectID constants and
// toggled independently per category. Consuming the event before the client plays it silences the
// sound.
//
// Both SoundEffectPlayed and AreaSoundEffectPlayed carry a (possibly null) getSource() actor. When
// "mute others only" is on, a sound is only eligible for muting if it is sourced from another
// player. NPC-sourced sounds and sounds with no source (environment/ambient) are never muted in
// this mode, and your own sounds stay audible even though they can arrive as an area sound whose
// source happens to be you.
//
// Safety exemption: when "never mute others in the Wilderness" is on (default), a sound sourced
// from another player is never consumed while the local player is in the Wilderness
// (VarbitID.INSIDE_WILDERNESS) or on a PvP/Deadman world (WorldType.isPvpWorld), since another
// player's noise there is a PKer warning. This overrides both the category toggles and "mute others
// only". NPC-sourced, self-sourced, and sourceless sounds are not danger cues and keep normal
// behavior. Sound events arrive on the client thread, so the varbit is read directly per event.
@Slf4j
@Singleton
public class SoundEffectMutesFeature implements Feature
{
    private static final int[] SKILLING = {
        SoundEffectID.WOODCHOP,
        SoundEffectID.TREE_FALL,
        SoundEffectID.MINE1,
        SoundEffectID.FRY,
        SoundEffectID.ANVIL_SINGLE_1,
        SoundEffectID.ANVIL_SINGLE_2,
        SoundEffectID.FLINT,
        SoundEffectID.FIRE_LIT,
        SoundEffectID.PICK,
        SoundEffectID.BONES_DOWN,
        SoundEffectID.PICK2,
        SoundEffectID.PUT_DOWN,
        SoundEffectID.GE_UP_AMOUNT,
        SoundEffectID.GE_DOWN_AMOUNT,
        SoundEffectID.GE_TRADE_OK,
        SoundEffectID.GE_COLLECT_ITEMS,
        SoundEffectID.GE_COLLECT_COINS,
    };

    private static final int[] PRAYER = {
        SoundEffectID.THICK_SKIN,
        SoundEffectID.STRENGTH_BURST,
        SoundEffectID.CLARITY,
        SoundEffectID.SHARP_EYE,
        SoundEffectID.MYSTIC_WILL,
        SoundEffectID.ROCK_SKIN,
        SoundEffectID.SUPERHUMAN_STRENGTH,
        SoundEffectID.IMPROVED_REFLEXES,
        SoundEffectID.RAPID_RESTORE,
        SoundEffectID.RAPID_HEAL,
        SoundEffectID.PROTECT_ITEMS,
        SoundEffectID.HAWK_EYE,
        SoundEffectID.MYSTIC_LORE,
        SoundEffectID.STEEL_SKIN,
        SoundEffectID.ULTIMATE_STRENGTH,
        SoundEffectID.INCREDIBLE_REFLEXES,
        SoundEffectID.PROTECT_FROM_MAGIC,
        SoundEffectID.PROTECT_FROM_MISSILES,
        SoundEffectID.PROTECT_FROM_MELEE,
        SoundEffectID.EAGLE_EYE,
        SoundEffectID.RT_DEADEYE_PRAYER_ACTIVATE_10,
        SoundEffectID.MYSTIC_MIGHT,
        SoundEffectID.RT_MYSTIC_VIGOUR_ACTIVATE,
        SoundEffectID.RETRIBUTION,
        SoundEffectID.REDEMPTION,
        SoundEffectID.SMITE,
        SoundEffectID.KR_CHIVALRY,
        SoundEffectID.KR_PIETY,
        SoundEffectID.CANCEL_PRAYER,
        SoundEffectID.PRAYER_DRAIN,
    };

    private static final int[] TOWN_CRIER = {
        SoundEffectID.TOWN_CRIER_RING_BELL_UP,
        SoundEffectID.TOWN_CRIER_RING_BELL_DOWN,
        SoundEffectID.TOWN_CRIER_SCRATCH_HEAD,
    };

    private static final int[] TELEPORT = {
        SoundEffectID.TELEPORT_ALL,
        SoundEffectID.SMOKEPUFF,
    };

    private static final int[] NONE = new int[0];

    // Sorted muted sound ids, rebuilt on config change.
    private volatile int[] muted = NONE;
    private volatile boolean othersOnly;
    private volatile boolean wildernessExempt;
    // Last logged verdict, so repeats of the same sound log once.
    private String lastSoundVerdict;

    @Inject
    private Client client;

    @Inject
    private EventBus eventBus;

    @Inject
    private QolConfig config;

    @Override
    public void startUp()
    {
        rebuild();
        if (log.isDebugEnabled())
        {
            log.debug("[config] mutes skilling={} prayer={} townCrier={} teleport={} othersOnly={} wildernessExempt={}",
                config.muteSkilling(), config.mutePrayer(), config.muteTownCrier(), config.muteTeleport(),
                config.muteOthersOnly(), config.muteOthersWildernessExempt());
        }
        eventBus.register(this);
    }

    @Override
    public void shutDown()
    {
        eventBus.unregister(this);
        muted = NONE;
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged event)
    {
        // Every mute setting key starts with "mute".
        if (QolConfig.GROUP.equals(event.getGroup()) && event.getKey() != null && event.getKey().startsWith("mute"))
        {
            rebuild();
        }
    }

    @Subscribe
    public void onSoundEffectPlayed(SoundEffectPlayed event)
    {
        if (isMuted(event.getSoundId()))
        {
            boolean mute = shouldMute(event.getSource());
            if (mute)
            {
                event.consume();
            }
            if (log.isDebugEnabled())
            {
                logVerdict(event.getSoundId(), mute, event.getSource());
            }
        }
    }

    @Subscribe
    public void onAreaSoundEffectPlayed(AreaSoundEffectPlayed event)
    {
        if (isMuted(event.getSoundId()))
        {
            boolean mute = shouldMute(event.getSource());
            if (mute)
            {
                event.consume();
            }
            if (log.isDebugEnabled())
            {
                logVerdict(event.getSoundId(), mute, event.getSource());
            }
        }
    }

    private void logVerdict(int soundId, boolean mute, Actor source)
    {
        String kind = source == null ? "none"
            : source == client.getLocalPlayer() ? "own"
            : source instanceof Player ? "other"
            : "npc";
        String verdict = soundId + (mute ? " consumed source=" : " kept source=") + kind;
        if (!verdict.equals(lastSoundVerdict))
        {
            lastSoundVerdict = verdict;
            if (log.isDebugEnabled())
            {
                log.debug("[mutes] sound {}", verdict);
            }
        }
    }

    // When "mute others only" is off, every matching sound is muted. When it's on, only sounds
    // sourced from another player are muted; NPC-sourced, sourceless, and your own sounds are left
    // audible. Regardless of either, the Wilderness/PvP safety exemption keeps other players'
    // sounds audible in dangerous areas.
    private boolean shouldMute(Actor source)
    {
        if (wildernessExempt && isOtherPlayer(source) && inPvpDanger())
        {
            return false;
        }
        if (!othersOnly)
        {
            return true;
        }
        return isOtherPlayer(source);
    }

    private boolean isMuted(int soundId)
    {
        int[] ids = muted;
        return ids.length != 0 && Arrays.binarySearch(ids, soundId) >= 0;
    }

    private boolean isOtherPlayer(Actor source)
    {
        return source instanceof Player && source != client.getLocalPlayer();
    }

    private boolean inPvpDanger()
    {
        return client.getVarbitValue(VarbitID.INSIDE_WILDERNESS) == 1
            || WorldType.isPvpWorld(client.getWorldType());
    }

    private void rebuild()
    {
        othersOnly = config.muteOthersOnly();
        wildernessExempt = config.muteOthersWildernessExempt();
        int[] ids = NONE;
        if (config.muteSkilling())
        {
            ids = add(ids, SKILLING);
        }
        if (config.mutePrayer())
        {
            ids = add(ids, PRAYER);
        }
        if (config.muteTownCrier())
        {
            ids = add(ids, TOWN_CRIER);
        }
        if (config.muteTeleport())
        {
            ids = add(ids, TELEPORT);
        }
        Arrays.sort(ids);
        muted = ids;
        if (log.isDebugEnabled())
        {
            log.debug("[mutes] muted sound set rebuilt: {} ids", ids.length);
        }
    }

    private static int[] add(int[] ids, int[] more)
    {
        int[] out = Arrays.copyOf(ids, ids.length + more.length);
        System.arraycopy(more, 0, out, ids.length, more.length);
        return out;
    }
}
