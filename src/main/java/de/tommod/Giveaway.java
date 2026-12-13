package de.tommod;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Teilnehmerliste und Timer, unabhängig von Minecraft. */
public class Giveaway {
    private static final int MAX_NAMES_SHOWN = 10;

    private final String keyword;
    private final long durationMillis;
    private final Map<String, String> participants = new LinkedHashMap<>();
    private long deadline = -1; // läuft erst, sobald der Chat verbunden ist

    public Giveaway(String keyword, int seconds) {
        this.keyword = keyword.trim();
        this.durationMillis = seconds * 1000L;
    }

    public synchronized void startTimer(long now) {
        if (deadline < 0) {
            deadline = now + durationMillis;
        }
    }

    public synchronized boolean isOver(long now) {
        return deadline >= 0 && now >= deadline;
    }

    public synchronized void onMessage(String name, String message, long now) {
        // Manche Chat-Programme hängen unsichtbare Zeichen an doppelte Nachrichten an.
        String text = message.replaceAll("[\\p{Cf}\\x{E0000}]", "").trim();
        if (deadline >= 0 && !isOver(now) && text.equalsIgnoreCase(keyword)) {
            participants.putIfAbsent(name.toLowerCase(Locale.ROOT), name);
        }
    }

    public synchronized List<String> hologramLines(long now, TwitchChat.Status status) {
        List<String> lines = new ArrayList<>();
        lines.add("§d§lGIVEAWAY!");
        lines.add("§fSchreib §a" + keyword.replace("§", "") + " §fim Twitch-Chat");

        if (deadline < 0) {
            lines.add("§eVerbinde mit Twitch...");
        } else if (isOver(now)) {
            lines.add("§c§lZeit abgelaufen!");
        } else {
            long left = (deadline - now + 999) / 1000;
            String time = String.format("%02d:%02d", left / 60, left % 60);
            lines.add("§eNoch " + time + (status == TwitchChat.Status.CONNECTED ? "" : " §c(Verbindung weg)"));
        }

        lines.add("§bTeilnehmer: " + participants.size());
        List<String> names = new ArrayList<>(participants.values());
        int from = Math.max(0, names.size() - MAX_NAMES_SHOWN);
        if (from > 0) {
            lines.add("§7+" + from + " weitere");
        }
        for (String name : names.subList(from, names.size())) {
            lines.add("§f" + name);
        }
        return lines;
    }
}
