<!-- Page représentant l'affichage des départs d'un train -->
<#import "utils.ftl" as u>
    <@u.page>
        <!-- On récupère les champs "noTrain' et "departs" grâce au fichier DepartGUI qui les communique au fichier ftl -->

            <!-- "departs" est une liste contenant tous les départs d'un train -->
            <#list departs as depart>
                <div class="cadre">
                    <p>${depart.getH()} : Gare de ${depart.decomposeLigne(1)}</p> <!--Accesseur pour afficher sous forme d'heure -->
                    <p>Ligne n°${depart.getNoLigne()} : ${depart.getNomLigne()}</p> <!-- Accesseurs dans Entity, la classe Depart-->
                    <!-- Formulaire pour supprimer un départ -->
                    <form action="/depart/supprimer?notrain=${depart.getNoTrain()?c}&heure=${depart.getHeure()?c}&noligne=${depart.getNoLigne()?c}" method="POST">
                        <input type="submit" value="Supprimer" />
                    </form>
                </div>
            </#list>

        <!-- Formulaire pour ajouter un départ (renvoie sur depart-add.ftl) -->
        <p>
            <a href="/depart/ajout?notrain=${noTrain?c}">Ajouter un nouveau départ</a>
        </p>
    </@u.page>