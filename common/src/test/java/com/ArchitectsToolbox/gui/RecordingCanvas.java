package com.ArchitectsToolbox.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A screen-sized canvas that draws nothing and remembers where text went, so a test can click on it. */
final class RecordingCanvas implements GuiCanvas {
    record Text(String text, int x, int y) {}

    private final int width;
    private final int height;
    final List<Text> texts = new ArrayList<>();

    RecordingCanvas(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public int width() {
        return width;
    }

    @Override
    public int height() {
        return height;
    }

    @Override
    public void fill(int x0, int y0, int x1, int y1, int argb) {}

    @Override
    public void text(Component text, int x, int y, int argb) {
        texts.add(new Text(text.getString(), x, y));
    }

    @Override
    public int textWidth(Component text) {
        return 6 * text.getString().length();
    }

    @Override
    public void item(ItemStack stack, int x, int y) {}

    Text find(String text) {
        return texts.stream().filter(t -> t.text().equals(text)).findFirst()
                .orElseThrow(() -> new AssertionError("not drawn: " + text + " in " + texts));
    }
}
