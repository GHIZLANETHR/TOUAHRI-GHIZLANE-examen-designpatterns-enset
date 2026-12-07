
package org.ghizlane.adapter;

public class AncienCalculateur {

    public int prixCentimes(int poidsGrammes, double distanceKm) {

        return (int) Math.round(
                500 + (8 * distanceKm) + (0.15 * poidsGrammes)
        );
    }
}
