package projetjee.model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * JavaBean : Une ligne de bon de livraison : quantité livrée d'une ligne de commande.
 */
public class LigneBL implements Serializable {

    private int idLigneBl;
    private int idBl;
    private int idLigneCommande;
    private String designationProduit;
    private int quantiteLivree;
    private BigDecimal prixUnitaireHt;
    private BigDecimal tauxTva;

    // Constructeur sans argument (obligatoire pour un JavaBean)
    public LigneBL() {
    }

    // ----- Getters et setters -----
    public int getIdLigneBl() {
        return idLigneBl;
    }

    public void setIdLigneBl(int idLigneBl) {
        this.idLigneBl = idLigneBl;
    }

    public int getIdBl() {
        return idBl;
    }

    public void setIdBl(int idBl) {
        this.idBl = idBl;
    }

    public int getIdLigneCommande() {
        return idLigneCommande;
    }

    public void setIdLigneCommande(int idLigneCommande) {
        this.idLigneCommande = idLigneCommande;
    }

    public String getDesignationProduit() {
        return designationProduit;
    }

    public void setDesignationProduit(String designationProduit) {
        this.designationProduit = designationProduit;
    }

    public int getQuantiteLivree() {
        return quantiteLivree;
    }

    public void setQuantiteLivree(int quantiteLivree) {
        this.quantiteLivree = quantiteLivree;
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
}
