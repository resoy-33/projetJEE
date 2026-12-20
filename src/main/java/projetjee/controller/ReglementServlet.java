package projetjee.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import projetjee.DAO.FactureDAO;
import projetjee.DAO.ReglementDAO;
import projetjee.model.Reglement;
import projetjee.utils.Formulaire;

/**
 * Enregistrement d'un règlement. Le formulaire se trouve sur la page détail de la facture.
 */
@WebServlet("/reglements")
public class ReglementServlet extends HttpServlet {

    private final ReglementDAO reglementDAO = new ReglementDAO();
    private final FactureDAO factureDAO = new FactureDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int idFacture = Integer.parseInt(request.getParameter("idFacture"));
        String erreur;
        try {
            Reglement r = new Reglement();
            r.setIdFacture(idFacture);
            r.setDateReglement(Formulaire.date(request.getParameter("dateReglement")));
            r.setMontant(Formulaire.decimal(request.getParameter("montant")));
            r.setModeReglement(request.getParameter("modeReglement"));
            r.setReference(request.getParameter("reference"));

            if (r.getDateReglement() == null || r.getMontant() == null || Formulaire.vide(r.getModeReglement())) {
                erreur = "La date, le montant et le mode de règlement sont obligatoires.";
            } else {
                // Le DAO refuse un montant <= 0 ou supérieur au reste à payer (transaction)
                reglementDAO.enregistrer(r);
                response.sendRedirect(request.getContextPath() + "/factures?action=detail&id=" + idFacture);
                return;
            }
        } catch (IllegalArgumentException e) {   // NumberFormatException en fait partie
            erreur = "Le montant doit être un nombre et la date valide.";
        } catch (SQLException e) {
            erreur = e.getMessage();
        }

        // Erreur : on réaffiche la facture avec le message
        try {
            request.setAttribute("erreur", erreur);
            request.setAttribute("facture", factureDAO.trouverParId(idFacture));
            request.setAttribute("aujourdhui", Formulaire.aujourdhui());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/WEB-INF/vues/factures/detail.jsp").forward(request, response);
    }
}
