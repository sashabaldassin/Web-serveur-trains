package com.uca;

import com.uca.dao.*;
import com.uca.gui.*;

import com.uca.entity.*;
import freemarker.template.TemplateException;


import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


import static com.uca.dao.ArretDAO.getMaxRang;
import static com.uca.dao.LigneDAO.offNom;
import static spark.Spark.*;


public class StartServer {

    /**
     * getAccueil.
     * @return la page d'accueil du site.
     * @throws SQLException en cas d'erreur de requête.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     * @throws IOException en cas d'erreur de sortie.
     */
    public static String getAccueil() throws SQLException, TemplateException, IOException {
        List<List<Gare>> gareLigne = new ArrayList<>();
        for(Ligne l : LigneDAO.getInstance().getAll()){
            gareLigne.add(GareDAO.getInstance().getGaresLigne(l.getNo()));
        }
        return IndexGUI.getIndex(GareDAO.getInstance().getAll(), gareLigne);
    }


    /**
     * Classe principale du serveur Spark
     * pour plus d'info : http://sparkjava.com/documentation
     */
    public static void main(String[] args) throws SQLException {

        // Configuration de Spark
        staticFiles.location("/static/");
        port(8081);

        // initialisation du pool de connections
        ConnectionPool.init();

        // Création de la base de données, si besoin
        DBInitializer.init();

        /**
         * Définition des routes
         */


//***************************************************************************************************************************************************//

        /*********************************************************************
         * *******************************************************************
         *                            ACCUEIL                                *
         *********************************************************************
         *********************************************************************/

//***************************************************************************************************************************************************//

        /**
         * Renvoie à l'index de l'application.
         */
        get("/", (req, res) -> getAccueil());

        /**
         * Requête affichant la page d'accueil.
         */
        get("/accueil", (req, res) -> getAccueil());


//***************************************************************************************************************************************************//

        /*********************************************************************
         * *******************************************************************
         *                            TRAIN                                  *
         *********************************************************************
         *********************************************************************/

//***************************************************************************************************************************************************//

        /**
         * Page listant les trains.
         */
        get("/train", (req, res) -> TrainGUI.list(TrainDAO.getInstance().getAll()));

        /**
         * Requête pour l'ajout d'un nouveau train.
         */
        post("/train", (req, res) -> {
            int no = 0;
            String type = "";
            try {
                no = Integer.parseInt(req.queryParams("no"));
                type = req.queryParams("type");
            } catch (Exception e) {
                // en cas d'erreur de lecture des paramètres de la requête HTTP,
                // on retourne une erreur HTTP 400
                halt(400, "un paramètre est manquant ou n'est pas au bon format");
            }
            TrainDAO.getInstance().add(new Train(no, type));
            return TrainGUI.list(TrainDAO.getInstance().getAll());
        });


        /**
         *  Page du formulaire pour l'ajout d'un nouveau train.
         */
        get("/train/ajout", (req, res) -> TrainGUI.add());


        /**
         *  Requête pour la suppression d'un train.
         */
        post("/train/supprimer", (req, res) -> {
            int no = Integer.parseInt(req.queryParams("no"));
            TrainDAO.delete(no);
            // une fois le train supprimé,
            // on redirige le client sur la page listant les trains avec une redirection
            // temporaire
            res.redirect("/train");
            return "";
        });

        // gestion des exceptions InvalidInputException
        // Cette exception est levée quand un paramètre d'une requête est invalide
        exception(InvalidInputException.class, (exception, req, res) -> {
            // On retourne le code HTTP 400 signifiant une erreur dans la requête du client
            // plus d'info : https://fr.wikipedia.org/wiki/Liste_des_codes_HTTP
            res.status(400);

            // On précise ici le corps de la page retournée
            // avec le message stocké dans l'exception
            res.body(exception.getMessage());
        });
//***************************************************************************************************************************************************//

        /*********************************************************************
         * *******************************************************************
         *                            LIGNE                                  *
         *********************************************************************
         *********************************************************************/

//***************************************************************************************************************************************************//
        /**
         * Page listant les lignes.
         */
        get("/ligne", (req, res) -> LigneGUI.list(LigneDAO.getInstance().getAll()));


        /**
         * Requête pour l'ajout d'une nouvelle ligne.
         */
        post("/ligne", (req, res) -> {
            int no = 0;
            String depart;
            String arrivee;
            float duree = 0.0f;
            String ligne = "";

            try {
                no = Integer.parseInt(req.queryParams("no"));
                depart = req.queryParams("depart");
                arrivee = req.queryParams("arrivee");
                duree = Float.parseFloat(req.queryParams("Duree"));
                ligne = String.format("%s-%s", depart,arrivee);
                offNom(ligne); //On vérifie que le paramètre est donné sous le bon format
            } catch (InvalidInputException e) {
                halt(400, "Le format du nom de la ligne est incorrect. Le format attendu est Nomville-Nomville.");
            } catch (Exception e) {
                halt(400, "un paramètre est manquant ou n'est pas au bon format");
            }
            LigneDAO.getInstance().add(new Ligne(no, ligne, duree));
            return LigneGUI.list(LigneDAO.getInstance().getAll());
        });


        /**
         * Page du formulaire pour l'ajout d'une nouvelle ligne.
         */
        get("/ligne/ajout", (req, res) -> LigneGUI.add(GareDAO.getInstance().getAllGare()));


        /**
         *  Requête pour la suppression d'un train
         */
        post("/ligne/supprimer", (req, res) -> {
            LigneDAO.delete(Integer.parseInt(req.queryParams("no")));
            res.redirect("/ligne");
            return "";
        });

        exception(InvalidInputException.class, (exception, req, res) -> {
            res.status(400);
            res.body(exception.getMessage());
        });

//***************************************************************************************************************************************************//

        /*****************************************************************/
        /*****************************************************************/
        /**************************** Arrêts *****************************/
        /*****************************************************************/
        /*****************************************************************/

//***************************************************************************************************************************************************//

        /**
         * Afficher la page des arrêts d'une ligne.
         */
        get("/arret", (req, res) -> {
            int noLigne = Integer.parseInt(req.queryParams("noligne"));
            return ArretGUI.list(ArretDAO.getInstance().getArret(noLigne), noLigne, getMaxRang(noLigne), getMaxRang(noLigne), GareDAO.getInstance().getGaresLigne(noLigne));
        });


        /**
         * Afficher la page d'ajout d'arrêts.
         */
        get("/arret/ajout", (req, res) -> {
            int noLigne = Integer.parseInt(req.queryParams("noligne"));
            return ArretGUI.add(noLigne, getMaxRang(noLigne), GareDAO.getInstance().getAllGare());
        });


        /**
         * Requête pour ajouter un nouvel arrêt.
         */
        post("/arret", (req, res) -> {
            String ville = "";
            float chrono = 0;
            int noLigne = 0;
            int rang = 0;
            try {
                noLigne = Integer.parseInt(req.queryParams("noligne"));
                ville = req.queryParams("Ville");
                chrono = Float.parseFloat(req.queryParams("chrono"));
                rang = Integer.parseInt(req.queryParams("rang"));
            } catch (Exception e) {
                halt(400, "un paramètre est manquant ou n'est pas au bon format");
            }
            ArretDAO.getInstance().add(new Arret(noLigne, rang, ville, chrono, GareDAO.getNoGare(ville)), rang);
            return ArretGUI.list(ArretDAO.getInstance().getArret(noLigne), noLigne, rang, getMaxRang(noLigne), GareDAO.getInstance().getGaresLigne(noLigne));
        });


        /**
         * Requête pour la suppression d'un arrêt.
         */
        post("/arret/supprimer", (req, res) -> {
            int noLigne = Integer.parseInt(req.queryParams("noligne"));
            int rang = Integer.parseInt(req.queryParams("rang"));
            // Supprimer l'arrêt en utilisant la méthode delete de votre DAO
            ArretDAO.delete(noLigne, rang);
            // Rediriger vers la page listant les arrêts de la ligne concernée
            res.redirect("/arret?noligne=" + noLigne);
            return "";
        });

//***************************************************************************************************************************************************//

        /******************************************************************/
        /******************************************************************/
        /**************************** Départs *****************************/
        /******************************************************************/
        /******************************************************************/

//***************************************************************************************************************************************************//

        /**
         * Page affichant la liste des départs d'un train.
         */
        get("/depart", (req, res) -> {
            int noTrain = Integer.parseInt(req.queryParams("notrain"));
            return DepartGUI.list(DepartDAO.getInstance().getDepart(noTrain), noTrain);
        });


        /**
         * Page affichant le formulaire pour ajouter un départ.
         */
        get("/depart/ajout", (req, res) -> {
            int noTrain = Integer.parseInt(req.queryParams("notrain"));
            float minHeure = DepartDAO.minHeureDepart(noTrain);
            return DepartGUI.add(minHeure, DepartDAO.lignePossibles(noTrain), noTrain);
        });


        /**
         * Requête pour l'ajout d'un nouveau départ.
         */
        post("/depart", (req, res) -> {
            int noTrain = 0;
            float heure = 0;
            int noLigne = 0;
            try {
                noTrain = Integer.parseInt(req.queryParams("notrain"));
                noLigne = Integer.parseInt(req.queryParams("noligne"));
                heure = Float.parseFloat(req.queryParams("heure"));
            } catch (Exception e) {
                halt(400, "un paramètre est manquant ou n'est pas au bon format");
            }
            DepartDAO.getInstance().add(new Depart(noLigne, heure, noTrain, DepartDAO.getNomLigne(noLigne), DepartDAO.getTypeTrain(noTrain)));
            return DepartGUI.list(DepartDAO.getInstance().getDepart(noTrain), noTrain);
        });


        /**
         * Requête pour la suppression d'un départ.
         */
        post("/depart/supprimer", (req, res) -> {
            int noLigne = Integer.parseInt(req.queryParams("noligne"));
            int noTrain = Integer.parseInt(req.queryParams("notrain"));
            float heure = Float.parseFloat(req.queryParams("heure"));
            // Supprimer le départ en utilisant la méthode delete de votre DAO
            DepartDAO.delete(noLigne, heure, noTrain);
            // Rediriger vers la page listant les départs du train concerné
            res.redirect("/depart?notrain=" + noTrain);

            return "";
        });

//***************************************************************************************************************************************************//

        /*****************************************************************/
        /*****************************************************************/
        /************************* Itinéraires ***************************/
        /*****************************************************************/
        /*****************************************************************/

//***************************************************************************************************************************************************//

        /**
         * Afficher la page pour sélectionner un itinéraire.
         */
        get("/recherche", (req, res) -> ItineraireGUI.formulaire(GareDAO.getInstance().getAllGare()));

        /**
         * Requête pour trouver l'itinéraire demandé.
         */
        post("/recherche", (req, res) -> {
            String depart = req.queryParams("gdepart");
            String arrivee = req.queryParams("garrivee");
            String correspondance = req.queryParams("correspondance");
            //L'utilisateur souhaite une correspondance
            if (correspondance != null && correspondance.equals("true")) {
                return ItineraireGUI.listC(DepartDAO.trainItineraireCorrespondance(LigneDAO.trouveLigneCorrespondance(depart, arrivee)));
            }
            return ItineraireGUI.list(DepartDAO.trainItineraire(LigneDAO.trouveLigne(depart, arrivee)));
        });


//***************************************************************************************************************************************************//

        /*****************************************************************/
        /*****************************************************************/
        /***************************** Gare ******************************/
        /*****************************************************************/
        /*****************************************************************/

//***************************************************************************************************************************************************//


        /**
         * Afficher la page de toutes les gares.
         */
        get("/gare", (req, res) -> GareGUI.list(GareDAO.getInstance().getAllGare()));


        /**
         * Afficher la page d'ajout d'une gare.
         */
        get("/gare/ajout", (req, res) -> GareGUI.add());


        /**
         * Requête pour ajouter une nouvelle gare.
         */
        post("/gare", (req, res) -> {
            String ville = "";
            float longitude = 0;
            int noGare = 0;
            float latitude = 0;
            try {
                noGare = Integer.parseInt(req.queryParams("nogare"));
                ville = req.queryParams("Ville");
                longitude = Float.parseFloat(req.queryParams("longitude"));
                latitude = Float.parseFloat(req.queryParams("latitude"));
            } catch (Exception e) {

                halt(400, "un paramètre est manquant ou n'est pas au bon format");
            }
            GareDAO.getInstance().add(new Gare(noGare, ville, longitude, latitude));
            return GareGUI.list(GareDAO.getInstance().getAllGare());
        });


        /**
         * Requête pour la suppression d'une gare.
         */
        post("/gare/supprimer", (req, res) -> {
            int noGare = Integer.parseInt(req.queryParams("gare"));
            GareDAO.delete(noGare);
            // Rediriger vers la page listant toutes les gares
            res.redirect("/gare");
            return "";
        });


        //***************************************************************************************************************************************************//

        /*****************************************************************/
        /*****************************************************************/
        /***************************** BDD ******************************/
        /*****************************************************************/
        /*****************************************************************/

//***************************************************************************************************************************************************//

        /**
         * Requête pour remplir la base de données.
         */
        get("/bdd", (req, res) -> {
            bdd.affecteBDD();
            return getAccueil();
        });
    }
}
