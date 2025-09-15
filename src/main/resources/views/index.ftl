<!-- Fichier représentant la page d'accueil du site -->
<#import "utils.ftl" as u>

<@u.page>
  <body>
  <div class="container">
    <div class="content">
      <p>Bienvenue sur notre site de gestion ferroviaire.</p>
      <p>Grâce à notre base de données, plusieurs choses vous sont permises :</p>
      <ul>
        <li> <h3>Trains</h3>
          <p>Vous pouvez consulter les trains de la base de données ainsi qu'en ajouter.</p></li>
        <li> <h3>Lignes</h3>
          <p>Vous pouvez consulter les lignes de la base de données ainsi qu'en ajouter.</p>
          <p>Il vous est également possible de visualiser l'ensemble des lignes sur la carte suivante.</p>
        </li>
        <li> <h3>Arrêts</h3>
          <p>Vous pouvez consulter les arrêts de chaque ligne ainsi qu'en ajouter.</p>
          <p>Il vous est également possible de visualiser tous les arrêts de la ligne sur la carte.</p>
        </li>
        <li> <h3>Départs</h3>
          <p>Vous pouvez consulter les départs de chaque train ainsi qu'en ajouter.</p>
        </li>
        <li> <h3>Gares</h3>
          <p>Vous pouvez consulter toutes les gares ainsi qu'en ajouter.</p>
          <p>Il vous est également possible de visualiser chaque gare sur la carte.</p>
        </li>
        <li> <h3>Itinéraires</h3>
          <p>Enfin, il est possible de rechercher des itinéraires pour une destination choisie, avec ou sans correspondance.</p>
        </li>
      </ul>
    </div>
    <div class="map">
      <div id="map" style="height: 400px;"></div>
    </div>
  </div>
  <script src="https://unpkg.com/leaflet/dist/leaflet.js"></script>
  <link rel="stylesheet" href="https://unpkg.com/leaflet/dist/leaflet.css" />
  <script>
    var map = L.map('map').setView([46.603354, 1.888334], 5);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 18,
    }).addTo(map);

    // Points de la gare
    var gareMarkers = [
      <#list gares as gare>
      {
        coords: [${gare.getLatitude()?c}, ${gare.getLongitude()?c}],
        title: "${gare.getVille()?js_string}"
      },
      </#list>
    ];
    gareMarkers.forEach(marker => {
      L.marker(marker.coords).addTo(map).bindTooltip(marker.title);
    });

    // Fonction pour supprimer toutes les lignes existantes de la carte
    function removeAllLines() {
      map.eachLayer(function (layer) {
        if (layer instanceof L.Polyline) {
          map.removeLayer(layer);
        }
      });
    }

    // Fonction pour mettre à jour les lignes sur la carte
    function updateLines(lignesCoords) {
      // Supprimer toutes les lignes existantes de la carte
      removeAllLines();

      // Recréer les lignes avec les nouvelles coordonnées
      lignesCoords.forEach(function (ligneCoords) {
        L.polyline(ligneCoords, {color: 'black'}).addTo(map);
      });
    }
s
    updateLines([
      <#list lignes as ligne>
      [
        <#list ligne as gare>
        [${gare.getLatitude()?c}, ${gare.getLongitude()?c}],
        </#list>
      ],
      </#list>
    ]);
  </script>
  </body>
</@u.page>
