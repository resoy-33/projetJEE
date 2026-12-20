<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="projetjee.model.Client" %>
<% String titre = "Clients"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>
<%
    List<Client> listeClients = (List<Client>) request.getAttribute("listeClients");
    boolean commercial = moi.hasRole("COMMERCIAL");
%>

<div class="entete-page">
    <h1>Clients</h1>
    <% if (commercial) { %>
        <a class="btn btn-primaire" href="<%= ctx %>/clients?action=form">Nouveau client</a>
    <% } %>
</div>

<div class="carte"><div class="carte-corps">
    <form method="get" action="<%= ctx %>/clients" class="ligne-filtres">
        <div class="champ">
            <label for="recherche">Rechercher</label>
            <input type="text" id="recherche" name="recherche" value="<%= afficher(request.getParameter("recherche")) %>"
                   placeholder="Nom, email ou identifiant fiscal">
        </div>
        <button type="submit" class="btn">Rechercher</button>
    </form>
</div></div>

<div class="carte">
    <table>
        <tr><th>Raison sociale / nom</th><th>Téléphone</th><th>Email</th><th>Identifiant fiscal</th><th>État</th><th></th></tr>
        <% for (Client cl : listeClients) { %>
            <tr>
                <td><a href="<%= ctx %>/clients?action=detail&id=<%= cl.getIdClient() %>"><%= afficher(cl.getRaisonSociale()) %></a></td>
                <td><%= afficher(cl.getTelephone()) %></td>
                <td><%= afficher(cl.getEmail()) %></td>
                <td><%= afficher(cl.getIdentifiantFiscal()) %></td>
                <td>
                    <% if (cl.isActif()) { %>
                        <span class="badge actif">Actif</span>
                    <% } else { %>
                        <span class="badge inactif">Inactif</span>
                    <% } %>
                </td>
                <td>
                    <% if (commercial) { %>
                        <a class="btn btn-petit" href="<%= ctx %>/clients?action=form&id=<%= cl.getIdClient() %>">Modifier</a>
                        <form class="en-ligne" method="post" action="<%= ctx %>/clients">
                            <input type="hidden" name="id" value="<%= cl.getIdClient() %>">
                            <input type="hidden" name="action" value="<%= cl.isActif() ? "desactiver" : "activer" %>">
                            <button class="btn btn-petit" type="submit"><%= cl.isActif() ? "Désactiver" : "Activer" %></button>
                        </form>
                        <form class="en-ligne" method="post" action="<%= ctx %>/clients"
                              onsubmit="return confirm('Supprimer ce client ?');">
                            <input type="hidden" name="id" value="<%= cl.getIdClient() %>">
                            <input type="hidden" name="action" value="supprimer">
                            <button class="btn btn-petit btn-danger" type="submit">Supprimer</button>
                        </form>
                    <% } %>
                </td>
            </tr>
        <% } %>
        <% if (listeClients.isEmpty()) { %>
            <tr><td colspan="6" class="sous-titre">Aucun client trouvé.</td></tr>
        <% } %>
    </table>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
