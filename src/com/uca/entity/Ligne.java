//*Fichier représentant l'objet ligne*//

package com.uca.entity;

public class Ligne {

    private final int no;
    private final String nom;
    //On ajoute cet attribut pour deux raisons :
        //Dans un arrêt, on veut pouvoir mettre le terminus automatiquement, donc il faut le chrono max.
        //Dans un départ, on veut qu'un train ne soit pas deux fois au même endroit : il ne peut pas faire un départ s'il n'a pas fini sa ligne.
        //Ainsi, on a besoin de la durée pour empêcher un départ trop tôt.
    private float duree;

    /**
     * Constructeur.
     * Créé une nouvelle ligne.
     * @param no le numéro de ligne.
     * @param nom le nom de la ligne.
     * @param duree la durée de la ligne.
     */
    public Ligne(int no, String nom, float duree) {
        this.no = no;
        this.nom = nom;
        this.duree = duree;
    }

    /**
     * Constructeur.
     * Créé une nouvelle ligne.
     * @param no le numéro de ligne.
     * @param nom le nom de la ligne.
     */
    public Ligne(int no, String nom) {
        this.no = no;
        this.nom = nom;
    }

    /**
     * getNo.
     * @return le numéro de la ligne.
     */
    public int getNo() {
        return this.no;
    }

    /**
     * getNom.
     * @return le nom de la ligne.
     */
    public String getNom() {
        return this.nom;
    }

    /**
     * toString.
     * @return l'affichage d'une ligne.
     */
    public String toString(){
        return this.nom + "    "+ this.no + "\n";
    }

    /**
     * getDuree.
     * @return la durée de la ligne.
     */
    public float getDuree() {
        return this.duree;
    }

}

