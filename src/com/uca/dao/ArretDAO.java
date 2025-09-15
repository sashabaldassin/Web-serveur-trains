package com.uca.dao;

import com.uca.InvalidInputException;
import com.uca.entity.Arret;
import java.sql.*;


/**
 * Classe permet de modifier les arrêts stockés dans la table ARRET
 */
public class ArretDAO extends AbstractDAO<Arret> {

    // l'unique instance de ce singleton
    private final static ArretDAO INSTANCE = new ArretDAO();

    /**
     * Constructeur.
     */
    protected ArretDAO() {
        super("ARRET");
    }

    /**
     * getInstance.
     * @return l'instance de la classe.
     */
    public static ArretDAO getInstance() {
        return INSTANCE;
    }

    /**
     * getFromResultSet.
     * Implémentation de la méthode abstraite héritée.
     * Elle transforme un tuple du ResultSet en un objet Arret.
     * @param rs tuple contenant tous les champs pour créer un nouvel Arret.
     * @return le nouvel objet Arret.
     * @throws SQLException en cas d'erreur de requête.
     */
    public Arret getFromResultSet(ResultSet rs) throws SQLException {
        return new Arret(rs.getInt("NoLigne"), rs.getInt("Rang"), rs.getString("Ville"), rs.getFloat("Chrono"), GareDAO.getNoGare(rs.getString("Ville")));
    }

    /**
     * getMaxRang.
     * Retourne le rang maximal créé sur la ligne.
     * @param noLigne le numéro de la ligne sur laquelle on veut le rang max.
     * @return le rang maximal de la ligne.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static int getMaxRang(int noLigne) throws SQLException {
        //Requête SQL pour sélectionner le plus grand rang des arrêts sur la ligne
        String query = "SELECT MAX(RANG) AS max_rang FROM arret WHERE NoLigne = ?";
        Connection connection = ConnectionPool.getConnection();
        int maxRang = 1; // initialiser la variable pour stocker le résultat
                          // On l'initialise à 1 si aucun rang n'a été ajouté par l'utilisateur
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED); // niveau d'isolation
            // Ce niveau d'isolation garantit qu'une transaction ne peut lire que des données qui ont été confirmées par d'autres transactions.
            //Pour avoir le rang max, il nous faut des valeurs dans la base de données.
            //De plus les actions de cette fonction ne dépendent pas de l'utilisateur, elle est interne aux fonctions.


            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, noLigne);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int tmpMaxRang = resultSet.getInt("max_rang");
                //Si le résultat est vide, on laisse -1, sinon on met le rang max
                maxRang = resultSet.wasNull() ? 1 : tmpMaxRang;
            }
        } catch (SQLException e) {
            connection.rollback(); // On annule la transaction
            throw e;
        }
        connection.commit(); //On sauvegarde la transaction dans la base de donnée
        ConnectionPool.releaseConnection(connection); // toujours libérer la connexion dans le bloc finally
        return maxRang;
    }

    /**
     * add.
     * Insérer un nouvel arrêt dans la base de données.
     * @param arret le nouvel arrêt à insérer.
     * @param rang le rang de l'arrêt pour l'avoir directement.
     * @throws SQLException en cas d'erreur de requête.
     * @throws InvalidInputException si l'utilisateur remplit mal le formulaire.
     */
    public void add(Arret arret, int rang) throws SQLException, InvalidInputException {
        Connection connection = ConnectionPool.getConnection();
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE); //Niveau d'isolation
            //Tout dépend de l'utilisateur dans les requêtes suivantes.
            //On veut garantir qu'aucune autre transaction ne peut modifier les données accédées par cette transaction en cours,
            // et que toutes les modifications apportées par une transaction sont visibles uniquement après la fin de cette transaction


            //On vérifie que le rang est différent de 0, car on l'ajoute automatiquement, on fait le choix d'empêcher la modification par l'utilisateur
            if (rang != 0) {
                //On sélectionne le rang actuel déjà existant (qui sera le rang au-dessus de celui qu'on insère) et le rang inférieur
                PreparedStatement pStatement = connection.prepareStatement("SELECT * FROM arret WHERE (rang = ? OR rang = ?) AND NoLigne = ?");
                pStatement.setInt(1, rang);
                pStatement.setInt(2, rang - 1);
                pStatement.setInt(3, arret.getNoLigne());
                ResultSet r = pStatement.executeQuery();

                //Grâce au résultat obtenu, on pourra calculer la différence minimum entre l'arrêt du dessous et du dessus qui doit être
                //de 15mn
                while (r.next()) {
                    float chrono = r.getFloat("Chrono");
                    //On fait la valeur absolue pour obtenir une valeur positive dans les deux soustractions
                    float difference = Math.abs(arret.getChrono() - chrono);
                    //On lance une exception si ce temps n'est pas respecté
                    if (difference < 0.25) {
                        String message = String.format("Différence de chrono inférieure à 15mn");
                        throw new InvalidInputException(message);
                    }
                }
                if (rang >= 0 || rang <= getMaxRang(arret.getNoLigne())) {

                    /*On effectue la même requête pour savoir si cette fois le chrono est valide par rapport au rang et aux autres chronos*/
                    /*On pourra ainsi obtenir un message d'erreur différent*/
                    PreparedStatement chronoStatement = connection.prepareStatement("SELECT chrono FROM arret WHERE (rang = ? OR rang = ?) AND NoLigne = ? ORDER BY chrono DESC;");
                    chronoStatement.setInt(1, rang);
                    chronoStatement.setInt(2, rang-1);
                    chronoStatement.setInt(3, arret.getNoLigne());
                    ResultSet result = chronoStatement.executeQuery();
                    if (result.next()) {
                        float chronoRangActuel = result.getFloat("chrono");
                        if (result.next()) {
                            float chronoRangPrecedent = result.getFloat("chrono");

                            // Vérification que le nouveau chrono soit supérieur à celui du rang en-dessous
                            if (arret.getChrono() <= chronoRangPrecedent ) {
                                String message = "Le chrono n'est pas valide, il doit être supérieur au rang précédent!";
                                throw new InvalidInputException(message);
                                // Vérification que le nouveau chrono soit inférieur à celui du rang du dessus
                            } else if (arret.getChrono() > chronoRangActuel) {
                                String message = "Le chrono n'est pas valide, il doit être inférieur au rang suivant!";
                                throw new InvalidInputException(message);


                            //Si les deux vérifications sur les chronos sont valides, on peut ajouter un nouvel arrêt

                                /*On n'interdit pas d'avoir plusieurs fois le même nom de ville : À Paris il y a plusieurs gares dans la même ville
                                par exemple.
                                 */

                            } else {

                                //On sélectionne d'abord tous les rangs au-dessus de celui que l'on veut ajouter
                                PreparedStatement preparedStatement = connection.prepareStatement("SELECT rang FROM arret WHERE rang >= ? AND NoLigne = ? ORDER BY rang DESC;");
                                preparedStatement.setInt(1, rang);
                                preparedStatement.setInt(2, arret.getNoLigne());
                                ResultSet res = preparedStatement.executeQuery();

                                //Pour pouvoir les incrémenter et ne pas avoir de violation de clé primaire
                                while (res.next()) {
                                    int currentRank = res.getInt("rang");
                                    PreparedStatement updateStatement = connection.prepareStatement("UPDATE arret SET rang = ? WHERE rang = ? AND NoLigne = ?");
                                    updateStatement.setInt(1, currentRank + 1); //Incrémentation dans la requête SQL
                                    updateStatement.setInt(2, currentRank);
                                    updateStatement.setInt(3, arret.getNoLigne());
                                    updateStatement.executeUpdate();
                                    updateStatement.close();
                                }

                                // On peut enfin insérer le nouvel arrêt
                                PreparedStatement insertStatement = connection.prepareStatement("INSERT INTO arret VALUES (?, ?, ?, ?, ?);");
                                insertStatement.setInt(1, arret.getNoLigne());
                                insertStatement.setInt(2, rang);
                                insertStatement.setString(3, arret.getVille());
                                insertStatement.setFloat(4, arret.getChrono());
                                insertStatement.setInt(5, GareDAO.getNoGare(arret.getVille()));
                                insertStatement.executeUpdate();
                                insertStatement.close();
                            }
                        }
                    }
                } else {
                    String message = "Rang invalide";
                    throw new InvalidInputException(message);
                }
            } else {
                //Si on essaye de supprimer le premier rang, cependant cela, est normalement impossible
                //Mesure de sécurité
                String message = "Impossible de changer le premier arrêt !";
                throw new InvalidInputException(message);
            }

        } catch (SQLException e) {
            connection.rollback(); // On annule la transaction

            // on récupère le code de l'état SQL
            String sqlState = (e).getSQLState();

            // dans le cas où c'est une erreur due à une violation de la clé primaire
            if (sqlState.equalsIgnoreCase("23505")) {
                String message = String.format("le rang %d de la ligne %d existe déjà", arret.getRang(), arret.getNoLigne());
                throw new InvalidInputException(message);
            }
            throw e;
        }
        connection.commit(); //On sauvegarde la transaction
        ConnectionPool.releaseConnection(connection);
    }

    /**
     * delete.
     * Supprime un arrêt.
     * @param no le numéro de la ligne.
     * @param rang le rang de l'arrêt.
     * @throws SQLException en cas d'erreur de requête.
     */
    public static void delete(int no, int rang) throws SQLException, InvalidInputException {
        Connection connection = ConnectionPool.getConnection();
        try {
            connection.setAutoCommit(false); //On désactive l'auto-commit
            connection.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            //Les valeurs de cette transaction ne sont pas données par l'utilisateur.
            //On garantit qu'une transaction peut lire plusieurs fois les mêmes données sans que celles-ci
            // soient modifiées par d'autres transactions.

            //On ne peut supprimer ni le terminus ne le départ
            if (!(rang == 0 || rang == getMaxRang(no))) {
                //D'abord, on supprime l'arrêt et donc le rang
                PreparedStatement deleteStatement = connection.prepareStatement("DELETE FROM arret WHERE NoLigne = ? AND rang = ?");
                deleteStatement.setInt(1, no);
                deleteStatement.setInt(2, rang);
                deleteStatement.executeUpdate();
                //On sélectionne tous les arrêts ayant un rang au-dessus de celui que l'on vient de supprimer
                PreparedStatement preparedStatement = connection.prepareStatement("SELECT rang FROM arret WHERE rang > ? AND NoLigne = ? ORDER BY rang ASC;");
                preparedStatement.setInt(1, rang);
                preparedStatement.setInt(2, no);
                ResultSet res = preparedStatement.executeQuery();

                while (res.next()) {
                    int currentRank = res.getInt("rang");
                    //Et on les décrémente tous à la fin ce qui évite la violation de clé primaire du rang supprimé
                    PreparedStatement updateStatement = connection.prepareStatement("UPDATE arret SET rang = ? WHERE rang = ? AND NoLigne = ?");
                    updateStatement.setInt(1, currentRank - 1); //Décrémentation dans la requête SQL
                    updateStatement.setInt(2, currentRank);
                    updateStatement.setInt(3, no);
                    updateStatement.executeUpdate();
                    updateStatement.close();
                }
            } else {
                String message = "Ce rang ne peut être supprimé !";
                throw new InvalidInputException(message);
            }
        } catch (SQLException e) {
            connection.rollback(); //On annule la transaction en cas d'exception SQL levée
            throw e;
        }
        connection.commit(); //On sauvegarde la transaction
        ConnectionPool.releaseConnection(connection);
    }
}
