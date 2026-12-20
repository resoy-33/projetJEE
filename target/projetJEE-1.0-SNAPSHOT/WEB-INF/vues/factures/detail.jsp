<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="projetjee.model.LigneFacture" %>
<%@ page import="projetjee.model.Reglement" %>
<% String titre = "Facture"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>

<%-- La facture (avec ses lignes et ses règlements) a été placée dans la requête par FactureServlet --%>
<jsp:useBean id="facture" class="projetjee.model.Facture" scope="request"/>
<%
    String statut = facture.getStatut();
    boolean comptable = moi.hasRole("COMPTABLE");
    boolean annulable = statut.equals("NON_REGLEE") && facture.getReglements().isEmpty();
    boolean payable = statut.equals("NON_REGLEE") || statut.equals("PARTIELLEMENT_REGLEE");
%>

<div class="entete-page">
    <div>
        <h1>Facture <jsp:getProperty name="facture" property="numero"/>
            <span class="badge <%= statut %>"><%= statut %></span></h1>
        <div class="sous-titre">
            Date : <jsp:getProperty name="facture" property="dateFacture"/>
            · Client : <a href="<%= ctx %>/clients?action=detail&id=<%= facture.getIdClient() %>"><%= afficher(facture.getNomClient()) %></a>
        </div>
    </div>
    <% if (comptable && annulable) { %>
        <form class="en-ligne" method="post" action="<%= ctx %>/factures"
              onsubmit="return confirm('Annuler cette facture ? Ses BL pourront être refacturés.');">
            <input type="hidden" name="id" value="<%= facture.getIdFacture() %>">
            <input type="hidden" name="action" value="annuler">
            <button class="btn btn-danger" type="submit">Annuler la facture</button>
        </form>
    <% } %>
</div>

<div class="carte">
    <div class="carte-entete">Lignes facturées</div>
    <table>
        <tr><th>BL</th><th>Produit</th><th class="nombre">Quantité</th><th class="nombre">Prix HT</th>
            <th class="nombre">TVA %</th><th class="nombre">Montant HT</th><th class="nombre">TVA</th></tr>
        <% for (LigneFacture l : facture.getLignes()) { %>
            <tr>
                <td><%= l.getNumeroBl() %></td>
                <td><%= afficher(l.getDesignationProduit()) %></td>
                <td class="nombre"><%= l.getQuantiteFacturee() %></td>
                <td class="nombre"><%= l.getPrixUnitaireHt() %></td>
                <td class="nombre"><%= l.getTauxTva() %></td>
                <td class="nombre"><%= l.getMontantHt() %></td>
                <td class="nombre"><%= l.getMontantTva() %></td>
            </tr>
        <% } %>
        <tfoot>
            <tr><td colspan="5">Total HT</td><td class="nombre" colspan="2"><jsp:getProperty name="facture" property="montantHt"/></td></tr>
            <tr><td colspan="5">Total TVA</td><td class="nombre" colspan="2"><jsp:getProperty name="facture" property="montantTva"/></td></tr>
            <tr><td colspan="5">Total TTC (DT)</td><td class="nombre" colspan="2"><jsp:getProperty name="facture" property="montantTtc"/></td></tr>
            <tr><td colspan="5">Déjà réglé</td><td class="nombre" colspan="2"><jsp:getProperty name="facture" property="montantRegle"/></td></tr>
            <tr><td colspan="5">Reste à payer</td><td class="nombre" colspan="2"><jsp:getProperty name="facture" property="resteAPayer"/></td></tr>
        </tfoot>
    </table>
</div>

<div class="carte">
    <div class="carte-entete">Règlements</div>
    <table>
        <tr><th>Date</th><th>Mode</th><th>Référence</th><th class="nombre">Montant</th></tr>
        <% for (Reglement r : facture.getReglements()) { %>
            <tr>
                <td><%= r.getDateReglement() %></td>
                <td><%= r.getModeReglement() %></td>
                <td><%= afficher(r.getReference()) %></td>
                <td class="nombre"><%= r.getMontant() %></td>
            </tr>
        <% } %>
        <% if (facture.getReglements().isEmpty()) { %>
            <tr><td colspan="4" class="sous-titre">Aucun règlement.</td></tr>
        <% } %>
    </table>

    <% if (comptable && payable) { %>
        <div class="carte-corps">
            <form method="post" action="<%= ctx %>/reglements" class="ligne-filtres">
                <input type="hidden" name="idFacture" value="<%= facture.getIdFacture() %>">
                <div class="champ">
                    <label for="dateReglement">Date</label>
                    <input type="date" id="dateReglement" name="dateReglement" value="<%= request.getAttribute("aujourdhui") %>" required>
                </div>
                <div class="champ">
                    <label for="montant">Montant (DT)</label>
                    <%-- Pas de minimum/maximum HTML : le contrôle est fait côté serveur (scénario de test 8) --%>
                    <input type="text" id="montant" name="montant" value="<%= facture.getResteAPayer() %>" required>
                </div>
                <div class="champ">
                    <label for="modeReglement">Mode</label>
                    <select id="modeReglement" name="modeReglement">
                        <option value="ESPECES">Espèces</option>
                        <option value="VIREMENT">Virement</option>
                        <option value="CHEQUE">Chèque</option>
                        <option value="AUTRE">Autre</option>
                    </select>
                </div>
                <div class="champ">
                    <label for="reference">Référence (n° chèque, virement...)</label>
                    <input type="text" id="reference" name="reference">
                </div>
                <button type="submit" class="btn btn-primaire">Enregistrer le règlement</button>
            </form>
        </div>
    <% } %>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
