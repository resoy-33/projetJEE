<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<% String titre = "Utilisateurs"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>
<%
    List<Utilisateur> listeUtilisateurs = (List<Utilisateur>) request.getAttribute("listeUtilisateurs");
%>

<div class="entete-page">
    <h1>Utilisateurs et rôles</h1>
    <a class="btn btn-primaire" href="<%= ctx %>/admin/utilisateurs?action=form">Nouvel utilisateur</a>
</div>

<div class="carte">
    <table>
        <tr><th>Nom</th><th>Email</th><th>Rôles</th><th>État</th><th></th></tr>
        <% for (Utilisateur u : listeUtilisateurs) { %>
            <tr>
                <td><%= afficher(u.getNomComplet()) %></td>
                <td><%= afficher(u.getEmail()) %></td>
                <td>
                    <% for (String r : u.getRoles()) { %>
                        <span class="badge"><%= r %></span>
                    <% } %>
                </td>
                <td>
                    <% if (u.isActif()) { %>
                        <span class="badge actif">Actif</span>
                    <% } else { %>
                        <span class="badge inactif">Inactif</span>
                    <% } %>
                </td>
                <td>
                    <a class="btn btn-petit" href="<%= ctx %>/admin/utilisateurs?action=form&id=<%= u.getIdUtilisateur() %>">Modifier</a>
                    <form class="en-ligne" method="post" action="<%= ctx %>/admin/utilisateurs">
                        <input type="hidden" name="id" value="<%= u.getIdUtilisateur() %>">
                        <input type="hidden" name="action" value="<%= u.isActif() ? "desactiver" : "activer" %>">
                        <button class="btn btn-petit" type="submit"><%= u.isActif() ? "Désactiver" : "Activer" %></button>
                    </form>
                </td>
            </tr>
        <% } %>
    </table>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
