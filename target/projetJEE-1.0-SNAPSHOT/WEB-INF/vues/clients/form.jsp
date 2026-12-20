<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<% String titre = "Client"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>

<%-- Bean Client : celui placé dans la requête par ClientServlet (modification ou erreur),
     sinon jsp:useBean crée un client vide (nouveau client) --%>
<jsp:useBean id="client" class="projetjee.model.Client" scope="request"/>

<div class="entete-page">
    <h1><%= client.getIdClient() == 0 ? "Nouveau client" : "Modifier le client" %></h1>
</div>

<div class="carte"><div class="carte-corps">
    <form method="post" action="<%= ctx %>/clients">
        <input type="hidden" name="action" value="enregistrer">
        <input type="hidden" name="id" value="<%= client.getIdClient() %>">
        <div class="formulaire">
            <div class="champ">
                <label for="raisonSociale">Raison sociale ou nom *</label>
                <input type="text" id="raisonSociale" name="raisonSociale" value="<%= afficher(client.getRaisonSociale()) %>" required>
            </div>
            <div class="champ">
                <label for="identifiantFiscal">Identifiant fiscal</label>
                <input type="text" id="identifiantFiscal" name="identifiantFiscal" value="<%= afficher(client.getIdentifiantFiscal()) %>">
            </div>
            <div class="champ">
                <label for="adresse">Adresse</label>
                <input type="text" id="adresse" name="adresse" value="<%= afficher(client.getAdresse()) %>">
            </div>
            <div class="champ">
                <label for="telephone">Téléphone</label>
                <input type="text" id="telephone" name="telephone" value="<%= afficher(client.getTelephone()) %>">
            </div>
            <div class="champ">
                <label for="email">Email</label>
                <input type="email" id="email" name="email" value="<%= afficher(client.getEmail()) %>">
            </div>
        </div>
        <div class="actions">
            <button type="submit" class="btn btn-primaire">Enregistrer</button>
            <a class="btn" href="<%= ctx %>/clients">Annuler</a>
        </div>
    </form>
</div></div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
