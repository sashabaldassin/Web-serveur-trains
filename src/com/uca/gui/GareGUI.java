package com.uca.gui;

import com.uca.entity.Gare;
import freemarker.template.TemplateException;
import java.io.IOException;
import java.util.*;

/**
 * Cette classe permet de générer les pages HTML qui concernent les gares
 */
public class GareGUI {

    /**
     * list.
     * @return la page HTML affichant toutes les gares.
     * @throws IOException en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String list(List<Gare> gares) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        //Titre
        input.put("title", "Gares");
        input.put("gares", gares);

        return AbstractGUI.callTemplate("gare.ftl", input);
    }

    /**
     * add.
     * @return page HTML permettant l'ajout d'une gare.
     * @throws IOException en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String add() throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        //Titre de la page
        input.put("title", "Ajouter une gare");


        return AbstractGUI.callTemplate("gare-add.ftl", input);
    }
}