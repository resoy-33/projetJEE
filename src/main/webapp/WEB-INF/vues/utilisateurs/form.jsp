<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<% String titre = "Utilisateur"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>

<%-- Bean Utilisateur placé dans la requête par UtilisateurServlet (attribut "u"),
     sinon jsp:useBean crée un utilisateur vide (nouveau compte) --%>
<jsp:useBean id="u" class="projetjee.model.Utilisateur" scope="request"/>
<%
    boolean nouveau = u.getIdUtilisateur() == 0;
    boolean coche = (nouveau && request.getAttribute("erreur") == null) || u.isActif();
    String[] tousLesRoles = {"ADMIN", "COMMERCIAL", "MAGASINIER", "COMPTABLE"};
%>

<div class="entete-page">
    <h1><%= nouveau ? "Nouvel utilisateur" : "Modifier l'utilisateur" %></h1>
</div>

<div class="carte"><div class="carte-corps">
    <form method="post" action="<%= ctx %>/admin/utilisateurs">
        <input type="hidden" name="action" value="enregistrer">
        <input type="hidden" name="id" value="<%= u.getIdUtilisateur() %>">
        <div class="formulaire">
            <div class="champ">
                <label for="nom">Nom *</label>
                <input type="text" id="nom" name="nom" value="<%= afficher(u.getNom()) %>" required>
            </div>
            <div class="champ">
                <label for="prenom">Prénom *</label>
                <input type="text" id="prenom" name="prenom" value="<%= afficher(u.getPrenom()) %>" required>
            </div>
            <div class="champ">
                <label for="email">Email *</label>
                <input type="email" id="email" name="email" value="<%= afficher(u.getEmail()) %>" required>
            </div>
            <div class="champ">
                <label for="motDePasse">Mot de passe <%= nouveau ? "*" : "(vide = inchangé)" %></label>
                <input type="password" id="motDePasse" name="motDePasse">
            </div>
        </div>
        <div class="champ" style="margin-top:16px">
            <label>Rôles *</label>
            <% for (String r : tousLesRoles) { %>
                <label style="display:inline-block; margin-right:16px; font-weight:400">
                    <input type="checkbox" name="roles" value="<%= r %>" <%= u.getRoles().contains(r) ? "checked" : "" %>> <%= r %>
                </label>
            <% } %>
        </div>
        <div class="champ">
            <label style="font-weight:400"><input type="checkbox" name="actif" <%= coche ? "checked" : "" %>> Compte actif</label>
        </div>
        <div class="actions">
            <button type="submit" class="btn btn-primaire">Enregistrer</button>
            <a class="btn" href="<%= ctx %>/admin/utilisateurs">Annuler</a>
        </div>
    </form>
</div></div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
