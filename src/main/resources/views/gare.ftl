<!-- Page représentant l'affichage des gares -->
<#import "utils.ftl" as u>

<@u.page>
    <!--Dans un tableau, on crée 5 colonnes : numéro de la gare, ville, longitude, latitude et une colonne pour supprimer chaque gare -->
    <table>
        <tr>
            <th>Gare</th>
            <th>Ville</th>
            <th>Longitude</th>
            <th>Latitude</th>
            <th></th>
        </tr>
        <!-- "gares" est une liste contenant toutes les gares de la base de données -->
        <#list gares as gare>
            <tr>
                <td>${gare.getNoGare()}</td> <!-- Accesseurs dans le fichier Entity de la classe Gare -->
                <td>${gare.getVille()}</td>
                <td>${gare.getLongitude()}</td>
                <td>${gare.getLatitude()}</td>
                <td>
                    <!-- Formulaire de suppression d'une gare -->
                    <form action="/gare/supprimer?noGare=${gare.getNoGare()}" method="POST">
                        <input type="hidden" name="gare" value="${gare.getNoGare()}">
                        <input type="submit" value="Supprimer"/>
                    </form>
                </td>
            </tr>
        </#list>
    </table>

    <!-- Formulaire pour ajouter une gare (renvoie sur gare-add.ftl) -->
    <p>
        <a href="/gare/ajout">Ajouter une nouvelle gare</a>
    </p>
</@u.page>
