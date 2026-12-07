
package org.ghizlane.observer;

import org.ghizlane.model.Expedition;

public interface ObservateurExpedition {

    void notifier(Expedition expedition,
                  String ancienEtat,
                  String nouvelEtat);
}
