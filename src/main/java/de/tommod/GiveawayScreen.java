package de.tommod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class GiveawayScreen extends Screen {
    // Eingaben bleiben bis zum Neustart des Spiels erhalten.
    private static String lastChannel = "";
    private static String lastKeyword = "!join";
    private static String lastMinutes = "5";

    private final Screen parent;
    private EditBox channel;
    private EditBox keyword;
    private EditBox minutes;
    private String error = "";

    GiveawayScreen(Screen parent) {
        super(Component.literal("GIVEAWAY!"));
        this.parent = parent;
    }

    private int top() {
        return Math.max(30, height / 2 - 90);
    }

    @Override
    protected void init() {
        channel = field(top() + 12, "Twitch-Name", lastChannel, 25);
        keyword = field(top() + 48, "Teilnahme-Nachricht", lastKeyword, 100);
        minutes = field(top() + 84, "Timer in Minuten", lastMinutes, 4);

        boolean running = GiveawayManager.isActive();
        addRenderableWidget(Button.builder(
                        Component.literal(running ? "Laufendes Giveaway beenden" : "Giveaway starten"),
                        button -> {
                            if (running) {
                                GiveawayManager.end();
                                rebuildWidgets();
                            } else {
                                start();
                            }
                        })
                .bounds(width / 2 - 100, top() + 120, 200, 20)
                .build());
        addRenderableWidget(Button.builder(Component.literal("Zurück"), button -> onClose())
                .bounds(width / 2 - 100, top() + 144, 200, 20)
                .build());
    }

    private EditBox field(int y, String label, String value, int maxLength) {
        EditBox box = new EditBox(font, width / 2 - 100, y, 200, 20, Component.literal(label));
        box.setMaxLength(maxLength);
        box.setValue(value);
        return addRenderableWidget(box);
    }

    @Override
    protected void rebuildWidgets() {
        remember();
        super.rebuildWidgets();
    }

    private void remember() {
        if (channel != null) {
            lastChannel = channel.getValue();
            lastKeyword = keyword.getValue();
            lastMinutes = minutes.getValue();
        }
    }

    private void start() {
        remember();
        String name = lastChannel.trim().toLowerCase(java.util.Locale.ROOT);
        String word = lastKeyword.trim();
        int time;
        try {
            time = Integer.parseInt(lastMinutes.trim());
        } catch (NumberFormatException e) {
            time = 0;
        }

        if (!name.matches("[a-z0-9_]{3,25}")) {
            error = "Bitte einen gültigen Twitch-Namen eingeben.";
        } else if (word.isEmpty()) {
            error = "Bitte eine Teilnahme-Nachricht eingeben.";
        } else if (time < 1 || time > 1440) {
            error = "Timer: 1 bis 1440 Minuten.";
        } else if (minecraft.player == null) {
            error = "Du musst in einer Welt oder auf einem Server sein.";
        } else {
            GiveawayManager.start(name, word, time * 60);
            minecraft.setScreen(null);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        int left = width / 2 - 100;
        graphics.drawCenteredString(font, title, width / 2, top() - 18, 0xFFFFFFFF);
        graphics.drawString(font, "Dein Twitch-Name", left, top(), 0xFFAAAAAA, true);
        graphics.drawString(font, "Nachricht zum Mitmachen", left, top() + 36, 0xFFAAAAAA, true);
        graphics.drawString(font, "Timer (Minuten)", left, top() + 72, 0xFFAAAAAA, true);
        graphics.drawCenteredString(font, error, width / 2, top() + 170, 0xFFFF5555);
    }

    @Override
    public void onClose() {
        remember();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
