package projetjee.DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import projetjee.model.Commande;
import projetjee.model.LigneCommande;
import projetjee.utils.DBConnection;

/**
 * Accès aux tables commande et ligne_commande.
 */
public class CommandeDAO {

    private static final String SELECT_COMMANDE =
            "SELECT c.*, cl.raison_sociale FROM commande c JOIN client cl ON cl.id_client = c.id_client ";

    /**
     * Recherche des commandes par client, date et statut.
     * Un critère null ou vide n'est pas pris en compte.
     */
    public List<Commande> rechercher(Integer idClient, Date date, String statut) throws SQLException {
        String sql = SELECT_COMMANDE + "WHERE 1 = 1";
        List<Object> parametres = new ArrayList<>();
        if (idClient != null) {
            sql += " AND c.id_client = ?";
            parametres.add(idClient);
        }
        if (date != null) {
            sql += " AND c.date_commande = ?";
            parametres.add(date);
        }
        if (statut != null && !statut.isEmpty()) {
            sql += " AND c.statut = ?";
            parametres.add(statut);
        }
        sql += " ORDER BY c.id_commande DESC";

        List<Commande> liste = new ArrayList<>();
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < parametres.size(); i++) {
                ps.setObject(i + 1, parametres.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Commande c = lire(rs);
                    c.setLignes(chargerLignes(cnx, c.getIdCommande()));
                    liste.add(c);
                }
            }
        }
        return liste;
    }

    // Commandes que le magasinier doit encore livrer
    public List<Commande> listerAPreparer() throws SQLException {
        List<Commande> liste = new ArrayList<>();
        String sql = SELECT_COMMANDE + "WHERE c.statut IN ('VALIDEE', 'PARTIELLEMENT_LIVREE') ORDER BY c.date_commande";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Commande c = lire(rs);
                c.setLignes(chargerLignes(cnx, c.getIdCommande()));
                liste.add(c);
            }
        }
        return liste;
    }

    // Une commande avec ses lignes (et les quantités déjà livrées)
    public Commande trouverParId(int id) throws SQLException {
        String sql = SELECT_COMMANDE + "WHERE c.id_commande = ?";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Commande c = lire(rs);
                    c.setLignes(chargerLignes(cnx, id));
                    return c;
                }
            }
        }
        return null;
    }

    // Crée une commande en BROUILLON et retourne son identifiant
    public int creer(Commande c) throws SQLException {
        String sql = "INSERT INTO commande (date_commande, statut, id_client, id_utilisateur) VALUES (?, 'BROUILLON', ?, ?)";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, c.getDateCommande());
            ps.setInt(2, c.getIdClient());
            ps.setInt(3, c.getIdUtilisateur());
            ps.executeUpdate();
            int id;
            try (ResultSet cle = ps.getGeneratedKeys()) {
                cle.next();
                id = cle.getInt(1);
            }
            // Numéro lisible et unique construit à partir de l'identifiant : CMD-00001
            try (PreparedStatement ps2 = cnx.prepareStatement("UPDATE commande SET numero = ? WHERE id_commande = ?")) {
                ps2.setString(1, String.format("CMD-%05d", id));
                ps2.setInt(2, id);
                ps2.executeUpdate();
            }
            return id;
        }
    }

    // Ajoute une ligne : le prix HT et la TVA sont copiés depuis le produit à ce moment-là
    public void ajouterLigne(int idCommande, int idProduit, int quantite) throws SQLException {
        String sql = "INSERT INTO ligne_commande (id_commande, id_produit, quantite, prix_unitaire_ht, taux_tva) "
                + "SELECT ?, id_produit, ?, prix_ht, taux_tva FROM produit WHERE id_produit = ?";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            ps.setInt(2, quantite);
            ps.setInt(3, idProduit);
            ps.executeUpdate();
        }
    }

    public void supprimerLigne(int idLigne, int idCommande) throws SQLException {
        String sql = "DELETE FROM ligne_commande WHERE id_ligne = ? AND id_commande = ?";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idLigne);
            ps.setInt(2, idCommande);
            ps.executeUpdate();
        }
    }

    public void changerStatut(int idCommande, String statut) throws SQLException {
        try (Connection cnx = DBConnection.getConnection()) {
            changerStatut(cnx, idCommande, statut);
        }
    }

    // Version utilisée à l'intérieur d'une transaction (même connexion)
    public static void changerStatut(Connection cnx, int idCommande, String statut) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("UPDATE commande SET statut = ? WHERE id_commande = ?")) {
            ps.setString(1, statut);
            ps.setInt(2, idCommande);
            ps.executeUpdate();
        }
    }

    /**
     * Lignes d'une commande avec la quantité déjà livrée (somme des BL non annulés).
     * Méthode statique : elle est réutilisée par LivraisonDAO dans sa transaction.
     */
    public static List<LigneCommande> chargerLignes(Connection cnx, int idCommande) throws SQLException {
        List<LigneCommande> lignes = new ArrayList<>();
        String sql = "SELECT lc.*, p.reference, p.designation, "
                + "  (SELECT COALESCE(SUM(lb.quantite_livree), 0) FROM ligne_bl lb "
                + "   JOIN bon_livraison bl ON bl.id_bl = lb.id_bl "
                + "   WHERE lb.id_ligne_commande = lc.id_ligne AND bl.statut <> 'ANNULE') AS deja_livree "
                + "FROM ligne_commande lc JOIN produit p ON p.id_produit = lc.id_produit "
                + "WHERE lc.id_commande = ? ORDER BY lc.id_ligne";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneCommande l = new LigneCommande();
                    l.setIdLigne(rs.getInt("id_ligne"));
                    l.setIdCommande(rs.getInt("id_commande"));
                    l.setIdProduit(rs.getInt("id_produit"));
                    l.setReferenceProduit(rs.getString("reference"));
                    l.setDesignationProduit(rs.getString("designation"));
                    l.setQuantite(rs.getInt("quantite"));
                    l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                    l.setTauxTva(rs.getBigDecimal("taux_tva"));
                    l.setQuantiteLivree(rs.getInt("deja_livree"));
                    lignes.add(l);
                }
            }
        }
        return lignes;
    }

    private Commande lire(ResultSet rs) throws SQLException {
        Commande c = new Commande();
        c.setIdCommande(rs.getInt("id_commande"));
        c.setNumero(rs.getString("numero"));
        c.setDateCommande(rs.getDate("date_commande"));
        c.setStatut(rs.getString("statut"));
        c.setIdClient(rs.getInt("id_client"));
        c.setNomClient(rs.getString("raison_sociale"));
        c.setIdUtilisateur(rs.getInt("id_utilisateur"));
        return c;
    }
}
