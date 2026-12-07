
package org.ghizlane.factory;

import org.ghizlane.model.Site;
import org.ghizlane.model.Troncon;

public interface FabriqueTroncon {

    Troncon creerTroncon(
            Site depart,
            Site arrivee,
            double distanceKm
    );
}
