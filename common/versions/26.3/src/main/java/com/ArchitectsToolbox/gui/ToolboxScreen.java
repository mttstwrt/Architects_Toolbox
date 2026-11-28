package com.ArchitectsToolbox.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Fits the mod's screens to 26.3's render method signatures, so the screens themselves are shared across 26.x. */
abstract class ToolboxScreen extends Screen {
    ToolboxScreen(Component title) {
        super(title);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (drawsWidgets()) {
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        }
        draw(graphics, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (drawsBackground()) {
            super.extractBackground(graphics, mouseX, mouseY, partialTick);
        }
    }

    /** Whether the game draws this screen's widgets before {@link #draw}. */
    boolean drawsWidgets() {
        return true;
    }

    /** Whether the game's blur and menu background are drawn behind this screen. */
    boolean drawsBackground() {
        return true;
    }

    abstract void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY);
}
