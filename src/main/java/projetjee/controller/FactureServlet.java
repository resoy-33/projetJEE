package projetjee.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import projetjee.DAO.ClientDAO;
import projetjee.DAO.FactureDAO;
import projetjee.DAO.LivraisonDAO;
import projetjee.utils.Formulaire;

/**
 * Factures.
 * GET  : action = liste (défaut) | form (idClient facultatif) | detail
 * POST : action = creer | annuler
 */
@WebServlet("/factures")
public class FactureServlet extends HttpServlet {

    private final FactureDAO factureDAO = new FactureDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final LivraisonDAO livraisonDAO = new LivraisonDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("form".equals(action)) {
                afficherFormulaire(request, response);
            } else if ("detail".equals(action)) {
                afficherDetail(request, response, Integer.parseInt(request.getParameter("id")));
            } else {
                Integer idClient = null;
                try {
                    idClient = Formulaire.entier(request.getParameter("idClient"));
                } catch (NumberFormatException e) {
                    request.setAttribute("erreur", "Client invalide.");
                }
                request.setAttribute("listeFactures", factureDAO.rechercher(
                        request.getParameter("numero"), idClient, request.getParameter("statut")));
                request.setAttribute("clients", clientDAO.rechercher(null));
                request.getRequestDispatcher("/WEB-INF/vues/factures/liste.jsp").forward(request, response);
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
                    factureDAO.annuler(id);
                } catch (SQLException e) {
                    request.setAttribute("erreur", e.getMessage());
                    afficherDetail(request, response, id);
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/factures?action=detail&id=" + id);
                return;
            }

            // action = creer : un client, une date, et les BL cochés
            try {
                Integer idClient = Formulaire.entier(request.getParameter("idClient"));
                Date date = Formulaire.date(request.getParameter("dateFacture"));
                if (idClient == null || date == null) {
                    throw new IllegalArgumentException();
                }
                List<Integer> idsBl = new ArrayList<>();
                String[] coches = request.getParameterValues("idBl");
                if (coches != null) {
                    for (String idBl : coches) {
                        idsBl.add(Integer.valueOf(idBl));
                    }
                }
                int idFacture = factureDAO.creer(idClient, date, idsBl);
                response.sendRedirect(request.getContextPath() + "/factures?action=detail&id=" + idFacture);
            } catch (IllegalArgumentException e) {
                request.setAttribute("erreur", "Client ou date invalide.");
                afficherFormulaire(request, response);
            } catch (SQLException e) {
                request.setAttribute("erreur", e.getMessage());
                afficherFormulaire(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // Étape 1 : choisir le client ; étape 2 : cocher ses BL non facturés
    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        request.setAttribute("clients", clientDAO.rechercher(null));
        request.setAttribute("aujourdhui", Formulaire.aujourdhui());
        Integer idClient = null;
        try {
            idClient = Formulaire.entier(request.getParameter("idClient"));
        } catch (NumberFormatException e) {
            // client invalide : on reste à l'étape 1
        }
        if (idClient != null) {
            request.setAttribute("idClient", idClient);
            request.setAttribute("blFacturables", livraisonDAO.listerFacturables(idClient));
        }
        request.getRequestDispatcher("/WEB-INF/vues/factures/form.jsp").forward(request, response);
    }

    private void afficherDetail(HttpServletRequest request, HttpServletResponse response, int id)
            throws ServletException, IOException, SQLException {
        request.setAttribute("facture", factureDAO.trouverParId(id));
        request.setAttribute("aujourdhui", Formulaire.aujourdhui());
        request.getRequestDispatcher("/WEB-INF/vues/factures/detail.jsp").forward(request, response);
    }
}
