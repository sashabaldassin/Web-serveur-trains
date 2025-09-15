<!-- Page représentant l'affichage des arrêts d'une ligne -->
<#import "utils.ftl" as u>

<@u.page>
    <script src="https://unpkg.com/leaflet/dist/leaflet.js"></script>
    <link rel="stylesheet" href="https://unpkg.com/leaflet/dist/leaflet.css" />
    <div id="map" style="height: 400px;"></div>

    <!-- On affiche une carte qui situe la ligne et ses arrêts. -->
    <script>
        var map = L.map('map').setView([46.603354, 1.888334], 5);
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 18,
        }).addTo(map);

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


        function drawLineBetweenGares(gareCoords) {
            for (var i = 0; i < gareCoords.length - 1; i++) {
                var startPoint = gareCoords[i];
                var endPoint = gareCoords[i + 1];
                L.polyline([startPoint, endPoint], {color: 'blue'}).addTo(map); // Change 'blue' to your desired color
            }
        }

        var garesCoords = [
            <#list gares as gare>
            [${gare.getLatitude()?c}, ${gare.getLongitude()?c}],
            </#list>
        ];

        drawLineBetweenGares(garesCoords);
    </script>

    <h2>Arrêts de la ligne</h2>
    <!-- On récupère les champs "noligne", "rang" et "arrets" grâce au fichier ArretGUI qui les communique au fichier ftl -->
        <!--Dans un tableau, on crée 5 colonnes : numéro de ligne, ville, rang, chrono et une colonne pour supprimer chaque arrêt -->
    <table>
        <tr>
            <th>Ville</th>
            <th>Rang</th>
            <th>Chrono</th>
            <th></th>
        </tr>
        <!-- "arrets" est une liste contenant tous les arrêts d'une ligne -->
        <#list arrets as arret>
            <tr>
                <td>${arret.getVille()}</td> <!-- Accesseurs dans le fichier Entity de la classe Arret -->
                <td>${arret.getRang()}</td>
                <td>${arret.getCh()}</td> <!-- Accesseur pour obtenir un affichage sous format d'heure et non de float -->
                <td>
                    <!-- Formulaire de suppression d'un arrêt -->
                    <#if arret_index != 0 && arret_index != maxRang > <!-- on n'affiche pas l'option de supprimer sur le premier et dernier arrêt -->
                        <!-- Supprimer le premier ou dernier arrêt n'a pas de sens : une ligne part de son départ et finit à son terminus-->
                        <!-- De plus, on laisse le chrono maximal afin de définir la durée des lignes, et qu'un train ne puisse être deux fois au même endroit -->
                    <form action="/arret/supprimer?noligne=${noligne}" method="POST">
                        <input type="hidden" name="rang" value="${arret.getRang()}">
                        <input type="submit" value="Supprimer"/>
                    </form>
                    </#if>
                </td>
            </tr>
        </#list>
    </table>

    <!-- Formulaire pour ajouter un arrêt (renvoie sur arret-add.ftl) -->
    <p>
        <a href="/arret/ajout?noligne=${noligne}&rang=${rang}">Ajouter un nouvel arrêt</a>
    </p>
</@u.page>
