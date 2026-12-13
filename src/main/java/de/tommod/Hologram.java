package de.tommod;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;

/**
 * Hologramm aus unsichtbaren Rüstungsständern. Es existiert nur in deinem Spiel,
 * der Server bekommt davon nichts mit.
 */
class Hologram {
    private static final double LINE_HEIGHT = 0.27;
    // Ein Namensschild wird so weit über den Füßen des Rüstungsständers gezeichnet.
    private static final double NAME_OFFSET = 2.475;

    private final List<ArmorStand> stands = new ArrayList<>();
    private ClientLevel level;
    private Vec3 anchor; // oberste Zeile
    private int nextId = -787000;

    void update(Minecraft client, List<String> lines) {
        if (client.level == null || client.player == null) {
            return;
        }
        if (client.level != level) {
            // Neue Welt oder Dimension: Hologramm neu vor dem Spieler aufstellen.
            stands.clear();
            level = client.level;
            Vec3 look = client.player.getLookAngle();
            Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
            anchor = client.player.position().add(flat.x * 3, 3.2, flat.z * 3);
        }
        // Falls das Spiel einen Rüstungsständer entfernt hat, alles neu aufbauen.
        if (stands.stream().anyMatch(Entity::isRemoved)) {
            removeStands();
        }
        while (stands.size() < lines.size()) {
            stands.add(spawn(stands.size()));
        }
        while (stands.size() > lines.size()) {
            discard(stands.remove(stands.size() - 1));
        }
        for (int i = 0; i < lines.size(); i++) {
            stands.get(i).setCustomName(Component.literal(lines.get(i)));
        }
    }

    private ArmorStand spawn(int line) {
        ArmorStand stand = new ArmorStand(level, anchor.x, anchor.y - line * LINE_HEIGHT - NAME_OFFSET, anchor.z) {
            @Override
            public boolean isPickable() {
                return false; // nicht anklickbar, damit nichts an den Server geschickt wird
            }
        };
        stand.setId(nextId--);
        stand.setInvisible(true);
        stand.setNoGravity(true);
        stand.setCustomNameVisible(true);
        level.addEntity(stand);
        return stand;
    }

    private void discard(ArmorStand stand) {
        if (level != null && !stand.isRemoved()) {
            level.removeEntity(stand.getId(), Entity.RemovalReason.DISCARDED);
        }
    }

    private void removeStands() {
        stands.forEach(this::discard);
        stands.clear();
    }

    void remove() {
        removeStands();
        level = null;
    }
}
