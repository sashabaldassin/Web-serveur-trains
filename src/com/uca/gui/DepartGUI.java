package com.uca.gui;


import com.uca.entity.Ligne;
import freemarker.template.TemplateException;
import com.uca.entity.Depart;
import java.io.IOException;
import java.util.*;

/**
 * Cette classe permet de générer les pages HTML qui concernent les départs.
 */
public class DepartGUI {

    /**
     * list.
     * @param departs la liste de tous les départs d'un train.
     * @param noTrain le numéro de train des départs pour le titre.
     * @return la page HTML affichant les départs dans une liste.
     * @throws IOException en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String list(List<Depart> departs, int noTrain) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        String titre = String.format("Départs du train n°%d", noTrain);
        //Titre de la page
        input.put("title", titre);
        input.put("departs", departs);
        input.put("noTrain", noTrain); //On ne peut pas utiliser les fichiers entity si la liste est vide

        return AbstractGUI.callTemplate("depart.ftl", input);
    }

    /**
     * add.
     * @param noTrain le numéro de train auquel on ajoute un départ.
     * @param minHeure l'heure minimale du nouveau départ.
     * @param lignes la liste des lignes déjà créée possible à mettre dans une balise SELECT pour que ce soit plus simple
     *               pour l'utilisateur.
     * @return retourne la page du formulaire pour ajouter une ligne.
     * @throws IOException en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String add(float minHeure, List<Ligne> lignes, int noTrain) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        //Titre
        input.put("title", "Ajouter un départ");
        input.put("notrain", noTrain);
        input.put("minHeure", minHeure);
        input.put("lignes", lignes);

        return AbstractGUI.callTemplate("depart-add.ftl", input);
    }
}