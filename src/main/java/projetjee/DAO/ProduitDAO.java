package projetjee.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import projetjee.model.Produit;
import projetjee.utils.DBConnection;

/**
 * Accès à la table produit.
 */
public class ProduitDAO {

    // Recherche par référence ou désignation (tous les produits si motCle est vide)
    public List<Produit> rechercher(String motCle) throws SQLException {
        List<Produit> liste = new ArrayList<>();
        String sql = "SELECT * FROM produit WHERE reference LIKE ? OR designation LIKE ? ORDER BY reference";
        String filtre = "%" + (motCle == null ? "" : motCle.trim()) + "%";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, filtre);
            ps.setString(2, filtre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lire(rs));
                }
            }
        }
        return liste;
    }

    // Produits actifs (pour la liste déroulante des lignes de commande)
    public List<Produit> listerActifs() throws SQLException {
        List<Produit> liste = new ArrayList<>();
        String sql = "SELECT * FROM produit WHERE actif = 1 ORDER BY reference";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(lire(rs));
            }
        }
        return liste;
    }

    public Produit trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM produit WHERE id_produit = ?";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return lire(rs);
                }
            }
        }
        return null;
    }

    // Ajoute (id = 0) ou modifie un produit
    public void enregistrer(Produit p) throws SQLException {
        String sql;
        if (p.getIdProduit() == 0) {
            sql = "INSERT INTO produit (reference, designation, prix_ht, taux_tva, quantite_stock, actif) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
        } else {
            sql = "UPDATE produit SET reference = ?, designation = ?, prix_ht = ?, taux_tva = ?, quantite_stock = ?, "
                    + "actif = ? WHERE id_produit = ?";
        }
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, p.getReference());
            ps.setString(2, p.getDesignation());
            ps.setBigDecimal(3, p.getPrixHt());
            ps.setBigDecimal(4, p.getTauxTva());
            ps.setInt(5, p.getQuantiteStock());
            ps.setBoolean(6, p.isActif());
            if (p.getIdProduit() != 0) {
                ps.setInt(7, p.getIdProduit());
            }
            ps.executeUpdate();
        }
    }

    private Produit lire(ResultSet rs) throws SQLException {
        Produit p = new Produit();
        p.setIdProduit(rs.getInt("id_produit"));
        p.setReference(rs.getString("reference"));
        p.setDesignation(rs.getString("designation"));
        p.setPrixHt(rs.getBigDecimal("prix_ht"));
        p.setTauxTva(rs.getBigDecimal("taux_tva"));
        p.setQuantiteStock(rs.getInt("quantite_stock"));
        p.setActif(rs.getBoolean("actif"));
        return p;
    }
}
