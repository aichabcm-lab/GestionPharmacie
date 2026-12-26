
package dao;

import database.ConnexionDB;
import model.Fournisseur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FournisseurDAO {

    // CREATE
    public void ajouter(Fournisseur f) throws SQLException {

        String sql = """
                INSERT INTO fournisseurs
                (id, nom, telephone, email, adresse)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, f.id());
            ps.setString(2, f.nom());
            ps.setString(3, f.telephone());
            ps.setString(4, f.email());
            ps.setString(5, f.adresse());

            ps.executeUpdate();
        }
    }

    // READ
    public Optional<Fournisseur> rechercherParId(int id)
            throws SQLException {

        String sql = "SELECT * FROM fournisseurs WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(convertirFournisseur(rs));
                }
            }
        }

        return Optional.empty();
    }

    // UPDATE
    public boolean modifier(Fournisseur f) throws SQLException {

        String sql = """
                UPDATE fournisseurs
                SET nom = ?, telephone = ?,
                    email = ?, adresse = ?
                WHERE id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, f.nom());
            ps.setString(2, f.telephone());
            ps.setString(3, f.email());
            ps.setString(4, f.adresse());
            ps.setInt(5, f.id());

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE
    public boolean supprimer(int id) throws SQLException {

        String sql = "DELETE FROM fournisseurs WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Afficher tous les fournisseurs
    public List<Fournisseur> afficherTous() throws SQLException {

        List<Fournisseur> fournisseurs = new ArrayList<>();

        String sql = "SELECT * FROM fournisseurs ORDER BY id";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                fournisseurs.add(convertirFournisseur(rs));
            }
        }

        return fournisseurs;
    }

    // Transformer une ligne SQL en record Fournisseur
    private Fournisseur convertirFournisseur(ResultSet rs)
            throws SQLException {

        return new Fournisseur(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("telephone"),
                rs.getString("email"),
                rs.getString("adresse")
        );
    }
}
