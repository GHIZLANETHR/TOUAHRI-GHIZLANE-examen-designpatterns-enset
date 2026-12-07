package org.ghizlane.decorator;

import org.ghizlane.strategy.PolitiqueTarifaire;

public class ManutentionSpeciale extends OptionTroncon {

    public ManutentionSpeciale(PolitiqueTarifaire politiqueDecorée) {
        super(politiqueDecorée);
    }

    @Override
    protected double obtenirSupplement() {
        return 7.0;
    }
}