
package org.ghizlane.model;

import org.ghizlane.state.EtatExpedition;
import org.ghizlane.state.Preparation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Expedition {

    private final Colis colis;

    private final List<Troncon> itineraire = new ArrayList<>();

    private EtatExpedition etat;

    public Expedition(Colis colis) {

        if (colis == null) {
            throw new IllegalArgumentException("Colis obligatoire");
        }

        this.colis = colis;
        this.etat = new Preparation();
    }

    // Ajouter un tronçon
    public void ajouterTroncon(Troncon troncon) {
        etat.ajouterTroncon(this, troncon);
    }

    // Supprimer un tronçon
    public void supprimerTroncon(int index) {
        etat.supprimerTroncon(this, index);
    }

    // Méthode interne pour ajouter un tronçon
    public void ajouterTronconInterne(Troncon troncon) {

        if (troncon == null) {
            throw new IllegalArgumentException("Tronçon obligatoire");
        }

        if (!itineraire.isEmpty()) {

            Troncon dernier = itineraire.get(itineraire.size() - 1);

            if (!dernier.getArrivee().getCode()
                    .equals(troncon.getDepart().getCode())) {

                throw new IllegalArgumentException(
                        "Itinéraire discontinu : les sites ne correspondent pas"
                );
            }
        }

        itineraire.add(troncon);
    }

    // Méthode interne pour supprimer un tronçon
    public void supprimerTronconInterne(int index) {

        if (index < 0 || index >= itineraire.size()) {
            throw new IndexOutOfBoundsException(
                    "Index du tronçon invalide"
            );
        }

        itineraire.remove(index);
    }

    // Vérifier la validité de l'itinéraire
    public boolean estItineraireValide() {

        if (itineraire.isEmpty()) {
            return false;
        }

        for (int i = 0; i < itineraire.size() - 1; i++) {

            Troncon actuel = itineraire.get(i);
            Troncon suivant = itineraire.get(i + 1);

            if (!actuel.getArrivee().getCode()
                    .equals(suivant.getDepart().getCode())) {
                return false;
            }
        }

        return true;
    }

    // Expédier le colis
    public void expedier() {
        etat.expedier(this);
    }

    // Confirmer la livraison
    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    // Changer l'état
    public void changerEtat(EtatExpedition nouvelEtat) {

        if (nouvelEtat == null) {
            throw new IllegalArgumentException("État obligatoire");
        }

        this.etat = nouvelEtat;
    }

    public String getEtat() {
        return etat.getNom();
    }

    public EtatExpedition getEtatExpedition() {
        return etat;
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getItineraire() {
        return Collections.unmodifiableList(itineraire);
    }
}
