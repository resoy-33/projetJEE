<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="projetjee.model.LigneBL" %>
<% String titre = "Bon de livraison"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>

<%-- Le bon de livraison a été placé dans la requête par LivraisonServlet --%>
<jsp:useBean id="bl" class="projetjee.model.BonLivraison" scope="request"/>

<div class="entete-page">
    <div>
        <h1>Bon de livraison <jsp:getProperty name="bl" property="numero"/>
            <span class="badge <%= bl.getStatut() %>"><%= bl.getStatut() %></span></h1>
        <div class="sous-titre">
            Date : <jsp:getProperty name="bl" property="dateBl"/>
            · Commande : <a href="<%= ctx %>/commandes?action=detail&id=<%= bl.getIdCommande() %>"><%= bl.getNumeroCommande() %></a>
            · Client : <%= afficher(bl.getNomClient()) %>
        </div>
    </div>
    <% if (moi.hasRole("MAGASINIER") && "EMIS".equals(bl.getStatut())) { %>
        <form class="en-ligne" method="post" action="<%= ctx %>/livraisons"
              onsubmit="return confirm('Annuler ce bon de livraison ? Le stock sera restitué.');">
            <input type="hidden" name="id" value="<%= bl.getIdBl() %>">
            <input type="hidden" name="action" value="annuler">
            <button class="btn btn-danger" type="submit">Annuler le BL</button>
        </form>
    <% } %>
</div>

<div class="carte">
    <div class="carte-entete">Lignes livrées</div>
    <table>
        <tr><th>Produit</th><th class="nombre">Quantité livrée</th><th class="nombre">Prix HT</th><th class="nombre">TVA %</th></tr>
        <% for (LigneBL l : bl.getLignes()) { %>
            <tr>
                <td><%= afficher(l.getDesignationProduit()) %></td>
                <td class="nombre"><%= l.getQuantiteLivree() %></td>
                <td class="nombre"><%= l.getPrixUnitaireHt() %></td>
                <td class="nombre"><%= l.getTauxTva() %></td>
            </tr>
        <% } %>
    </table>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
