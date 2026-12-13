package de.tommod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** Start-Taste und Abstand für das Spawner-Macro. */
class SpawnerScreen extends Screen {
    private final Screen parent;
    private Button keyButton;
    private boolean waiting;
    private boolean valid = true;

    SpawnerScreen(Screen parent) {
        super(Component.literal("Spawner-Macro"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        keyButton = addRenderableWidget(Button.builder(keyLabel(), button -> {
                    waiting = true;
                    button.setMessage(Component.literal("> Drück jetzt eine Taste <"));
                })
                .bounds(width / 2 - 100, height / 2 - 36, 200, 20)
                .build());
        EditBox minutes = new EditBox(font, width / 2 - 100, height / 2 + 4, 200, 20, Component.literal("Minuten"));
        minutes.setMaxLength(4);
        minutes.setValue(Integer.toString(TomModClient.SPAWNER.minutes()));
        minutes.setResponder(this::applyMinutes);
        addRenderableWidget(minutes);
        addRenderableWidget(Button.builder(Component.literal("Zurück"), button -> onClose())
                .bounds(width / 2 - 100, height / 2 + 32, 200, 20)
                .build());
    }

    private void applyMinutes(String text) {
        int value;
        try {
            value = Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            value = 0;
        }
        valid = value >= 1 && value <= 1440;
        if (valid) {
            TomModClient.SPAWNER.setMinutes(value);
        }
    }

    private Component keyLabel() {
        KeyMapping key = TomModClient.spawnerKey;
        String name = key.isUnbound() ? "noch keine" : key.getTranslatedKeyMessage().getString();
        return Component.literal("Start-Taste: " + name);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!waiting) {
            return super.keyPressed(event);
        }
        waiting = false;
        if (!event.isEscape()) {
            TomModClient.spawnerKey.setKey(InputConstants.getKey(event));
            KeyMapping.resetMapping();
            minecraft.options.save(); // bleibt nach dem Neustart gespeichert
        }
        keyButton.setMessage(keyLabel());
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, height / 2 - 72, 0xFFFFC857);
        g.drawCenteredString(font, "Menü schließen, Spawner anschauen, Taste drücken", width / 2, height / 2 - 54, 0xFFAAAAAA);
        g.drawCenteredString(font, valid ? "Alle wie viele Minuten leeren?" : "§cBitte 1 bis 1440 eingeben",
                width / 2, height / 2 - 8, 0xFFFFFFFF);
        g.drawCenteredString(font, TomModClient.SPAWNER.isActive() ? "§aStatus: AN" : "§cStatus: AUS",
                width / 2, height / 2 + 60, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
