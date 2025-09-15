package com.uca.gui;

import freemarker.template.TemplateException;

import com.uca.entity.Train;

import java.io.IOException;
import java.util.*;

/**
 * Cette classe permet de générer les pages HTML qui concernent les trains
 */
public class TrainGUI {

    /**
     * @param trains liste contenant tous les trains de la base de données.
     * @return retourne la page HTML affichant les trains dans une liste
     * @throws IOException en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String list(List<Train> trains) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        //Titre de la page
        input.put("title", "Trains");
        input.put("trains", trains);

        return AbstractGUI.callTemplate("train.ftl", input);
    }

    /**
     * add.
     * @return retourne la page du formulaire pour ajouter un train
     * @throws IOException en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String add() throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        //Titre de la page
        input.put("title", "Ajouter un train");

        return AbstractGUI.callTemplate("train-add.ftl", input);
    }

}
