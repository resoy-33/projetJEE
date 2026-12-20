package projetjee.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean : Une commande client avec ses lignes.
 */
public class Commande implements Serializable {

    private int idCommande;
    private String numero;
    private Date dateCommande;
    private String statut;
    private int idClient;
    private String nomClient;
    private int idUtilisateur;
    private List<LigneCommande> lignes = new ArrayList<>();

    // Constructeur sans argument (obligatoire pour un JavaBean)
    public Commande() {
    }

    // ----- Getters et setters -----
    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        this.idCommande = idCommande;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Date getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(Date dateCommande) {
        this.dateCommande = dateCommande;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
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

    public int getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(int idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public List<LigneCommande> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneCommande> lignes) {
        this.lignes = lignes;
    }

    // ----- Méthodes métier (calculs) -----
    public BigDecimal getMontantHt() {
        BigDecimal total = BigDecimal.ZERO;
        for (LigneCommande l : lignes) {
            total = total.add(l.getMontantHt());
        }
        return total;
    }

    public BigDecimal getMontantTva() {
        BigDecimal total = BigDecimal.ZERO;
        for (LigneCommande l : lignes) {
            total = total.add(l.getMontantTva());
        }
        return total;
    }

    public BigDecimal getMontantTtc() {
        return getMontantHt().add(getMontantTva());
    }

    // Vrai si au moins une unité a déjà été livrée
    public boolean isDejaLivree() {
        for (LigneCommande l : lignes) {
            if (l.getQuantiteLivree() > 0) {
                return true;
            }
        }
        return false;
    }

    // Vrai si toutes les lignes sont entièrement livrées
    public boolean isToutLivre() {
        for (LigneCommande l : lignes) {
            if (l.getResteALivrer() > 0) {
                return false;
            }
        }
        return true;
    }
}
