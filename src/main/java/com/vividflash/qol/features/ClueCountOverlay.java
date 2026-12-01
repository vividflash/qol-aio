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

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.ComponentConstants;
import net.runelite.client.ui.overlay.components.ComponentOrientation;
import net.runelite.client.ui.overlay.components.ImageComponent;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.PanelComponent;
import net.runelite.client.ui.overlay.components.SplitComponent;

// The clue scroll icon next to the per-tier counts line. Content is set by ClueCountFeature on the
// client thread only when counts or config change; render only sizes the panel to the text.
@Singleton
public class ClueCountOverlay extends OverlayPanel
{
    private static final int IMAGE_GAP = 4;
    private static final int ICON_ITEM_ID = ItemID.TRAIL_CLUE_HARD_MAP001;

    private final ItemManager itemManager;
    private final PanelComponent textPanel = new PanelComponent();
    private final Rectangle textBorder = new Rectangle();
    private final Dimension preferredSize = new Dimension();
    private ImageComponent icon;
    private int iconWidth;
    private int iconHeight;
    private String plainText;
    private boolean visible;

    // The panel width, measured once for the text and font it was worked out from.
    private String widthText;
    private Font widthFont;

    @Inject
    ClueCountOverlay(ItemManager itemManager)
    {
        this.itemManager = itemManager;
        setPosition(OverlayPosition.TOP_LEFT);
        // Above widgets: the bank covers this corner in fixed mode, and counts change while it is open.
        setLayer(OverlayLayer.ABOVE_WIDGETS);
        setClearChildren(false);
        textPanel.setBackgroundColor(null);
        textPanel.setBorder(textBorder);
    }

    // Shows the line; numbers may carry <col=...> tags, plain is the same line without them.
    void show(String tagged, String plain)
    {
        if (icon == null)
        {
            // Loaded on first show, after login, so the icon is not a blank pre-login image.
            BufferedImage image = itemManager.getImage(ICON_ITEM_ID);
            icon = new ImageComponent(image);
            iconWidth = image.getWidth();
            iconHeight = image.getHeight();
        }
        textPanel.getChildren().clear();
        textPanel.getChildren().add(LineComponent.builder().left(tagged).build());
        panelComponent.getChildren().clear();
        panelComponent.getChildren().add(SplitComponent.builder()
            .first(icon)
            .second(textPanel)
            .orientation(ComponentOrientation.HORIZONTAL)
            .gap(new Point(IMAGE_GAP, 0))
            .build());
        plainText = plain;
        visible = true;
    }

    void hide()
    {
        visible = false;
        panelComponent.getChildren().clear();
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        if (!visible)
        {
            return null;
        }
        FontMetrics metrics = graphics.getFontMetrics();
        if (!plainText.equals(widthText) || !metrics.getFont().equals(widthFont))
        {
            widthText = plainText;
            widthFont = metrics.getFont();
            preferredSize.width = 2 * ComponentConstants.STANDARD_BORDER + iconWidth + IMAGE_GAP
                + metrics.stringWidth(plainText);
            // Centres the line on the icon.
            textBorder.y = Math.max(0, (iconHeight - metrics.getHeight()) / 2);
        }
        panelComponent.setPreferredSize(preferredSize);
        return super.render(graphics);
    }
}
