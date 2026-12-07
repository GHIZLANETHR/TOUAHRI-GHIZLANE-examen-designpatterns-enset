
package org.ghizlane.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdapterTest {

    private CalculateurAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new CalculateurAdapter(
                new AncienCalculateur()
        );
    }

    // Test 1 : Calcul du prix
    @Test
    void testCalculPrix() {

        double resultat = adapter.calculerCout(10, 90);

        assertEquals(27.20, resultat, 0.001);
    }

    // Test 2 : Arrondi du poids
    @Test
    void testArrondiPoids() {

        AncienCalculateur ancien = new AncienCalculateur() {

            @Override
            public int prixCentimes(int poidsGrammes, double distanceKm) {
                assertEquals(1235, poidsGrammes);
                return 1000;
            }
        };

        CalculateurAdapter adaptateur =
                new CalculateurAdapter(ancien);

        assertEquals(10.0,
                adaptateur.calculerCout(1.2346, 10),
                0.001);
    }

    // Test 3 : Conversion centimes en DH
    @Test
    void testConversionCentimesDH() {

        AncienCalculateur ancien = new AncienCalculateur() {

            @Override
            public int prixCentimes(int poidsGrammes, double distanceKm) {
                return 1550;
            }
        };

        CalculateurAdapter adaptateur =
                new CalculateurAdapter(ancien);

        assertEquals(15.50,
                adaptateur.calculerCout(2, 50),
                0.001);
    }

    // Test 4 : Ancien calculateur null
    @Test
    void testCalculateurNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new CalculateurAdapter(null)
        );
    }

    // Test 5 : Poids invalide
    @Test
    void testPoidsInvalide() {

        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.calculerCout(-2, 90)
        );
    }

    // Test 6 : Distance invalide
    @Test
    void testDistanceInvalide() {

        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.calculerCout(10, 0)
        );
    }
}
