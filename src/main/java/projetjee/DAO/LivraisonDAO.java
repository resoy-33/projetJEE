package projetjee.DAO;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import projetjee.model.BonLivraison;
import projetjee.model.LigneBL;
import projetjee.model.LigneCommande;
import projetjee.utils.DBConnection;

/**
 * Accès aux tables bon_livraison et ligne_bl.
 */
public class LivraisonDAO {

    private static final String SELECT_BL =
            "SELECT bl.*, c.numero AS numero_commande, c.id_client, cl.raison_sociale FROM bon_livraison bl "
            + "JOIN commande c ON c.id_commande = bl.id_commande "
            + "JOIN client cl ON cl.id_client = c.id_client ";

    /**
     * Crée un bon de livraison (TRANSACTION).
     * quantites : pour chaque id de ligne de commande, la quantité à livrer (0 = ligne non livrée).
     * Règles vérifiées : commande validée, quantité <= reste à livrer, quantité <= stock.
     * Si une règle n'est pas respectée : rollback, rien n'est enregistré.
     */
    public int creer(int idCommande, Date dateBl, Map<Integer, Integer> quantites) throws SQLException {
        try (Connection cnx = DBConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                // 1. La commande doit être validée ou partiellement livrée
                String statut = lireStatutCommande(cnx, idCommande);
                if (!"VALIDEE".equals(statut) && !"PARTIELLEMENT_LIVREE".equals(statut)) {
                    throw new SQLException("Seule une commande validée ou partiellement livrée peut être livrée.");
                }

                // 2. Vérification de chaque ligne
                List<LigneCommande> lignes = CommandeDAO.chargerLignes(cnx, idCommande);
                int total = 0;
                for (LigneCommande l : lignes) {
                    int qte = quantites.getOrDefault(l.getIdLigne(), 0);
                    if (qte < 0) {
                        throw new SQLException("La quantité livrée ne peut pas être négative.");
                    }
                    if (qte > l.getResteALivrer()) {
                        throw new SQLException("Quantité supérieure au reste à livrer pour " + l.getDesignationProduit()
                                + " (reste : " + l.getResteALivrer() + ").");
                    }
                    if (qte > lireStock(cnx, l.getIdProduit())) {
                        throw new SQLException("Stock insuffisant pour " + l.getDesignationProduit() + ".");
                    }
                    total += qte;
                }
                if (total == 0) {
                    throw new SQLException("Saisissez au moins une quantité à livrer.");
                }

                // 3. Insertion du BL et de son numéro
                int idBl;
                String sqlBl = "INSERT INTO bon_livraison (date_bl, statut, id_commande) VALUES (?, 'EMIS', ?)";
                try (PreparedStatement ps = cnx.prepareStatement(sqlBl, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setDate(1, dateBl);
                    ps.setInt(2, idCommande);
                    ps.executeUpdate();
                    try (ResultSet cle = ps.getGeneratedKeys()) {
                        cle.next();
                        idBl = cle.getInt(1);
                    }
                }
                try (PreparedStatement ps = cnx.prepareStatement("UPDATE bon_livraison SET numero = ? WHERE id_bl = ?")) {
                    ps.setString(1, String.format("BL-%05d", idBl));
                    ps.setInt(2, idBl);
                    ps.executeUpdate();
                }

                // 4. Lignes du BL + sortie de stock
                String sqlLigne = "INSERT INTO ligne_bl (id_bl, id_ligne_commande, quantite_livree) VALUES (?, ?, ?)";
                String sqlStock = "UPDATE produit SET quantite_stock = quantite_stock - ? WHERE id_produit = ?";
                try (PreparedStatement psLigne = cnx.prepareStatement(sqlLigne);
                     PreparedStatement psStock = cnx.prepareStatement(sqlStock)) {
                    for (LigneCommande l : lignes) {
                        int qte = quantites.getOrDefault(l.getIdLigne(), 0);
                        if (qte > 0) {
                            psLigne.setInt(1, idBl);
                            psLigne.setInt(2, l.getIdLigne());
                            psLigne.setInt(3, qte);
                            psLigne.executeUpdate();

                            psStock.setInt(1, qte);
                            psStock.setInt(2, l.getIdProduit());
                            psStock.executeUpdate();
                        }
                    }
                }

                // 5. Nouveau statut de la commande
                mettreAJourStatutCommande(cnx, idCommande);

                cnx.commit();
                return idBl;
            } catch (SQLException e) {
                cnx.rollback();
                throw e;
            }
        }
    }

    /**
     * Annule un BL non facturé (TRANSACTION) : le stock est restitué
     * et le statut de la commande est recalculé.
     */
    public void annuler(int idBl) throws SQLException {
        try (Connection cnx = DBConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                BonLivraison bl = trouverParId(cnx, idBl);
                if (bl == null || !"EMIS".equals(bl.getStatut())) {
                    throw new SQLException("Seul un BL émis et non facturé peut être annulé.");
                }
                String sqlStock = "UPDATE produit p JOIN ligne_commande lc ON lc.id_produit = p.id_produit "
                        + "SET p.quantite_stock = p.quantite_stock + ? WHERE lc.id_ligne = ?";
                try (PreparedStatement ps = cnx.prepareStatement(sqlStock)) {
                    for (LigneBL l : bl.getLignes()) {
                        ps.setInt(1, l.getQuantiteLivree());
                        ps.setInt(2, l.getIdLigneCommande());
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = cnx.prepareStatement("UPDATE bon_livraison SET statut = 'ANNULE' WHERE id_bl = ?")) {
                    ps.setInt(1, idBl);
                    ps.executeUpdate();
                }
                mettreAJourStatutCommande(cnx, bl.getIdCommande());
                cnx.commit();
            } catch (SQLException e) {
                cnx.rollback();
                throw e;
            }
        }
    }

    public List<BonLivraison> lister() throws SQLException {
        return listerAvecFiltre("", 0);
    }

    public List<BonLivraison> listerParCommande(int idCommande) throws SQLException {
        return listerAvecFiltre("WHERE bl.id_commande = ? ", idCommande);
    }

    // BL émis et pas encore facturés d'un client (proposés lors de la création d'une facture)
    public List<BonLivraison> listerFacturables(int idClient) throws SQLException {
        List<BonLivraison> liste = listerAvecFiltre("WHERE bl.statut = 'EMIS' AND c.id_client = ? ", idClient);
        try (Connection cnx = DBConnection.getConnection()) {
            for (BonLivraison bl : liste) {
                bl.setLignes(chargerLignes(cnx, bl.getIdBl()));
            }
        }
        return liste;
    }

    public BonLivraison trouverParId(int idBl) throws SQLException {
        try (Connection cnx = DBConnection.getConnection()) {
            return trouverParId(cnx, idBl);
        }
    }

    // ----- Méthodes privées -----

    private BonLivraison trouverParId(Connection cnx, int idBl) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement(SELECT_BL + "WHERE bl.id_bl = ?")) {
            ps.setInt(1, idBl);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BonLivraison bl = lire(rs);
                    bl.setLignes(chargerLignes(cnx, idBl));
                    return bl;
                }
            }
        }
        return null;
    }

    private List<BonLivraison> listerAvecFiltre(String where, int valeur) throws SQLException {
        List<BonLivraison> liste = new ArrayList<>();
        try (Connection cnx = DBConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(SELECT_BL + where + "ORDER BY bl.id_bl DESC")) {
            if (!where.isEmpty()) {
                ps.setInt(1, valeur);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lire(rs));
                }
            }
        }
        return liste;
    }

    private List<LigneBL> chargerLignes(Connection cnx, int idBl) throws SQLException {
        List<LigneBL> lignes = new ArrayList<>();
        String sql = "SELECT lb.*, p.designation, lc.prix_unitaire_ht, lc.taux_tva FROM ligne_bl lb "
                + "JOIN ligne_commande lc ON lc.id_ligne = lb.id_ligne_commande "
                + "JOIN produit p ON p.id_produit = lc.id_produit WHERE lb.id_bl = ? ORDER BY lb.id_ligne_bl";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idBl);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LigneBL l = new LigneBL();
                    l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                    l.setIdBl(rs.getInt("id_bl"));
                    l.setIdLigneCommande(rs.getInt("id_ligne_commande"));
                    l.setDesignationProduit(rs.getString("designation"));
                    l.setQuantiteLivree(rs.getInt("quantite_livree"));
                    l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                    l.setTauxTva(rs.getBigDecimal("taux_tva"));
                    lignes.add(l);
                }
            }
        }
        return lignes;
    }

    // Statut de la commande d'après ce qui reste à livrer
    private void mettreAJourStatutCommande(Connection cnx, int idCommande) throws SQLException {
        List<LigneCommande> lignes = CommandeDAO.chargerLignes(cnx, idCommande);
        boolean toutLivre = true;
        boolean rienLivre = true;
        for (LigneCommande l : lignes) {
            if (l.getResteALivrer() > 0) {
                toutLivre = false;
            }
            if (l.getQuantiteLivree() > 0) {
                rienLivre = false;
            }
        }
        String statut;
        if (toutLivre) {
            statut = "LIVREE";
        } else if (rienLivre) {
            statut = "VALIDEE";
        } else {
            statut = "PARTIELLEMENT_LIVREE";
        }
        CommandeDAO.changerStatut(cnx, idCommande, statut);
    }

    // FOR UPDATE : verrouille la ligne pendant la transaction (deux BL en même temps restent cohérents)
    private String lireStatutCommande(Connection cnx, int idCommande) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("SELECT statut FROM commande WHERE id_commande = ? FOR UPDATE")) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("statut") : null;
            }
        }
    }

    private int lireStock(Connection cnx, int idProduit) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("SELECT quantite_stock FROM produit WHERE id_produit = ?")) {
            ps.setInt(1, idProduit);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("quantite_stock") : 0;
            }
        }
    }

    private BonLivraison lire(ResultSet rs) throws SQLException {
        BonLivraison bl = new BonLivraison();
        bl.setIdBl(rs.getInt("id_bl"));
        bl.setNumero(rs.getString("numero"));
        bl.setDateBl(rs.getDate("date_bl"));
        bl.setStatut(rs.getString("statut"));
        bl.setIdCommande(rs.getInt("id_commande"));
        bl.setNumeroCommande(rs.getString("numero_commande"));
        bl.setIdClient(rs.getInt("id_client"));
        bl.setNomClient(rs.getString("raison_sociale"));
        return bl;
    }
}
