package com.uca.gui;

import com.uca.entity.*;
import freemarker.template.TemplateException;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Générateur pour la page d'accueil (voir TrainGUI pour plus de détails)
 */
public class IndexGUI {

    /**
     * getIndex.
     * @return la page d'accueil.
     * @throws IOException en cas d'erreur de sortie.
     * @throws TemplateException en cas d'erreur lors de la génération du ftl.
     */
    public static String getIndex(List<Gare> gares, List<List<Gare>> gareLigne) throws IOException, TemplateException {
        Map<String, Object> input = new HashMap<>();
        input.put("title", "Bienvenue sur le site de gestion ferroviaire");
        input.put("gares", gares);
        input.put("lignes", gareLigne);

        return AbstractGUI.callTemplate("index.ftl", input);
    }
}