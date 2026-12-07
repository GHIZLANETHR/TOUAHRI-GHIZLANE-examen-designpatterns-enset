
package org.ghizlane.state;

import org.ghizlane.model.Expedition;
import org.ghizlane.model.Troncon;

public interface EtatExpedition {

    void ajouterTroncon(Expedition expedition, Troncon troncon);

    void supprimerTroncon(Expedition expedition, int index);

    void expedier(Expedition expedition);

    void confirmerLivraison(Expedition expedition);

    String getNom();
}
