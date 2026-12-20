package projetjee.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import projetjee.DAO.CommandeDAO;
import projetjee.DAO.FactureDAO;
import projetjee.DAO.StatistiquesDAO;

/**
 * Tableau de bord : indicateurs, commandes à livrer et factures non soldées.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final StatistiquesDAO statistiquesDAO = new StatistiquesDAO();
    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final FactureDAO factureDAO = new FactureDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("stats", statistiquesDAO.calculer());
            request.setAttribute("aLivrer", commandeDAO.listerAPreparer());
            request.setAttribute("nonReglees", factureDAO.rechercher(null, null, "NON_REGLEE"));
            request.setAttribute("partiellementReglees", factureDAO.rechercher(null, null, "PARTIELLEMENT_REGLEE"));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/WEB-INF/vues/dashboard.jsp").forward(request, response);
    }
}
