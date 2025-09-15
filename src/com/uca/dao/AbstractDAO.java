package com.uca.dao;

import java.sql.*;
import java.util.*;

/**
 * Classe abstraite d'objet d'accès aux données (Data Access Object)
 * Cette classe est paramétrée par un type d'objet
 * dont les instances sont stockée dans une seule table.
 */
public abstract class AbstractDAO<P> {

    // nom de la table
    protected final String tableName;

    protected AbstractDAO(String tableName) {
        this.tableName = tableName;
    }

    /**
     * getFromResultSet.
     * @return  un object à partir d'un tuple
     * qui contient toutes les colonnes de la table.
     */
    protected abstract P getFromResultSet(ResultSet rs) throws SQLException;

    /**
     * getAll.
     * @return  la liste qui contient tous les objets.
     */
    public List<P> getAll() throws SQLException {
        return getSelectStar(String.format("SELECT * FROM %s", this.tableName));
    }

    /**
     * getAllGare.
     * @return toutes les gares de la ville dans l'ordre alphabétique.
     * @throws SQLException en cas d'erreur de requête.
     */
    public List<P> getAllGare() throws SQLException {
        return getSelectStar(String.format("SELECT * FROM %s ORDER BY Ville ASC", this.tableName));
    }

    /**
     * getArret.
     * @param noLigne le numéro de la ligne.
     * @return la liste qui contient tous les arrêts d'une ligne.
     */
    public List<P> getArret(int noLigne) throws SQLException {
        String query = "SELECT * FROM arret WHERE NoLigne = ? ORDER BY rang ASC";
        return getSelectStar(query, noLigne);
    }

    /**
     * getItineraire.
     * @param noLigne le numéro de la ligne.
     * @return tous les trains qui passent sur la ligne.
     */
    public List<P> getItineraire(int noLigne) throws SQLException {
        String query = "SELECT * FROM TRAIN INNER JOIN DEPART ON TRAIN.NoTrain = DEPART.NoTrain WHERE DEPART.NoLigne = ?";
        return getSelectStar(query, noLigne);
    }

    /**
     * getDepart.
     * @param noTrain le numéro du train.
     * @return la liste contenant tous les départs du train.
     * @throws SQLException en cas d'erreur de requête.
     */
    public List<P> getDepart(int noTrain) throws SQLException {
        String query = "SELECT * FROM depart WHERE NoTrain = ? ORDER BY heure ASC;";
        return getSelectStar(query, noTrain);
    }

    /**
     * getGaresLigne.
     * @param noLigne le numéro de la ligne.
     * @return la liste contenant toutes les gares d'une ligne.
     * @throws SQLException en cas d'erreur de requête.
     */
    public List<P> getGaresLigne(int noLigne) throws SQLException {
        String query = "SELECT * FROM Gare JOIN ARRET ON Gare.noGare = Arret.noGare WHERE NoLigne = ? ORDER BY RANG ASC";
        return getSelectStar(query, noLigne);
    }



    /**
     * getSelectStar.
     * @param query la chaîne de caractères contenant la requête SQL.
     * @param no le paramère à mettre à la place du "?" dans la requête.
     *@return une liste d'objets contenant le résultat de la requête SQL.
     */
    protected List<P> getSelectStar(String query, int no) throws SQLException {
        // on récupère une connection depuis connection pool
        Connection connection = ConnectionPool.getConnection();
        // on définit une liste où on stocke les résultats
        List<P> objects = new ArrayList<>();
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Pour avoir toutes les valeurs d'une table, il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur, elle est interne aux fonctions.

            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, no); // Set the value of the first parameter to noLigne
            ResultSet resultSet = preparedStatement.executeQuery();

            // tant qu'il reste des résultats
            while (resultSet.next()) {
                // on convertit le tuple en object
                P o = getFromResultSet(resultSet);
                objects.add(o);
            }
        } catch (SQLException e) {
            // en cas d'erreur, on annule la transaction
            connection.rollback();
            throw (e);
        }
        // on valide la transaction
        connection.commit();
        // on rend la connection
        ConnectionPool.releaseConnection(connection);

        return objects;
    }

    /**
     * getSelectStar.
     * @param query la chaîne de caractères contenant la requête SQL.
     *@return une liste d'objets contenant le résultat de la requête SQL.
     */
    protected List<P> getSelectStar(String query) throws SQLException {
        // on récupère une connection depuis connection pool
        Connection connection = ConnectionPool.getConnection();

        // on définit une liste où on stocke les résultats
        List<P> objects = new ArrayList<>();
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Pour avoir toutes les valeurs d'une table, il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur, elle est interne aux fonctions.

            // on exécute la requête SQL
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery();
            // tant qu'il reste des résultats
            while (resultSet.next()) {
                // on convertit le tuple en object
                P o = getFromResultSet(resultSet);
                objects.add(o);
            }
        } catch (SQLException e) {
            // en cas d'erreur, on annule la transaction
            connection.rollback();
            throw e;
        }
        // on valide la transaction
        connection.commit();
        // on rend la connection
        ConnectionPool.releaseConnection(connection);

        return objects;
    }
}
