
package org.ghizlane.javafx.service;

import org.ghizlane.decorator.ManutentionSpeciale;
import org.ghizlane.decorator.SuiviRenforce;
import org.ghizlane.factory.FabriqueTroncon;
import org.ghizlane.factory.FabriqueTronconExpress;
import org.ghizlane.factory.FabriqueTronconStandard;
import org.ghizlane.model.Colis;
import org.ghizlane.model.Expedition;
import org.ghizlane.model.Site;
import org.ghizlane.model.Troncon;
import org.ghizlane.security.ContexteSecurite;
import org.ghizlane.security.Role;
import org.ghizlane.security.Utilisateur;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExpeditionService {

    private final List<Troncon> troncons = new ArrayList<>();

    private Expedition expedition;

    // =========================
    // Création d'un tronçon
    // Factory Method + Decorator
    // =========================

    public Troncon creerTroncon(
            Site depart,
            Site arrivee,
            double distanceKm,
            String typeTarif,
            boolean suiviRenforce,
            boolean manutentionSpeciale
    ) {

        FabriqueTroncon fabrique;

        if ("Express".equalsIgnoreCase(typeTarif)) {

            fabrique = new FabriqueTronconExpress();

        } else if ("Standard".equalsIgnoreCase(typeTarif)) {

            fabrique = new FabriqueTronconStandard();

        } else {

            throw new IllegalArgumentException(
                    "Type de tarif inconnu."
            );
        }

        Troncon troncon = fabrique.creerTroncon(
                depart,
                arrivee,
                distanceKm
        );

        // Application du pattern Decorator
        if (suiviRenforce) {
            troncon.ajouterOption(SuiviRenforce::new);
        }

        if (manutentionSpeciale) {
            troncon.ajouterOption(ManutentionSpeciale::new);
        }

        troncons.add(troncon);

        return troncon;
    }

    // =========================
    // Création d'une expédition
    // Sans Builder
    // =========================

    public Expedition creerExpedition(
            String reference,
            double poidsKg
    ) {

        if (expedition != null) {
            throw new IllegalStateException(
                    "Une expédition existe déjà. Réinitialisez avant d'en créer une autre."
            );
        }

        if (troncons.isEmpty()) {
            throw new IllegalStateException(
                    "Ajoutez au moins un tronçon."
            );
        }

        // Création du colis
        Colis colis = new Colis(reference, poidsKg);

        // Création directe de l'expédition
        expedition = new Expedition(colis);

        try {

            // Ajout des tronçons via le pattern State
            for (Troncon troncon : troncons) {
                expedition.ajouterTroncon(troncon);
            }

            // Vérification de la continuité
            if (!expedition.estItineraireValide()) {
                throw new IllegalStateException(
                        "L'itinéraire est invalide."
                );
            }

            return expedition;

        } catch (RuntimeException e) {

            expedition = null;

            throw e;
        }
    }

    // =========================
    // Calcul du coût total
    // =========================

    public double calculerCout() {

        if (expedition == null) {
            throw new IllegalStateException(
                    "Aucune expédition n'a été créée."
            );
        }

        return expedition.estimerCout();
    }

    // =========================
    // Expédition sécurisée
    // Pattern State + Security
    // =========================

    public void expedier(Role role) {

        verifierExpedition();

        executerAvecRole(
                role,
                () -> expedition.expedier()
        );
    }

    // =========================
    // Confirmation de livraison
    // =========================

    public void confirmerLivraison(Role role) {

        verifierExpedition();

        executerAvecRole(
                role,
                () -> expedition.confirmerLivraison()
        );
    }

    // =========================
    // Gestion de la sécurité
    // =========================

    private void executerAvecRole(
            Role role,
            Runnable operation
    ) {

        if (role == null) {
            throw new IllegalArgumentException(
                    "Le rôle utilisateur est obligatoire."
            );
        }

        Utilisateur utilisateur = new Utilisateur(
                "utilisateur-interface",
                role
        );

        try {

            ContexteSecurite.connecter(utilisateur);

            operation.run();

        } finally {

            ContexteSecurite.deconnecter();
        }
    }

    // =========================
    // Vérification de l'expédition
    // =========================

    private void verifierExpedition() {

        if (expedition == null) {
            throw new IllegalStateException(
                    "Aucune expédition n'a été créée."
            );
        }
    }

    // =========================
    // Ajout manuel d'un tronçon
    // =========================

    public void ajouterTroncon(Troncon troncon) {

        if (expedition != null) {
            throw new IllegalStateException(
                    "L'expédition est déjà créée."
            );
        }

        if (troncon == null) {
            throw new IllegalArgumentException(
                    "Le tronçon ne peut pas être null."
            );
        }

        troncons.add(troncon);
    }

    // =========================
    // Suppression du dernier tronçon
    // =========================

    public void supprimerDernierTroncon() {

        if (expedition != null) {
            throw new IllegalStateException(
                    "L'expédition est déjà créée."
            );
        }

        if (!troncons.isEmpty()) {
            troncons.remove(troncons.size() - 1);
        }
    }

    // =========================
    // Getters
    // =========================

    public List<Troncon> getTroncons() {

        return Collections.unmodifiableList(troncons);
    }

    public Expedition getExpedition() {

        return expedition;
    }

    // =========================
    // Réinitialisation
    // =========================

    public void reinitialiser() {

        troncons.clear();

        expedition = null;
    }
}
