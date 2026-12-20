package projetjee.DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import projetjee.model.Facture;
import projetjee.model.LigneFacture;
import projetjee.model.Reglement;
import projetjee.utils.DBConnection;

/**
 * Accès aux tables facture et ligne_facture.
 */
public class FactureDAO {

    // montant_regle est calculé (somme des règlements), il n'est pas stocké
    private static final String SELECT_FACTURE =
            "SELECT f.*, cl.raison_sociale, "
            + "(SELECT COALESCE(SUM(r.montant), 0) FROM reglement r WHERE r.id_facture = f.id_facture) AS montant_regle "
            + "FROM facture f JOIN client cl ON cl.id_client = f.id_client ";

    /**
     * Crée une facture à partir de BL entiers d'un même client (TRANSACTION).
     * Pas de double facturation : un BL n'est accepté que s'il est encore au statut EMIS,
     * et il passe aussitôt au statut FACTURE.
     */
    public int creer(int idClient, Date dateFacture, List<Integer> idsBl) throws SQLException {
        if (idsBl.isEmpty()) {
            throw new SQLException("Choisissez au moins un bon de livraison.");
        }
        try (Connection cnx = DBConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                // 1. En-tête de la facture (montants calculés à l'étape 4)
                int idFacture;
                String sqlFacture = "INSERT INTO facture (date_facture, id_client, statut) VALUES (?, ?, 'NON_REGLEE')";
                try (PreparedStatement ps = cnx.prepareStatement(sqlFacture, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setDate(1, dateFacture);
                    ps.setInt(2, idClient);
                    ps.executeUpdate();
                    try (ResultSet cle = ps.getGeneratedKeys()) {
                        cle.next();
                        idFacture = cle.getInt(1);
                    }
                }
                try (PreparedStatement ps = cnx.prepareStatement("UPDATE facture SET numero = ? WHERE id_facture = ?")) {
                    ps.setString(1, String.format("FAC-%05d", idFacture));
                    ps.setInt(2, idFacture);
                    ps.executeUpdate();
                }

                // 2. Chaque BL passe à FACTURE, seulement s'il est EMIS et appartient au client
                String sqlBl = "UPDATE bon_livraison SET statut = 'FACTURE' WHERE id_bl = ? AND statut = 'EMIS' "
                        + "AND id_commande IN (SELECT id_commande FROM commande WHERE id_client = ?)";
                // 3. Une ligne de facture par ligne de BL, avec le prix figé de la commande
                String sqlLignes = "INSERT INTO ligne_facture (id_facture, id_ligne_bl, quantite_facturee, prix_unitaire_ht, taux_tva) "
                        + "SELECT ?, lb.id_ligne_bl, lb.quantite_livree, lc.prix_unitaire_ht, lc.taux_tva "
                        + "FROM ligne_bl lb JOIN ligne_commande lc ON lc.id_ligne = lb.id_ligne_commande WHERE lb.id_bl = ?";
                try (PreparedStatement psBl = cnx.prepareStatement(sqlBl);
                     PreparedStatement psLignes = cnx.prepareStatement(sqlLignes)) {
                    for (int idBl : idsBl) {
                        psBl.setInt(1, idBl);
                        psBl.setInt(2, idClient);
                        if (psBl.executeUpdate() == 0) {
                            throw new SQLException("Le bon de livraison n°" + idBl
                                    + " est déjà facturé, annulé ou n'appartient pas à ce client.");
                        }
                        psLignes.setInt(1, idFacture);
                        psLignes.setInt(2, idBl);
                        psLignes.executeUpdate();
                    }
                }

                // 4. Montants HT, TVA et TTC calculés à partir des lignes facturées
                String sqlTotaux = "UPDATE facture f JOIN ("
                        + "  SELECT SUM(quantite_facturee * prix_unitaire_ht) AS ht, "
                        + "         SUM(ROUND(quantite_facturee * prix_unitaire_ht * taux_tva / 100, 3)) AS tva "
                        + "  FROM ligne_facture WHERE id_facture = ?) t "
                        + "SET f.montant_ht = t.ht, f.montant_tva = t.tva, f.montant_ttc = t.ht + t.tva "
                        + "WHERE f.id_facture = ?";
                try (PreparedStatement ps = cnx.prepareStatement(sqlTotaux)) {
                    ps.setInt(1, idFacture);
                    ps.setInt(2, idFacture);
                    ps.executeUpdate();
                }

                cnx.commit();
                return idFacture;
            } catch (SQLException e) {
                cnx.rollback();
                throw e;
            }
        }
    }

    /**
     * Annule une facture sans règlement (TRANSACTION) : ses BL redeviennent EMIS
     * et pourront être facturés à nouveau.
     */
    public void annuler(int idFacture) throws SQLException {
        try (Connection cnx = DBConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                Facture f = trouverParId(cnx, idFacture);
                if (f == null || "ANNULEE".equals(f.getStatut())) {
                    throw new SQLException("Cette facture est déjà annulée.");
                }
                if (f.getMontantRegle().signum() > 0) {
                    throw new SQLException("Impossible d'annuler une facture qui a déjà des règlements.");
                }
                try (PreparedStatement ps = cnx.prepareStatement("UPDATE facture SET statut = 'ANNULEE' WHERE id_facture = ?")) {
                    ps.setInt(1, idFacture);
                    ps.executeUpdate();
                }
                String sqlBl = "UPDATE bon_livraison SET statut = 'EMIS' WHERE id_bl IN ("
                        + "SELECT lb.id_bl FROM ligne_facture lf JOIN ligne_bl lb ON lb.id_ligne_bl = lf.id_ligne_bl "
                        + "WHERE lf.id_facture = ?)";
                try (PreparedStatement ps = cnx.prepareStatement(sqlBl)) {
                    ps.setInt(1, idFacture);
                    ps.executeUpdate();
                }
                cnx.commit();
            } catch (SQLException e) {
                cnx.rollback();
                throw e;
            }
        }
    }

    /**
     * Recherche par numéro, client et statut. Un critère null ou vide n'est pas pris en compte.
     */
    public List<Facture> rechercher(String numero, Integer idClient, String statut) throws SQLException {
        String sql = SELECT_FACTURE + "WHERE 1 = 1";
        List<Object> parametres = new ArrayList<>();
        if (numero != null && !numero.trim().isEmpty()) {
            sql += " AND f.numero LIKE ?";
            parametres.add("%" + numero.trim() + "%");
        }
        if (idClient != null) {
            sql += " AND f.id_client = ?";
            parametres.add(idClient);
        }
        if (statut != null && !statut.isEmpty()) {
            sql += " AND f.statut = ?";
            parametres.add(statut);
        }
        sql += " ORDER BY f.id_facture DESC";

        List<Facture> liste = new ArrayList<>();
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            for (int i = 0; i < parametres.size(); i++) {
                ps.setObject(i + 1, parametres.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lire(rs));
                }
            }
        }
        return liste;
    }

    // Factures liées à une commande (via ses BL)
    public List<Facture> listerParCommande(int idCommande) throws SQLException {
        String sql = SELECT_FACTURE + "WHERE f.id_facture IN ("
                + "SELECT lf.id_facture FROM ligne_facture lf "
                + "JOIN ligne_bl lb ON lb.id_ligne_bl = lf.id_ligne_bl "
                + "JOIN bon_livraison bl ON bl.id_bl = lb.id_bl WHERE bl.id_commande = ?) "
                + "ORDER BY f.id_facture";
        List<Facture> liste = new ArrayList<>();
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lire(rs));
                }
            }
        }
        return liste;
    }

    public Facture trouverParId(int idFacture) throws SQLException {
        try (Connection cnx = DBConnection.getConnection()) {
            return trouverParId(cnx, idFacture);
        }
    }

    // ----- Méthodes privées -----

    private Facture trouverParId(Connection cnx, int idFacture) throws SQLException {
        Facture f = null;
        try (PreparedStatement ps = cnx.prepareStatement(SELECT_FACTURE + "WHERE f.id_facture = ?")) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    f = lire(rs);
                }
            }
        }
        if (f == null) {
            return null;
        }

        // Lignes de la facture
        String sqlLignes = "SELECT lf.*, p.designation, bl.numero AS numero_bl FROM ligne_facture lf "
                + "JOIN ligne_bl lb ON lb.id_ligne_bl = lf.id_ligne_bl "
                + "JOIN bon_livraison bl ON bl.id_bl = lb.id_bl "
                + "JOIN ligne_commande lc ON lc.id_ligne = lb.id_ligne_commande "
                + "JOIN produit p ON p.id_produit = lc.id_produit "
                + "WHERE lf.id_facture = ? ORDER BY lf.id_ligne_facture";
        try (PreparedStatement ps = cnx.prepareStatement(sqlLignes)) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneFacture l = new LigneFacture();
                    l.setIdLigneFacture(rs.getInt("id_ligne_facture"));
                    l.setIdFacture(rs.getInt("id_facture"));
                    l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                    l.setNumeroBl(rs.getString("numero_bl"));
                    l.setDesignationProduit(rs.getString("designation"));
                    l.setQuantiteFacturee(rs.getInt("quantite_facturee"));
                    l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                    l.setTauxTva(rs.getBigDecimal("taux_tva"));
                    f.getLignes().add(l);
                }
            }
        }

        // Règlements de la facture
        try (PreparedStatement ps = cnx.prepareStatement(
                "SELECT * FROM reglement WHERE id_facture = ? ORDER BY date_reglement, id_reglement")) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reglement r = new Reglement();
                    r.setIdReglement(rs.getInt("id_reglement"));
                    r.setDateReglement(rs.getDate("date_reglement"));
                    r.setMontant(rs.getBigDecimal("montant"));
                    r.setModeReglement(rs.getString("mode_reglement"));
                    r.setReference(rs.getString("reference"));
                    r.setIdFacture(idFacture);
                    f.getReglements().add(r);
                }
            }
        }
        return f;
    }

    private Facture lire(ResultSet rs) throws SQLException {
        Facture f = new Facture();
        f.setIdFacture(rs.getInt("id_facture"));
        f.setNumero(rs.getString("numero"));
        f.setDateFacture(rs.getDate("date_facture"));
        f.setIdClient(rs.getInt("id_client"));
        f.setNomClient(rs.getString("raison_sociale"));
        f.setMontantHt(rs.getBigDecimal("montant_ht"));
        f.setMontantTva(rs.getBigDecimal("montant_tva"));
        f.setMontantTtc(rs.getBigDecimal("montant_ttc"));
        f.setStatut(rs.getString("statut"));
        f.setMontantRegle(rs.getBigDecimal("montant_regle"));
        return f;
    }
}
