//*Fichier représentant l'objet départ*//

package com.uca.entity;

public class Depart {

    private final int noLigne;
    private final float heure;
    private final int noTrain;
    //Attributs pour afficher dans le ftl, plus simple pour l'utilisateur
    private String nomLigne;
    private String typeTrain;

    /**
     * Constructeur.
     * Créé un nouveau départ
     * @param noLigne numéro de la ligne.
     * @param heure l'heure du départ.
     * @param noTrain le numéro de train.
     */
    public Depart(int noLigne, float heure, int noTrain) {
        this.noLigne = noLigne;
        this.heure = heure;
        this.noTrain = noTrain;
    }

    /**
     * Constructeur.
     * Créé un nouveau départ
     * @param noLigne numéro de la ligne.
     * @param heure l'heure du départ.
     * @param noTrain le numéro de train.
     * @param nomLigne le nom de la ligne.
     * @param type le type du train.
     */
    public Depart(int noLigne, float heure, int noTrain, String nomLigne, String type) {
        this.noLigne = noLigne;
        this.heure = heure;
        this.noTrain = noTrain;
        this.nomLigne = nomLigne;
        this.typeTrain = type;
    }

    /**
     * getNoLigne.
     * @return le numéro de la ligne où se situe le départ.
     */
    public int getNoLigne() {
        return this.noLigne;
    }

    /**
     * getHeure.
     * @return l'heure du départ.
     */
    public float getHeure() {
        return this.heure;
    }

    /**
     * getH.
     * @return l'heure du départ sous format d'heures et de minutes.
     */
    public String getH() {return String.format("%dh%02d", (int) heure % 24, (int) ((heure - (int)heure) * 60));}

    /**
     * getNoTrain.
     * @return le numéro de train passant par ce départ.
     */
    public int getNoTrain(){
        return this.noTrain;
    }

    /**
     * getNomLigne.
     * @return le nom de la ligne.
     */
    public String getNomLigne() {
        return this.nomLigne;
    }

    /**
     * getTypeTrain.
     * @return le nom de la ligne.
     */
    public String getTypeTrain() {
        return this.typeTrain;
    }

    /**
     * decomposeLigne.
     * @return le nom des deux villes de la ligne dans un tableau.
     */
    public String decomposeLigne(int num) {
        String[] villes = this.nomLigne.split("-");
        if (villes.length != 2) {
            throw new IllegalArgumentException("La ligne doit être au format 'Ville1-Ville2'");
        }
        if(num == 1) {
            return villes[0];
        }
        return villes[1];
    }


}

