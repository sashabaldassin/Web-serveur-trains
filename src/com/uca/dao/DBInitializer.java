package com.uca.dao;

import java.sql.*;

public class DBInitializer {

    /**
     * Cette méthode permet d'initialiser la BD en créant les tables manquantes
     */
    public static void init() {
        Connection connection = ConnectionPool.getConnection();
        PreparedStatement statement;

        try {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE); // niveau d'isolation

            if (!tableExists(connection, "TRAIN")) {
                statement = connection
                        .prepareStatement("CREATE TABLE TRAIN (NoTrain integer, Type text,primary key(NoTrain));");
                statement.executeUpdate();
            }


            if (!tableExists(connection, "LIGNE")) {
                statement = connection
                        .prepareStatement("CREATE TABLE LIGNE (NoLigne integer, Nom text,primary key(NoLigne));");
                statement.executeUpdate();
            }

            if (!tableExists(connection, "DEPART")) {
                statement = connection.prepareStatement("CREATE TABLE DEPART (NoLigne integer, Heure DECIMAL, NoTrain integer, primary key(Heure,NoLigne,NoTrain), FOREIGN KEY (NoLigne) REFERENCES LIGNE(NoLigne) ON DELETE CASCADE ON UPDATE CASCADE, FOREIGN KEY (NoTrain) REFERENCES TRAIN(NoTrain) ON DELETE CASCADE ON UPDATE CASCADE);");
                statement.executeUpdate();
            }

            //On rajoute une table GARE pour faciliter le choix de création de ligne, d'arrêt et de recherche pour l'utilisateur.
            //Les valeurs lui sont toutes connues et on les obtient plus facilement.
            //C'est aussi plus cohérent d'avoir des arrêts qui sont des gares.
            //Cette table sert également à afficher les gares sur la carte.
            if (!tableExists(connection, "GARE")) {
                statement = connection.prepareStatement("CREATE TABLE GARE (NoGare integer, Ville text,Longitude DECIMAL, Latitude DECIMAL, primary key(NoGare));");
                statement.executeUpdate();
            }

            if (!tableExists(connection, "ARRET")) {
                statement = connection.prepareStatement("CREATE TABLE ARRET (NoLigne integer, Rang integer, Ville text, Chrono DECIMAL, NoGare integer, primary key(Rang,NoLigne), FOREIGN KEY (NoLigne) REFERENCES LIGNE(NoLigne) ON DELETE CASCADE ON UPDATE CASCADE, FOREIGN KEY (NoGare) REFERENCES GARE(NoGare) ON DELETE CASCADE ON UPDATE CASCADE);");
                statement.executeUpdate();
            }

            connection.commit();
            ConnectionPool.releaseConnection(connection);

        } catch (SQLException e) {
            System.out.println(e.toString());
            try {
                connection.rollback();
            } catch (SQLException ex) {
                System.out.println("Erreur lors du rollback : " + ex.getMessage());
            }
            e.printStackTrace();
            throw new RuntimeException("!!!! impossible d'initialiser la base !!!!");
        }
    }

    /**
     * Teste si une table existe dans la base de données
     */
    private static boolean tableExists(Connection connection, String tableName) throws SQLException {
        DatabaseMetaData meta = connection.getMetaData();
        ResultSet resultSet = meta.getTables(null, null, tableName.toLowerCase(), new String[] { "TABLE" });
        return resultSet.next();
    }
}
