package projetjee.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import projetjee.DAO.ClientDAO;
import projetjee.DAO.CommandeDAO;
import projetjee.DAO.FactureDAO;
import projetjee.DAO.LivraisonDAO;
import projetjee.DAO.ProduitDAO;
import projetjee.model.Commande;
import projetjee.model.Utilisateur;
import projetjee.utils.Formulaire;

/**
 * Gestion des commandes.
 * GET  : action = liste (défaut) | form | detail
 * POST : action = creer | ajouterLigne | supprimerLigne | valider | annuler
 */
@WebServlet("/commandes")
public class CommandeServlet extends HttpServlet {

    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final ProduitDAO produitDAO = new ProduitDAO();
    private final LivraisonDAO livraisonDAO = new LivraisonDAO();
    private final FactureDAO factureDAO = new FactureDAO();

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
            if ("creer".equals(action)) {
                creer(request, response);
                return;
            }

            int id = Integer.parseInt(request.getParameter("id"));
            Commande commande = commandeDAO.trouverParId(id);
            String erreur = null;

            if ("ajouterLigne".equals(action)) {
                erreur = ajouterLigne(request, commande);

            } else if ("supprimerLigne".equals(action)) {
                if (!"BROUILLON".equals(commande.getStatut())) {
                    erreur = "On ne peut modifier que les commandes en brouillon.";
                } else {
                    commandeDAO.supprimerLigne(Integer.parseInt(request.getParameter("idLigne")), id);
                }

            } else if ("valider".equals(action)) {
                // Règle : une commande doit contenir au moins une ligne pour être validée
                if (!"BROUILLON".equals(commande.getStatut())) {
                    erreur = "Seule une commande en brouillon peut être validée.";
                } else if (commande.getLignes().isEmpty()) {
                    erreur = "Ajoutez au moins une ligne avant de valider la commande.";
                } else {
                    commandeDAO.changerStatut(id, "VALIDEE");
                }

            } else if ("annuler".equals(action)) {
                // Règle : pas d'annulation si une partie a déjà été livrée
                boolean annulable = "BROUILLON".equals(commande.getStatut()) || "VALIDEE".equals(commande.getStatut());
                if (!annulable || commande.isDejaLivree()) {
                    erreur = "Une commande déjà livrée (même partiellement) ne peut pas être annulée.";
                } else {
                    commandeDAO.changerStatut(id, "ANNULEE");
                }
            }

            if (erreur != null) {
                request.setAttribute("erreur", erreur);
                afficherDetail(request, response, id);
            } else {
                response.sendRedirect(request.getContextPath() + "/commandes?action=detail&id=" + id);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void creer(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        String erreur = null;
        try {
            Integer idClient = Formulaire.entier(request.getParameter("idClient"));
            Date date = Formulaire.date(request.getParameter("dateCommande"));
            if (idClient == null || date == null) {
                erreur = "Choisissez un client et une date.";
            } else {
                Commande c = new Commande();
                c.setIdClient(idClient);
                c.setDateCommande(date);
                Utilisateur u = (Utilisateur) request.getSession().getAttribute("utilisateur");
                c.setIdUtilisateur(u.getIdUtilisateur());
                int id = commandeDAO.creer(c);
                response.sendRedirect(request.getContextPath() + "/commandes?action=detail&id=" + id);
                return;
            }
        } catch (IllegalArgumentException e) {   // NumberFormatException en fait partie
            erreur = "Client ou date invalide.";
        }
        request.setAttribute("erreur", erreur);
        afficherFormulaire(request, response);
    }

    // Retourne un message d'erreur, ou null si la ligne a été ajoutée
    private String ajouterLigne(HttpServletRequest request, Commande commande) throws SQLException {
        if (!"BROUILLON".equals(commande.getStatut())) {
            return "On ne peut ajouter des lignes qu'à une commande en brouillon.";
        }
        try {
            Integer idProduit = Formulaire.entier(request.getParameter("idProduit"));
            Integer quantite = Formulaire.entier(request.getParameter("quantite"));
            if (idProduit == null || quantite == null) {
                return "Choisissez un produit et une quantité.";
            }
            if (quantite <= 0) {
                return "La quantité doit être strictement positive.";
            }
            commandeDAO.ajouterLigne(commande.getIdCommande(), idProduit, quantite);
            return null;
        } catch (NumberFormatException e) {
            return "La quantité doit être un nombre entier.";
        }
    }

    private void afficherListe(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        Integer idClient = null;
        Date date = null;
        try {
            idClient = Formulaire.entier(request.getParameter("idClient"));
            date = Formulaire.date(request.getParameter("date"));
        } catch (IllegalArgumentException e) {
            request.setAttribute("erreur", "Critères de recherche invalides.");
        }
        request.setAttribute("listeCommandes", commandeDAO.rechercher(idClient, date, request.getParameter("statut")));
        request.setAttribute("clients", clientDAO.rechercher(null));
        request.getRequestDispatcher("/WEB-INF/vues/commandes/liste.jsp").forward(request, response);
    }

    private void afficherFormulaire(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        request.setAttribute("clients", clientDAO.listerActifs());
        request.setAttribute("aujourdhui", Formulaire.aujourdhui());
        request.getRequestDispatcher("/WEB-INF/vues/commandes/form.jsp").forward(request, response);
    }

    // Détail : la commande, ses lignes, et les documents liés (BL, factures)
    private void afficherDetail(HttpServletRequest request, HttpServletResponse response, int id)
            throws ServletException, IOException, SQLException {
        request.setAttribute("commande", commandeDAO.trouverParId(id));
        request.setAttribute("produits", produitDAO.listerActifs());
        request.setAttribute("livraisons", livraisonDAO.listerParCommande(id));
        request.setAttribute("factures", factureDAO.listerParCommande(id));
        request.getRequestDispatcher("/WEB-INF/vues/commandes/detail.jsp").forward(request, response);
    }
}
