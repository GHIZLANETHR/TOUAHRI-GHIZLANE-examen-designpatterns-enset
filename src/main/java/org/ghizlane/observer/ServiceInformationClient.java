
package org.ghizlane.observer;

import org.ghizlane.model.Expedition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ServiceInformationClient implements ObservateurExpedition {

    private final List<String> notifications = new ArrayList<>();

    @Override
    public void notifier(
            Expedition expedition,
            String ancienEtat,
            String nouvelEtat) {

        String message = "Information client : votre colis "
                + expedition.getColis().getReference()
                + " est passé de "
                + ancienEtat
                + " à "
                + nouvelEtat;

        notifications.add(message);

        System.out.println("[SERVICE CLIENT] " + message);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    public int getNombreNotifications() {
        return notifications.size();
    }
}
