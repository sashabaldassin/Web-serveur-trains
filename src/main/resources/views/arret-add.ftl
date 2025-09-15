<!-- Page représentant l'affichage de l'ajout d'un arrêt pour une ligne -->
<#import "utils.ftl" as u>
    <@u.page>
        <span id="connexion"></span>
        <form action="/arret" method="POST" id="ajout">

            <p>
                <!-- On affiche le numéro de la ligne que l'on rend non modifiiable -->
                <label for="noligne">Numéro de la ligne</label>
                <input type="number" name="noligne" value="${noligne}" readonly/>
            </p>

            <p>
                <!-- Pour le rang, le minimum est à 0 et l'utilisateur peut naviguer jusqu'au rang maximum + 1 -->
                <!-- Par défaut, on affiche le rang supérieur au rang maximum pour l'ajout -->
                <label for="rang">Rang</label>
                <input type="number" name="rang" id="rang" min='1' max="${rang}" value="${rang}" />
            </p>

            <p>
                <label for="Ville">Ville</label>
                <select name="Ville" id="Ville">
                <#list gares as gare>
                    <option value="${gare.getVille()}">${gare.getVille()}</option>
                </#list>
                </select>
            </p>
            <p>
                <!-- On peut ajouter un chrono ayant une précision de 0.01 -->
                <label for="chrono">Chrono (en heure)</label>
                <input type="number" name="chrono" min="0.25" value="0.25" id="chrono" step="0.01" />
            </p>
            <p>
                <input type="submit" value="Ajouter" />
            </p>
        </form>
        <script src="/script.js"></script>
    </@u.page>