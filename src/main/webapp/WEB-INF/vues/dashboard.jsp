<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="projetjee.model.Commande" %>
<%@ page import="projetjee.model.Facture" %>
<% String titre = "Tableau de bord"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>

<%-- Le bean Statistiques a été placé dans la requête par DashboardServlet (chapitre IV) --%>
<jsp:useBean id="stats" class="projetjee.model.Statistiques" scope="request"/>
<%
    List<Commande> aLivrer = (List<Commande>) request.getAttribute("aLivrer");
    List<Facture> nonReglees = (List<Facture>) request.getAttribute("nonReglees");
    // On ajoute les factures partiellement réglées à la même liste
    nonReglees.addAll((List<Facture>) request.getAttribute("partiellementReglees"));
%>

<div class="entete-page">
    <h1>Tableau de bord</h1>
</div>

<div class="grille">
    <div class="carte indicateur"><div class="carte-corps">
        <div class="libelle">Commandes</div>
        <div class="valeur"><jsp:getProperty name="stats" property="nbCommandes"/></div>
    </div></div>
    <div class="carte indicateur"><div class="carte-corps">
        <div class="libelle">Montant des ventes (TTC facturé)</div>
        <div class="valeur"><jsp:getProperty name="stats" property="montantVentes"/> DT</div>
    </div></div>
    <div class="carte indicateur"><div class="carte-corps">
        <div class="libelle">Factures non soldées</div>
        <div class="valeur"><jsp:getProperty name="stats" property="nbFacturesNonReglees"/></div>
        <div class="sous-titre">Reste dû : <jsp:getProperty name="stats" property="montantNonRegle"/> DT</div>
    </div></div>
    <div class="carte indicateur"><div class="carte-corps">
        <div class="libelle">Règlements enregistrés</div>
        <div class="valeur"><jsp:getProperty name="stats" property="nbReglements"/></div>
        <div class="sous-titre">Total : <jsp:getProperty name="stats" property="montantReglements"/> DT</div>
    </div></div>
</div>

<div class="carte">
    <div class="carte-entete">Commandes à livrer</div>
    <table>
        <tr><th>Numéro</th><th>Date</th><th>Client</th><th>Statut</th><th></th></tr>
        <% for (Commande c : aLivrer) { %>
            <tr>
                <td><%= c.getNumero() %></td>
                <td><%= c.getDateCommande() %></td>
                <td><%= afficher(c.getNomClient()) %></td>
                <td><span class="badge <%= c.getStatut() %>"><%= c.getStatut() %></span></td>
                <td><a href="<%= ctx %>/commandes?action=detail&id=<%= c.getIdCommande() %>">Voir</a></td>
            </tr>
        <% } %>
        <% if (aLivrer.isEmpty()) { %>
            <tr><td colspan="5" class="sous-titre">Aucune commande à livrer.</td></tr>
        <% } %>
    </table>
</div>

<div class="carte">
    <div class="carte-entete">Factures non soldées</div>
    <table>
        <tr><th>Numéro</th><th>Client</th><th class="nombre">TTC</th><th class="nombre">Reste à payer</th><th>Statut</th><th></th></tr>
        <% for (Facture f : nonReglees) { %>
            <tr>
                <td><%= f.getNumero() %></td>
                <td><%= afficher(f.getNomClient()) %></td>
                <td class="nombre"><%= f.getMontantTtc() %></td>
                <td class="nombre"><%= f.getResteAPayer() %></td>
                <td><span class="badge <%= f.getStatut() %>"><%= f.getStatut() %></span></td>
                <td><a href="<%= ctx %>/factures?action=detail&id=<%= f.getIdFacture() %>">Voir</a></td>
            </tr>
        <% } %>
        <% if (nonReglees.isEmpty()) { %>
            <tr><td colspan="6" class="sous-titre">Toutes les factures sont réglées.</td></tr>
        <% } %>
    </table>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
