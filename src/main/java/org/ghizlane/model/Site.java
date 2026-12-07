package org.ghizlane.model;

public class Site {

    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Code obligatoire");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Nom obligatoire");
        }
        if (type == null) {
            throw new IllegalArgumentException("Type obligatoire");
        }

        this.code = code;
        this.nom = nom;
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public TypeSite getType() {
        return type;
    }
}
