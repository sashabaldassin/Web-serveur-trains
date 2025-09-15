package com.uca.dao;

import com.uca.InvalidInputException;
import com.uca.entity.Gare;
import java.sql.*;

import static com.uca.dao.DepartDAO.retourneArrive;
import static com.uca.dao.DepartDAO.retourneDepart;

/**
 * Classe permet de modifier les trains stockés dans la table gare
 */
public class GareDAO extends AbstractDAO<Gare> {

    private final static GareDAO INSTANCE = new GareDAO();

    /**
     * Constructeur.
     */
    protected GareDAO() {
        super("GARE");
    }

    /**
     * getInstance.
     * @return l'instance d'une classe.
     */
    public static GareDAO getInstance() {
        return INSTANCE;
    }

    /**
     * getFromResultSet.
     * @param rs le résultat de la requête SQL.
     * @return une Gare avec le ResultSet.
     * @throws SQLException en cas d'erreur de la requête.
     */
    public Gare getFromResultSet(ResultSet rs) throws SQLException {
        return new Gare(rs.getInt("noGare"), rs.getString("Ville"), rs.getFloat("Longitude"), rs.getFloat("Latitude"));
    }

    /**
     * getNoGare.
     * @param nom le nom de la ville où se situe la gare.
     * @return le numéro de la gare de la ville.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static int getNoGare(String nom) throws SQLException {
        Connection connection = ConnectionPool.getConnection();
        int noGare = 0;
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Pour avoir le numéro de gare, il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur.

            PreparedStatement preparedStatement = connection.prepareStatement("SELECT noGare FROM GARE WHERE Ville = ?;");
            preparedStatement.setString(1, nom);
            ResultSet r = preparedStatement.executeQuery();
            if (r.next()) {
                noGare = r.getInt("noGare");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        connection.commit();
        ConnectionPool.releaseConnection(connection);
        return noGare;
    }


    /**
     * add.
     * @param gare la gare qui est à ajouter.
     * Insère une nouvelle gare dans la base de données.
     * @throws SQLException en cas d'erreur de requête.
     * @throws InvalidInputException si l'utilisateur a commis une erreur en remplissant le formulaire.
     */
    public void add(Gare gare) throws SQLException, InvalidInputException {
        Connection connection = ConnectionPool.getConnection();
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            //Tout dépend de l'utilisateur dans les requêtes suivantes.
            //On veut garantir qu'aucune autre transaction ne peut modifier les données accédées par cette transaction en cours,
            // et que toutes les modifications apportées par une transaction sont visibles uniquement après la fin de cette transaction

            PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO gare VALUES (?, ?, ?, ?);");
            preparedStatement.setInt(1, gare.getNoGare());
            preparedStatement.setString(2, gare.getVille());
            preparedStatement.setFloat(3, gare.getLongitude());
            preparedStatement.setFloat(4, gare.getLatitude());
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            // dès qu'une exception SQL est levée, il faut annuler la transaction
            connection.rollback();

            // on récupère le code de l'état SQL

            String sqlState = (e).getSQLState();

            // dans le cas où c'est une erreur due à une violation de la clé primaire
            if (sqlState.equalsIgnoreCase("23505")) {
                String message = String.format("le gare de numéro %s existe déjà", gare.getNoGare());
                throw new InvalidInputException(message);
            }
            throw e;
        }
        connection.commit();
        ConnectionPool.releaseConnection(connection);
    }

    /**
     * delete.
     * @param no le numéro de la gare à supprimer.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static void delete(int no) throws SQLException {
        Connection connection = ConnectionPool.getConnection();
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            //Les valeurs de cette transaction ne sont pas données par l'utilisateur.
            //On garantit qu'une transaction peut lire plusieurs fois les mêmes données sans que celles-ci
            // soient modifiées par d'autres transactions.

            //On récupère le nom de la ville de la gare
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT Ville FROM gare WHERE noGare = ?;");
            preparedStatement.setInt(1, no);
            ResultSet r = preparedStatement.executeQuery();
            String ville = "";
            if(r.next()){
                ville = r.getString("Ville");
            }
            //On récupère ensuite toutes les villes
            preparedStatement = connection.prepareStatement("SELECT * FROM ligne");
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                int noLigne = resultSet.getInt("noLigne");
                String nom = resultSet.getString("Nom");
                //Avant de supprimer la gare, on supprime les lignes dont l'une des villes est la gare
                if(retourneDepart(nom).equals(ville) || retourneArrive(nom).equals(ville)){
                    //Puis on supprime la ligne
                    preparedStatement = connection.prepareStatement("DELETE FROM ligne WHERE noLigne = ?;");
                    preparedStatement.setInt(1, noLigne);
                    preparedStatement.executeUpdate();
                }
            }
            preparedStatement = connection.prepareStatement("DELETE FROM gare WHERE noGare =?;");
            preparedStatement.setInt(1, no);
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            // dès qu'une exception SQL est levée, il faut annuler la transaction
            connection.rollback();
            // on propage l'exception
            throw e;
        }

        connection.commit(); //On sauvegarde la transaction
        ConnectionPool.releaseConnection(connection);
    }

}
