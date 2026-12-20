package projetjee.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import projetjee.model.Utilisateur;

/**
 * Filtre exécuté AVANT chaque Servlet :
 * 1. encodage UTF-8 des paramètres,
 * 2. utilisateur connecté (sinon page de connexion),
 * 3. rôle suffisant pour les actions d'écriture (sinon erreur 403).
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        request.setCharacterEncoding("UTF-8");

        String chemin = request.getServletPath();

        // Pages publiques : connexion et feuille de style
        if (chemin.equals("/login") || chemin.startsWith("/css/")) {
            chain.doFilter(request, response);
            return;
        }

        // Utilisateur connecté ?
        HttpSession session = request.getSession(false);
        Utilisateur utilisateur = (session == null) ? null : (Utilisateur) session.getAttribute("utilisateur");
        if (utilisateur == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Rôle suffisant ?
        boolean ecriture = request.getMethod().equals("POST") || "form".equals(request.getParameter("action"));
        String role = roleNecessaire(chemin, ecriture);
        if (role != null && !utilisateur.hasRole(role)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès refusé : rôle " + role + " nécessaire.");
            return;
        }

        chain.doFilter(request, response);
    }

    /**
     * Rôle nécessaire selon le module. La consultation (GET) est ouverte à tous les connectés,
     * sauf l'administration. ADMIN a tous les droits (voir Utilisateur.hasRole).
     */
    private String roleNecessaire(String chemin, boolean ecriture) {
        if (chemin.startsWith("/admin")) {
            return "ADMIN";
        }
        if (!ecriture) {
            return null;
        }
        if (chemin.startsWith("/clients") || chemin.startsWith("/commandes")) {
            return "COMMERCIAL";
        }
        if (chemin.startsWith("/produits") || chemin.startsWith("/livraisons")) {
            return "MAGASINIER";
        }
        if (chemin.startsWith("/factures") || chemin.startsWith("/reglements")) {
            return "COMPTABLE";
        }
        return null;
    }
}
