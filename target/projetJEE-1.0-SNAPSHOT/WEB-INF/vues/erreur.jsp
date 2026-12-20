<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<% String titre = "Erreur"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>
<%
    // Code d'erreur HTTP transmis par Tomcat (403, 404 ou 500)
    Integer code = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
    String message = (String) request.getAttribute("jakarta.servlet.error.message");
%>
<div class="carte">
    <div class="carte-corps">
        <% if (code != null && code == 403) { %>
            <h1>Accès refusé</h1>
            <p>Votre rôle ne permet pas d'utiliser cette fonction.</p>
        <% } else if (code != null && code == 404) { %>
            <h1>Page introuvable</h1>
        <% } else { %>
            <h1>Une erreur est survenue</h1>
            <p class="sous-titre"><%= afficher(message) %></p>
        <% } %>
        <a class="btn" href="<%= ctx %>/dashboard">Retour au tableau de bord</a>
    </div>
</div>
<%@ include file="/WEB-INF/vues/footer.jsp" %>
