
package org.ghizlane.model;

import org.ghizlane.strategy.PolitiqueTarifaire;
import java.util.function.UnaryOperator;

public class Troncon {

    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;

    private PolitiqueTarifaire politiqueTarifaire;

    public Troncon(
            Site depart,
            Site arrivee,
            double distanceKm,
            PolitiqueTarifaire politiqueTarifaire) {

        if (depart == null || arrivee == null) {
            throw new IllegalArgumentException("Les sites sont obligatoires");
        }

        if (depart.getCode().equals(arrivee.getCode())) {
            throw new IllegalArgumentException("Les sites doivent être différents");
        }

        if (distanceKm <= 0 || !Double.isFinite(distanceKm)) {
            throw new IllegalArgumentException("Distance invalide");
        }

        setPolitiqueTarifaire(politiqueTarifaire);

        this.depart = depart;
        this.arrivee = arrivee;
        this.distanceKm = distanceKm;
    }

    public double calculerCout(double poidsKg) {
        if (poidsKg <= 0 || !Double.isFinite(poidsKg)) {
            throw new IllegalArgumentException("Poids invalide");
        }

        return politiqueTarifaire.calculerCout(poidsKg, distanceKm);
    }

    public void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        if (politiqueTarifaire == null) {
            throw new IllegalArgumentException("Politique obligatoire");
        }

        this.politiqueTarifaire = politiqueTarifaire;
    }

    public Site getDepart() {
        return depart;
    }

    public Site getArrivee() {
        return arrivee;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public PolitiqueTarifaire getPolitiqueTarifaire() {
        return politiqueTarifaire;
    }
    public void ajouterOption(UnaryOperator<PolitiqueTarifaire> decorateur) {
        if (decorateur == null) {
            throw new IllegalArgumentException(
                    "Le décorateur ne peut pas être null"
            );
        }

        this.politiqueTarifaire = decorateur.apply(this.politiqueTarifaire);
    }
}
