<!-- Page représentant l'affichage des différents trains pour l'itinéraire demandé sans correspondance -->
<#import "utils.ftl" as u>
<@u.page>
    <!-- On récupère le champ "trains" grâce au fichier ItineraireGUI qui le communique au fichier ftl -->
    <!-- "trains" est une liste contenant tous les trains pour cet itinéraire -->
    <div class="cadre">
        <#list trains as train>
            <div class="trajet">
                <!-- Horaires à gauche -->
                <div class="horaires">
                    <h4>${train.depart.getH()} <br>-</h4>
                    <h4>${train.duree}</h4>
                </div>
                <!-- Train et Ligne à droite-->
                <div class="infos">
                    <h4>Train n° ${train.depart.getNoTrain()} - ${train.depart.getTypeTrain()}</h4>
                    <h4>Ligne n°${train.depart.getNoLigne()} - ${train.depart.getNomLigne()}</h4>
                </div>
            </div>
        </#list>
    </div>
</@u.page>
