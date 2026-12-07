package org.ghizlane.security;

import java.util.Objects;

public class Utilisateur {

    private final String identifiant;
    private final Role role;
    public Utilisateur(String identifiant, Role role) {

        if (identifiant == null || identifiant.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant est obligatoire"
            );
        }
        this.identifiant = identifiant;
        this.role = Objects.requireNonNull(
                role,
                "Le rôle est obligatoire"
        );
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public Role getRole() {
        return role;
    }
}