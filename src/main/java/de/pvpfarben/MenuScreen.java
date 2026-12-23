package de.pvpfarben;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MenuScreen extends Screen {
    private static final int[] PRESETS = {0xFF8800, 0xFF2020, 0x30FF40, 0x00E5FF, 0xFF40C0, 0xFFEE00};
    private static final String[] NAMES = {"Orange", "Rot", "Grün", "Cyan", "Pink", "Gelb"};

    public MenuScreen() {
        super(Component.literal("PvP Farben"));
    }

    @Override
    protected void init() {
        Config config = Config.INSTANCE;
        int left = width / 2 - 120;
        int top = height / 2 - 100;

        button("Blast-Farbe: " + (config.enabled ? "AN" : "AUS"), left, top + 22, 240, () -> {
            config.enabled = !config.enabled;
            refresh();
        });
        for (int i = 0; i < PRESETS.length; i++) {
            int color = PRESETS[i];
            button(NAMES[i], left + (i % 3) * 81, top + 48 + (i / 3) * 22, 78, () -> {
                config.color = color;
                refresh();
            });
        }

        EditBox hex = new EditBox(font, left + 80, top + 94, 70, 18, Component.literal("Hex-Farbe"));
        hex.setMaxLength(6);
        hex.setValue(String.format("%06X", config.color));
        hex.setResponder(text -> {
            if (text.matches("[0-9a-fA-F]{6}")) {
                config.color = Integer.parseInt(text, 16);
                config.save();
            }
        });
        addRenderableWidget(hex);

        Theme[] themes = Theme.values();
        for (int i = 0; i < themes.length; i++) {
            int index = i;
            button(themes[i].label, left + i * 61, top + 134, 57, () -> {
                config.theme = index;
                refresh();
            });
        }

        Button auction = button("Auktion und Giveaway", left, top + 160, 240, this::openAuction);
        auction.active = FabricLoader.getInstance().isModLoaded("auctionmod");
    }

    private Button button(String label, int x, int y, int w, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
                .bounds(x, y, w, 20).build());
    }

    private void refresh() {
        Config.INSTANCE.save();
        rebuildWidgets();
    }

    private void openAuction() {
        try {
            Object screen = Class.forName("de.auctionmod.MenuScreen").getConstructor().newInstance();
            minecraft.setScreen((Screen) screen);
        } catch (ReflectiveOperationException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Theme theme = Theme.current();
        int left = width / 2 - 130;
        int top = height / 2 - 100;
        g.fill(left - 2, top - 2, left + 262, top + 190, theme.accent);
        g.fill(left, top, left + 260, top + 188, theme.background);
        g.drawCenteredString(font, "PvP Farben · " + theme.label, width / 2, top + 7, theme.accent);
        g.drawString(font, "Hex:", left + 45, top + 99, 0xFFFFFFFF);
        g.fill(left + 170, top + 94, left + 215, top + 112, 0xFF000000 | Config.INSTANCE.color);
        g.drawString(font, "Design", left + 10, top + 121, theme.accent);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
