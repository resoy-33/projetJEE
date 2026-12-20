<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="projetjee.model.BonLivraison" %>
<%@ page import="projetjee.model.Client" %>
<%@ page import="projetjee.model.LigneBL" %>
<% String titre = "Nouvelle facture"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>
<%
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    // idClient et blFacturables ne sont présents qu'après le choix du client (étape 2)
    Integer idClient = (Integer) request.getAttribute("idClient");
    List<BonLivraison> blFacturables = (List<BonLivraison>) request.getAttribute("blFacturables");
%>

<div class="entete-page">
    <h1>Nouvelle facture</h1>
</div>

<%-- Étape 1 : choix du client (formulaire GET qui recharge la page avec ses BL) --%>
<div class="carte"><div class="carte-corps">
    <form method="get" action="<%= ctx %>/factures" class="ligne-filtres">
        <input type="hidden" name="action" value="form">
        <div class="champ">
            <label for="idClientChoix">1. Client</label>
            <select id="idClientChoix" name="idClient" required>
                <option value="">Choisir un client</option>
                <% for (Client cl : clients) { %>
                    <option value="<%= cl.getIdClient() %>" <%= idClient != null && idClient == cl.getIdClient() ? "selected" : "" %>>
                        <%= afficher(cl.getRaisonSociale()) %></option>
                <% } %>
            </select>
        </div>
        <button type="submit" class="btn">Afficher ses BL non facturés</button>
    </form>
</div></div>

<%-- Étape 2 : cocher les BL à facturer --%>
<% if (idClient != null) { %>
    <div class="carte">
        <div class="carte-entete">2. Bons de livraison à facturer</div>
        <form method="post" action="<%= ctx %>/factures">
            <input type="hidden" name="action" value="creer">
            <input type="hidden" name="idClient" value="<%= idClient %>">
            <table>
                <tr><th></th><th>BL</th><th>Date</th><th>Commande</th><th>Lignes livrées</th></tr>
                <% for (BonLivraison bl : blFacturables) { %>
                    <tr>
                        <td><input type="checkbox" name="idBl" value="<%= bl.getIdBl() %>" checked></td>
                        <td><%= bl.getNumero() %></td>
                        <td><%= bl.getDateBl() %></td>
                        <td><%= bl.getNumeroCommande() %></td>
                        <td>
                            <% for (LigneBL l : bl.getLignes()) { %>
                                <%= l.getQuantiteLivree() %> × <%= afficher(l.getDesignationProduit()) %>
                                (<%= l.getPrixUnitaireHt() %> DT HT)<br>
                            <% } %>
                        </td>
                    </tr>
                <% } %>
                <% if (blFacturables.isEmpty()) { %>
                    <tr><td colspan="5" class="sous-titre">Ce client n'a aucun bon de livraison à facturer.</td></tr>
                <% } %>
            </table>
            <% if (!blFacturables.isEmpty()) { %>
                <div class="carte-corps">
                    <div class="champ" style="max-width:220px">
                        <label for="dateFacture">Date de la facture</label>
                        <input type="date" id="dateFacture" name="dateFacture" value="<%= request.getAttribute("aujourdhui") %>" required>
                    </div>
                    <div class="actions">
                        <button type="submit" class="btn btn-primaire">Créer la facture</button>
                        <a class="btn" href="<%= ctx %>/factures">Annuler</a>
                    </div>
                </div>
            <% } %>
        </form>
    </div>
<% } %>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
