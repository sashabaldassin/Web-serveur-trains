package com.uca.dao;

import com.uca.InvalidInputException;

import com.uca.entity.Depart;
import com.uca.entity.Ligne;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


/**
 * Classe permet de modifier les départs stockés dans la table DEPART.
 */
public class DepartDAO extends AbstractDAO<Depart> {

    private final static DepartDAO INSTANCE = new DepartDAO(); // l'unique instance de ce singleton

    /**
     * Constructeur.
     */
    protected DepartDAO() {
        super("DEPART");
    }

    /**
     * getInstance.
     * @return l'instance de la classe.
     */
    public static DepartDAO getInstance() {
        return INSTANCE;
    }

    /**
     * getFromResultSet.
     * Implémentation de la méthode abstraite héritée.
     * Elle transforme un tuple du ResultSet en un objet Depart.
     * @param rs tuple contenant les champs du nouvel objet Depart.
     * @return Un nouveau départ.
     * @throws SQLException en cas d'erreur de requête.
     */
    public Depart getFromResultSet(ResultSet rs) throws SQLException {
        return new Depart(rs.getInt("NoLigne"), rs.getFloat("Heure"), rs.getInt("NoTrain"), getNomLigne(rs.getInt("noLigne")), getTypeTrain(rs.getInt("noTrain")));
    }

    /**
     * retourneDepart.
     * @param ligne la ligne dont on veut la première ville.
     * @return la ville de départ.
     */
    public static String retourneDepart(String ligne) {
        String[] parts = ligne.split("-"); //On divise le nom de la ligne
        if (parts.length > 0) {
            return parts[0]; //On retourne la première partie
        } else {
            // Si la chaîne ne contient pas de tiret, retournez la chaîne entière
            return ligne;
        }
    }

    /**
     * retourneArrive.
     * @param ligne la ligne dont on veut la première ville.
     * @return la ville d'arrivée.
     */
    public static String retourneArrive(String ligne) {
        String[] parts = ligne.split("-"); //On divise le nom de la ligne
        if (parts.length > 0) {
            return parts[1]; //On retourne la première partie
        } else {
            // Si la chaîne ne contient pas de tiret, retournez la chaîne entière
            return ligne;
        }
    }

    /**
     * minHeureDepart.
     * Retourne l'heure minimale à laquelle un train pourra avoir un nouveau départ.
     * @param noTrain le train.
     * @return l'heure minimale.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static float minHeureDepart(int noTrain) throws SQLException {
        // Requête SQL pour obtenir le numéro de ligne du dernier départ du train
        Connection connection = ConnectionPool.getConnection();
        float maxChrono = 0.0f;
        float heureDernierDepart = 0.0f;
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur, elle est interne aux fonctions.

            PreparedStatement lastDepartStatement = connection.prepareStatement("SELECT * FROM depart WHERE NoTrain = ? ORDER BY heure DESC LIMIT 1;");
            lastDepartStatement.setInt(1, noTrain);
            ResultSet lastDepartResultSet = lastDepartStatement.executeQuery();
            int lastDepartNoLigne = 0;

            boolean dernierDepartExiste = false; // Booléen pour vérifier si un dernier départ existe
            if (lastDepartResultSet.next()) {
                dernierDepartExiste = true;
                lastDepartNoLigne = lastDepartResultSet.getInt("NoLigne");
                heureDernierDepart = lastDepartResultSet.getFloat("Heure");
            }

            //Requête SQL pour sélectionner le chrono du terminus de la ligne
            PreparedStatement maxChronoStatement = connection.prepareStatement("SELECT MAX(chrono) FROM arret WHERE NoLigne = ?;");
            maxChronoStatement.setInt(1, lastDepartNoLigne);
            ResultSet maxChronoResultSet = maxChronoStatement.executeQuery();
            if (maxChronoResultSet.next()) {
                maxChrono = maxChronoResultSet.getFloat(1);
            }

            // Vérifier si un dernier départ existe
            if (!dernierDepartExiste) {
                return 0.0f;
            }
        } catch (SQLException e) {
            connection.rollback(); //On annule la transaction en cas d'exception SQL levé
            throw e;
        }
        connection.commit(); //On sauvegarde la transaction dans la base de donnée
        ConnectionPool.releaseConnection(connection);
        return maxChrono + heureDernierDepart + 0.26f;
    }

    /**
     * dureeLigne.
     * Retourne l'heure minimale à laquelle un train pourra repartir après un départ.
     * @param depart le depart.
     * @return l'heure minimale.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static String dureeLigne(Depart depart) throws SQLException {
        // Requête SQL pour obtenir le numéro de ligne du dernier départ du train
        Connection connection = ConnectionPool.getConnection();
        float maxChrono = 0.0f;
        float heureDernierDepart = 0.0f;
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur, elle est interne aux fonctions.

            //Requête SQL pour sélectionner le chrono du terminus de la ligne
            PreparedStatement maxChronoStatement = connection.prepareStatement("SELECT MAX(chrono) FROM arret WHERE NoLigne = ?;");
            maxChronoStatement.setInt(1, depart.getNoLigne());
            ResultSet maxChronoResultSet = maxChronoStatement.executeQuery();
            if (maxChronoResultSet.next()) {
                maxChrono = maxChronoResultSet.getFloat(1);
            }

        } catch (SQLException e) {
            connection.rollback(); //On annule la transaction en cas d'exception SQL levé
            throw e;
        }
        connection.commit(); //On sauvegarde la transaction dans la base de donnée
        ConnectionPool.releaseConnection(connection);
        float heure = maxChrono + depart.getHeure();
        return String.format("%dh%02d", (int) heure % 24, (int) ((heure - (int)heure) * 60));
    }


    /**
     * lignePossibles.
     * @param noTrain le numéro du train du départ à ajouter.
     * @return la liste des lignes sur lesquelles le train peut repartir.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static List<Ligne> lignePossibles(int noTrain) throws SQLException {
        Connection connection = ConnectionPool.getConnection();
        List<Ligne> lignes = new ArrayList<>();
        try {
            connection.setAutoCommit(false); //Désactivation de l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur, elle est interne aux fonctions.

            //Requête pour sélectionner le nom de la ligne du dernier départ du train
            PreparedStatement lastDepartS = connection.prepareStatement("SELECT Nom FROM LIGNE WHERE noLigne = (SELECT NoLigne FROM depart WHERE NoTrain = ? AND Heure = (SELECT MAX(heure) FROM DEPART WHERE noTrain = ?));");
            lastDepartS.setInt(1, noTrain);
            lastDepartS.setInt(2, noTrain);
            ResultSet resultSet = lastDepartS.executeQuery();
            String NomLigne = "";
            if (resultSet.next()) {
                NomLigne = resultSet.getString("Nom");
            }

            PreparedStatement ps = connection.prepareStatement("SELECT * FROM LIGNE;");
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                if(retourneDepart(rs.getString("Nom")).equals(retourneArrive(NomLigne))){
                    lignes.add(new Ligne(rs.getInt("NoLigne"), rs.getString("Nom")));
                }
            }

        } catch (SQLException e) {
            connection.rollback(); //On annule la transaction en cas d'erreur
            throw e;
        } finally {
            connection.commit(); //On sauvegarde la transaction dans la base de donnée
            ConnectionPool.releaseConnection(connection);
        }
        return lignes;
    }




    /**
     * trainItineraire.
     * @param lignes la liste des lignes.
     * @return la liste des trains passant par les lignes respectant les itinéraires.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static List<Depart> trainItineraire(List<Integer> lignes) throws SQLException {
        List<Depart> trains = new ArrayList<>();
        for(int ligne : lignes){
            List<Depart> t = DepartDAO.getInstance().getItineraire(ligne);
            for(Depart train : t){
                if(!trains.contains(train)){
                    trains.add(train);
                }
            }
        }
        return trains;
    }

    /**
     * trainItineraireCorrespondance.
     * @param lignes la liste des lignes.
     * @return la liste des trains passant par les lignes respectant les itinéraires avec correspondance.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static List<List<Depart>> trainItineraireCorrespondance(List<List<Integer>> lignes) throws SQLException {
        List<List<Depart>> trains = new ArrayList<>();
        Connection connection = ConnectionPool.getConnection();
        try {
            // On parcourt chaque ligne
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur, elle est interne aux fonctions.

            for (List<Integer> ligne : lignes) {
                List<Depart> train = trainItineraire(ligne);

                PreparedStatement ps = connection.prepareStatement("SELECT MAX(chrono) AS max_chrono FROM ARRET WHERE noLigne = ?;");
                ps.setInt(1, ligne.get(0));
                ResultSet rs = ps.executeQuery();
                float maxChrono = 0;
                if (rs.next()) {
                    maxChrono = rs.getFloat("max_chrono");
                }

                // On parcourt chaque départ sur cette ligne
                for (int i = 0; i < train.size(); i++) {
                    Depart depart1 = train.get(i);

                    // Puis, on cherche les correspondances pour ce départ
                    for (int j = 0; j < train.size(); j++) {
                        if (i != j) { // Ne pas comparer le même départ
                            Depart depart2 = train.get(j);

                            // On vérifie si l'heure de départ du deuxième train est après l'heure d'arrivée du premier train
                            if (depart2.getHeure() > (depart1.getHeure() + maxChrono) && depart1.getNoLigne()!=(depart2.getNoLigne()) && depart1.getNoLigne()==lignes.get(0).get(0)) {
                                // Créer un nouvel itinéraire avec cette correspondance
                                List<Depart> itineraire = new ArrayList<>();
                                itineraire.add(depart1);
                                itineraire.add(depart2);
                                trains.add(itineraire);
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            connection.rollback(); //On annule la transaction en cas d'exception SQL levé
            throw e;
        }
        connection.commit(); //On sauvegarde la transaction dans la base de donnée
        ConnectionPool.releaseConnection(connection);
        return trains;
    }


    /**
     * getNomLigne.
     * Retourne le nom d'une ligne à l'aide de son numéro.
     * @param noLigne le numéro de la ligne.
     * @return le nom de la ligne.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static String getNomLigne(int noLigne) throws SQLException {
        Connection connection = ConnectionPool.getConnection();
        String nom = "";
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur, elle est interne aux fonctions.

            PreparedStatement preparedStatement = connection.prepareStatement("SELECT Nom FROM LIGNE WHERE NoLigne = ?;");
            preparedStatement.setInt(1, noLigne);
            ResultSet resultSet = preparedStatement.executeQuery();
            //On récupère le résultat de la requête SQL
            if (resultSet.next()) {
                nom = resultSet.getString("Nom");
            }
        } catch (SQLException e) {
            connection.rollback(); //On annule la transaction en cas d'exception SQL levé
            throw e;
        }
        connection.commit();
        ConnectionPool.releaseConnection(connection);
        return nom;
    }

    /**
     * getTypeTrain.
     * Retourne le type du train.
     * @param noTrain le numéro de la ligne.
     * @return le nom de la ligne
     * @throws SQLException en cas d'erreur de requête.
     */
    public static String getTypeTrain(int noTrain) throws SQLException {
        Connection connection = ConnectionPool.getConnection();
        String type = "";
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur, elle est interne aux fonctions.

            PreparedStatement preparedStatement = connection.prepareStatement("SELECT Type FROM Train WHERE NoTrain = ?;");
            preparedStatement.setInt(1, noTrain);
            ResultSet resultSet = preparedStatement.executeQuery();
            //On récupère le résultat de la requête SQL
            if (resultSet.next()) {
                type = resultSet.getString("Type");
            }
        }  catch (SQLException e) {
            connection.rollback(); //On annule la transaction en cas d'exception SQL levé
            throw e;
        }
        connection.commit(); //On sauvegarde la transaction dans la base de donnée
        ConnectionPool.releaseConnection(connection);
        return type;
    }

    /**
     * add.
     * Insère un nouveau départ à la base de données.
     * @param depart le nouveau départ à insérer.
     * @throws SQLException en cas d'erreur de requête.
     * @throws InvalidInputException si l'utilisateur remplit mal le formulaire.
     */
    public void add(Depart depart) throws SQLException, InvalidInputException {
        Connection connection = ConnectionPool.getConnection();
        try {
            connection.setAutoCommit(false); //Désactivation de l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE); //Niveau d'isolation
            //Tout dépend de l'utilisateur dans les requêtes suivantes.
            //On veut garantir qu'aucune autre transaction ne peut modifier les données accédées par cette transaction en cours,
            // et que toutes les modifications apportées par une transaction sont visibles uniquement après la fin de cette transaction

            // Requête SQL pour obtenir le numéro de ligne du dernier départ du train
            PreparedStatement lastDepartStatement = connection.prepareStatement("SELECT NoLigne FROM depart WHERE NoTrain = ? ORDER BY heure DESC LIMIT 1;");
            lastDepartStatement.setInt(1, depart.getNoTrain());
            ResultSet lastDepartResultSet = lastDepartStatement.executeQuery();
            int lastDepartNoLigne = 0; // Définir une valeur par défaut
            if (lastDepartResultSet.next()) {
                lastDepartNoLigne = lastDepartResultSet.getInt("NoLigne");
            }

            //Requête SQL pour sélectionner le chrono du terminus de la ligne
            PreparedStatement maxChronoStatement = connection.prepareStatement("SELECT MAX(chrono) AS max_chrono FROM arret WHERE NoLigne = ?;");
            maxChronoStatement.setInt(1, lastDepartNoLigne);
            ResultSet maxChronoResultSet = maxChronoStatement.executeQuery();
            float maxChrono = 0.0f;
            if (maxChronoResultSet.next()) {
                maxChrono = maxChronoResultSet.getFloat("max_chrono");
            }

            //Requête SQL pour vérifier que le train n'ait pas un nouveau départ avant d'avoir eu le temps de finir sa ligne
            PreparedStatement overlapStatement = connection.prepareStatement("SELECT COUNT(*) FROM depart WHERE ABS(heure - ?) < ? AND NoTrain = ?;");
            overlapStatement.setFloat(1, depart.getHeure());
            overlapStatement.setFloat(2, (maxChrono + 0.25f));
            overlapStatement.setInt(3, depart.getNoTrain());
            ResultSet resultSet = overlapStatement.executeQuery();

            if (resultSet.next() && resultSet.getInt(1) > 0) {
                throw new InvalidInputException("Le train n'est pas encore arrivé au bout de la ligne");
            }

            overlapStatement = connection.prepareStatement("SELECT heure FROM depart WHERE noTrain = ?;");
            overlapStatement.setFloat(1, depart.getNoTrain());
            resultSet = overlapStatement.executeQuery();
            boolean departExiste = false;
            if(resultSet.next()){
                if(!resultSet.wasNull()){
                    departExiste = true;
                }
            }

            //On vérifie que le nouveau départ du train soit le terminus de sa dernière ligne empruntée
            //Le train ne peut pas se téléporter d'un endroit à un autre
            if(!retourneArrive(getNomLigne(lastDepartNoLigne)).equals(retourneDepart(depart.getNomLigne())) && departExiste){
                String message = String.format("Le train ne peut pas se téléporter. Il doit repartir de %s !", retourneArrive(getNomLigne(lastDepartNoLigne)));
                throw new InvalidInputException(message);
            }
            // Insertion du nouveau départ si aucune condition n'est violée
            //On oblige à insérer en dernier pour qu'un train soit obligé de partir une fois sa ligne terminée et au bon endroit.
            //Seulement la condition de la boucle de 24h n'est pas respectée. Il peut ne pas retourner au début sur le dernier départ.
            PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO depart VALUES (?, ?, ?);");
            preparedStatement.setInt(1, depart.getNoLigne());
            preparedStatement.setFloat(2, depart.getHeure());
            preparedStatement.setInt(3, depart.getNoTrain());
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            connection.rollback(); //On annule la transaction en cas d'erreur
            throw e;
        } finally {
            connection.commit(); //On sauvegarde la transaction dans la base de donnée
            ConnectionPool.releaseConnection(connection);
        }
    }

    /**
     * delete.
     * Supprime un départ.
     * @param noLigne le numéro de la ligne du départ.
     * @param heure l'heure du départ.
     * @param noTrain le numéro du train prenant ce départ.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static void delete(int noLigne, float heure, int noTrain) throws SQLException {
        //On peut supprimer n'importe quel départ et pas que celui de la fin.
        //Le train aura forcément le temps d'arriver au prochain départ, on peut imaginer qu'il ne prend pas de voyageurs sur la ligne ou qu'il reste à la gare
        //Si c'est la même gare.
        Connection connection = ConnectionPool.getConnection();
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            //Les valeurs de cette transaction ne sont pas données par l'utilisateur.
            //On garantit qu'une transaction peut lire plusieurs fois les mêmes données sans que celles-ci
            // soient modifiées par d'autres transactions.

            //Requête SQL pour supprimer le départ de la base de données.
            PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM depart WHERE NoLigne =? AND (heure > ? AND heure < ?) AND NoTrain = ?;");
            preparedStatement.setInt(1, noLigne);
            preparedStatement.setFloat(2, heure-0.1f); //Pour des raisons que j'ignore, cela ne supprime quand je mets la valeur exacte
            preparedStatement.setFloat(3, heure+0.1f); //J'ai donc essayé de faire par encadrement, une ligne ne pouvant pas durée moins de 15mn, cet encadrement ne peut supprimer qu'un départ
            preparedStatement.setInt(4, noTrain);
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            connection.rollback(); //On annule la transaction en cas d'exception SQL levé
            throw e;
        }

        connection.commit(); //On sauvegarde la transaction
        ConnectionPool.releaseConnection(connection);
    }
}
