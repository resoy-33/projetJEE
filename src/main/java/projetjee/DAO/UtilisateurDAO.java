package projetjee.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import projetjee.model.Utilisateur;
import projetjee.utils.DBConnection;

/**
 * Accès aux tables utilisateur, role et utilisateur_role.
 */
public class UtilisateurDAO {

    // Retourne l'utilisateur actif si l'email et le mot de passe (déjà haché) sont corrects, sinon null
    public Utilisateur authentifier(String email, String motDePasseHache) throws SQLException {
        String sql = "SELECT * FROM utilisateur WHERE email = ? AND mot_de_passe = ? AND actif = 1";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, motDePasseHache);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Utilisateur u = lire(rs);
                    u.setRoles(chargerRoles(cnx, u.getIdUtilisateur()));
                    return u;
                }
            }
        }
        return null;
    }

    public List<Utilisateur> lister() throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT * FROM utilisateur ORDER BY nom, prenom";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Utilisateur u = lire(rs);
                u.setRoles(chargerRoles(cnx, u.getIdUtilisateur()));
                liste.add(u);
            }
        }
        return liste;
    }

    public Utilisateur trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM utilisateur WHERE id_utilisateur = ?";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Utilisateur u = lire(rs);
                    u.setRoles(chargerRoles(cnx, id));
                    return u;
                }
            }
        }
        return null;
    }

    /**
     * Ajoute (id = 0) ou modifie un utilisateur, puis remplace ses rôles.
     * Transaction : l'utilisateur et ses rôles sont enregistrés ensemble.
     * Si motDePasse est null (modification sans nouveau mot de passe), il n'est pas changé.
     */
    public void enregistrer(Utilisateur u) throws SQLException {
        try (Connection cnx = DBConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                if (u.getIdUtilisateur() == 0) {
                    String sql = "INSERT INTO utilisateur (nom, prenom, email, mot_de_passe, actif) VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, u.getNom());
                        ps.setString(2, u.getPrenom());
                        ps.setString(3, u.getEmail());
                        ps.setString(4, u.getMotDePasse());
                        ps.setBoolean(5, u.isActif());
                        ps.executeUpdate();
                        try (ResultSet cle = ps.getGeneratedKeys()) {
                            cle.next();
                            u.setIdUtilisateur(cle.getInt(1));
                        }
                    }
                } else {
                    String sql = "UPDATE utilisateur SET nom = ?, prenom = ?, email = ?, actif = ? WHERE id_utilisateur = ?";
                    try (PreparedStatement ps = cnx.prepareStatement(sql)) {
                        ps.setString(1, u.getNom());
                        ps.setString(2, u.getPrenom());
                        ps.setString(3, u.getEmail());
                        ps.setBoolean(4, u.isActif());
                        ps.setInt(5, u.getIdUtilisateur());
                        ps.executeUpdate();
                    }
                    if (u.getMotDePasse() != null) {
                        try (PreparedStatement ps = cnx.prepareStatement(
                                "UPDATE utilisateur SET mot_de_passe = ? WHERE id_utilisateur = ?")) {
                            ps.setString(1, u.getMotDePasse());
                            ps.setInt(2, u.getIdUtilisateur());
                            ps.executeUpdate();
                        }
                    }
                }

                // Rôles : on supprime les anciens puis on insère les rôles cochés
                try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM utilisateur_role WHERE id_utilisateur = ?")) {
                    ps.setInt(1, u.getIdUtilisateur());
                    ps.executeUpdate();
                }
                String sqlRole = "INSERT INTO utilisateur_role (id_utilisateur, id_role) "
                        + "SELECT ?, id_role FROM role WHERE libelle = ?";
                try (PreparedStatement ps = cnx.prepareStatement(sqlRole)) {
                    for (String role : u.getRoles()) {
                        ps.setInt(1, u.getIdUtilisateur());
                        ps.setString(2, role);
                        ps.executeUpdate();
                    }
                }
                cnx.commit();
            } catch (SQLException e) {
                cnx.rollback();
                throw e;
            }
        }
    }

    public void changerActif(int id, boolean actif) throws SQLException {
        String sql = "UPDATE utilisateur SET actif = ? WHERE id_utilisateur = ?";
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    // ----- Méthodes privées -----

    private List<String> chargerRoles(Connection cnx, int idUtilisateur) throws SQLException {
        List<String> roles = new ArrayList<>();
        String sql = "SELECT r.libelle FROM role r JOIN utilisateur_role ur ON ur.id_role = r.id_role "
                + "WHERE ur.id_utilisateur = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    roles.add(rs.getString("libelle"));
                }
            }
        }
        return roles;
    }

    private Utilisateur lire(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setIdUtilisateur(rs.getInt("id_utilisateur"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setActif(rs.getBoolean("actif"));
        return u;
    }
}
