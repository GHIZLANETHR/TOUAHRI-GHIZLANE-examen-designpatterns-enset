
package org.ghizlane.state;

import org.ghizlane.model.Expedition;
import org.ghizlane.model.Troncon;

public class Preparation implements EtatExpedition {

    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        expedition.ajouterTronconInterne(troncon);
    }

    @Override
    public void supprimerTroncon(Expedition expedition, int index) {
        expedition.supprimerTronconInterne(index);
    }

    @Override
    public void expedier(Expedition expedition) {

        if (!expedition.estItineraireValide()) {
            throw new IllegalStateException(
                    "Impossible d'expédier : itinéraire invalide"
            );
        }

        expedition.changerEtat(new EnTransit());
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException(
                "Impossible de confirmer : expédition en préparation"
        );
    }

    @Override
    public String getNom() {
        return "PREPARATION";
    }
}
