
package org.ghizlane.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import org.ghizlane.security.ContexteSecurite;
import org.ghizlane.security.Role;
import org.ghizlane.security.Utilisateur;
import org.junit.jupiter.api.AfterEach;

class StateTest {

    private Site casablanca;
    private Site rabat;
    private Site tanger;

    private Colis colis;
    private Troncon troncon1;
    private Troncon troncon2;

    private Expedition expedition;
    private final Utilisateur agent =
            new Utilisateur("agent01", Role.AGENT);

    @BeforeEach
    void setUp() {
        ContexteSecurite.deconnecter();
        ContexteSecurite.connecter(agent);

        casablanca = new Site(
                "CAS", "Casablanca", TypeSite.DEPOT);

        rabat = new Site(
                "RAB", "Rabat", TypeSite.CENTRE_TRI);

        tanger = new Site(
                "TAN", "Tanger", TypeSite.POINT_RELAIS);

        colis = new Colis("COL001", 10);

        troncon1 = new Troncon(
                casablanca, rabat, 90,
                new org.ghizlane.strategy.TarifStandard());

        troncon2 = new Troncon(
                rabat, tanger, 250,
                new org.ghizlane.strategy.TarifExpress());

        expedition = new Expedition(colis);
    }

    // Test 1 : Etat initial
    @Test
    void testEtatInitial() {

        assertEquals("PREPARATION", expedition.getEtat());
    }

    // Test 2 : Ajouter un tronçon en préparation
    @Test
    void testAjouterTroncon() {

        expedition.ajouterTroncon(troncon1);

        assertEquals(1, expedition.getItineraire().size());
    }

    // Test 3 : Itinéraire valide avec deux tronçons
    @Test
    void testItineraireValide() {

        expedition.ajouterTroncon(troncon1);
        expedition.ajouterTroncon(troncon2);

        assertTrue(expedition.estItineraireValide());
    }

    // Test 4 : Itinéraire discontinu
    @Test
    void testItineraireInvalide() {

        expedition.ajouterTroncon(troncon1);

        Troncon tronconInvalide = new Troncon(
                tanger, casablanca, 300,
                new org.ghizlane.strategy.TarifStandard());

        assertThrows(
                IllegalArgumentException.class,
                () -> expedition.ajouterTroncon(tronconInvalide)
        );

        assertEquals(1, expedition.getItineraire().size());
        assertEquals("PREPARATION", expedition.getEtat());
    }

    // Test 5 : Refuser l'expédition sans itinéraire
    @Test
    void testExpedierSansItineraire() {

        assertThrows(
                IllegalStateException.class,
                () -> expedition.expedier()
        );

        assertEquals("PREPARATION", expedition.getEtat());
    }

    // Test 6 : Expédier une expédition valide
    @Test
    void testExpedier() {

        expedition.ajouterTroncon(troncon1);
        expedition.ajouterTroncon(troncon2);

        expedition.expedier();

        assertEquals("EN_TRANSIT", expedition.getEtat());
    }

    // Test 7 : Modifier l'itinéraire en transit
    @Test
    void testModificationInterditeEnTransit() {

        expedition.ajouterTroncon(troncon1);
        expedition.expedier();

        assertThrows(
                IllegalStateException.class,
                () -> expedition.ajouterTroncon(troncon2)
        );

        assertEquals(1, expedition.getItineraire().size());
        assertEquals("EN_TRANSIT", expedition.getEtat());
    }

    // Test 8 : Confirmer la livraison
    @Test
    void testConfirmerLivraison() {

        expedition.ajouterTroncon(troncon1);
        expedition.expedier();

        expedition.confirmerLivraison();

        assertEquals("LIVREE", expedition.getEtat());
    }

    // Test 9 : Confirmer avant expédition
    @Test
    void testConfirmerAvantExpedition() {

        assertThrows(
                IllegalStateException.class,
                () -> expedition.confirmerLivraison()
        );

        assertEquals("PREPARATION", expedition.getEtat());
    }

    // Test 10 : Opérations interdites après livraison
    @Test
    void testOperationsApresLivraison() {

        expedition.ajouterTroncon(troncon1);
        expedition.expedier();
        expedition.confirmerLivraison();

        assertThrows(
                IllegalStateException.class,
                () -> expedition.ajouterTroncon(troncon2)
        );

        assertThrows(
                IllegalStateException.class,
                () -> expedition.expedier()
        );

        assertThrows(
                IllegalStateException.class,
                () -> expedition.confirmerLivraison()
        );

        assertEquals("LIVREE", expedition.getEtat());
        assertEquals(1, expedition.getItineraire().size());
    }

    // Test 11 : Supprimer un tronçon en préparation
    @Test
    void testSupprimerTronconEnPreparation() {

        expedition.ajouterTroncon(troncon1);
        expedition.supprimerTroncon(0);

        assertEquals(0, expedition.getItineraire().size());
        assertFalse(expedition.estItineraireValide());
    }

    // Test 12 : Supprimer un tronçon en transit
    @Test
    void testSupprimerTronconEnTransit() {

        expedition.ajouterTroncon(troncon1);
        expedition.expedier();

        assertThrows(
                IllegalStateException.class,
                () -> expedition.supprimerTroncon(0)
        );

        assertEquals(1, expedition.getItineraire().size());
        assertEquals("EN_TRANSIT", expedition.getEtat());
    }
    @AfterEach
    void tearDown() {
        ContexteSecurite.deconnecter();
    }
}
