package org.ghizlane.logging;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class Journalisation {

    private static final List<String> journaux =
            new CopyOnWriteArrayList<>();

    private Journalisation() {
    }

    public static void enregistrer(String message) {
        journaux.add(message);
        System.out.println("[JOURNAL] " + message);
    }

    public static List<String> getJournaux() {
        return List.copyOf(journaux);
    }

    public static void vider() {
        journaux.clear();
    }
}