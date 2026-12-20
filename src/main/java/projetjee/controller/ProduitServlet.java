package projetjee.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import projetjee.DAO.ProduitDAO;
import projetjee.model.Produit;
import projetjee.utils.Formulaire;

/**
 * Gestion des produits et du stock.
 * GET  : action = liste (défaut) | form
 * POST : action = enregistrer
 */
@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private final ProduitDAO produitDAO = new ProduitDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if ("form".equals(request.getParameter("action"))) {
                Integer id = Formulaire.entier(request.getParameter("id"));
                if (id != null) {
                    request.setAttribute("produit", produitDAO.trouverParId(id));
                }
                request.getRequestDispatcher("/WEB-INF/vues/produits/form.jsp").forward(request, response);
            } else {
                request.setAttribute("listeProduits", produitDAO.rechercher(request.getParameter("recherche")));
                request.getRequestDispatcher("/WEB-INF/vues/produits/liste.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Produit p = new Produit();
        String erreur = null;
        try {
            Integer id = Formulaire.entier(request.getParameter("id"));
            p.setIdProduit(id == null ? 0 : id);
            p.setReference(request.getParameter("reference"));
            p.setDesignation(request.getParameter("designation"));
            p.setActif(request.getParameter("actif") != null);

            if (Formulaire.vide(p.getReference()) || Formulaire.vide(p.getDesignation())) {
                erreur = "La référence et la désignation sont obligatoires.";
            } else {
                // Conversions : une saisie non numérique lève NumberFormatException
                BigDecimal prix = Formulaire.decimal(request.getParameter("prixHt"));
                BigDecimal tva = Formulaire.decimal(request.getParameter("tauxTva"));
                Integer stock = Formulaire.entier(request.getParameter("quantiteStock"));
                p.setPrixHt(prix);
                p.setTauxTva(tva);
                p.setQuantiteStock(stock == null ? 0 : stock);

                if (prix == null || prix.signum() < 0) {
                    erreur = "Le prix HT doit être positif ou nul.";
                } else if (tva == null || tva.signum() < 0 || tva.compareTo(BigDecimal.valueOf(100)) > 0) {
                    erreur = "Le taux de TVA doit être compris entre 0 et 100.";
                } else if (p.getQuantiteStock() < 0) {
                    erreur = "La quantité en stock ne peut pas être négative.";
                }
            }
        } catch (NumberFormatException e) {
            erreur = "Le prix, la TVA et le stock doivent être des nombres.";
        }

        if (erreur == null) {
            try {
                p.setReference(p.getReference().trim());
                produitDAO.enregistrer(p);
                response.sendRedirect(request.getContextPath() + "/produits");
                return;
            } catch (SQLIntegrityConstraintViolationException e) {
                erreur = "La référence " + p.getReference() + " existe déjà.";
            } catch (SQLException e) {
                throw new ServletException(e);
            }
        }

        request.setAttribute("erreur", erreur);
        request.setAttribute("produit", p);
        request.getRequestDispatcher("/WEB-INF/vues/produits/form.jsp").forward(request, response);
    }
}
