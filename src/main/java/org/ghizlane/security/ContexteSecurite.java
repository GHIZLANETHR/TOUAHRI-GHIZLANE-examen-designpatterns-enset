package org.ghizlane.security;

public final class ContexteSecurite {

    private static final ThreadLocal<Utilisateur> utilisateurCourant =
            new ThreadLocal<>();

    private ContexteSecurite() {
    }
    public static void connecter(Utilisateur utilisateur) {

        if (utilisateur == null) {
            throw new IllegalArgumentException(
                    "L'utilisateur ne peut pas être null"
            );
        }
        utilisateurCourant.set(utilisateur);
    }

    public static Utilisateur getUtilisateurCourant() {
        return utilisateurCourant.get();
    }

    public static void deconnecter() {
        utilisateurCourant.remove();
    }
}