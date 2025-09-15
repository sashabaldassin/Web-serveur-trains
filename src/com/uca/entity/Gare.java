//*Fichier représentant l'objet gare*//

package com.uca.entity;

public class Gare {

    private final int noGare;
    private final String ville;
    private final float longitude;
    private final float latitude;

    /**
     * Constructeur.
     * Crée une nouvelle gare.
     * @param noGare numéro de la gare.
     * @param ville la ville où se situe la gare.
     * @param longitude la longitude de la gare.
     * @param latitude la latitude de la gare.
     */
    public Gare(int noGare, String ville, float longitude, float latitude) {
        this.noGare = noGare;
        this.ville = ville;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /**
     * getNoGare.
     * @return le numéro de la gare.
     */
    public int getNoGare() {
        return this.noGare;
    }


    /**
     * getVille.
     * @return la ville dans laquelle se situe la gare.
     */
    public String getVille(){
        return this.ville;
    }


    /**
     * getLongitude.
     * @return la longitude de la gare.
     */
    public float getLongitude(){
        return this.longitude;
    }

    /**
     * getLatitude.
     * @return la latitude de la gare.
     */
    public float getLatitude(){
        return this.latitude;
    }


}

