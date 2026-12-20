<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%
    String erreur = (String) request.getAttribute("erreur");
    String email = request.getParameter("email");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Connexion - Gestion des ventes</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
<div class="connexion">
    <h1>Gestion des ventes</h1>
    <div class="carte">
        <div class="carte-corps">
            <% if (erreur != null) { %>
                <div class="alerte alerte-erreur"><%= erreur %></div>
            <% } %>
            <form method="post" action="<%= request.getContextPath() %>/login">
                <div class="champ">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email"
                           value="<%= email == null ? "" : email.replace("\"", "&quot;") %>" required>
                </div>
                <div class="champ">
                    <label for="motDePasse">Mot de passe</label>
                    <input type="password" id="motDePasse" name="motDePasse" required>
                </div>
                <button type="submit" class="btn btn-primaire">Se connecter</button>
            </form>
        </div>
    </div>
</div>
</body>
</html>
