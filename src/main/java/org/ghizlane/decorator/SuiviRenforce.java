package org.ghizlane.decorator;

import org.ghizlane.strategy.PolitiqueTarifaire;

public class SuiviRenforce extends OptionTroncon {

    public SuiviRenforce(PolitiqueTarifaire politiqueDecorée) {
        super(politiqueDecorée);
    }

    @Override
    protected double obtenirSupplement() {
        return 3.0;
    }
}