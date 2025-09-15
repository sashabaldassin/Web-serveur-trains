/** Ce fichier a été créé suite au fait de refaire à chaque fois les gares, et notamment latitude et longitude, quand je devais supprimer la table Gare.
 * Désormais, il suffit juste de faire "/bdd" et tout se remplit automatiquement.
 */


package com.uca;

import com.uca.dao.ConnectionPool;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class bdd {
    public static void affecteBDD() throws SQLException {
        Connection connection = ConnectionPool.getConnection();
        try {
            connection.setAutoCommit(false);

            // Suppression de toutes les données existantes
            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM ARRET;")) {
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM DEPART;")) {
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM LIGNE;")) {
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM TRAIN;")) {
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement("DELETE FROM GARE;")) {
                statement.executeUpdate();
            }

            connection.commit();

            // Insertion des données
            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO TRAIN VALUES (?, ?), (?, ?), (?, ?), (?, ?);")) {
                statement.setInt(1, 9634);
                statement.setString(2, "INTERCITE");
                statement.setInt(3, 3472);
                statement.setString(4, "TER");
                statement.setInt(5, 4486);
                statement.setString(6, "TGV");
                statement.setInt(7, 8645);
                statement.setString(8, "TGV");
                statement.executeUpdate();
            }

            connection.commit();

            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO LIGNE VALUES (?, ?), (?, ?), (?, ?), (?, ?);")) {
                statement.setInt(1, 0);
                statement.setString(2, "Clermont-Paris");
                statement.setInt(3, 1);
                statement.setString(4, "Paris-Clermont");
                statement.setInt(5, 2);
                statement.setString(6, "Paris-Lille");
                statement.setInt(7, 3);
                statement.setString(8, "Lille-Paris");
                statement.executeUpdate();
            }

            connection.commit();

            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO DEPART VALUES (?, ?, ?), (?, ?, ?), (?, ?, ?), (?, ?, ?);")) {
                statement.setInt(1, 0);
                statement.setFloat(2, 8);
                statement.setInt(3, 4486);

                statement.setInt(4, 2);
                statement.setFloat(5, 13);
                statement.setInt(6, 9634);

                statement.setInt(7, 1);
                statement.setFloat(8, 14);
                statement.setInt(9, 4486);

                statement.setInt(10, 3);
                statement.setFloat(11, 17f);
                statement.setInt(12, 8645);


                statement.executeUpdate();
            }

            connection.commit();

            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO GARE VALUES (?, ?, ?, ?), (?, ?, ?, ?), (?, ?, ?, ?), (?, ?, ?, ?), (?, ?, ?, ?), (?, ?, ?, ?), (?, ?, ?, ?), (?, ?, ?, ?), (?, ?, ?, ?), (?, ?, ?, ?), (?, ?, ?, ?), (?, ?, ?, ?) ;")) {
                statement.setInt(1, 0);
                statement.setString(2, "Clermont");
                statement.setFloat(3,3.0816f);
                statement.setFloat(4, 45.7797f);

                statement.setInt(5, 1);
                statement.setString(6, "Riom");
                statement.setFloat(7, 3.111f);
                statement.setFloat(8, 45.891f);

                statement.setInt(9, 2);
                statement.setString(10, "Vichy");
                statement.setFloat(11, 3.428f);
                statement.setFloat(12, 46.129f);

                statement.setInt(13, 3);
                statement.setString(14, "Moulin");
                statement.setFloat(15, 3.3346f);
                statement.setFloat(16, 46.567f);

                statement.setInt(17, 4);
                statement.setString(18, "Nevers");
                statement.setFloat(19, 3.156f);
                statement.setFloat(20, 46.99f);

                statement.setInt(21, 5);
                statement.setString(22, "Paris");
                statement.setFloat(23, 2.352f);
                statement.setFloat(24, 48.857f);

                statement.setInt(25, 6);
                statement.setString(26, "Lille");
                statement.setFloat(27, 3.057f);
                statement.setFloat(28, 50.629f);

                statement.setInt(29, 7);
                statement.setString(30, "Brest");
                statement.setFloat(31,-4.486f);
                statement.setFloat(32, 48.39f);

                statement.setInt(33, 8);
                statement.setString(34, "Lyon");
                statement.setFloat(35, 4.85f);
                statement.setFloat(36, 45.75f);

                statement.setInt(37, 9);
                statement.setString(38, "Nice");
                statement.setFloat(39, 7.268f);
                statement.setFloat(40, 43.701f);

                statement.setInt(41, 10);
                statement.setString(42, "Strasbourg");
                statement.setFloat(43, 7.752f);
                statement.setFloat(44, 48.573f);

                statement.setInt(45, 11);
                statement.setString(46, "Marseille");
                statement.setFloat(47, 5.37f);
                statement.setFloat(48, 43.297f);

                statement.executeUpdate();
            }

            connection.commit();

            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO ARRET VALUES (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?), (?, ?, ?, ?, ?) ;")) {
                statement.setInt(1, 0);
                statement.setInt(2, 0);
                statement.setString(3, "Clermont");
                statement.setFloat(4, 0);
                statement.setInt(5, 0);

                statement.setInt(6, 0);
                statement.setInt(7, 1);
                statement.setString(8, "Riom");
                statement.setFloat(9, 0.25f);
                statement.setInt(10, 1);

                statement.setInt(11, 0);
                statement.setInt(12, 2);
                statement.setString(13, "Vichy");
                statement.setFloat(14, 1);
                statement.setInt(15, 2);

                statement.setInt(16, 0);
                statement.setInt(17, 3);
                statement.setString(18, "Moulin");
                statement.setFloat(19, 1.5f);
                statement.setInt(20, 3);

                statement.setInt(21, 0);
                statement.setInt(22, 4);
                statement.setString(23, "Nevers");
                statement.setFloat(24, 2);
                statement.setInt(25, 4);

                statement.setInt(26, 0);
                statement.setInt(27, 5);
                statement.setString(28, "Paris");
                statement.setFloat(29, 4);
                statement.setInt(30, 5);

                statement.setInt(31, 1);
                statement.setInt(32, 0);
                statement.setString(33, "Paris");
                statement.setFloat(34, 0);
                statement.setInt(35, 5);

                statement.setInt(36, 1);
                statement.setInt(37, 1);
                statement.setString(38, "Clermont");
                statement.setFloat(39, 4);
                statement.setInt(40, 0);

                statement.setInt(41, 2);
                statement.setInt(42, 0);
                statement.setString(43, "Paris");
                statement.setFloat(44, 0);
                statement.setInt(45, 5);

                statement.setInt(46, 2);
                statement.setInt(47, 1);
                statement.setString(48, "Lille");
                statement.setFloat(49, 2);
                statement.setInt(50, 6);

                statement.setInt(51, 3);
                statement.setInt(52, 0);
                statement.setString(53, "Lille");
                statement.setFloat(54, 0);
                statement.setInt(55, 6);

                statement.setInt(56, 3);
                statement.setInt(57, 1);
                statement.setString(58, "Paris");
                statement.setFloat(59, 2);
                statement.setInt(60, 5);

                statement.executeUpdate();
            }
            connection.commit();

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Erreur lors de l'affectation des valeurs de la base de données !");
        }
        connection.commit();
    }

}

