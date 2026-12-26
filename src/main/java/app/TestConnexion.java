
package app;

import database.ConnexionDB;
import java.sql.Connection;
import java.sql.SQLException;

public class TestConnexion {

    public static void main(String[] args) {

        try (Connection connexion =
                     ConnexionDB.getConnection()) {

            System.out.println(
                "Connexion PostgreSQL reussie !"
            );

            System.out.println(
                "Base de donnees : " + connexion.getCatalog()
            );

            System.out.println(
                "Driver : " + connexion.getMetaData()
                                        .getDriverName()
            );

        } catch (SQLException e) {

            System.err.println(
                "Erreur de connexion : " + e.getMessage()
            );

            throw new RuntimeException(e);
        }
    }
}

