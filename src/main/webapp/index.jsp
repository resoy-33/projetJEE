<%-- Page d'accueil : redirige vers le tableau de bord (le filtre renvoie vers /login si besoin) --%>
<% response.sendRedirect(request.getContextPath() + "/dashboard"); %>