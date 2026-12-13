package de.tommod;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Kachel-Menü: Suchfeld oben rechts, darunter drei Spalten. */
public class TomMenu extends Screen {
    private static final int GAP = 6;
    private static final int TILE_HEIGHT = 40;
    private static final String[] HEADERS = {"Streamer", "Macros", "Extras"};

    private enum Action { GIVEAWAY, SPAWNER, NEXT_UPDATE }

    private record Tile(int column, int row, String name, String info, Item icon, Action action) {
    }

    // Neue Funktionen ersetzen hier einfach eine "Bald"-Kachel.
    private static final List<Tile> TILES = List.of(
            new Tile(0, 0, "GIVEAWAY!", "Twitch-Verlosung", Items.CHEST, Action.GIVEAWAY),
            new Tile(0, 1, "Auction", "Nächstes Update", Items.GOLD_INGOT, Action.NEXT_UPDATE),
            new Tile(0, 2, "Bald", "Nächstes Update", Items.GRAY_DYE, Action.NEXT_UPDATE),
            new Tile(1, 0, "Spawner-Macro", "Leert Spawner\nautomatisch", Items.SPAWNER, Action.SPAWNER),
            new Tile(1, 1, "Bald", "Nächstes Update", Items.GRAY_DYE, Action.NEXT_UPDATE),
            new Tile(1, 2, "Bald", "Nächstes Update", Items.GRAY_DYE, Action.NEXT_UPDATE),
            new Tile(2, 0, "Bald", "Nächstes Update", Items.GRAY_DYE, Action.NEXT_UPDATE),
            new Tile(2, 1, "Bald", "Nächstes Update", Items.GRAY_DYE, Action.NEXT_UPDATE),
            new Tile(2, 2, "Bald", "Nächstes Update", Items.GRAY_DYE, Action.NEXT_UPDATE));

    private EditBox search;
    private String query = "";
    private String hint = "";

    public TomMenu() {
        super(Component.literal("TomMod"));
    }

    private int panelWidth() {
        return Math.min(480, width - 20);
    }

    private int columnWidth() {
        return (panelWidth() - 2 * GAP) / 3;
    }

    private int columnX(int column) {
        return (width - panelWidth()) / 2 + column * (columnWidth() + GAP);
    }

    private int top() {
        return Math.max(16, (height - 204) / 2);
    }

    private int tileY(int row) {
        return top() + 46 + row * (TILE_HEIGHT + 4);
    }

    @Override
    protected void init() {
        search = new EditBox(font, columnX(2), top(), columnWidth(), 20, Component.literal("Suchen"));
        search.setHint(Component.literal("§7Suchen..."));
        search.setValue(query);
        search.setResponder(value -> query = value);
        addRenderableWidget(search);
        setInitialFocus(search);
    }

    private boolean visible(Tile tile) {
        return query.isBlank()
                || tile.name().toLowerCase(Locale.ROOT).contains(query.trim().toLowerCase(Locale.ROOT));
    }

    private boolean inside(Tile tile, double mouseX, double mouseY) {
        int x = columnX(tile.column());
        int y = tileY(tile.row());
        return mouseX >= x && mouseX < x + columnWidth() && mouseY >= y && mouseY < y + TILE_HEIGHT;
    }

    private static void rounded(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        rounded(g, columnX(0) - 6, top() - 8, panelWidth() + 12, 198, 0xE0141A2A);
        g.drawString(font, "§lTomMod", columnX(0) + 4, top() + 6, 0xFFFFC857, true);
        for (int i = 0; i < HEADERS.length; i++) {
            g.drawString(font, HEADERS[i], columnX(i) + 4, top() + 32, 0xFFFFC857, true);
        }

        for (Tile tile : TILES) {
            if (!visible(tile)) {
                continue;
            }
            int x = columnX(tile.column());
            int y = tileY(tile.row());
            boolean usable = tile.action() != Action.NEXT_UPDATE;
            rounded(g, x, y, columnWidth(), TILE_HEIGHT, inside(tile, mouseX, mouseY) ? 0xFF3A4766 : 0xFF232C44);
            g.renderItem(new ItemStack(tile.icon()), x + 6, y + 12);
            int textWidth = columnWidth() - 30;
            g.drawString(font, font.plainSubstrByWidth(tile.name(), textWidth), x + 27, y + 7,
                    usable ? 0xFFFFFFFF : 0xFF9AA3B8, true);
            boolean running = tile.action() == Action.SPAWNER && TomModClient.SPAWNER.isActive()
                    || tile.action() == Action.GIVEAWAY && GiveawayManager.isActive();
            String[] lines = (running ? "Läuft" : tile.info()).split("\n");
            for (int i = 0; i < lines.length; i++) {
                g.drawString(font, font.plainSubstrByWidth(lines[i], textWidth), x + 27, y + 18 + i * 10,
                        running ? 0xFF6EE7A0 : 0xFF7C86A0, true);
            }
        }

        super.render(g, mouseX, mouseY, delta); // Suchfeld
        g.drawCenteredString(font, hint, width / 2, top() + 196, 0xFFFFFF55);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (Tile tile : TILES) {
                if (visible(tile) && inside(tile, event.x(), event.y())) {
                    switch (tile.action()) {
                        case GIVEAWAY -> minecraft.setScreen(new GiveawayScreen(this));
                        case SPAWNER -> minecraft.setScreen(new SpawnerScreen(this));
                        case NEXT_UPDATE -> hint = "In the next update!";
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
