package projetjee.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * JavaBean : Indicateurs du tableau de bord (comme StatistiquesBourseBean du TP3).
 */
public class Statistiques implements Serializable {

    private int nbCommandes;
    private BigDecimal montantVentes = BigDecimal.ZERO;
    private int nbFacturesNonReglees;
    private BigDecimal montantNonRegle = BigDecimal.ZERO;
    private int nbReglements;
    private BigDecimal montantReglements = BigDecimal.ZERO;

    // Constructeur sans argument (obligatoire pour un JavaBean)
    public Statistiques() {
    }

    // ----- Getters et setters -----
    public int getNbCommandes() {
        return nbCommandes;
    }

    public void setNbCommandes(int nbCommandes) {
        this.nbCommandes = nbCommandes;
    }

    public BigDecimal getMontantVentes() {
        return montantVentes;
    }

    public void setMontantVentes(BigDecimal montantVentes) {
        this.montantVentes = montantVentes;
    }

    public int getNbFacturesNonReglees() {
        return nbFacturesNonReglees;
    }

    public void setNbFacturesNonReglees(int nbFacturesNonReglees) {
        this.nbFacturesNonReglees = nbFacturesNonReglees;
    }

    public BigDecimal getMontantNonRegle() {
        return montantNonRegle;
    }

    public void setMontantNonRegle(BigDecimal montantNonRegle) {
        this.montantNonRegle = montantNonRegle;
    }

    public int getNbReglements() {
        return nbReglements;
    }

    public void setNbReglements(int nbReglements) {
        this.nbReglements = nbReglements;
    }

    public BigDecimal getMontantReglements() {
        return montantReglements;
    }

    public void setMontantReglements(BigDecimal montantReglements) {
        this.montantReglements = montantReglements;
    }
}
