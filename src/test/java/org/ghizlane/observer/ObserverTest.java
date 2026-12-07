
package org.ghizlane.observer;

import org.ghizlane.model.*;
import org.ghizlane.strategy.TarifStandard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.ghizlane.security.ContexteSecurite;
import org.ghizlane.security.Role;
import org.ghizlane.security.Utilisateur;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

class ObserverTest {
    private Expedition expedition;
    private TableauDeBord tableauDeBord;
    private ServiceInformationClient serviceClient;
    private Troncon troncon;
    private final Utilisateur agent =
            new Utilisateur("agent01", Role.AGENT);
    @BeforeEach
    void setUp() {
        ContexteSecurite.deconnecter();
        ContexteSecurite.connecter(agent);
        Site casablanca = new Site(
                "CAS", "Casablanca", TypeSite.DEPOT);

        Site rabat = new Site(
                "RAB", "Rabat", TypeSite.CENTRE_TRI);

        Colis colis = new Colis("COL001", 10);

        troncon = new Troncon(
                casablanca,
                rabat,
                90,
                new TarifStandard()
        );
        expedition = new Expedition(colis);
        tableauDeBord = new TableauDeBord();
        serviceClient = new ServiceInformationClient();

        expedition.abonner(tableauDeBord);
        expedition.abonner(serviceClient);
    }

    // Test 1 : Abonnement
    @Test
    void testAbonner() {

        assertEquals(2, expedition.getNombreObservateurs());
    }

    // Test 2 : Désabonnement
    @Test
    void testDesabonner() {

        expedition.desabonner(tableauDeBord);

        assertEquals(1, expedition.getNombreObservateurs());
    }

    // Test 3 : Notification du tableau de bord
    @Test
    void testNotificationTableauDeBord() {

        expedition.ajouterTroncon(troncon);
        expedition.expedier();

        assertEquals(1,
                tableauDeBord.getNombreNotifications());

        assertTrue(
                tableauDeBord.getNotifications()
                        .get(0).contains("PREPARATION -> EN_TRANSIT")
        );
    }

    // Test 4 : Notification du service client
    @Test
    void testNotificationServiceClient() {

        expedition.ajouterTroncon(troncon);
        expedition.expedier();

        assertEquals(1,
                serviceClient.getNombreNotifications());

        assertTrue(
                serviceClient.getNotifications()
                        .get(0).contains("COL001")
        );
    }

    // Test 5 : Notification après expédition
    @Test
    void testNotificationApresExpedition() {

        expedition.ajouterTroncon(troncon);
        expedition.expedier();

        assertEquals("EN_TRANSIT", expedition.getEtat());

        assertEquals(1,
                tableauDeBord.getNombreNotifications());

        assertEquals(1,
                serviceClient.getNombreNotifications());
    }

    // Test 6 : Notification après livraison
    @Test
    void testNotificationApresLivraison() {

        expedition.ajouterTroncon(troncon);

        expedition.expedier();
        expedition.confirmerLivraison();

        assertEquals("LIVREE", expedition.getEtat());

        assertEquals(2,
                tableauDeBord.getNombreNotifications());

        assertEquals(2,
                serviceClient.getNombreNotifications());
    }

    // Test 7 : Aucune notification si expédition refusée
    @Test
    void testAucuneNotificationApresEchec() {

        assertThrows(
                IllegalStateException.class,
                () -> expedition.expedier()
        );

        assertEquals("PREPARATION", expedition.getEtat());

        assertEquals(0,
                tableauDeBord.getNombreNotifications());

        assertEquals(0,
                serviceClient.getNombreNotifications());
    }

    // Test 8 : Pas de doublon d'abonnement
    @Test
    void testAbonnementSansDoublon() {

        expedition.abonner(tableauDeBord);

        assertEquals(2, expedition.getNombreObservateurs());

        expedition.ajouterTroncon(troncon);
        expedition.expedier();

        assertEquals(1,
                tableauDeBord.getNombreNotifications());
    }
    @AfterEach
    void tearDown() {
        ContexteSecurite.deconnecter();
    }
}
