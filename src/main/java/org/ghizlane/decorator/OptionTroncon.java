package org.ghizlane.decorator;

import org.ghizlane.strategy.PolitiqueTarifaire;

import java.util.Objects;

public abstract class OptionTroncon implements PolitiqueTarifaire {

    protected final PolitiqueTarifaire politiqueDecorée;

    public OptionTroncon(PolitiqueTarifaire politiqueDecorée) {
        this.politiqueDecorée = Objects.requireNonNull(
                politiqueDecorée,
                "La politique tarifaire ne peut pas être null"
        );
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        return politiqueDecorée.calculerCout(poidsKg, distanceKm)
                + obtenirSupplement();
    }

    protected abstract double obtenirSupplement();
}