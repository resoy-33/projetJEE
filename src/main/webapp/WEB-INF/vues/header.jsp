<%@ page pageEncoding="UTF-8" %>
<%@ page import="projetjee.model.Utilisateur" %>
<%!
    // Balise de déclaration : méthode utilisable dans toutes les pages qui incluent l'en-tête.
    // Affiche une valeur : rien si elle est null, et les caractères < > " & neutralisés.
    private String afficher(Object valeur) {
        if (valeur == null) {
            return "";
        }
        return valeur.toString().replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    // Chemin de l'application (ex. /GestionVentesApp) pour construire les liens
    String ctx = request.getContextPath();
    // Utilisateur connecté, placé dans la session par LoginServlet
    Utilisateur moi = (Utilisateur) session.getAttribute("utilisateur");
    // Message d'erreur éventuel placé dans la requête par la Servlet
    String erreur = (String) request.getAttribute("erreur");
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><%= titre %> - Gestion des ventes</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
<nav class="navbar">
    <a class="marque" href="<%= ctx %>/dashboard">Gestion des ventes</a>
    <a class="lien" href="<%= ctx %>/dashboard">Tableau de bord</a>
    <a class="lien" href="<%= ctx %>/clients">Clients</a>
    <a class="lien" href="<%= ctx %>/produits">Produits</a>
    <a class="lien" href="<%= ctx %>/commandes">Commandes</a>
    <a class="lien" href="<%= ctx %>/livraisons">Livraisons</a>
    <a class="lien" href="<%= ctx %>/factures">Factures</a>
    <% if (moi != null && moi.hasRole("ADMIN")) { %>
        <a class="lien" href="<%= ctx %>/admin/utilisateurs">Utilisateurs</a>
    <% } %>
    <% if (moi != null) { %>
    <div class="droite">
        <span><%= afficher(moi.getNomComplet()) %> (<%= afficher(moi.getRoles()) %>)</span>
        <a class="btn btn-petit" href="<%= ctx %>/logout">Déconnexion</a>
    </div>
    <% } %>
</nav>
<main class="page">
<% if (erreur != null) { %>
    <div class="alerte alerte-erreur"><%= afficher(erreur) %></div>
<% } %>
