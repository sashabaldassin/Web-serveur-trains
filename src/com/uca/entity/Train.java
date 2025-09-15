//*Fichier représentant l'objet train*//

package com.uca.entity;

public class Train {

    private final int no;
    private final String type;

    /**
     * Constructeur.
     * Créé un nouveau train.
     * @param no le numéro du train.
     * @param type le type de train.
     */
    public Train(int no, String type) {
        this.no = no;
        this.type = type;
    }

    /**
     * getNo.
     * @return le numéro du train.
     */
    public int getNo() {
        return this.no;
    }

    /**
     * getType.
     * @return le type de train.
     */
    public String getType() {
        return this.type;
    }
}
