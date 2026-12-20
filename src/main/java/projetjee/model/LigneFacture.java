package projetjee.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * JavaBean : Une ligne de facture, issue d'une ligne de BL.
 */
public class LigneFacture implements Serializable {

    private int idLigneFacture;
    private int idFacture;
    private int idLigneBl;
    private String numeroBl;
    private String designationProduit;
    private int quantiteFacturee;
    private BigDecimal prixUnitaireHt;
    private BigDecimal tauxTva;

    // Constructeur sans argument (obligatoire pour un JavaBean)
    public LigneFacture() {
    }

    // ----- Getters et setters -----
    public int getIdLigneFacture() {
        return idLigneFacture;
    }

    public void setIdLigneFacture(int idLigneFacture) {
        this.idLigneFacture = idLigneFacture;
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }

    public int getIdLigneBl() {
        return idLigneBl;
    }

    public void setIdLigneBl(int idLigneBl) {
        this.idLigneBl = idLigneBl;
    }

    public String getNumeroBl() {
        return numeroBl;
    }

    public void setNumeroBl(String numeroBl) {
        this.numeroBl = numeroBl;
    }

    public String getDesignationProduit() {
        return designationProduit;
    }

    public void setDesignationProduit(String designationProduit) {
        this.designationProduit = designationProduit;
    }

    public int getQuantiteFacturee() {
        return quantiteFacturee;
    }

    public void setQuantiteFacturee(int quantiteFacturee) {
        this.quantiteFacturee = quantiteFacturee;
    }

    public BigDecimal getPrixUnitaireHt() {
        return prixUnitaireHt;
    }

    public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) {
        this.prixUnitaireHt = prixUnitaireHt;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public void setTauxTva(BigDecimal tauxTva) {
        this.tauxTva = tauxTva;
    }

    // ----- Méthodes métier (calculs) -----
    public BigDecimal getMontantHt() {
        return prixUnitaireHt.multiply(BigDecimal.valueOf(quantiteFacturee));
    }

    public BigDecimal getMontantTva() {
        return getMontantHt().multiply(tauxTva).divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
    }
}
