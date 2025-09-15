<!-- Page représentant l'affichage des différents trains -->
<#import "utils.ftl" as u>
  <@u.page>
    <!-- On récupère le champ "trains" grâce au fichier TrainGUI qui le communique au fichier ftl -->
    <table>
      <!--Dans un tableau, on crée 4 colonnes : le type, le numéro du train, un accès aux départs de chaque train
 et une colonne pour supprimer chaque train -->

      <!-- "trains" est une liste contenant tous les trains de la gestion ferroviaire -->
      <#list trains as train>
        <tr>
          <td>
            Train n°${train.getNo()}
          </td>
          <td>
            ${train.getType()} <!-- Accesseurs dans le fichier Entity de la classe Train -->
          </td>
          <!-- Formulaire pour accéder aux départs du train en cours (renvoie sur depart.ftl) -->
          <td>
              <a href="/depart?notrain=${train.getNo()?c}">Accéder aux départs</a>
          </td>
          <!-- Formulaire pour supprimer un train -->
          <td>
            <form action="/train/supprimer?no=${train.getNo()?c}" method="POST">
              <input type="submit" value="supprimer" />
            </form>
          </td>
        </tr>
      </#list>
    </table>

    <!--Formulaire pour ajouter un train (renvoie sur train-add.ftl) -->
    <p>
      <a href="/train/ajout">Ajouter un nouveau train</a>
    </p>
  </@u.page>