package cm.uy1.scolarite.util;

public final class ValidationUtil {

    private ValidationUtil() {}

    public static double validerNote(String texte, String nomChamp) {
        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException(nomChamp + " est obligatoire.");
        }
        double valeur;
        try {
            valeur = Double.parseDouble(texte.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nomChamp + " doit être un nombre (ex : 14.5).");
        }
        if (valeur < 0.0 || valeur > 20.0) {
            throw new IllegalArgumentException(nomChamp + " doit être compris entre 0 et 20.");
        }
        return valeur;
    }

    public static String validerMatricule(String matricule) {
        if (matricule == null || matricule.isBlank()) {
            throw new IllegalArgumentException("Le matricule est obligatoire.");
        }
        String m = matricule.trim();
        if (m.length() > 20) {
            throw new IllegalArgumentException("Le matricule ne peut pas dépasser 20 caractères.");
        }
        return m;
    }

    public static String validerObligatoire(String valeur, String nomChamp) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(nomChamp + " est obligatoire.");
        }
        return valeur.trim();
    }

    /** Libellé d'année académique : format strict AAAA-AAAA avec deux années consécutives. */
    public static String validerAnnee(String libelle) {
        String l = validerObligatoire(libelle, "Le libellé de l'année");
        if (!l.matches("\\d{4}-\\d{4}")) {
            throw new IllegalArgumentException(
                "Le libellé doit être au format AAAA-AAAA (ex : 2025-2026).");
        }
        int debut = Integer.parseInt(l.substring(0, 4));
        int fin = Integer.parseInt(l.substring(5));
        if (fin != debut + 1) {
            throw new IllegalArgumentException(
                "L'année de fin doit suivre l'année de début (ex : 2025-2026).");
        }
        return l;
    }
}
