package projetjee.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import projetjee.DAO.ClientDAO;
import projetjee.DAO.CommandeDAO;
import projetjee.DAO.FactureDAO;
import projetjee.model.Client;
import projetjee.utils.Formulaire;

/**
 * Gestion des clients.
 * GET  : action = liste (défaut) | form | detail
 * POST : action = enregistrer | activer | desactiver | supprimer
 */
@WebServlet("/clients")
public class ClientServlet extends HttpServlet {

    private final ClientDAO clientDAO = new ClientDAO();
    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final FactureDAO factureDAO = new FactureDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("form".equals(action)) {
                Integer id = Formulaire.entier(request.getParameter("id"));
                if (id != null) {
                    request.setAttribute("client", clientDAO.trouverParId(id));
                }
                request.getRequestDispatcher("/WEB-INF/vues/clients/form.jsp").forward(request, response);

            } else if ("detail".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                request.setAttribute("client", clientDAO.trouverParId(id));
                request.setAttribute("commandes", commandeDAO.rechercher(id, null, null));
                request.setAttribute("factures", factureDAO.rechercher(null, id, null));
                request.getRequestDispatcher("/WEB-INF/vues/clients/detail.jsp").forward(request, response);

            } else {
                afficherListe(request, response);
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
            if ("enregistrer".equals(action)) {
                enregistrer(request, response);
                return;
            }

            int id = Integer.parseInt(request.getParameter("id"));
            if ("activer".equals(action)) {
                clientDAO.changerActif(id, true);
            } else if ("desactiver".equals(action)) {
                clientDAO.changerActif(id, false);
            } else if ("supprimer".equals(action)) {
                try {
                    clientDAO.supprimer(id);
                } catch (SQLIntegrityConstraintViolationException e) {
                    // La clé étrangère protège l'historique commercial
                    request.setAttribute("erreur", "Ce client a des commandes ou des factures : "
                            + "il ne peut pas être supprimé. Désactivez-le à la place.");
                    afficherListe(request, response);
                    return;
                }
            }
            response.sendRedirect(request.getContextPath() + "/clients");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void enregistrer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        // Le bean est rempli avec les valeurs saisies (pour les réafficher en cas d'erreur)
        Client c = new Client();
        Integer id = Formulaire.entier(request.getParameter("id"));
        c.setIdClient(id == null ? 0 : id);
        c.setRaisonSociale(request.getParameter("raisonSociale"));
        c.setAdresse(request.getParameter("adresse"));
        c.setTelephone(request.getParameter("telephone"));
        c.setEmail(request.getParameter("email"));
        c.setIdentifiantFiscal(request.getParameter("identifiantFiscal"));

        // Validation (TP2, Partie 4)
        String erreur = null;
        if (Formulaire.vide(c.getRaisonSociale())) {
            erreur = "La raison sociale ou le nom est obligatoire.";
        } else if (!Formulaire.vide(c.getEmail()) && !c.getEmail().contains("@")) {
            erreur = "L'email n'est pas valide.";
        }
        if (erreur != null) {
            request.setAttribute("erreur", erreur);
            request.setAttribute("client", c);
            request.getRequestDispatcher("/WEB-INF/vues/clients/form.jsp").forward(request, response);
            return;
        }

        c.setRaisonSociale(c.getRaisonSociale().trim());
        clientDAO.enregistrer(c);
        response.sendRedirect(request.getContextPath() + "/clients");
    }

    private void afficherListe(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        request.setAttribute("listeClients", clientDAO.rechercher(request.getParameter("recherche")));
        request.getRequestDispatcher("/WEB-INF/vues/clients/liste.jsp").forward(request, response);
    }
}
