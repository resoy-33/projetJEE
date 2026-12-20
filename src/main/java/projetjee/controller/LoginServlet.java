package projetjee.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import projetjee.DAO.UtilisateurDAO;
import projetjee.model.Utilisateur;
import projetjee.utils.Formulaire;
import projetjee.utils.MotDePasse;

/**
 * Connexion : GET affiche le formulaire, POST vérifie l'email et le mot de passe.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/vues/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String motDePasse = request.getParameter("motDePasse");

        if (Formulaire.vide(email) || Formulaire.vide(motDePasse)) {
            request.setAttribute("erreur", "Saisissez l'email et le mot de passe.");
            doGet(request, response);
            return;
        }

        try {
            Utilisateur u = utilisateurDAO.authentifier(email.trim(), MotDePasse.hacher(motDePasse));
            if (u == null) {
                request.setAttribute("erreur", "Email ou mot de passe incorrect.");
                doGet(request, response);
                return;
            }
            // L'utilisateur est gardé en session pendant toute la navigation
            request.getSession().setAttribute("utilisateur", u);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
