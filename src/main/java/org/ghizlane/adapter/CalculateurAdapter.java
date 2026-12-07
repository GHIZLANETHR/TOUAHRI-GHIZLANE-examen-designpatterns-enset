
package org.ghizlane.adapter;

import org.ghizlane.strategy.PolitiqueTarifaire;

public class CalculateurAdapter implements PolitiqueTarifaire {

    private final AncienCalculateur ancienCalculateur;

    public CalculateurAdapter(AncienCalculateur ancienCalculateur) {

        if (ancienCalculateur == null) {
            throw new IllegalArgumentException(
                    "Ancien calculateur obligatoire"
            );
        }

        this.ancienCalculateur = ancienCalculateur;
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {

        if (poidsKg <= 0 || !Double.isFinite(poidsKg)) {
            throw new IllegalArgumentException("Poids invalide");
        }

        if (distanceKm <= 0 || !Double.isFinite(distanceKm)) {
            throw new IllegalArgumentException("Distance invalide");
        }

        // Conversion kilogrammes vers grammes
        int poidsGrammes = (int) Math.round(poidsKg * 1000);

        // Appel de l'ancien calculateur
        int prixCentimes = ancienCalculateur.prixCentimes(
                poidsGrammes,
                distanceKm
        );

        // Conversion centimes vers DH
        return prixCentimes / 100.0;
    }
}
