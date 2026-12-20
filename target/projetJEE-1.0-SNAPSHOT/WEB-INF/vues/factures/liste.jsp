<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="projetjee.model.Client" %>
<%@ page import="projetjee.model.Facture" %>
<% String titre = "Factures"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>
<%
    List<Facture> listeFactures = (List<Facture>) request.getAttribute("listeFactures");
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    String idClientChoisi = request.getParameter("idClient");
    String statutChoisi = request.getParameter("statut");
    String[] statuts = {"NON_REGLEE", "PARTIELLEMENT_REGLEE", "REGLEE", "ANNULEE"};
%>

<div class="entete-page">
    <h1>Factures</h1>
    <% if (moi.hasRole("COMPTABLE")) { %>
        <a class="btn btn-primaire" href="<%= ctx %>/factures?action=form">Nouvelle facture</a>
    <% } %>
</div>

<%-- Recherche par numéro, client ou statut de règlement --%>
<div class="carte"><div class="carte-corps">
    <form method="get" action="<%= ctx %>/factures" class="ligne-filtres">
        <div class="champ">
            <label for="numero">Numéro</label>
            <input type="text" id="numero" name="numero" value="<%= afficher(request.getParameter("numero")) %>" placeholder="FAC-00001">
        </div>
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
        <tr><th>Numéro</th><th>Date</th><th>Client</th><th class="nombre">TTC</th><th class="nombre">Réglé</th>
            <th class="nombre">Reste à payer</th><th>Statut</th></tr>
        <% for (Facture f : listeFactures) { %>
            <tr>
                <td><a href="<%= ctx %>/factures?action=detail&id=<%= f.getIdFacture() %>"><%= f.getNumero() %></a></td>
                <td><%= f.getDateFacture() %></td>
                <td><%= afficher(f.getNomClient()) %></td>
                <td class="nombre"><%= f.getMontantTtc() %></td>
                <td class="nombre"><%= f.getMontantRegle() %></td>
                <td class="nombre"><%= f.getResteAPayer() %></td>
                <td><span class="badge <%= f.getStatut() %>"><%= f.getStatut() %></span></td>
            </tr>
        <% } %>
        <% if (listeFactures.isEmpty()) { %>
            <tr><td colspan="7" class="sous-titre">Aucune facture trouvée.</td></tr>
        <% } %>
    </table>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
