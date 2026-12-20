package projetjee.DAO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import projetjee.model.Reglement;
import projetjee.utils.DBConnection;

/**
 * Accès à la table reglement.
 */
public class ReglementDAO {

    /**
     * Enregistre un règlement (TRANSACTION) puis met à jour le statut de la facture.
     * Refuse un montant nul ou négatif, ou supérieur au reste à payer.
     */
    public void enregistrer(Reglement r) throws SQLException {
        try (Connection cnx = DBConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                // 1. Lire la facture (FOR UPDATE : verrouillée jusqu'au commit)
                BigDecimal montantTtc;
                String statut;
                try (PreparedStatement ps = cnx.prepareStatement(
                        "SELECT montant_ttc, statut FROM facture WHERE id_facture = ? FOR UPDATE")) {
                    ps.setInt(1, r.getIdFacture());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Facture introuvable.");
                        }
                        montantTtc = rs.getBigDecimal("montant_ttc");
                        statut = rs.getString("statut");
                    }
                }
                if ("ANNULEE".equals(statut) || "REGLEE".equals(statut)) {
                    throw new SQLException("Cette facture est " + statut.toLowerCase() + " : aucun règlement possible.");
                }

                // 2. Contrôles du montant
                BigDecimal dejaRegle = totalRegle(cnx, r.getIdFacture());
                BigDecimal reste = montantTtc.subtract(dejaRegle);
                if (r.getMontant().signum() <= 0) {
                    throw new SQLException("Le montant doit être strictement positif.");
                }
                if (r.getMontant().compareTo(reste) > 0) {
                    throw new SQLException("Le montant dépasse le reste à payer (" + reste + " DT).");
                }

                // 3. Insertion du règlement
                String sql = "INSERT INTO reglement (date_reglement, montant, mode_reglement, reference, id_facture) "
                        + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = cnx.prepareStatement(sql)) {
                    ps.setDate(1, r.getDateReglement());
                    ps.setBigDecimal(2, r.getMontant());
                    ps.setString(3, r.getModeReglement());
                    ps.setString(4, r.getReference());
                    ps.setInt(5, r.getIdFacture());
                    ps.executeUpdate();
                }

                // 4. Nouveau statut : REGLEE si plus rien à payer, sinon PARTIELLEMENT_REGLEE
                BigDecimal nouveauTotal = dejaRegle.add(r.getMontant());
                String nouveauStatut = nouveauTotal.compareTo(montantTtc) >= 0 ? "REGLEE" : "PARTIELLEMENT_REGLEE";
                try (PreparedStatement ps = cnx.prepareStatement("UPDATE facture SET statut = ? WHERE id_facture = ?")) {
                    ps.setString(1, nouveauStatut);
                    ps.setInt(2, r.getIdFacture());
                    ps.executeUpdate();
                }

                cnx.commit();
            } catch (SQLException e) {
                cnx.rollback();
                throw e;
            }
        }
    }

    private BigDecimal totalRegle(Connection cnx, int idFacture) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement(
                "SELECT COALESCE(SUM(montant), 0) AS total FROM reglement WHERE id_facture = ?")) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal("total");
            }
        }
    }
}
