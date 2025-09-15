<!-- Page représentant l'affichage des différentes lignes -->
<#import "utils.ftl" as u>

<@u.page>
    <!-- On récupère le champ "lignes" grâce au fichier LigneGUI qui le communique au fichier ftl -->
    <table>
        <!--Dans un tableau, on crée 4 colonnes : le nom, le numéro de ligne, un accès aux arrêts de chaque ligne
         et une colonne pour supprimer chaque ligne -->

        <!-- "lignes" est une liste contenant toutes les lignes de train -->
        <#list lignes as ligne>
            <tr>
                <td>Ligne n°${ligne.getNo()} : ${ligne.getNom()}</td> <!-- Accesseurs dans le fichier Entity de la classe Ligne -->

                <!-- Formulaire pour accéder aux arrêts de la ligne en cours (renvoie sur arret.ftl) -->
                <td>
                    <a href="/arret?noligne=${ligne.getNo()?c}">Accèder aux arrêts</a>
                </td>
                <!-- Formulaire pour supprimer une ligne -->
                <td>
                    <form action="/ligne/supprimer?no=${ligne.getNo()?c}" method="POST">
                        <input type="submit" value="Supprimer"/>
                    </form>
                </td>
            </tr>
        </#list> 
    </table>

    <!--Formulaire pour ajouter une ligne (renvoie sur ligne-add.ftl) -->
    <p>
        <a href="/ligne/ajout">Ajouter une nouvelle ligne</a>
    </p>
</@u.page>
