<!-- Page représentant l'affichage des différents trains pour l'itinéraire demandé avec une correspondance -->
<#import "utils.ftl" as u>
<@u.page>

        <!-- "trains" est une liste contenant toutes les listes de départs pour cet itinéraire -->
        <#list trains as itinerary>
            <div class="cadre">
                <!-- Pour chaque itinéraire, on affiche les départs et les correspondances -->
                <#list itinerary.departures as depart>
                <div class="trajet">
                    <!-- Horaires à gauche -->
                    <div class="horaires">
                        <h4>${depart.depart.getH()} <br>- </h4>
                        <h4>${depart.duree}</h4>
                    </div>
                    <!-- Trains et Lignes à droite-->
                    <div class="infos">
                        <h4>Train n° ${depart.depart.getNoTrain()} - ${depart.depart.getTypeTrain()}</h4>
                        <h4>Ligne n°${depart.depart.getNoLigne()} - ${depart.depart.getNomLigne()}</h4>
                    </div>
                </div>
                </#list>

            </div>
        </#list>
</@u.page>
