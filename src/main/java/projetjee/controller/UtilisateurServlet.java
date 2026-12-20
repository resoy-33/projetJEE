package projetjee.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import projetjee.DAO.UtilisateurDAO;
import projetjee.model.Utilisateur;
import projetjee.utils.Formulaire;
import projetjee.utils.MotDePasse;

/**
 * Administration des comptes utilisateurs (rôle ADMIN, contrôlé par AuthFilter).
 * GET  : action = liste (défaut) | form
 * POST : action = enregistrer | activer | desactiver
 */
@WebServlet("/admin/utilisateurs")
public class UtilisateurServlet extends HttpServlet {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if ("form".equals(request.getParameter("action"))) {
                Integer id = Formulaire.entier(request.getParameter("id"));
                if (id != null) {
                    request.setAttribute("u", utilisateurDAO.trouverParId(id));
                }
                request.getRequestDispatcher("/WEB-INF/vues/utilisateurs/form.jsp").forward(request, response);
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
            Utilisateur connecte = (Utilisateur) request.getSession().getAttribute("utilisateur");
            if ("desactiver".equals(action) && id == connecte.getIdUtilisateur()) {
                request.setAttribute("erreur", "Vous ne pouvez pas désactiver votre propre compte.");
                afficherListe(request, response);
                return;
            }
            utilisateurDAO.changerActif(id, "activer".equals(action));
            response.sendRedirect(request.getContextPath() + "/admin/utilisateurs");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void enregistrer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        Utilisateur u = new Utilisateur();
        Integer id = Formulaire.entier(request.getParameter("id"));
        u.setIdUtilisateur(id == null ? 0 : id);
        u.setNom(request.getParameter("nom"));
        u.setPrenom(request.getParameter("prenom"));
        u.setEmail(request.getParameter("email"));
        u.setActif(request.getParameter("actif") != null);
        String[] roles = request.getParameterValues("roles");
        u.setRoles(roles == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(roles)));
        String motDePasse = request.getParameter("motDePasse");

        String erreur = null;
        if (Formulaire.vide(u.getNom()) || Formulaire.vide(u.getPrenom()) || Formulaire.vide(u.getEmail())) {
            erreur = "Le nom, le prénom et l'email sont obligatoires.";
        } else if (u.getIdUtilisateur() == 0 && Formulaire.vide(motDePasse)) {
            erreur = "Le mot de passe est obligatoire pour un nouveau compte.";
        } else if (u.getRoles().isEmpty()) {
            erreur = "Cochez au moins un rôle.";
        }

        if (erreur == null) {
            // Nouveau mot de passe : on enregistre son empreinte ; champ vide en modification : inchangé
            u.setMotDePasse(Formulaire.vide(motDePasse) ? null : MotDePasse.hacher(motDePasse));
            try {
                utilisateurDAO.enregistrer(u);
                response.sendRedirect(request.getContextPath() + "/admin/utilisateurs");
                return;
            } catch (SQLIntegrityConstraintViolationException e) {
                erreur = "Cet email est déjà utilisé.";
            }
        }
        request.setAttribute("erreur", erreur);
        request.setAttribute("u", u);
        request.getRequestDispatcher("/WEB-INF/vues/utilisateurs/form.jsp").forward(request, response);
    }

    private void afficherListe(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        List<Utilisateur> liste = utilisateurDAO.lister();
        request.setAttribute("listeUtilisateurs", liste);
        request.getRequestDispatcher("/WEB-INF/vues/utilisateurs/liste.jsp").forward(request, response);
    }
}
