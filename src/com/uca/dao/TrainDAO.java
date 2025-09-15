package com.uca.dao;

import com.uca.InvalidInputException;
import com.uca.entity.*;
import java.sql.*;


/**
 * Classe permet de modifier les trains stockés dans la table TRAIN.
 * Elle est un singleton, c'est-à-dire une classe qui n'a qu'une seule instance
 * Plus d'info : https://fr.wikipedia.org/wiki/Singleton_(patron_de_conception)
 */
public class TrainDAO extends AbstractDAO<Train> {

    // l'unique instance de ce singleton
    private final static TrainDAO INSTANCE = new TrainDAO();

    protected TrainDAO() {
        super("TRAIN");
    }

    /**
     * getInstance.
     * @return l'instance de la classe.
     */
    public static TrainDAO getInstance() {
        return INSTANCE;
    }


    /**
     * getFromResultSet.
     * @param rs tuple contenant le résultat.
     * @return le tuple transformé en objet Train.
     * @throws SQLException
     */
    public Train getFromResultSet(ResultSet rs) throws SQLException {
        return new Train(rs.getInt("notrain"), rs.getString("type"));
    }


    /**
     * add.
     * Insère un nouveau train.
     * @param train le train.
     * @throws SQLException en cas d'erreur de requête.
     * @throws InvalidInputException en cas d'erreur de remplissage de formulaire.
     */
    public void add(Train train) throws SQLException, InvalidInputException {
        Connection connection = ConnectionPool.getConnection();
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            //Tout dépend de l'utilisateur dans les requêtes suivantes.
            //On veut garantir qu'aucune autre transaction ne peut modifier les données accédées par cette transaction en cours,
            // et que toutes les modifications apportées par une transaction sont visibles uniquement après la fin de cette transaction

            PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO train(notrain, type) VALUES (?, ?);");
            preparedStatement.setInt(1, train.getNo());
            preparedStatement.setString(2, train.getType());
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            // dès qu'une exception SQL est levée, il faut annuler la transaction
            connection.rollback();

            // on récupère le code de l'état SQL
            String sqlState = (e).getSQLState();

            // dans le cas où c'est une erreur due à une violation de la clé primaire
            if (sqlState.equalsIgnoreCase("23505")) {
                String message = String.format("le train de numéro %s existe déjà", train.getNo());
                throw new InvalidInputException(message);
            }

            throw e;
        }
        connection.commit();
        ConnectionPool.releaseConnection(connection);
    }


    public static void delete(int no) throws SQLException {
        Connection connection = ConnectionPool.getConnection();

        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            //Les valeurs de cette transaction ne sont pas données par l'utilisateur.
            //On garantit qu'une transaction peut lire plusieurs fois les mêmes données sans que celles-ci
            // soient modifiées par d'autres transactions.

            PreparedStatement preparedStatement = connection.prepareStatement("DELETE FROM train WHERE notrain =?;");
            preparedStatement.setInt(1, no);
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            // dès qu'une exception SQL est levée, il faut annuler la transaction
            connection.rollback();
            // on propage l'exception
            throw e;
        }

        connection.commit();
        ConnectionPool.releaseConnection(connection);
    }
}
