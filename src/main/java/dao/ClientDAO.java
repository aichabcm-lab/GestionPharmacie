
package dao;

import database.ConnexionDB;
import model.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDAO {

    // CREATE
    public void ajouter(Client c) throws SQLException {

        String sql = """
                INSERT INTO clients
                (id, nom, prenom, telephone, email)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, c.id());
            ps.setString(2, c.nom());
            ps.setString(3, c.prenom());
            ps.setString(4, c.telephone());
            ps.setString(5, c.email());

            ps.executeUpdate();
        }
    }

    // READ
    public Optional<Client> rechercherParId(int id)
            throws SQLException {

        String sql = "SELECT * FROM clients WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(convertirClient(rs));
                }
            }
        }

        return Optional.empty();
    }

    // UPDATE
    public boolean modifier(Client c) throws SQLException {

        String sql = """
                UPDATE clients
                SET nom = ?, prenom = ?,
                    telephone = ?, email = ?
                WHERE id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.nom());
            ps.setString(2, c.prenom());
            ps.setString(3, c.telephone());
            ps.setString(4, c.email());
            ps.setInt(5, c.id());

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE
    public boolean supprimer(int id) throws SQLException {

        String sql = "DELETE FROM clients WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Afficher tous les clients
    public List<Client> afficherTous() throws SQLException {

        List<Client> clients = new ArrayList<>();

        String sql = "SELECT * FROM clients ORDER BY id";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clients.add(convertirClient(rs));
            }
        }

        return clients;
    }

    // Convertir une ligne SQL en record Client
    private Client convertirClient(ResultSet rs)
            throws SQLException {

        return new Client(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("telephone"),
                rs.getString("email")
        );
    }
}
