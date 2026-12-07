package org.ghizlane.strategy;
import org.ghizlane.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StrategyTest {
    private Site casablanca;
    private Site rabat;
    private Colis colis;
    private Troncon troncon;
    @BeforeEach
    void setUp() {
        casablanca = new Site(
                "CAS", "Casablanca", TypeSite.DEPOT);

        rabat = new Site(
                "RAB", "Rabat", TypeSite.CENTRE_TRI);

        colis = new Colis("COL001", 10);

        troncon = new Troncon(
                casablanca,
                rabat,
                90,
                new TarifStandard()
        );
    }

    // Test 1 : Tarif standard
    @Test
    void testTarifStandard() {
        double cout = troncon.calculerCout(colis.getPoidsKg());

        assertEquals(27.2, cout, 0.001);
    }

    // Test 2 : Tarif express
    @Test
    void testTarifExpress() {
        troncon.setPolitiqueTarifaire(new TarifExpress());

        double cout = troncon.calculerCout(colis.getPoidsKg());

        assertEquals(40.8, cout, 0.001);
    }

    // Test 3 : Remplacement dynamique
    @Test
    void testRemplacementPolitiqueTarifaire() {

        double coutStandard =
                troncon.calculerCout(colis.getPoidsKg());

        troncon.setPolitiqueTarifaire(new TarifExpress());

        double coutExpress =
                troncon.calculerCout(colis.getPoidsKg());

        assertEquals(27.2, coutStandard, 0.001);
        assertEquals(40.8, coutExpress, 0.001);
        assertNotEquals(coutStandard, coutExpress);
    }

    // Test 4 : Politique nulle
    @Test
    void testPolitiqueNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> troncon.setPolitiqueTarifaire(null)
        );
    }

    // Test 5 : Poids invalide
    @Test
    void testPoidsInvalide() {

        assertThrows(
                IllegalArgumentException.class,
                () -> troncon.calculerCout(-5)
        );
    }

    // Test 6 : Distance invalide
    @Test
    void testDistanceInvalide() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Troncon(
                        casablanca,
                        rabat,
                        0,
                        new TarifStandard()
                )
        );
    }
}
