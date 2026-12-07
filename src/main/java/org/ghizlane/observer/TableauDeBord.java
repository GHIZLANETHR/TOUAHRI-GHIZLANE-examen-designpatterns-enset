
package org.ghizlane.observer;

import org.ghizlane.model.Expedition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TableauDeBord implements ObservateurExpedition {

    private final List<String> notifications = new ArrayList<>();

    @Override
    public void notifier(
            Expedition expedition,
            String ancienEtat,
            String nouvelEtat) {

        String message = "Expédition "
                + expedition.getColis().getReference()
                + " : "
                + ancienEtat
                + " -> "
                + nouvelEtat;

        notifications.add(message);

        System.out.println("[TABLEAU DE BORD] " + message);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    public int getNombreNotifications() {
        return notifications.size();
    }
}
