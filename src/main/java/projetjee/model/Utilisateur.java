package projetjee.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean : Un utilisateur de l'application et ses rôles.
 */
public class Utilisateur implements Serializable {

    private int idUtilisateur;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private boolean actif;
    private List<String> roles = new ArrayList<>();

    // Constructeur sans argument (obligatoire pour un JavaBean)
    public Utilisateur() {
    }

    // ----- Getters et setters -----
    public int getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(int idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    // Méthode métier : l'utilisateur a-t-il ce rôle ? (ADMIN a tous les droits)
    public boolean hasRole(String role) {
        return roles.contains(role) || roles.contains("ADMIN");
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
