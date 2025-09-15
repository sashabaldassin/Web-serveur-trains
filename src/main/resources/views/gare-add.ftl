<!-- Page représentant l'affichage de l'ajout d'une gare -->
<#import "utils.ftl" as u>
<@u.page>
    <span id="connexion"></span>
    <form action="/gare" method="POST" id="ajout">

        <p>
            <label for="nogare">Numéro de la gare</label>
            <input type="number" name="nogare" min="0" />
        </p>

        <p>
            <label for="Ville">Ville</label>
            <input type="text" name="Ville" id="Ville" />
        </p>

        <p>
            <!-- On peut ajouter une longitude ayant une grande précision -->
            <label for="longitude">Longitude</label>
            <input type="number" name="longitude"  id="longitude" step="0.00000000000001" />
        </p>
        <p>
            <!-- On peut ajouter une latitude ayant une grande précision -->
            <label for="latitude">Latitude</label>
            <input type="text" name="latitude" id="latitude" />
        </p>

        <p>
            <input type="submit" value="Ajouter" />
        </p>
    </form>
    <!-- Script js si l'utilisateur fait une erreur lorsqu'il remplit le formulaire -->
    <script src="/script.js"></script>
</@u.page>