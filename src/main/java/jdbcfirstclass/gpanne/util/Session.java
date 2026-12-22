package jdbcfirstclass.gpanne.util;

import jdbcfirstclass.gpanne.model.Utilisateur;

/** Garde l'utilisateur connecte pour tous les ecrans. */
public class Session {

    private static Utilisateur utilisateur;

    public static Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public static void setUtilisateur(Utilisateur u) {
        utilisateur = u;
    }
}
