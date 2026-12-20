package projetjee.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * JavaBean : Un produit du catalogue.
 */
public class Produit implements Serializable {

    private int idProduit;
    private String reference;
    private String designation;
    private BigDecimal prixHt;
    private BigDecimal tauxTva;
    private int quantiteStock;
    private boolean actif;

    // Constructeur sans argument (obligatoire pour un JavaBean)
    public Produit() {
    }

    // ----- Getters et setters -----
    public int getIdProduit() {
        return idProduit;
    }

    public void setIdProduit(int idProduit) {
        this.idProduit = idProduit;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public BigDecimal getPrixHt() {
        return prixHt;
    }

    public void setPrixHt(BigDecimal prixHt) {
        this.prixHt = prixHt;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public void setTauxTva(BigDecimal tauxTva) {
        this.tauxTva = tauxTva;
    }

    public int getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(int quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
