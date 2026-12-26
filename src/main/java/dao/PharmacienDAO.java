package dao;

import database.ConnexionDB;
import model.Pharmacien;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PharmacienDAO {

    // 1. AJOUTER

    public void ajouter(Pharmacien p) throws SQLException {

        String sql = """
                INSERT INTO pharmaciens
                (id, nom, prenom, matricule)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getId());
            ps.setString(2, p.getNom());
            ps.setString(3, p.getPrenom());
            ps.setString(4, p.getMatricule());

            ps.executeUpdate();
        }
    }

    // 2. RECHERCHER PAR ID

    public Optional<Pharmacien> rechercherParId(int id)
            throws SQLException {

        String sql = "SELECT * FROM pharmaciens WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(convertir(rs));
                }
            }
        }

        return Optional.empty();
    }

    // 3. MODIFIER

    public boolean modifier(Pharmacien p) throws SQLException {

        String sql = """
                UPDATE pharmaciens
                SET nom = ?, prenom = ?, matricule = ?
                WHERE id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getNom());
            ps.setString(2, p.getPrenom());
            ps.setString(3, p.getMatricule());
            ps.setInt(4, p.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // 4. SUPPRIMER

    public boolean supprimer(int id) throws SQLException {

        String sql = "DELETE FROM pharmaciens WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // 5. AFFICHER TOUS

    public List<Pharmacien> afficherTous() throws SQLException {

        List<Pharmacien> pharmaciens = new ArrayList<>();

        String sql = "SELECT * FROM pharmaciens ORDER BY id";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pharmaciens.add(convertir(rs));
            }
        }

        return pharmaciens;
    }

    // CONVERTIR UNE LIGNE SQL EN OBJET JAVA

    private Pharmacien convertir(ResultSet rs)
            throws SQLException {

        return new Pharmacien(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("matricule")
        );
    }
}