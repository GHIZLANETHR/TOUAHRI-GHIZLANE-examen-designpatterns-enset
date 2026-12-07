
package org.ghizlane.state;

import org.ghizlane.model.Expedition;
import org.ghizlane.model.Troncon;

public class Livree implements EtatExpedition {

    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        throw new IllegalStateException(
                "Modification interdite : expédition livrée"
        );
    }

    @Override
    public void supprimerTroncon(Expedition expedition, int index) {
        throw new IllegalStateException(
                "Modification interdite : expédition livrée"
        );
    }

    @Override
    public void expedier(Expedition expedition) {
        throw new IllegalStateException(
                "Expédition déjà livrée"
        );
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException(
                "Expédition déjà livrée"
        );
    }

    @Override
    public String getNom() {
        return "LIVREE";
    }
}
