<!-- Page représentant l'affichage de l'ajout d'un départ pour un train -->
<#import "utils.ftl" as u>
    <@u.page>
        <span id="connexion"></span>
        <form action="/depart" method="POST" id="ajout">

            <!-- On affiche le numéro du train que l'on rend non modifiable -->
            <label for="notrain">Numéro du train </label>
            <input type="number" name="notrain" value="${notrain?c}" readonly/>


            <p>
                <label for="noligne">Numéro de la ligne</label>
                <select name="noligne" id="noligne">
                    <#list lignes as ligne>
                        <option value="${ligne.getNo()}">Ligne ${ligne.getNo()} : ${ligne.getNom()}</option>
                    </#list>
                </select>
            </p>
            <p>
                <label for="heure">Heure</label>
                <input type="number" name="heure" min=${minHeure?replace(",", ".")} value=${minHeure?replace(",", ".")} max="23.99" id="heure" step="0.01" />
                <!--En inspectant la page source, ainsi qu'en affichant les valeurs dans le GUI, j'ai observé que mon chiffre, admettons 13.25, se transformer en 13,25-->
                <!--Du coup, le formulaire ne voulait pas l'afficher-->
                <!--À l'aide de cette fonction, le formulaire m'affiche les bonnes valeurs-->
            </p>
            <p>
                <input type="submit" value="Ajouter" />
            </p>
        </form>
        <script src="/script.js"></script>
    </@u.page>