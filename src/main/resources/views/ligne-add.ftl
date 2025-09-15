<!-- Page représentant l'affichage de l'ajout d'une ligne -->
<#import "utils.ftl" as u>

<@u.page>
  <span id="connexion"></span>
  <form action="/ligne" method="POST" id="ajout">
    <p>
      <label for="no">Numéro de la ligne</label>
      <input type="number" name="no" id="no" min="0" value="0" />
    </p>
    <p>
      <label for="depart">Gare de départ</label>
      <select name="depart" id="depart">
        <#list gares as gare>
          <option value="${gare.getVille()}">${gare.getVille()}</option>
        </#list>
      </select>
    </p>
    <p>
      <label for="arrivee">Gare d'arrivée</label>
      <select name="arrivee" id="arrivee">
        <#list gares as gare>
          <option value="${gare.getVille()}">${gare.getVille()}</option>
        </#list>
      </select>
    </p>
    <p>
      <label for="Duree">Durée</label>
      <!-- Minimum 15mn pour qu'il y ait au moins 15mn d'écart entre le départ et l'arrivée -->
      <input type="number" min="0.25" value="0.25" name="Duree" id="Duree" step="0.01"/>
    </p>
    <p>
      <input type="submit" value="Ajouter"/>
    </p>
  </form>
  <script src="/script.js"></script>
</@u.page>
