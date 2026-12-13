package de.tommod;

import java.util.List;
import net.minecraft.client.Minecraft;

/** Verbindet Twitch-Chat, Giveaway und Hologramm. */
public final class GiveawayManager {
    private static final Hologram HOLOGRAM = new Hologram();
    private static Giveaway giveaway;
    private static TwitchChat chat;

    private GiveawayManager() {
    }

    public static boolean isActive() {
        return giveaway != null;
    }

    public static void start(String channel, String keyword, int seconds) {
        end();
        Giveaway current = new Giveaway(keyword, seconds);
        giveaway = current;
        chat = new TwitchChat(channel,
                (name, message) -> current.onMessage(name, message, System.currentTimeMillis()));
    }

    public static boolean end() {
        if (giveaway == null) {
            return false;
        }
        if (chat != null) {
            chat.close();
            chat = null;
        }
        giveaway = null;
        HOLOGRAM.remove();
        return true;
    }

    static void tick(Minecraft client) {
        if (giveaway == null) {
            return;
        }
        long now = System.currentTimeMillis();
        TwitchChat.Status status = chat == null ? TwitchChat.Status.CONNECTED : chat.status();
        if (status == TwitchChat.Status.CONNECTED) {
            giveaway.startTimer(now);
        }
        // Nach Ablauf wird nichts mehr gelesen, die Liste bleibt stehen.
        if (chat != null && giveaway.isOver(now)) {
            chat.close();
            chat = null;
        }
        List<String> lines = giveaway.hologramLines(now, status);
        HOLOGRAM.update(client, lines);
    }
}
