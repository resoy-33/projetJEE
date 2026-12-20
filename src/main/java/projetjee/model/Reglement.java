package projetjee.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;

/**
 * JavaBean : Un règlement (paiement) d'une facture.
 */
public class Reglement implements Serializable {

    private int idReglement;
    private Date dateReglement;
    private BigDecimal montant;
    private String modeReglement;
    private String reference;
    private int idFacture;

    // Constructeur sans argument (obligatoire pour un JavaBean)
    public Reglement() {
    }

    // ----- Getters et setters -----
    public int getIdReglement() {
        return idReglement;
    }

    public void setIdReglement(int idReglement) {
        this.idReglement = idReglement;
    }

    public Date getDateReglement() {
        return dateReglement;
    }

    public void setDateReglement(Date dateReglement) {
        this.dateReglement = dateReglement;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public String getModeReglement() {
        return modeReglement;
    }

    public void setModeReglement(String modeReglement) {
        this.modeReglement = modeReglement;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }
}
