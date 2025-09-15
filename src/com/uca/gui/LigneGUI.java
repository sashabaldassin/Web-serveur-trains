package com.uca.gui;

import com.uca.entity.Gare;
import freemarker.template.TemplateException;

import com.uca.entity.Ligne;

import java.io.IOException;
import java.util.*;

/**
 * Cette classe permet de générer les pages HTML qui concernent les lignes.
 */
public class LigneGUI {

    /**
     * list.
     * Retourne la page HTML affichant les lignes.
     * @param lignes liste contenant toutes les lignes de la base de données.
     * @return page HTML contenant toutes les lignes.
     * @throws IOException en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String list(List<Ligne> lignes) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        //Titre de la page
        input.put("title", "Lignes");
        input.put("lignes", lignes);

        return AbstractGUI.callTemplate("ligne.ftl", input);
    }

    /**
     * add.
     * @return la page de formulaire affichant les lignes.
     * @throws IOException en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String add(List<Gare> gares) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        //Titre de la page
        input.put("title", "Ajouter une ligne");
        input.put("gares", gares);

        return AbstractGUI.callTemplate("ligne-add.ftl", input);
    }
}