//*Fichier représentant l'objet arrêt*//

package com.uca.entity;

public class Arret {

    private final int noLigne;
    private final int rang;
    private final String ville;
    private final float chrono;
    private final int noGare;

    /**
     * Constructeur.
     * Crée un nouvel arrêt.
     * @param noLigne numéro de la ligne.
     * @param rang numéro de rang.
     * @param ville la ville où se situe l'arrêt.
     * @param chrono le chrono pour atteindre l'arrêt.
     * @param noGare le numéro de la gare où il y a un arrêt.
     */
    public Arret(int noLigne, int rang, String ville, float chrono, int noGare) {
        this.noLigne = noLigne;
        this.rang = rang;
        this.ville = ville;
        this.chrono = chrono;
        this.noGare = noGare;
    }

    /**
     * getNoLigne.
     * @return le numéro de ligne de l'arrêt.
     */
    public int getNoLigne() {
        return this.noLigne;
    }

    /**
     * getRang.
     * @return le rang de l'arrêt.
     */
    public int getRang() {
        return this.rang;
    }

    /**
     * getVille.
     * @return la ville dans laquelle se situe l'arrêt.
     */
    public String getVille(){
        return this.ville;
    }

    /**
     * getChrono.
     * @return le chrono pour arriver à cet arrêt.
     */
    public float getChrono(){
        return this.chrono;
    }

    /**
     * getCh.
     * @return le chrono de l'arrêt sous un format d'heures et de minutes.
     */
    public String getCh(){
        return String.format("%dh%02d", (int) chrono % 24, (int) ((chrono - (int)chrono) * 60));
    }

    /**
     * getNoGare.
     * @return le numéro de la gare où se situe cet arrêt.
     */
    public int getNoGare(){
        return this.noGare;
    }
}

