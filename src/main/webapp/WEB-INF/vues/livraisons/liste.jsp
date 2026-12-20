<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="projetjee.model.BonLivraison" %>
<%@ page import="projetjee.model.Commande" %>
<% String titre = "Livraisons"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>
<%
    List<Commande> aPreparer = (List<Commande>) request.getAttribute("aPreparer");
    List<BonLivraison> livraisons = (List<BonLivraison>) request.getAttribute("livraisons");
%>

<div class="entete-page">
    <h1>Livraisons</h1>
</div>

<div class="carte">
    <div class="carte-entete">Commandes à préparer</div>
    <table>
        <tr><th>Commande</th><th>Date</th><th>Client</th><th>Statut</th><th></th></tr>
        <% for (Commande cmd : aPreparer) { %>
            <tr>
                <td><a href="<%= ctx %>/commandes?action=detail&id=<%= cmd.getIdCommande() %>"><%= cmd.getNumero() %></a></td>
                <td><%= cmd.getDateCommande() %></td>
                <td><%= afficher(cmd.getNomClient()) %></td>
                <td><span class="badge <%= cmd.getStatut() %>"><%= cmd.getStatut() %></span></td>
                <td>
                    <% if (moi.hasRole("MAGASINIER")) { %>
                        <a class="btn btn-petit btn-primaire" href="<%= ctx %>/livraisons?action=form&idCommande=<%= cmd.getIdCommande() %>">Livrer</a>
                    <% } %>
                </td>
            </tr>
        <% } %>
        <% if (aPreparer.isEmpty()) { %>
            <tr><td colspan="5" class="sous-titre">Aucune commande à préparer.</td></tr>
        <% } %>
    </table>
</div>

<div class="carte">
    <div class="carte-entete">Tous les bons de livraison</div>
    <table>
        <tr><th>Numéro</th><th>Date</th><th>Commande</th><th>Client</th><th>Statut</th></tr>
        <% for (BonLivraison bl : livraisons) { %>
            <tr>
                <td><a href="<%= ctx %>/livraisons?action=detail&id=<%= bl.getIdBl() %>"><%= bl.getNumero() %></a></td>
                <td><%= bl.getDateBl() %></td>
                <td><a href="<%= ctx %>/commandes?action=detail&id=<%= bl.getIdCommande() %>"><%= bl.getNumeroCommande() %></a></td>
                <td><%= afficher(bl.getNomClient()) %></td>
                <td><span class="badge <%= bl.getStatut() %>"><%= bl.getStatut() %></span></td>
            </tr>
        <% } %>
        <% if (livraisons.isEmpty()) { %>
            <tr><td colspan="5" class="sous-titre">Aucun bon de livraison.</td></tr>
        <% } %>
    </table>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
