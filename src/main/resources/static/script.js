/**Fichier JavaScript pour avoir de l'AJAX.
 * Ainsi, lors de l'affichage d'une erreur, une nouvelle page ne s'affichera pas.
 */

document.addEventListener('DOMContentLoaded', function () {
    /* On récupère la span du HTML dans laquelle on va stocker la réponse du serveur par son ID : "connexion" */
    const text = document.getElementById("connexion");

    /* On récupère le formulaire */
    const formulaire = document.getElementById('ajout');

    /* Gestion d'évènement si le formulaire est envoyé en appuyant sur le bouton */
    formulaire.addEventListener("submit", function (event) {
        event.preventDefault(); // Empêche le comportement par défaut du formulaire

        /* On démarre une requête au serveur */
        const xhr = new XMLHttpRequest();
        xhr.onreadystatechange = function () {
            if (xhr.readyState === XMLHttpRequest.DONE) {
                if (xhr.status !== 200) { /* Le serveur renvoie un code valide */
                    /* En cas d'erreur de la requête, on affiche le message d'erreur renvoyé par le serveur */
                    text.textContent = xhr.responseText;
                    text.className = "error";
                }
                else{
                    /*Sinon, on renvoie sur la page où l'on se situait avant le formulaire */
                    window.document.write((xhr.responseText));
                }
            }
        };

        /* Méthode envoyée au serveur */
        xhr.open("POST", formulaire.action, true);
        /* On définit les entêtes de la requête */
        xhr.setRequestHeader("Content-type", "application/x-www-form-urlencoded");

        /* On récupère tous les champs de formulaire à l'intérieur du formulaire */
        const formData = new FormData(formulaire);

        /* On transforme les données du formulaire en chaîne de requête */
        const encodedData = new URLSearchParams(formData).toString();

        /* On envoie la requête au serveur */
        xhr.send(encodedData);
    });
});
