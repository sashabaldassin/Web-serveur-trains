<!-- Page représentant l'affichage de l'ajout d'un train-->
<#import "utils.ftl" as u>

  <@u.page>
    <form action="/train" method="POST" id="ajout">
      <p>
        <label for="no">Numéro de train</label>
        <input type="number" name="no" id="no" />
      </p>
      <p>
        <label for="type">Type</label>
        <!-- Balise SELECT afin que l'utilisateur puisse choisir le type qu'il souhaite parmi ceux qui existent -->
        <select id="type" name="type">
          <option value="TGV">TGV</option>
          <option value="TER">TER</option>
          <option value="INTERCITE">INTERCITE</option>
        </select>
      </p>
      <p>
        <input type="submit" value="Ajouter"/>
      </p>
      </form>
    <span id="connexion"></span>
    <!-- Script en cas d'erreur lors du remplissage du formulaire -->
    <script src="/script.js"></script>
  </@u.page>
