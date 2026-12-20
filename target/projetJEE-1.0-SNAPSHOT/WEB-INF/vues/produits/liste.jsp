<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="projetjee.model.Produit" %>
<% String titre = "Produits"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>
<%
    List<Produit> listeProduits = (List<Produit>) request.getAttribute("listeProduits");
    boolean magasinier = moi.hasRole("MAGASINIER");
%>

<div class="entete-page">
    <h1>Produits et stock</h1>
    <% if (magasinier) { %>
        <a class="btn btn-primaire" href="<%= ctx %>/produits?action=form">Nouveau produit</a>
    <% } %>
</div>

<div class="carte"><div class="carte-corps">
    <form method="get" action="<%= ctx %>/produits" class="ligne-filtres">
        <div class="champ">
            <label for="recherche">Rechercher</label>
            <input type="text" id="recherche" name="recherche" value="<%= afficher(request.getParameter("recherche")) %>"
                   placeholder="Référence ou désignation">
        </div>
        <button type="submit" class="btn">Rechercher</button>
    </form>
</div></div>

<div class="carte">
    <table>
        <tr><th>Référence</th><th>Désignation</th><th class="nombre">Prix HT</th><th class="nombre">TVA %</th>
            <th class="nombre">Stock</th><th>Disponibilité</th><th></th></tr>
        <% for (Produit p : listeProduits) { %>
            <tr>
                <td><%= afficher(p.getReference()) %></td>
                <td><%= afficher(p.getDesignation()) %></td>
                <td class="nombre"><%= p.getPrixHt() %></td>
                <td class="nombre"><%= p.getTauxTva() %></td>
                <td class="nombre"><%= p.getQuantiteStock() %></td>
                <td>
                    <% if (!p.isActif()) { %>
                        <span class="badge inactif">Inactif</span>
                    <% } else if (p.getQuantiteStock() > 0) { %>
                        <span class="badge actif">Disponible</span>
                    <% } else { %>
                        <span class="badge ANNULE">Rupture</span>
                    <% } %>
                </td>
                <td>
                    <% if (magasinier) { %>
                        <a class="btn btn-petit" href="<%= ctx %>/produits?action=form&id=<%= p.getIdProduit() %>">Modifier</a>
                    <% } %>
                </td>
            </tr>
        <% } %>
        <% if (listeProduits.isEmpty()) { %>
            <tr><td colspan="7" class="sous-titre">Aucun produit trouvé.</td></tr>
        <% } %>
    </table>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
