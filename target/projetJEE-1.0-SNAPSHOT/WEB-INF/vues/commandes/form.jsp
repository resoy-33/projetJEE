<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="projetjee.model.Client" %>
<% String titre = "Nouvelle commande"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>
<%
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    String idClientChoisi = request.getParameter("idClient");
%>

<div class="entete-page">
    <h1>Nouvelle commande</h1>
</div>

<div class="carte"><div class="carte-corps">
    <p class="sous-titre">La commande est créée en brouillon ; vous ajouterez ensuite les lignes sur sa fiche.</p>
    <form method="post" action="<%= ctx %>/commandes">
        <input type="hidden" name="action" value="creer">
        <div class="formulaire">
            <div class="champ">
                <label for="idClient">Client *</label>
                <select id="idClient" name="idClient" required>
                    <option value="">Choisir un client</option>
                    <% for (Client cl : clients) {
                           String id = String.valueOf(cl.getIdClient()); %>
                        <option value="<%= id %>" <%= id.equals(idClientChoisi) ? "selected" : "" %>><%= afficher(cl.getRaisonSociale()) %></option>
                    <% } %>
                </select>
            </div>
            <div class="champ">
                <label for="dateCommande">Date *</label>
                <input type="date" id="dateCommande" name="dateCommande" value="<%= request.getAttribute("aujourdhui") %>" required>
            </div>
        </div>
        <div class="actions">
            <button type="submit" class="btn btn-primaire">Créer la commande</button>
            <a class="btn" href="<%= ctx %>/commandes">Annuler</a>
        </div>
    </form>
</div></div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
