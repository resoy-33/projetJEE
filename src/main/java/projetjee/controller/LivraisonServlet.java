package projetjee.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import projetjee.DAO.CommandeDAO;
import projetjee.DAO.LivraisonDAO;
import projetjee.model.Commande;
import projetjee.model.LigneCommande;
import projetjee.utils.Formulaire;

/**
 * Bons de livraison.
 * GET  : action = liste (défaut) | form (idCommande) | detail
 * POST : action = creer | annuler
 */
@WebServlet("/livraisons")
public class LivraisonServlet extends HttpServlet {

    private final LivraisonDAO livraisonDAO = new LivraisonDAO();
    private final CommandeDAO commandeDAO = new CommandeDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("form".equals(action)) {
                afficherFormulaire(request, response, Integer.parseInt(request.getParameter("idCommande")));
            } else if ("detail".equals(action)) {
                request.setAttribute("bl", livraisonDAO.trouverParId(Integer.parseInt(request.getParameter("id"))));
                request.getRequestDispatcher("/WEB-INF/vues/livraisons/detail.jsp").forward(request, response);
            } else {
                request.setAttribute("aPreparer", commandeDAO.listerAPreparer());
                request.setAttribute("livraisons", livraisonDAO.lister());
                request.getRequestDispatcher("/WEB-INF/vues/livraisons/liste.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("annuler".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                try {
                    livraisonDAO.annuler(id);
                } catch (SQLException e) {
                    request.setAttribute("erreur", e.getMessage());
                    request.setAttribute("bl", livraisonDAO.trouverParId(id));
                    request.getRequestDispatcher("/WEB-INF/vues/livraisons/detail.jsp").forward(request, response);
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/livraisons?action=detail&id=" + id);
                return;
            }

            // action = creer
            int idCommande = Integer.parseInt(request.getParameter("idCommande"));
            Commande commande = commandeDAO.trouverParId(idCommande);
            try {
                Date dateBl = Formulaire.date(request.getParameter("dateBl"));
                if (dateBl == null) {
                    throw new IllegalArgumentException();
                }
                // Une quantité par ligne de commande : champ "qte_<idLigne>"
                Map<Integer, Integer> quantites = new HashMap<>();
                for (LigneCommande l : commande.getLignes()) {
                    Integer qte = Formulaire.entier(request.getParameter("qte_" + l.getIdLigne()));
                    quantites.put(l.getIdLigne(), qte == null ? 0 : qte);
                }
                // Le DAO vérifie les règles dans une transaction (reste à livrer, stock)
                int idBl = livraisonDAO.creer(idCommande, dateBl, quantites);
                response.sendRedirect(request.getContextPath() + "/livraisons?action=detail&id=" + idBl);
            } catch (IllegalArgumentException e) {
                request.setAttribute("erreur", "Date ou quantités invalides (nombres entiers attendus).");
                afficherFormulaire(request, response, idCommande);
            } catch (SQLException e) {
                // Règle non respectée : rollback déjà fait, on affiche le message
                request.setAttribute("erreur", e.getMessage());
                afficherFormulaire(request, response, idCommande);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response, int idCommande)
            throws ServletException, IOException, SQLException {
        request.setAttribute("commande", commandeDAO.trouverParId(idCommande));
        request.setAttribute("aujourdhui", Formulaire.aujourdhui());
        request.getRequestDispatcher("/WEB-INF/vues/livraisons/form.jsp").forward(request, response);
    }
}
