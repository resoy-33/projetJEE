<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="projetjee.model.LigneCommande" %>
<% String titre = "Nouveau bon de livraison"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>

<%-- La commande à livrer a été placée dans la requête par LivraisonServlet --%>
<jsp:useBean id="commande" class="projetjee.model.Commande" scope="request"/>

<div class="entete-page">
    <div>
        <h1>Nouveau bon de livraison</h1>
        <div class="sous-titre">Commande <jsp:getProperty name="commande" property="numero"/>
            · <%= afficher(commande.getNomClient()) %>
            · <span class="badge <%= commande.getStatut() %>"><%= commande.getStatut() %></span></div>
    </div>
</div>

<div class="carte">
    <form method="post" action="<%= ctx %>/livraisons">
        <input type="hidden" name="action" value="creer">
        <input type="hidden" name="idCommande" value="<%= commande.getIdCommande() %>">
        <div class="carte-corps">
            <div class="champ" style="max-width:220px">
                <label for="dateBl">Date de livraison</label>
                <input type="date" id="dateBl" name="dateBl" value="<%= request.getAttribute("aujourdhui") %>" required>
            </div>
            <p class="sous-titre">Saisissez la quantité livrée pour chaque ligne. Une quantité inférieure au reste donne une
                livraison partielle ; 0 = ligne non livrée.</p>
        </div>
        <table>
            <tr><th>Produit</th><th class="nombre">Commandé</th><th class="nombre">Déjà livré</th>
                <th class="nombre">Reste à livrer</th><th class="nombre">Quantité à livrer</th></tr>
            <% for (LigneCommande l : commande.getLignes()) { %>
                <tr>
                    <td><%= afficher(l.getDesignationProduit()) %></td>
                    <td class="nombre"><%= l.getQuantite() %></td>
                    <td class="nombre"><%= l.getQuantiteLivree() %></td>
                    <td class="nombre"><%= l.getResteALivrer() %></td>
                    <td class="nombre">
                        <%-- Un champ par ligne, nommé qte_<id de la ligne>, lu par LivraisonServlet.
                             Pas de maximum HTML : le contrôle est fait côté serveur (scénario de test 4) --%>
                        <input type="number" name="qte_<%= l.getIdLigne() %>" value="<%= l.getResteALivrer() %>"
                               min="0" style="max-width:120px">
                    </td>
                </tr>
            <% } %>
        </table>
        <div class="carte-corps actions">
            <button type="submit" class="btn btn-primaire">Enregistrer le bon de livraison</button>
            <a class="btn" href="<%= ctx %>/commandes?action=detail&id=<%= commande.getIdCommande() %>">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
