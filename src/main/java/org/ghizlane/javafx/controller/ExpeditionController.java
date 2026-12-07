
package org.ghizlane.javafx.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import org.ghizlane.decorator.ManutentionSpeciale;
import org.ghizlane.decorator.SuiviRenforce;
import org.ghizlane.factory.FabriqueTroncon;
import org.ghizlane.factory.FabriqueTronconExpress;
import org.ghizlane.factory.FabriqueTronconStandard;
import org.ghizlane.model.*;
import org.ghizlane.observer.ObservateurExpedition;
import org.ghizlane.security.*;

import java.util.ArrayList;
import java.util.List;

public class ExpeditionController {

    @FXML private TextField referenceField;
    @FXML private TextField poidsField;
    @FXML private TextField distanceField;

    @FXML private ComboBox<String> departCombo;
    @FXML private ComboBox<String> arriveeCombo;
    @FXML private ComboBox<String> tarifCombo;
    @FXML private ComboBox<Role> roleCombo;

    @FXML private CheckBox suiviCheck;
    @FXML private CheckBox manutentionCheck;

    @FXML private ListView<String> itineraireList;
    @FXML private TextArea notificationArea;

    @FXML private Label coutLabel;
    @FXML private Label etatLabel;

    @FXML private Button creerButton;
    @FXML private Button expedierButton;
    @FXML private Button livrerButton;

    // Liste des tronçons préparés
    private final List<Troncon> troncons = new ArrayList<>();

    // Expédition courante
    private Expedition expedition;

    // Sites disponibles
    private final Site casablanca =
            new Site("CAS", "Casablanca", TypeSite.DEPOT);

    private final Site rabat =
            new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);

    private final Site tanger =
            new Site("TAN", "Tanger", TypeSite.POINT_RELAIS);

    // =========================
    // Initialisation JavaFX
    // =========================

    @FXML
    public void initialize() {

        departCombo.setItems(FXCollections.observableArrayList(
                "Casablanca", "Rabat", "Tanger"
        ));

        arriveeCombo.setItems(FXCollections.observableArrayList(
                "Casablanca", "Rabat", "Tanger"
        ));

        tarifCombo.setItems(FXCollections.observableArrayList(
                "Standard", "Express"
        ));

        roleCombo.setItems(FXCollections.observableArrayList(
                Role.values()
        ));

        departCombo.setValue("Casablanca");
        arriveeCombo.setValue("Rabat");
        tarifCombo.setValue("Standard");
        roleCombo.setValue(Role.AGENT);

        notificationArea.setEditable(false);

        actualiserEtat("PREPARATION");

        expedierButton.setDisable(true);
        livrerButton.setDisable(true);
    }

    // =========================
    // Gestion des sites
    // =========================

    private Site trouverSite(String nom) {

        return switch (nom) {

            case "Casablanca" -> casablanca;

            case "Rabat" -> rabat;

            case "Tanger" -> tanger;

            default -> throw new IllegalArgumentException(
                    "Site inconnu : " + nom
            );
        };
    }

    // =========================
    // Ajout d'un tronçon
    // Pattern Factory + Decorator
    // =========================

    @FXML
    private void ajouterTroncon() {

        try {

            Site depart = trouverSite(departCombo.getValue());

            Site arrivee = trouverSite(arriveeCombo.getValue());

            if (depart.getCode().equals(arrivee.getCode())) {

                afficherErreur(
                        "Le départ et l'arrivée doivent être différents."
                );

                return;
            }

            double distance = Double.parseDouble(
                    distanceField.getText()
            );

            if (distance <= 0) {

                afficherErreur(
                        "La distance doit être strictement positive."
                );

                return;
            }

            // Sélection de la fabrique
            FabriqueTroncon fabrique;

            if ("Express".equals(tarifCombo.getValue())) {

                fabrique = new FabriqueTronconExpress();

            } else {

                fabrique = new FabriqueTronconStandard();
            }

            // Création du tronçon
            Troncon troncon = fabrique.creerTroncon(
                    depart,
                    arrivee,
                    distance
            );

            // Ajout des options avec Decorator
            if (suiviCheck.isSelected()) {

                troncon.ajouterOption(SuiviRenforce::new);
            }

            if (manutentionCheck.isSelected()) {

                troncon.ajouterOption(ManutentionSpeciale::new);
            }

            // Ajout à la liste temporaire
            troncons.add(troncon);

            // Affichage de l'itinéraire
            itineraireList.getItems().add(
                    depart.getNom() + " → " +
                            arrivee.getNom() + " | " +
                            distance + " km | " +
                            tarifCombo.getValue()
            );

            distanceField.clear();

            afficherMessage(
                    "Tronçon ajouté avec succès."
            );

            recalculerCout();

        } catch (NumberFormatException e) {

            afficherErreur(
                    "Saisissez une distance numérique valide."
            );

        } catch (IllegalArgumentException e) {

            afficherErreur(e.getMessage());
        }
    }

    // =========================
    // Suppression du dernier tronçon
    // =========================

    @FXML
    private void supprimerDernierTroncon() {

        if (troncons.isEmpty()) {

            afficherErreur(
                    "Aucun tronçon à supprimer."
            );

            return;
        }

        troncons.remove(troncons.size() - 1);

        itineraireList.getItems().remove(
                itineraireList.getItems().size() - 1
        );

        recalculerCout();

        afficherMessage(
                "Dernier tronçon supprimé."
        );
    }

    // =========================
    // Création de l'expédition
    // Sans Builder
    // Pattern State + Observer
    // =========================

    @FXML
    private void creerExpedition() {

        try {

            String reference = referenceField.getText().trim();

            if (reference.isEmpty()) {

                afficherErreur(
                        "La référence du colis est obligatoire."
                );

                return;
            }

            double poids = Double.parseDouble(
                    poidsField.getText()
            );

            // Création du colis
            Colis colis = new Colis(reference, poids);

            if (troncons.isEmpty()) {

                afficherErreur(
                        "Ajoutez au moins un tronçon à l'itinéraire."
                );

                return;
            }

            // Création directe de l'expédition
            expedition = new Expedition(colis);

            // Ajout des tronçons via le pattern State
            for (Troncon troncon : troncons) {

                expedition.ajouterTroncon(troncon);
            }

            // Vérification de l'itinéraire
            if (!expedition.estItineraireValide()) {

                expedition = null;

                expedierButton.setDisable(true);
                livrerButton.setDisable(true);

                afficherErreur(
                        "L'itinéraire est invalide."
                );

                return;
            }

            // Inscription de l'observateur
            ObservateurExpedition observateur =
                    (exp, ancienEtat, nouvelEtat) ->

                            afficherMessage(
                                    "Notification : " +
                                            ancienEtat + " → " +
                                            nouvelEtat
                            );

            expedition.abonner(observateur);

            // Mise à jour de l'interface
            actualiserEtat(expedition.getEtat());

            expedierButton.setDisable(false);
            livrerButton.setDisable(true);

            afficherMessage(
                    "Expédition " + reference +
                            " créée avec succès."
            );

            recalculerCout();

        } catch (NumberFormatException e) {

            afficherErreur(
                    "Le poids doit être un nombre valide."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {

            expedition = null;

            expedierButton.setDisable(true);
            livrerButton.setDisable(true);

            afficherErreur(e.getMessage());
        }
    }

    // =========================
    // Expédition du colis
    // Pattern State + Security
    // =========================

    @FXML
    private void expedier() {

        executerOperationSecurisee(() -> {

            expedition.expedier();

            actualiserEtat(expedition.getEtat());

            expedierButton.setDisable(true);
            livrerButton.setDisable(false);

            afficherMessage(
                    "Expédition envoyée avec succès."
            );
        });
    }

    // =========================
    // Confirmation de livraison
    // Pattern State + Security
    // =========================

    @FXML
    private void confirmerLivraison() {

        executerOperationSecurisee(() -> {

            expedition.confirmerLivraison();

            actualiserEtat(expedition.getEtat());

            livrerButton.setDisable(true);

            afficherMessage(
                    "Livraison confirmée avec succès."
            );
        });
    }

    // =========================
    // Gestion de la sécurité
    // =========================

    private void executerOperationSecurisee(
            Runnable operation) {

        if (expedition == null) {

            afficherErreur(
                    "Créez d'abord une expédition."
            );

            return;
        }

        Role role = roleCombo.getValue();

        if (role == null) {

            afficherErreur(
                    "Sélectionnez un rôle."
            );

            return;
        }

        Utilisateur utilisateur = new Utilisateur(
                "utilisateur-interface",
                role
        );

        try {

            ContexteSecurite.connecter(utilisateur);

            operation.run();

        } catch (AccesRefuseException e) {

            afficherErreur(
                    "Accès refusé : " + e.getMessage()
            );

        } catch (IllegalStateException e) {

            afficherErreur(e.getMessage());

        } finally {

            ContexteSecurite.deconnecter();
        }
    }

    // =========================
    // Calcul du coût
    // =========================

    private void recalculerCout() {

        if (troncons.isEmpty()) {

            coutLabel.setText("0.00 DH");

            return;
        }

        try {

            double poids = Double.parseDouble(
                    poidsField.getText()
            );

            if (poids <= 0) {

                coutLabel.setText("Poids invalide");

                return;
            }

            double total = troncons.stream()

                    .mapToDouble(
                            t -> t.calculerCout(poids)
                    )

                    .sum();

            coutLabel.setText(
                    String.format("%.2f DH", total)
            );

        } catch (NumberFormatException e) {

            coutLabel.setText("Poids invalide");
        }
    }

    // =========================
    // Actualisation de l'état
    // =========================

    private void actualiserEtat(String etat) {

        etatLabel.setText(etat);

        if ("PREPARATION".equals(etat)) {

            etatLabel.setStyle(
                    "-fx-text-fill: #D69E2E;"
            );

        } else if ("EN_TRANSIT".equals(etat)) {

            etatLabel.setStyle(
                    "-fx-text-fill: #3182CE;"
            );

        } else if ("LIVREE".equals(etat)) {

            etatLabel.setStyle(
                    "-fx-text-fill: #2F855A;"
            );
        }
    }

    // =========================
    // Notifications
    // =========================

    private void afficherMessage(String message) {

        notificationArea.appendText(
                "✓ " + message + "\n"
        );
    }

    private void afficherErreur(String message) {

        notificationArea.appendText(
                "✗ " + message + "\n"
        );
    }
}
