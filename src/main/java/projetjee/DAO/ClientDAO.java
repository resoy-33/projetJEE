package projetjee.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import projetjee.model.Client;
import projetjee.utils.DBConnection;

/**
 * Accès à la table client.
 */
public class ClientDAO {

    // Recherche par raison sociale, email ou identifiant fiscal (tous les clients si motCle est vide)
    public List<Client> rechercher(String motCle) throws SQLException {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT * FROM client WHERE raison_sociale LIKE ? OR email LIKE ? OR identifiant_fiscal LIKE ? "
                + "ORDER BY raison_sociale";
        String filtre = "%" + (motCle == null ? "" : motCle.trim()) + "%";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, filtre);
            ps.setString(2, filtre);
            ps.setString(3, filtre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lire(rs));
                }
            }
        }
        return liste;
    }

    // Clients actifs (pour les listes déroulantes)
    public List<Client> listerActifs() throws SQLException {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT * FROM client WHERE actif = 1 ORDER BY raison_sociale";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(lire(rs));
            }
        }
        return liste;
    }

    public Client trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM client WHERE id_client = ?";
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

    // Ajoute (id = 0) ou modifie un client
    public void enregistrer(Client c) throws SQLException {
        String sql;
        if (c.getIdClient() == 0) {
            sql = "INSERT INTO client (raison_sociale, adresse, telephone, email, identifiant_fiscal) VALUES (?, ?, ?, ?, ?)";
        } else {
            sql = "UPDATE client SET raison_sociale = ?, adresse = ?, telephone = ?, email = ?, identifiant_fiscal = ? "
                    + "WHERE id_client = ?";
        }
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, c.getRaisonSociale());
            ps.setString(2, c.getAdresse());
            ps.setString(3, c.getTelephone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getIdentifiantFiscal());
            if (c.getIdClient() != 0) {
                ps.setInt(6, c.getIdClient());
            }
            ps.executeUpdate();
        }
    }

    public void changerActif(int id, boolean actif) throws SQLException {
        String sql = "UPDATE client SET actif = ? WHERE id_client = ?";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /**
     * Supprime un client. Si le client a déjà des commandes ou des factures, la clé étrangère
     * refuse la suppression (SQLException) : il faut alors le désactiver pour garder l'historique.
     */
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM client WHERE id_client = ?";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Client lire(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setIdClient(rs.getInt("id_client"));
        c.setRaisonSociale(rs.getString("raison_sociale"));
        c.setAdresse(rs.getString("adresse"));
        c.setTelephone(rs.getString("telephone"));
        c.setEmail(rs.getString("email"));
        c.setIdentifiantFiscal(rs.getString("identifiant_fiscal"));
        c.setActif(rs.getBoolean("actif"));
        return c;
    }
}
