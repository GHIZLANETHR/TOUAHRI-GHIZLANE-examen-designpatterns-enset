
package org.ghizlane.model;

import org.ghizlane.observer.ObservateurExpedition;
import org.ghizlane.state.EtatExpedition;
import org.ghizlane.state.Preparation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Expedition {

    private final Colis colis;

    private final List<Troncon> itineraire = new ArrayList<>();

    private final List<ObservateurExpedition> observateurs =
            new ArrayList<>();

    private EtatExpedition etat;

    public Expedition(Colis colis) {

        if (colis == null) {
            throw new IllegalArgumentException("Colis obligatoire");
        }

        this.colis = colis;
        this.etat = new Preparation();
    }

    // =========================
    // Gestion des observateurs
    // =========================

    public void abonner(ObservateurExpedition observateur) {

        if (observateur == null) {
            throw new IllegalArgumentException(
                    "Observateur obligatoire"
            );
        }

        if (!observateurs.contains(observateur)) {
            observateurs.add(observateur);
        }
    }

    public void desabonner(ObservateurExpedition observateur) {
        observateurs.remove(observateur);
    }

    private void notifierObservateurs(
            String ancienEtat,
            String nouvelEtat) {

        for (ObservateurExpedition observateur :
                new ArrayList<>(observateurs)) {

            observateur.notifier(
                    this,
                    ancienEtat,
                    nouvelEtat
            );
        }
    }

    public int getNombreObservateurs() {
        return observateurs.size();
    }

    // =========================
    // Gestion de l'itinéraire
    // =========================

    public void ajouterTroncon(Troncon troncon) {
        etat.ajouterTroncon(this, troncon);
    }

    public void supprimerTroncon(int index) {
        etat.supprimerTroncon(this, index);
    }

    public void ajouterTronconInterne(Troncon troncon) {

        if (troncon == null) {
            throw new IllegalArgumentException(
                    "Tronçon obligatoire"
            );
        }

        if (!itineraire.isEmpty()) {

            Troncon dernier =
                    itineraire.get(itineraire.size() - 1);

            if (!dernier.getArrivee().getCode()
                    .equals(troncon.getDepart().getCode())) {

                throw new IllegalArgumentException(
                        "Itinéraire discontinu"
                );
            }
        }

        itineraire.add(troncon);
    }

    public void supprimerTronconInterne(int index) {

        if (index < 0 || index >= itineraire.size()) {
            throw new IndexOutOfBoundsException(
                    "Index invalide"
            );
        }

        itineraire.remove(index);
    }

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

    // =========================
    // Gestion des états
    // =========================

    public void expedier() {
        etat.expedier(this);
    }

    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    public void changerEtat(EtatExpedition nouvelEtat) {

        if (nouvelEtat == null) {
            throw new IllegalArgumentException(
                    "État obligatoire"
            );
        }

        String ancienEtat = etat.getNom();
        String nouveauEtat = nouvelEtat.getNom();

        // Changement d'état
        this.etat = nouvelEtat;

        // Notification après le changement réussi
        notifierObservateurs(ancienEtat, nouveauEtat);
    }

    // =========================
    // Getters
    // =========================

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
    public double estimerCout() {

        if (!estItineraireValide()) {
            throw new IllegalStateException(
                    "Impossible d'estimer le coût : itinéraire invalide"
            );
        }

        double coutTotal = 0.0;

        for (Troncon troncon : itineraire) {
            coutTotal += troncon.calculerCout(colis.getPoidsKg());
        }

        return coutTotal;
    }
}
