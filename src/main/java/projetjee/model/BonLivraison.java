package projetjee.model;

import java.io.Serializable;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean : Un bon de livraison (BL), lié à une commande.
 */
public class BonLivraison implements Serializable {

    private int idBl;
    private String numero;
    private Date dateBl;
    private String statut;
    private int idCommande;
    private String numeroCommande;
    private int idClient;
    private String nomClient;
    private List<LigneBL> lignes = new ArrayList<>();

    // Constructeur sans argument (obligatoire pour un JavaBean)
    public BonLivraison() {
    }

    // ----- Getters et setters -----
    public int getIdBl() {
        return idBl;
    }

    public void setIdBl(int idBl) {
        this.idBl = idBl;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Date getDateBl() {
        return dateBl;
    }

    public void setDateBl(Date dateBl) {
        this.dateBl = dateBl;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        this.idCommande = idCommande;
    }

    public String getNumeroCommande() {
        return numeroCommande;
    }

    public void setNumeroCommande(String numeroCommande) {
        this.numeroCommande = numeroCommande;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public String getNomClient() {
        return nomClient;
    }

    public void setNomClient(String nomClient) {
        this.nomClient = nomClient;
    }

    public List<LigneBL> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneBL> lignes) {
        this.lignes = lignes;
    }
}
