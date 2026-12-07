
package org.ghizlane;

import org.ghizlane.adapter.AncienCalculateur;
import org.ghizlane.adapter.CalculateurAdapter;
import org.ghizlane.decorator.ManutentionSpeciale;
import org.ghizlane.decorator.SuiviRenforce;
import org.ghizlane.factory.FabriqueTroncon;
import org.ghizlane.factory.FabriqueTronconStandard;
import org.ghizlane.factory.FabriqueTronconExpress;
import org.ghizlane.logging.Journalisation;
import org.ghizlane.model.Colis;
import org.ghizlane.model.Expedition;
import org.ghizlane.model.Site;
import org.ghizlane.model.Troncon;
import org.ghizlane.model.TypeSite;
import org.ghizlane.observer.ServiceInformationClient;
import org.ghizlane.observer.TableauDeBord;
import org.ghizlane.security.AccesRefuseException;
import org.ghizlane.security.ContexteSecurite;
import org.ghizlane.security.Role;
import org.ghizlane.security.Utilisateur;

public class Main {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println(" SYSTEME DE GESTION DES EXPEDITIONS");
        System.out.println("==========================================");

        Journalisation.vider();

        // 1. Création des sites
        Site casablanca = new Site(
                "CAS", "Casablanca", TypeSite.DEPOT
        );

        Site rabat = new Site(
                "RAB", "Rabat", TypeSite.CENTRE_TRI
        );

        Site tanger = new Site(
                "TAN", "Tanger", TypeSite.POINT_RELAIS
        );

        // 2. Création du colis
        Colis colis = new Colis("COLIS-001", 10.0);

        // 3. FACTORY METHOD + STRATEGY
        // Les fabriques créent les tronçons avec
        // la politique tarifaire appropriée.

        FabriqueTroncon fabriqueStandard =
                new FabriqueTronconStandard();

        FabriqueTroncon fabriqueExpress =
                new FabriqueTronconExpress();

        Troncon troncon1 = fabriqueStandard.creerTroncon(
                casablanca,
                rabat,
                90.0
        );

        Troncon troncon2 = fabriqueExpress.creerTroncon(
                rabat,
                tanger,
                250.0
        );

        System.out.println("\n--- FACTORY METHOD ---");
        System.out.println("Tronçon 1 créé avec la fabrique standard.");
        System.out.println("Tronçon 2 créé avec la fabrique express.");

        // 4. DECORATOR : ajout dynamique des options
        troncon1.ajouterOption(SuiviRenforce::new);
        troncon1.ajouterOption(ManutentionSpeciale::new);

        System.out.println("\nOptions ajoutées au premier tronçon :");
        System.out.println("- Suivi renforcé : +3 DH");
        System.out.println("- Manutention spéciale : +7 DH");

        // 5. Création de l'expédition
        Expedition expedition = new Expedition(colis);

        expedition.ajouterTroncon(troncon1);
        expedition.ajouterTroncon(troncon2);

        System.out.println("\n--- EXPEDITION ---");
        System.out.println("Référence : " + colis.getReference());
        System.out.println("Poids : " + colis.getPoidsKg() + " kg");
        System.out.println("Etat initial : " + expedition.getEtat());

        // 6. OBSERVER : abonnement des observateurs
        TableauDeBord tableauDeBord = new TableauDeBord();
        ServiceInformationClient serviceClient =
                new ServiceInformationClient();

        expedition.abonner(tableauDeBord);
        expedition.abonner(serviceClient);

        System.out.println(
                "Nombre d'observateurs : "
                        + expedition.getNombreObservateurs()
        );

        // 7. Calcul du coût avec Strategy et Decorator
        System.out.println("\n--- CALCUL DU COUT ---");

        double cout = expedition.estimerCout();

        System.out.printf("Coût total : %.2f DH%n", cout);

        // 8. ADAPTER : utilisation de l'ancien calculateur
        System.out.println("\n--- ADAPTER ---");

        CalculateurAdapter adapter =
                new CalculateurAdapter(new AncienCalculateur());

        double coutAdapte = adapter.calculerCout(
                colis.getPoidsKg(),
                90.0
        );

        System.out.printf(
                "Coût calculé avec l'ancien calculateur adapté : %.2f DH%n",
                coutAdapte
        );

        // 9. SECURITY : tentative d'expédition par un CLIENT
        System.out.println("\n--- CONTROLE D'ACCES ---");

        Utilisateur client = new Utilisateur(
                "client01", Role.CLIENT
        );

        ContexteSecurite.connecter(client);

        try {
            expedition.expedier();
            System.out.println("Expédition autorisée.");
        } catch (AccesRefuseException e) {
            System.out.println(
                    "Accès refusé au client : " + e.getMessage()
            );
        } finally {
            ContexteSecurite.deconnecter();
        }

        System.out.println(
                "Etat après le refus : " + expedition.getEtat()
        );

        // 10. SECURITY : expédition par un AGENT
        Utilisateur agent = new Utilisateur(
                "agent01", Role.AGENT
        );

        ContexteSecurite.connecter(agent);

        try {
            System.out.println("\n--- TRANSITION VERS EN TRANSIT ---");

            expedition.expedier();

            System.out.println(
                    "Nouvel état : " + expedition.getEtat()
            );

            System.out.println("\n--- CONFIRMATION DE LIVRAISON ---");

            expedition.confirmerLivraison();

            System.out.println(
                    "Nouvel état : " + expedition.getEtat()
            );

        } finally {
            ContexteSecurite.deconnecter();
        }

        // 11. Vérification des notifications
        System.out.println("\n--- OBSERVER ---");

        System.out.println(
                "Notifications tableau de bord : "
                        + tableauDeBord.getNombreNotifications()
        );

        System.out.println(
                "Notifications service client : "
                        + serviceClient.getNombreNotifications()
        );

        // 12. JOURNALISATION : affichage des journaux
        System.out.println("\n--- JOURNALISATION AOP ---");

        for (String journal : Journalisation.getJournaux()) {
            System.out.println(journal);
        }

        System.out.println("\n==========================================");
        System.out.println(" FIN DE LA DEMONSTRATION");
        System.out.println("==========================================");
    }
}
