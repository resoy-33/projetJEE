<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<% String titre = "Produit"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>

<%-- Bean Produit placé dans la requête par ProduitServlet, sinon produit vide (nouveau) --%>
<jsp:useBean id="produit" class="projetjee.model.Produit" scope="request"/>
<%
    boolean nouveau = produit.getIdProduit() == 0;
    // Un nouveau produit est actif par défaut ; un produit saisi avec erreur garde sa case
    boolean coche = (nouveau && request.getAttribute("erreur") == null) || produit.isActif();
%>

<div class="entete-page">
    <h1><%= nouveau ? "Nouveau produit" : "Modifier le produit" %></h1>
</div>

<div class="carte"><div class="carte-corps">
    <form method="post" action="<%= ctx %>/produits">
        <input type="hidden" name="id" value="<%= produit.getIdProduit() %>">
        <div class="formulaire">
            <div class="champ">
                <label for="reference">Référence *</label>
                <input type="text" id="reference" name="reference" value="<%= afficher(produit.getReference()) %>" required>
            </div>
            <div class="champ">
                <label for="designation">Désignation *</label>
                <input type="text" id="designation" name="designation" value="<%= afficher(produit.getDesignation()) %>" required>
            </div>
            <div class="champ">
                <label for="prixHt">Prix unitaire HT (DT) *</label>
                <input type="text" id="prixHt" name="prixHt" value="<%= afficher(produit.getPrixHt()) %>" required>
            </div>
            <div class="champ">
                <label for="tauxTva">Taux de TVA (%) *</label>
                <input type="text" id="tauxTva" name="tauxTva" value="<%= afficher(produit.getTauxTva()) %>" required>
            </div>
            <div class="champ">
                <label for="quantiteStock">Quantité en stock</label>
                <input type="number" id="quantiteStock" name="quantiteStock" value="<%= produit.getQuantiteStock() %>" min="0">
            </div>
            <div class="champ">
                <label><input type="checkbox" name="actif" <%= coche ? "checked" : "" %>> Produit actif</label>
            </div>
        </div>
        <div class="actions">
            <button type="submit" class="btn btn-primaire">Enregistrer</button>
            <a class="btn" href="<%= ctx %>/produits">Annuler</a>
        </div>
    </form>
</div></div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
