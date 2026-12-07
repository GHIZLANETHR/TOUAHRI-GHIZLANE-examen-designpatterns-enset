
package org.ghizlane.state;

import org.ghizlane.model.Expedition;
import org.ghizlane.model.Troncon;

public class EnTransit implements EtatExpedition {
    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        throw new IllegalStateException(
                "Modification interdite : expédition en transit"
        );
    }
    @Override
    public void supprimerTroncon(Expedition expedition, int index) {
        throw new IllegalStateException(
                "Modification interdite : expédition en transit"
        );
    }
    @Override
    public void expedier(Expedition expedition) {
        throw new IllegalStateException(
                "L'expédition est déjà en transit"
        );
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        expedition.changerEtat(new Livree());
    }

    @Override
    public String getNom() {
        return "EN_TRANSIT";
    }
}
