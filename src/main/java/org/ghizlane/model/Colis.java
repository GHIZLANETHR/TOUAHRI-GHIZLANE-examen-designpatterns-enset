package org.ghizlane.model;

public class Colis {

    private final String reference;
    private final double poidsKg;

    public Colis(String reference, double poidsKg) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("Référence obligatoire");
        }
        if (poidsKg <= 0 || !Double.isFinite(poidsKg)) {
            throw new IllegalArgumentException("Le poids doit être positif");
        }

        this.reference = reference;
        this.poidsKg = poidsKg;
    }

    public String getReference() {
        return reference;
    }

    public double getPoidsKg() {
        return poidsKg;
    }
}
