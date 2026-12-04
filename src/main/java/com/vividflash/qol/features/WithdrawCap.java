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

import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.events.MenuOptionClicked;

// The one withdraw cap check shared by every withdraw limit (Withdraw Limits, WL: Farming,
// WL: Fossil Island, WL: Superglass Make seaweed). A click is blocked when the cap is already
// reached or when the option takes out more than is left under it; otherwise the caller adds the
// returned amount to its tracked count, so a rapid follow-up click sees it before the inventory
// update lands.
@Slf4j
final class WithdrawCap
{
    static final int BLOCKED = -1;

    private WithdrawCap()
    {
    }

    // Returns BLOCKED (and consumes the click) or the amount to count. amountItemId is the bank item
    // the option takes out; prefix is the chat tag, label the item name in the message.
    static int check(Client client, MenuOptionClicked event, int amountItemId, int current, int limit,
        String prefix, String label, boolean showMessages)
    {
        if (current >= limit)
        {
            block(client, event, prefix, "Enough " + label + " already.", current, limit, showMessages);
            return BLOCKED;
        }

        int remaining = limit - current;
        int requested = MenuText.withdrawAmount(client, amountItemId, event.getMenuOption());
        if (requested > remaining)
        {
            block(client, event, prefix, "Only " + remaining + " more " + label + " allowed.", current, limit, showMessages);
            return BLOCKED;
        }

        // The Withdraw-X prompt carries no number, so it counts as the full headroom: safer to
        // over-block the next click than let it through.
        int counted = requested < 0 ? remaining : requested;
        if (log.isDebugEnabled())
        {
            log.debug("[{}] allowed withdraw of {} option={} current={} limit={} counted={}", prefix, label, event.getMenuOption(), current, limit, counted);
        }
        return counted;
    }

    private static void block(Client client, MenuOptionClicked event, String prefix, String message,
        int current, int limit, boolean showMessages)
    {
        event.consume();
        if (log.isDebugEnabled())
        {
            log.debug("[{}] blocked withdraw option={} current={} limit={}: {}", prefix, event.getMenuOption(), current, limit, message);
        }
        if (showMessages)
        {
            client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "[" + prefix + "] " + message, null);
        }
    }
}
