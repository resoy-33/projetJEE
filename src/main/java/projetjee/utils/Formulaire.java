package projetjee.utils;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * Petites méthodes de conversion des paramètres de formulaire, utilisées par les Servlets.
 * Une valeur mal saisie lève NumberFormatException ou IllegalArgumentException,
 * que la Servlet attrape pour afficher un message (TP2, Partie 4).
 */
public class Formulaire {

    // Vrai si le champ est absent ou ne contient que des espaces
    public static boolean vide(String valeur) {
        return valeur == null || valeur.trim().isEmpty();
    }

    // null si le champ est vide, sinon l'entier saisi
    public static Integer entier(String valeur) {
        return vide(valeur) ? null : Integer.valueOf(valeur.trim());
    }

    // null si le champ est vide, sinon le nombre décimal saisi (la virgule est acceptée)
    public static BigDecimal decimal(String valeur) {
        return vide(valeur) ? null : new BigDecimal(valeur.trim().replace(',', '.'));
    }

    // null si le champ est vide, sinon la date au format du champ HTML date (aaaa-mm-jj)
    public static Date date(String valeur) {
        return vide(valeur) ? null : Date.valueOf(valeur.trim());
    }

    // Date du jour (valeur par défaut des formulaires)
    public static Date aujourdhui() {
        return new Date(System.currentTimeMillis());
    }
}
