
package org.ghizlane.factory;

import org.ghizlane.model.Site;
import org.ghizlane.model.Troncon;
import org.ghizlane.strategy.TarifStandard;

public class FabriqueTronconStandard implements FabriqueTroncon {

    @Override
    public Troncon creerTroncon(
            Site depart,
            Site arrivee,
            double distanceKm
    ) {
        return new Troncon(
                depart,
                arrivee,
                distanceKm,
                new TarifStandard()
        );
    }
}
