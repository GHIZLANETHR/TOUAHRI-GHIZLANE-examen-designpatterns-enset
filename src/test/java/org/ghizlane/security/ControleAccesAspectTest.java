
package org.ghizlane.security;

import org.ghizlane.model.Colis;
import org.ghizlane.model.Expedition;
import org.ghizlane.model.Site;
import org.ghizlane.model.Troncon;
import org.ghizlane.model.TypeSite;
import org.ghizlane.strategy.TarifStandard;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ControleAccesAspectTest {

    private Expedition expedition;

    private final Utilisateur agent =
            new Utilisateur("agent01", Role.AGENT);

    private final Utilisateur client =
            new Utilisateur("client01", Role.CLIENT);

    private final Utilisateur admin =
            new Utilisateur("admin01", Role.ADMIN);

    @BeforeEach
    void setUp() {
        ContexteSecurite.deconnecter();

        Site casablanca = new Site(
                "CAS", "Casablanca", TypeSite.DEPOT
        );

        Site rabat = new Site(
                "RAB", "Rabat", TypeSite.CENTRE_TRI
        );

        Colis colis = new Colis("COL001", 10);

        Troncon troncon = new Troncon(
                casablanca,
                rabat,
                90,
                new TarifStandard()
        );

        expedition = new Expedition(colis);
        expedition.ajouterTroncon(troncon);
    }

    @AfterEach
    void tearDown() {
        ContexteSecurite.deconnecter();
    }

    private void preparerExpeditionEnTransit() {
        ContexteSecurite.connecter(agent);
        expedition.expedier();
        ContexteSecurite.deconnecter();
    }

    // Test 1 : un AGENT peut expédier un colis.

    @Test
    void agentPeutExpedier() {

        ContexteSecurite.connecter(agent);

        assertDoesNotThrow(() -> expedition.expedier());

        assertEquals(
                "EN_TRANSIT",
                expedition.getEtat()
        );
    }

    // Test 2 : un CLIENT ne peut pas expédier.

    @Test
    void clientNePeutPasExpedier() {

        ContexteSecurite.connecter(client);

        assertThrows(
                AccesRefuseException.class,
                () -> expedition.expedier()
        );

        assertEquals(
                "PREPARATION",
                expedition.getEtat()
        );
    }

    // Test 3 : un ADMIN n'est pas autorisé à expédier.

    @Test
    void adminNePeutPasExpedier() {

        ContexteSecurite.connecter(admin);

        assertThrows(
                AccesRefuseException.class,
                () -> expedition.expedier()
        );

        assertEquals(
                "PREPARATION",
                expedition.getEtat()
        );
    }

    // Test 4 : un utilisateur non connecté ne peut pas expédier.

    @Test
    void utilisateurNonConnecteNePeutPasExpedier() {

        assertThrows(
                AccesRefuseException.class,
                () -> expedition.expedier()
        );

        assertEquals(
                "PREPARATION",
                expedition.getEtat()
        );
    }

    // Test 5 : un AGENT peut confirmer une livraison.

    @Test
    void agentPeutConfirmerLivraison() {

        preparerExpeditionEnTransit();

        ContexteSecurite.connecter(agent);

        assertDoesNotThrow(
                () -> expedition.confirmerLivraison()
        );

        assertEquals(
                "LIVREE",
                expedition.getEtat()
        );
    }

    // Test 6 : un CLIENT ne peut pas confirmer une livraison.

    @Test
    void clientNePeutPasConfirmerLivraison() {

        preparerExpeditionEnTransit();

        ContexteSecurite.connecter(client);

        assertThrows(
                AccesRefuseException.class,
                () -> expedition.confirmerLivraison()
        );

        assertEquals(
                "EN_TRANSIT",
                expedition.getEtat()
        );
    }

    // Test 7 : un utilisateur non connecté ne peut pas confirmer.

    @Test
    void utilisateurNonConnecteNePeutPasConfirmerLivraison() {

        preparerExpeditionEnTransit();

        assertThrows(
                AccesRefuseException.class,
                () -> expedition.confirmerLivraison()
        );

        assertEquals(
                "EN_TRANSIT",
                expedition.getEtat()
        );
    }

    // Test 8 : un agent ne peut pas confirmer une livraison
    // si l'expédition n'a pas encore été expédiée.

    @Test
    void agentNePeutPasConfirmerAvantExpedition() {

        ContexteSecurite.connecter(agent);

        assertThrows(
                IllegalStateException.class,
                () -> expedition.confirmerLivraison()
        );

        assertEquals(
                "PREPARATION",
                expedition.getEtat()
        );
    }
}
