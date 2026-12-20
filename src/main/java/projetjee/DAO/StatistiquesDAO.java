package projetjee.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import projetjee.model.Statistiques;
import projetjee.utils.DBConnection;

/**
 * Indicateurs du tableau de bord, calculés par des requêtes d'agrégation (COUNT, SUM) comme au TP3.
 */
public class StatistiquesDAO {

    public Statistiques calculer() throws SQLException {
        Statistiques s = new Statistiques();
        try (Connection cnx = DBConnection.getConnection()) {

            // Nombre de commandes (hors annulées)
            try (PreparedStatement ps = cnx.prepareStatement(
                    "SELECT COUNT(*) AS nb FROM commande WHERE statut <> 'ANNULEE'");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                s.setNbCommandes(rs.getInt("nb"));
            }

            // Montant des ventes = total TTC des factures non annulées
            try (PreparedStatement ps = cnx.prepareStatement(
                    "SELECT COALESCE(SUM(montant_ttc), 0) AS total FROM facture WHERE statut <> 'ANNULEE'");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                s.setMontantVentes(rs.getBigDecimal("total"));
            }

            // Factures non réglées ou partiellement réglées, et montant restant dû
            String sqlNonReglees = "SELECT COUNT(*) AS nb, COALESCE(SUM(f.montant_ttc - "
                    + "(SELECT COALESCE(SUM(r.montant), 0) FROM reglement r WHERE r.id_facture = f.id_facture)), 0) AS reste "
                    + "FROM facture f WHERE f.statut IN ('NON_REGLEE', 'PARTIELLEMENT_REGLEE')";
            try (PreparedStatement ps = cnx.prepareStatement(sqlNonReglees);
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                s.setNbFacturesNonReglees(rs.getInt("nb"));
                s.setMontantNonRegle(rs.getBigDecimal("reste"));
            }

            // Règlements enregistrés
            try (PreparedStatement ps = cnx.prepareStatement(
                    "SELECT COUNT(*) AS nb, COALESCE(SUM(montant), 0) AS total FROM reglement");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                s.setNbReglements(rs.getInt("nb"));
                s.setMontantReglements(rs.getBigDecimal("total"));
            }
        }
        return s;
    }
}
