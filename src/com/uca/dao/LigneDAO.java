package com.uca.dao;

import com.uca.InvalidInputException;
import com.uca.entity.Ligne;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.uca.dao.DepartDAO.retourneArrive;
import static com.uca.dao.DepartDAO.retourneDepart;

/**
 * Classe qui permet de modifier les lignes stockées dans la table LIGNE.
 */
public class LigneDAO extends AbstractDAO<Ligne> {

    private final static LigneDAO INSTANCE = new LigneDAO(); // l'unique instance de ce singleton

    /**
     * Constructeur.
     */
    protected LigneDAO() {
        super("LIGNE");
    }

    /**
     * getInstance.
     * @return l'instance de la classe.
     */
    public static LigneDAO getInstance() {
        return INSTANCE;
    }

    /**
     * getFromResultSet.
     * Transforme un tuple du ResultSet en un objet Ligne.
     * Implémentation de la méthode abstraite héritée.
     * @param rs tuple contenant tous les champs pour créer la nouvelle Ligne.
     * @return une nouvelle Ligne.
     * @throws SQLException en cas d'erreur de requête.
     */
    public Ligne getFromResultSet(ResultSet rs) throws SQLException {
        return new Ligne(rs.getInt("NoLigne"), rs.getString("Nom"));
    }

    /**
     * offNom.
     * Vérifie que le nom de la ligne est correct. (Format : Nomville-Nomville)
     * Cette vérification est nécessaire pour la base de données, mais aussi pour que la méthode "retourneDepart" puisse
     * fontionner correctement.
     * @param nom nom de la ligne entré par l'utilisateur.
     * @throws InvalidInputException si l'utilisateur a fait une erreur lors du remplissage du formulaire.
     */
    public static void offNom(String nom) throws InvalidInputException {
        String motifRegex = "[A-Za-z]+-[A-Za-z]+"; //format accepté
        Pattern pattern = Pattern.compile(motifRegex);
        Matcher matcher = pattern.matcher(nom); //Vérification du nom de la ligne
        if (!matcher.matches()) {
            throw new InvalidInputException("Le format du nom de la ligne est incorrect. Le format attendu est NOM-NOM.");
        }
    }


    /**
     * trouveLigne.
     * @param ville1 la ville de départ.
     * @param ville2 la ville de départ.
     * @return toutes les lignes correspondant à l'itinéraire sans correspondance.
     * @throws InvalidInputException si l'utilisateur a fait une erreur lors du remplissage du formulaire.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static List<Integer> trouveLigne(String ville1, String ville2) throws InvalidInputException, SQLException {
        List<Integer> lignes = new ArrayList<>();
        Connection connection = ConnectionPool.getConnection();
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Pour rechercher des lignes, il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur.

            PreparedStatement pStatement = connection.prepareStatement("SELECT * FROM ligne "); //On sélectionne toutes les lignes
            ResultSet r = pStatement.executeQuery();
            while (r.next()) {
                int noLigne = r.getInt("NoLigne");
                String nom = r.getString("Nom");
                if (ville1.equals(retourneDepart(nom)) && ville2.equals(retourneArrive(nom)) && !lignes.contains(noLigne)){ //On cherche les lignes correspondantes
                    lignes.add(noLigne);
                }
            }
        } catch (SQLException e) {
            connection.rollback(); // On annule la transaction

            // on récupère le code de l'état SQL
            String sqlState = (e).getSQLState();

            // dans le cas où c'est une erreur due à une violation de la clé primaire
            if (sqlState.equalsIgnoreCase("23505")) {
                String message = "Cet itinéraire n'existe pas";
                throw new InvalidInputException(message);
            }
            throw e;
        }
        connection.commit(); //On sauvegarde la transaction
        ConnectionPool.releaseConnection(connection);
        return lignes;
    }

    /**
     * trouveLigneCorrespondance.
     * @param ville1 la ville de départ.
     * @param ville2 la ville de départ.
     * @return toutes les lignes correspondant à l'itinéraire avec une correspondance.
     * @throws InvalidInputException si l'utilisateur a fait une erreur lors du remplissage du formulaire.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static List<List<Integer>> trouveLigneCorrespondance(String ville1, String ville2) throws InvalidInputException, SQLException {
        List<Ligne> lignesDepart = new ArrayList<>(); //Liste pour stocker les lignes ayant la ville1 comme départ
        List<Ligne> lignesArrive = new ArrayList<>(); //Liste pour stocker les lignes ayant la ville2 comme arrivée
        List<List<Integer>> lignesTrouvees = new ArrayList<>(); //Liste finale contenant les itinéraires que l'on renverra
        Connection connection = ConnectionPool.getConnection();
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Pour rechercher des lignes, il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur.

            PreparedStatement pStatement = connection.prepareStatement("SELECT * FROM ligne "); //On sélectionne toutes les lignes pour les trier
            ResultSet r = pStatement.executeQuery();

            while (r.next()) {
                int noLigne = r.getInt("NoLigne");
                String nom = r.getString("Nom");
                Ligne l = new Ligne(noLigne, nom);
                if(ville1.equals(retourneDepart(nom)) && !ville2.equals(retourneArrive(nom))){ //Ville de départ
                    lignesDepart.add(l);
                } else if(!ville1.equals(retourneDepart(nom)) && ville2.equals(retourneArrive(nom))){ //Ville d'arrivée
                    lignesArrive.add(l);
                }
            }

            for(Ligne ldepart : lignesDepart){
                for(Ligne lArrive : lignesArrive ){
                    if(retourneDepart(lArrive.getNom()).equals(retourneArrive(ldepart.getNom()))){ //On cherche maintenant les lignes qui font une correspondance
                        List<Integer> avecCorrespondance = new ArrayList<>();
                        avecCorrespondance.add(ldepart.getNo());
                        avecCorrespondance.add(lArrive.getNo());
                        lignesTrouvees.add(avecCorrespondance);
                    }
                }
            }

        } catch (SQLException e) {
            connection.rollback(); // On annule la transaction

            // on récupère le code de l'état SQL
            String sqlState = (e).getSQLState();

            // dans le cas où c'est une erreur due à une violation de la clé primaire
            if (sqlState.equalsIgnoreCase("23505")) {
                String message = "Cet itinéraire n'existe pas";
                throw new InvalidInputException(message);
            }
            throw e;
        }
        connection.commit(); //On sauvegarde la transaction
        ConnectionPool.releaseConnection(connection);
        return lignesTrouvees;
    }


    /**
     * add.
     * Permet d'ajouter une ligne.
     * @param ligne L'objet Ligne à ajouter dans la base de données.
     * @throws SQLException en cas d'erreur de requête.
     * @throws InvalidInputException si l'utilisateur a fait une erreur lors du remplissage du formulaire.
     */
     public void add(Ligne ligne) throws SQLException, InvalidInputException {
        Connection connection = ConnectionPool.getConnection();
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE); // niveau d'isolation
            //Tout dépend de l'utilisateur dans les requêtes suivantes.
            //On veut garantir qu'aucune autre transaction ne peut modifier les données accédées par cette transaction en cours,
            // et que toutes les modifications apportées par une transaction sont visibles uniquement après la fin de cette transaction.

            //Ajout de la nouvelle ligne dans la base de données
            if(retourneDepart(ligne.getNom()).equals(retourneArrive(ligne.getNom()))){
                String message = "La gare de départ ne peut être égale à celle d'arrivée";
                throw new InvalidInputException(message);
            }
            PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO ligne(noligne, nom) VALUES (?, ?);");
            preparedStatement.setInt(1, ligne.getNo());
            preparedStatement.setString(2, ligne.getNom());
            preparedStatement.executeUpdate();

            //Création automatique du premier arrêt dès qu'une ligne est ajoutée en fonction de ses paramètres.

            preparedStatement = connection.prepareStatement("INSERT INTO arret VALUES (?, ?, ?, ?, ?);");
            preparedStatement.setInt(1, ligne.getNo()); // On remplit en fonction de la ligne que l'on vient d'ajouter
            preparedStatement.setInt(2, 0); //Premier rang est toujours 0
            preparedStatement.setString(3, retourneDepart(ligne.getNom())); // On récupère la ville de départ qui sera forcément toujours le premier arrêt
            preparedStatement.setInt(4, 0); //Chrono part toujours de 0
            preparedStatement.setInt(5, GareDAO.getNoGare(retourneDepart(ligne.getNom())));
            preparedStatement.executeUpdate();

            //Création automatique du terminus dès qu'une ligne est ajoutée en fonction de ses paramètres.

            preparedStatement = connection.prepareStatement("INSERT INTO arret VALUES (?, ?, ?, ?, ?);");
            preparedStatement.setInt(1, ligne.getNo()); // On remplit en fonction de la ligne que l'on vient d'ajouter
            preparedStatement.setInt(2, 1); //Au départ le terminus est de rang 1
            preparedStatement.setString(3, retourneArrive(ligne.getNom())); // On récupère la ville du terminus qui sera forcément toujours le dernier arrêt
            preparedStatement.setFloat(4, ligne.getDuree()); //Le dernier chrono sera la durée du trajet
            preparedStatement.setInt(5, GareDAO.getNoGare(retourneArrive(ligne.getNom())));
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            connection.rollback(); //Annulation de la transaction en cas d'exception SQL

            // on récupère le code de l'état SQL
            String sqlState = (e).getSQLState();

            // dans le cas où c'est une erreur due à une violation de la clé primaire
            if (sqlState.equalsIgnoreCase("23505")) {
                String message = String.format("la ligne de numéro %s existe déjà", ligne.getNo());
                throw new InvalidInputException(message);
            }
            // sinon propager l'erreur
            throw e;
        }
        connection.commit(); //On sauvegarde la transaction dans la base de données
        ConnectionPool.releaseConnection(connection);
    }

    /**
     * delete.
     * Permet de supprimer une ligne.
     * @param no le numéro de la ligne.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static void delete(int no) throws SQLException {
        Connection connection = ConnectionPool.getConnection();

        try {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ); // niveau d'isolation
            //Les valeurs de cette transaction ne sont pas données par l'utilisateur.
            //On garantit qu'une transaction peut lire plusieurs fois les mêmes données sans que celles-ci
            // soient modifiées par d'autres transactions.


            //*Requêtes SQL pour supprimer une ligne de la base de données*//

            //On peut enfin supprimer la ligne
            PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM ligne WHERE NoLigne =?;");
            preparedStatement.setInt(1, no);
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            // dès qu'une exception SQL est levée, il faut annuler la transaction
            connection.rollback();
            // on propage l'exception
            throw e;
        }
        
        connection.commit(); //On sauvegarde la transaction dans la base de données
        ConnectionPool.releaseConnection(connection);
    }
}
