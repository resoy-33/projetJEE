<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="projetjee.model.BonLivraison" %>
<%@ page import="projetjee.model.Facture" %>
<%@ page import="projetjee.model.LigneCommande" %>
<%@ page import="projetjee.model.Produit" %>
<% String titre = "Commande"; %>
<%@ include file="/WEB-INF/vues/header.jsp" %>

<%-- La commande (bean Commande) a été placée dans la requête par CommandeServlet --%>
<jsp:useBean id="commande" class="projetjee.model.Commande" scope="request"/>
<%
    List<Produit> produits = (List<Produit>) request.getAttribute("produits");
    List<BonLivraison> livraisons = (List<BonLivraison>) request.getAttribute("livraisons");
    List<Facture> factures = (List<Facture>) request.getAttribute("factures");

    String statut = commande.getStatut();
    boolean brouillon = statut.equals("BROUILLON");
    boolean commercial = moi.hasRole("COMMERCIAL");
    boolean livrable = statut.equals("VALIDEE") || statut.equals("PARTIELLEMENT_LIVREE");
    boolean annulable = (brouillon || statut.equals("VALIDEE")) && !commande.isDejaLivree();
%>

<div class="entete-page">
    <div>
        <h1>Commande <jsp:getProperty name="commande" property="numero"/>
            <span class="badge <%= statut %>"><%= statut %></span></h1>
        <div class="sous-titre">
            Client : <a href="<%= ctx %>/clients?action=detail&id=<%= commande.getIdClient() %>"><%= afficher(commande.getNomClient()) %></a>
            · Date : <jsp:getProperty name="commande" property="dateCommande"/>
        </div>
    </div>
    <div class="actions">
        <% if (commercial && brouillon) { %>
            <form class="en-ligne" method="post" action="<%= ctx %>/commandes">
                <input type="hidden" name="id" value="<%= commande.getIdCommande() %>">
                <input type="hidden" name="action" value="valider">
                <button class="btn btn-primaire" type="submit">Valider la commande</button>
            </form>
        <% } %>
        <% if (moi.hasRole("MAGASINIER") && livrable) { %>
            <a class="btn btn-primaire" href="<%= ctx %>/livraisons?action=form&idCommande=<%= commande.getIdCommande() %>">Créer un bon de livraison</a>
        <% } %>
        <% if (commercial && annulable) { %>
            <form class="en-ligne" method="post" action="<%= ctx %>/commandes" onsubmit="return confirm('Annuler cette commande ?');">
                <input type="hidden" name="id" value="<%= commande.getIdCommande() %>">
                <input type="hidden" name="action" value="annuler">
                <button class="btn btn-danger" type="submit">Annuler la commande</button>
            </form>
        <% } %>
    </div>
</div>

<div class="carte">
    <div class="carte-entete">Lignes de la commande</div>
    <table>
        <tr><th>Produit</th><th class="nombre">Quantité</th><th class="nombre">Prix HT</th><th class="nombre">TVA %</th>
            <th class="nombre">Montant HT</th><th class="nombre">Livré</th><th class="nombre">Reste à livrer</th><th></th></tr>
        <% for (LigneCommande l : commande.getLignes()) { %>
            <tr>
                <td><%= afficher(l.getReferenceProduit()) %> - <%= afficher(l.getDesignationProduit()) %></td>
                <td class="nombre"><%= l.getQuantite() %></td>
                <td class="nombre"><%= l.getPrixUnitaireHt() %></td>
                <td class="nombre"><%= l.getTauxTva() %></td>
                <td class="nombre"><%= l.getMontantHt() %></td>
                <td class="nombre"><%= l.getQuantiteLivree() %></td>
                <td class="nombre"><%= l.getResteALivrer() %></td>
                <td>
                    <% if (commercial && brouillon) { %>
                        <form class="en-ligne" method="post" action="<%= ctx %>/commandes">
                            <input type="hidden" name="id" value="<%= commande.getIdCommande() %>">
                            <input type="hidden" name="idLigne" value="<%= l.getIdLigne() %>">
                            <input type="hidden" name="action" value="supprimerLigne">
                            <button class="btn btn-petit btn-danger" type="submit">Retirer</button>
                        </form>
                    <% } %>
                </td>
            </tr>
        <% } %>
        <% if (commande.getLignes().isEmpty()) { %>
            <tr><td colspan="8" class="sous-titre">Aucune ligne pour l'instant.</td></tr>
        <% } %>
        <tfoot>
            <tr><td colspan="4">Total HT</td><td class="nombre"><jsp:getProperty name="commande" property="montantHt"/></td><td colspan="3"></td></tr>
            <tr><td colspan="4">TVA</td><td class="nombre"><jsp:getProperty name="commande" property="montantTva"/></td><td colspan="3"></td></tr>
            <tr><td colspan="4">Total TTC (DT)</td><td class="nombre"><jsp:getProperty name="commande" property="montantTtc"/></td><td colspan="3"></td></tr>
        </tfoot>
    </table>
</div>

<% if (commercial && brouillon) { %>
    <div class="carte">
        <div class="carte-entete">Ajouter une ligne</div>
        <div class="carte-corps">
            <form method="post" action="<%= ctx %>/commandes" class="ligne-filtres">
                <input type="hidden" name="id" value="<%= commande.getIdCommande() %>">
                <input type="hidden" name="action" value="ajouterLigne">
                <div class="champ">
                    <label for="idProduit">Produit</label>
                    <select id="idProduit" name="idProduit" required>
                        <option value="">Choisir un produit</option>
                        <% for (Produit p : produits) { %>
                            <option value="<%= p.getIdProduit() %>"><%= afficher(p.getReference()) %> - <%= afficher(p.getDesignation()) %>
                                (<%= p.getPrixHt() %> DT HT, stock <%= p.getQuantiteStock() %>)</option>
                        <% } %>
                    </select>
                </div>
                <div class="champ">
                    <label for="quantite">Quantité</label>
                    <input type="number" id="quantite" name="quantite" min="1" required>
                </div>
                <button type="submit" class="btn btn-primaire">Ajouter</button>
            </form>
        </div>
    </div>
<% } %>

<%-- Documents liés : bons de livraison et factures issus de cette commande --%>
<div class="carte">
    <div class="carte-entete">Bons de livraison <span class="sous-titre">(les BL au statut EMIS sont livrés mais restent à facturer)</span></div>
    <table>
        <tr><th>Numéro</th><th>Date</th><th>Statut</th></tr>
        <% for (BonLivraison bl : livraisons) { %>
            <tr>
                <td><a href="<%= ctx %>/livraisons?action=detail&id=<%= bl.getIdBl() %>"><%= bl.getNumero() %></a></td>
                <td><%= bl.getDateBl() %></td>
                <td><span class="badge <%= bl.getStatut() %>"><%= bl.getStatut() %></span></td>
            </tr>
        <% } %>
        <% if (livraisons.isEmpty()) { %>
            <tr><td colspan="3" class="sous-titre">Aucune livraison.</td></tr>
        <% } %>
    </table>
</div>

<div class="carte">
    <div class="carte-entete">Factures et règlements</div>
    <table>
        <tr><th>Numéro</th><th>Date</th><th class="nombre">TTC</th><th class="nombre">Réglé</th><th class="nombre">Reste à payer</th><th>Statut</th></tr>
        <% for (Facture f : factures) { %>
            <tr>
                <td><a href="<%= ctx %>/factures?action=detail&id=<%= f.getIdFacture() %>"><%= f.getNumero() %></a></td>
                <td><%= f.getDateFacture() %></td>
                <td class="nombre"><%= f.getMontantTtc() %></td>
                <td class="nombre"><%= f.getMontantRegle() %></td>
                <td class="nombre"><%= f.getResteAPayer() %></td>
                <td><span class="badge <%= f.getStatut() %>"><%= f.getStatut() %></span></td>
            </tr>
        <% } %>
        <% if (factures.isEmpty()) { %>
            <tr><td colspan="6" class="sous-titre">Aucune facture.</td></tr>
        <% } %>
    </table>
</div>

<%@ include file="/WEB-INF/vues/footer.jsp" %>
