package com.uca.gui;

import com.uca.entity.Depart;
import com.uca.entity.Gare;
import freemarker.template.TemplateException;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

import static com.uca.dao.DepartDAO.dureeLigne;

/**
 * Cette classe permet de générer les pages HTML qui concernent les itinéraires
 */

public class ItineraireGUI {

    /**
     * formulaire.
     *
     * @param gares la liste de toutes les gares de la base de données.
     * @return page HTML pour chercher un itinéraire.
     * @throws IOException       en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String formulaire(List<Gare> gares) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        //Titre de la page
        input.put("title", "Rechercher un itinéraire");
        input.put("gares", gares);

        return AbstractGUI.callTemplate("itineraire.ftl", input);
    }

    /**
     * list.
     *
     * @param train la liste des trains.
     * @return la liste des trains trouvés pour l'itinéraire.
     * @throws IOException       en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String list(List<Depart> train) throws IOException, TemplateException {
        List<Map<String, Object>> trainsList = new ArrayList<>();

        for (Depart depart : train) {
            Map<String, Object> trainMap = new HashMap<>();
            trainMap.put("depart", depart);
            try {
                String duree = dureeLigne(depart);
                trainMap.put("duree", duree);
            } catch (SQLException e) {
                // Gérer l'exception
                e.printStackTrace();
            }
            trainsList.add(trainMap);
        }

        Map<String, Object> input = new HashMap<>();
        input.put("title", "Trains trouvés pour l'itinéraire");
        input.put("trains", trainsList);

        try {
            return AbstractGUI.callTemplate("itineraireSimple.ftl", input);
        } catch (IOException | TemplateException e) {
            // Gérer l'exception
            e.printStackTrace();
            throw e;
        }
    }


    /**
     * list.
     *
     * @param trains la liste des trains.
     * @return la liste des trains trouvés pour l'itinéraire avec correspondance.
     * @throws IOException       en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String listC(List<List<Depart>> trains) throws IOException, TemplateException {
            List<Map<String, Object>> trainsList = new ArrayList<>();

            for (List<Depart> itinerary : trains) {
                Map<String, Object> itineraryMap = new HashMap<>();
                List<Map<String, Object>> departures = new ArrayList<>();

                for (Depart depart : itinerary) {
                    Map<String, Object> departMap = new HashMap<>();
                    departMap.put("depart", depart);
                    try {
                        String duree = dureeLigne(depart);
                        departMap.put("duree", duree);
                    } catch (SQLException e) {
                        // Gérer l'exception
                        e.printStackTrace();
                    }
                    departures.add(departMap);
                }

                itineraryMap.put("departures", departures);
                trainsList.add(itineraryMap);
            }

            Map<String, Object> input = new HashMap<>();
            input.put("title", "Trains trouvés pour l'itinéraire");
            input.put("trains", trainsList);

            try {
                return AbstractGUI.callTemplate("iteneraireC.ftl", input);
            } catch (IOException | TemplateException e) {
                // Gérer l'exception
                e.printStackTrace();
                throw e;
            }
        }
    }