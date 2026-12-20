<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="projetjee.model.Client" %>
<%@ page import="projetjee.model.Commande" %>
<% String titre = "Commandes"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>
<%
    List<Commande> listeCommandes = (List<Commande>) request.getAttribute("listeCommandes");
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    // Critères saisis, pour les réafficher dans le formulaire de recherche
    String idClientChoisi = request.getParameter("idClient");
    String statutChoisi = request.getParameter("statut");
    String[] statuts = {"BROUILLON", "VALIDEE", "PARTIELLEMENT_LIVREE", "LIVREE", "ANNULEE"};
%>

<div class="entete-page">
    <h1>Commandes</h1>
    <% if (moi.hasRole("COMMERCIAL")) { %>
        <a class="btn btn-primaire" href="<%= ctx %>/commandes?action=form">Nouvelle commande</a>
    <% } %>
</div>

<%-- Recherche par client, date ou statut --%>
<div class="carte"><div class="carte-corps">
    <form method="get" action="<%= ctx %>/commandes" class="ligne-filtres">
        <div class="champ">
            <label for="idClient">Client</label>
            <select id="idClient" name="idClient">
                <option value="">Tous</option>
                <% for (Client cl : clients) {
                       String id = String.valueOf(cl.getIdClient()); %>
                    <option value="<%= id %>" <%= id.equals(idClientChoisi) ? "selected" : "" %>><%= afficher(cl.getRaisonSociale()) %></option>
                <% } %>
            </select>
        </div>
        <div class="champ">
            <label for="date">Date</label>
            <input type="date" id="date" name="date" value="<%= afficher(request.getParameter("date")) %>">
        </div>
        <div class="champ">
            <label for="statut">Statut</label>
            <select id="statut" name="statut">
                <option value="">Tous</option>
                <% for (String s : statuts) { %>
                    <option value="<%= s %>" <%= s.equals(statutChoisi) ? "selected" : "" %>><%= s %></option>
                <% } %>
            </select>
        </div>
        <button type="submit" class="btn">Rechercher</button>
    </form>
</div></div>

<div class="carte">
    <table>
        <tr><th>Numéro</th><th>Date</th><th>Client</th><th class="nombre">Montant TTC</th><th>Statut</th></tr>
        <% for (Commande cmd : listeCommandes) { %>
            <tr>
                <td><a href="<%= ctx %>/commandes?action=detail&id=<%= cmd.getIdCommande() %>"><%= cmd.getNumero() %></a></td>
                <td><%= cmd.getDateCommande() %></td>
                <td><%= afficher(cmd.getNomClient()) %></td>
                <td class="nombre"><%= cmd.getMontantTtc() %></td>
                <td><span class="badge <%= cmd.getStatut() %>"><%= cmd.getStatut() %></span></td>
            </tr>
        <% } %>
        <% if (listeCommandes.isEmpty()) { %>
            <tr><td colspan="5" class="sous-titre">Aucune commande trouvée.</td></tr>
        <% } %>
    </table>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
