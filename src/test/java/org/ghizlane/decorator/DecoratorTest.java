package org.ghizlane.decorator;

import org.ghizlane.model.Colis;
import org.ghizlane.model.Expedition;
import org.ghizlane.model.Site;
import org.ghizlane.model.Troncon;
import org.ghizlane.model.TypeSite;
import org.ghizlane.strategy.TarifExpress;
import org.ghizlane.strategy.TarifStandard;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DecoratorTest {

    private Site creerSite(String code, String nom) {
        return new Site(code, nom, TypeSite.DEPOT);
    }

    private Troncon creerTroncon(
            Site depart,
            Site arrivee,
            double distance,
            org.ghizlane.strategy.PolitiqueTarifaire politique
    ) {
        return new Troncon(depart, arrivee, distance, politique);
    }

    @Test
    void tarifStandardSansOption() {
        Site a = creerSite("A", "Casablanca");
        Site b = creerSite("B", "Rabat");

        Troncon troncon = creerTroncon(
                a, b, 90, new TarifStandard()
        );

        // 5 + (0.08 * 90) + (1.50 * 10) = 27.20
        assertEquals(27.20, troncon.calculerCout(10), 0.001);
    }

    @Test
    void ajouterSuiviRenforce() {
        Site a = creerSite("A", "Casablanca");
        Site b = creerSite("B", "Rabat");

        Troncon troncon = creerTroncon(
                a, b, 90, new TarifStandard()
        );

        troncon.ajouterOption(SuiviRenforce::new);

        // 27.20 + 3 = 30.20
        assertEquals(30.20, troncon.calculerCout(10), 0.001);
    }

    @Test
    void ajouterManutentionSpeciale() {
        Site a = creerSite("A", "Casablanca");
        Site b = creerSite("B", "Rabat");

        Troncon troncon = creerTroncon(
                a, b, 90, new TarifStandard()
        );

        troncon.ajouterOption(ManutentionSpeciale::new);

        // 27.20 + 7 = 34.20
        assertEquals(34.20, troncon.calculerCout(10), 0.001);
    }

    @Test
    void cumulerLesDeuxOptions() {
        Site a = creerSite("A", "Casablanca");
        Site b = creerSite("B", "Rabat");

        Troncon troncon = creerTroncon(
                a, b, 90, new TarifStandard()
        );

        troncon.ajouterOption(SuiviRenforce::new);
        troncon.ajouterOption(ManutentionSpeciale::new);

        // 27.20 + 3 + 7 = 37.20
        assertEquals(37.20, troncon.calculerCout(10), 0.001);
    }

    @Test
    void optionsCumulablesDansUnAutreOrdre() {
        Site a = creerSite("A", "Casablanca");
        Site b = creerSite("B", "Rabat");

        Troncon troncon = creerTroncon(
                a, b, 90, new TarifStandard()
        );

        troncon.ajouterOption(ManutentionSpeciale::new);
        troncon.ajouterOption(SuiviRenforce::new);

        assertEquals(37.20, troncon.calculerCout(10), 0.001);
    }

    @Test
    void decoratorFonctionneAvecTarifExpress() {
        Site a = creerSite("A", "Casablanca");
        Site b = creerSite("B", "Rabat");

        Troncon troncon = creerTroncon(
                a, b, 90, new TarifExpress()
        );

        troncon.ajouterOption(SuiviRenforce::new);
        troncon.ajouterOption(ManutentionSpeciale::new);

        // 10 + (0.12 * 90) + (2 * 10) + 3 + 7 = 50.80
        assertEquals(50.80, troncon.calculerCout(10), 0.001);
    }

    @Test
    void estimerCoutDuneExpeditionAvecOptions() {
        Site a = creerSite("A", "Casablanca");
        Site b = creerSite("B", "Rabat");

        Colis colis = new Colis("COL001", 10);

        Troncon troncon = creerTroncon(
                a, b, 90, new TarifStandard()
        );

        troncon.ajouterOption(SuiviRenforce::new);
        troncon.ajouterOption(ManutentionSpeciale::new);

        Expedition expedition = new Expedition(colis);
        expedition.ajouterTroncon(troncon);

        assertEquals(37.20, expedition.estimerCout(), 0.001);
    }

    @Test
    void estimerCoutDePlusieursTroncons() {
        Site a = creerSite("A", "Casablanca");
        Site b = creerSite("B", "Rabat");
        Site c = creerSite("C", "Tanger");

        Colis colis = new Colis("COL002", 10);

        Troncon troncon1 = creerTroncon(
                a, b, 90, new TarifStandard()
        );

        Troncon troncon2 = creerTroncon(
                b, c, 100, new TarifStandard()
        );

        troncon1.ajouterOption(SuiviRenforce::new);
        troncon2.ajouterOption(ManutentionSpeciale::new);

        Expedition expedition = new Expedition(colis);
        expedition.ajouterTroncon(troncon1);
        expedition.ajouterTroncon(troncon2);

        // Tronçon 1 : 27.20 + 3 = 30.20
        // Tronçon 2 : 28.00 + 7 = 35.00
        // Total : 65.20
        assertEquals(65.20, expedition.estimerCout(), 0.001);
    }

    @Test
    void estimationRefuseeSansItineraireValide() {
        Colis colis = new Colis("COL003", 10);
        Expedition expedition = new Expedition(colis);

        assertThrows(
                IllegalStateException.class,
                expedition::estimerCout
        );
    }

    @Test
    void decorateurNullEstRefuse() {
        Site a = creerSite("A", "Casablanca");
        Site b = creerSite("B", "Rabat");

        Troncon troncon = creerTroncon(
                a, b, 90, new TarifStandard()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> troncon.ajouterOption(null)
        );
    }
}