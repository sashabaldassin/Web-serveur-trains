 <!-- Page intégrant le CSS, le titre de chaque page, le header et le nav contenant la liste des trains et des lignes -->
<!-- On inclut ce fichier dans chaque page pour compléter le body -->
<!-- On récupère le champ "title" avec chaque fichier GUI respectif -->
<#macro page>
  <html>

  <head>
    <title>
      ${title}
    </title>
    <link rel="stylesheet" href="/style.css" />
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
    <meta charset="utf-8" />
  </head>
  <header>
    <h1>Gestion ferroviaire </h1>
    <nav>
      <ul>
        <li><a href="http://localhost:8081">Accueil</a></li>
        <li><a href="/train">Trains</a></li>
        <li><a href="/ligne">Lignes</a></li>
        <li><a href="/gare">Gares</a></li>
        <li><a href="/recherche"><i class="fa fa-search"></i>  Rechercher </a></li>
      </ul>
    </nav>
  </header>

  <body>

    <h1>
      ${title}
    </h1>
    <#-- ici est inséré le contenu du sous template -->
      <#nested>
  </body>

  <footer>
    Projet réalisé par Sasha BALDASSIN
  </footer>

  </html>
</#macro>