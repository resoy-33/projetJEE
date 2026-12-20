<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="projetjee.model.Commande" %>
<%@ page import="projetjee.model.Facture" %>
<% String titre = "Fiche client"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>

<%-- Le bean Client est récupéré dans la requête (placé par ClientServlet) --%>
<jsp:useBean id="client" class="projetjee.model.Client" scope="request"/>
<%
    List<Commande> commandes = (List<Commande>) request.getAttribute("commandes");
    List<Facture> factures = (List<Facture>) request.getAttribute("factures");
%>

<div class="entete-page">
    <div>
        <h1><%= afficher(client.getRaisonSociale()) %></h1>
        <div class="sous-titre">
            <%= afficher(client.getAdresse()) %> · <%= afficher(client.getTelephone()) %> · <%= afficher(client.getEmail()) %>
            · Identifiant fiscal : <%= afficher(client.getIdentifiantFiscal()) %>
        </div>
    </div>
    <% if (moi.hasRole("COMMERCIAL")) { %>
        <a class="btn" href="<%= ctx %>/clients?action=form&id=<%= client.getIdClient() %>">Modifier</a>
    <% } %>
</div>

<div class="carte">
    <div class="carte-entete">Historique des commandes</div>
    <table>
        <tr><th>Numéro</th><th>Date</th><th class="nombre">Montant TTC</th><th>Statut</th></tr>
        <% for (Commande cmd : commandes) { %>
            <tr>
                <td><a href="<%= ctx %>/commandes?action=detail&id=<%= cmd.getIdCommande() %>"><%= cmd.getNumero() %></a></td>
                <td><%= cmd.getDateCommande() %></td>
                <td class="nombre"><%= cmd.getMontantTtc() %></td>
                <td><span class="badge <%= cmd.getStatut() %>"><%= cmd.getStatut() %></span></td>
            </tr>
        <% } %>
        <% if (commandes.isEmpty()) { %>
            <tr><td colspan="4" class="sous-titre">Aucune commande.</td></tr>
        <% } %>
    </table>
</div>

<div class="carte">
    <div class="carte-entete">Historique des factures</div>
    <table>
        <tr><th>Numéro</th><th>Date</th><th class="nombre">TTC</th><th class="nombre">Réglé</th><th class="nombre">Reste</th><th>Statut</th></tr>
        <% for (Facture f : factures) { %>
            <tr>
                <td><a href="<%= ctx %>/factures?action=detail&id=<%= f.getIdFacture() %>"><%= f.getNumero() %></a></td>
                <td><%= f.getDateFacture() %></td>
                <td class="nombre"><%= f.getMontantTtc() %></td>
                <td class="nombre"><%= f.getMontantRegle() %></td>
                <td class="nombre"><%= f.getResteAPayer() %></td>
                <td><span class="badge <%= f.getStatut() %>"><%= f.getStatut() %></span></td>
            </tr>
        <% } %>
        <% if (factures.isEmpty()) { %>
            <tr><td colspan="6" class="sous-titre">Aucune facture.</td></tr>
        <% } %>
    </table>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
