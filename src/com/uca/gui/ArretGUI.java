package com.uca.gui;

import com.uca.entity.Gare;
import freemarker.template.TemplateException;
import com.uca.entity.Arret;
import java.io.IOException;
import java.util.*;

/**
 * Cette classe permet de générer les pages HTML qui concernent les arrêts.
 */
public class ArretGUI {

    /**
     * list
     * @param arrets la liste des arrêts d'une ligne.
     * @param noLigne le numéro de cette ligne (plus simple par un argument).
     * @param rang le rang à mettre dans l'url.
     * @param maxRang le rang maximum (terminus).
     * @return la page HTML affichant les lignes dans une liste.
     * @throws IOException en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    //Autant d'argument pour que ce soit plus simple et compréhensible dans le ftl
    public static String list(List<Arret> arrets, int noLigne, int rang, int maxRang, List<Gare> gares) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        //Formatage du titre
        String titre = String.format("Ligne %d", noLigne);
        input.put("title", titre);
        input.put("arrets", arrets);
        input.put("noligne", noLigne);
        input.put("rang", rang); //Rang k dans l'url
        input.put("maxRang", maxRang); //Empêché de pouvoir supprimer ce rang dans le ftl
        input.put("gares", gares);
        //input.put("trains", trains);

        return AbstractGUI.callTemplate("arret.ftl", input);
    }

    /**
     * add
     * @param noLigne le numéro de la ligne où on ajoute un arrêt
     * @param rang le rang actuel pour pouvoir l'afficher dans le ftl pour l'utilisateur.
     * @return page HTML permettant l'ajout d'un arrêt.
     * @throws IOException en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String add(int noLigne, int rang, List<Gare> gares) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        //Titre de la page
        input.put("title", "Ajouter un arrêt");
        input.put("noligne", noLigne);
        input.put("rang", rang);
        input.put("gares", gares);

        return AbstractGUI.callTemplate("arret-add.ftl", input);
    }
}