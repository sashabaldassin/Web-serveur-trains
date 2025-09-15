<!-- Page représentant l'affichage de la recherche d'un itinéraire -->
<#import "utils.ftl" as u>
<@u.page>
    <form action="/recherche" method="POST">

        <p>
            <label for="gdepart">Gare de départ</label>
            <select name="gdepart" id="gdepart">
                <!-- On affiche toutes les gares existantes -->
                <#list gares as gare>
                    <#if gare_index == 0>
                        <option value="gare de départ">Sélectionnez une gare de départ</option>
                    </#if>
                    <option value="${gare.getVille()}">${gare.getVille()}</option>
                </#list>
            </select>
        </p>

        <p>
            <label for="garrivee">Gare d'arrivée</label>
            <select name="garrivee" id="garrivee">
                <#list gares as gare>
                    <#if gare_index == 0>
                        <option value="gare de départ">Sélectionnez une gare d'arrivée</option>
                    </#if>
                    <option value="${gare.getVille()}">${gare.getVille()}</option>
                </#list>
            </select>
        </p>
        <!-- Ajout de la checkbox pour autoriser une correspondance -->
        <p class="checkbox">
            <input type="checkbox" id="correspondance" name="correspondance" value="true">
            <label for="correspondance">Correspondance</label>
        </p>
        <p>
            <input type="submit" value="Rechercher" />
        </p>
    </form>

</@u.page>
