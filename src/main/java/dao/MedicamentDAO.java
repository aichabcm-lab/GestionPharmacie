
package dao;

import database.ConnexionDB;
import model.Medicament;
import enums.FormeMedicament;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicamentDAO {

    // ==========================
    // 1. CREATE : Ajouter
    // ==========================

    public void ajouter(Medicament m) throws SQLException {

        String sql = """
                INSERT INTO medicaments
                (id, nom, prix, code, dosage, forme,
                ordonnance_obligatoire, stock, date_expiration)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, m.getId());
            ps.setString(2, m.getNom());
            ps.setDouble(3, m.getPrix());
            ps.setString(4, m.getCode());
            ps.setString(5, m.getDosage());
            ps.setString(6, m.getForme().name());
            ps.setBoolean(7, m.isOrdonnanceObligatoire());
            ps.setInt(8, m.getStock());
            ps.setObject(9, m.getDateExpiration(), Types.DATE);

            ps.executeUpdate();

            System.out.println("Medicament ajoute avec succes !");
        }
    }

    // ==========================
    // 2. READ : Rechercher par ID
    // ==========================

    public Optional<Medicament> rechercherParId(int id)
            throws SQLException {

        String sql = "SELECT * FROM medicaments WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(convertirMedicament(rs));
                }
            }
        }

        return Optional.empty();
    }

    // ==========================
    // 3. UPDATE : Modifier
    // ==========================

    public boolean modifier(Medicament m)
            throws SQLException {

        String sql = """
                UPDATE medicaments
                SET nom = ?, prix = ?, code = ?,
                    dosage = ?, forme = ?,
                    ordonnance_obligatoire = ?,
                    stock = ?, date_expiration = ?
                WHERE id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, m.getNom());
            ps.setDouble(2, m.getPrix());
            ps.setString(3, m.getCode());
            ps.setString(4, m.getDosage());
            ps.setString(5, m.getForme().name());
            ps.setBoolean(6, m.isOrdonnanceObligatoire());
            ps.setInt(7, m.getStock());
            ps.setObject(8, m.getDateExpiration(), Types.DATE);
            ps.setInt(9, m.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // ==========================
    // 4. DELETE : Supprimer
    // ==========================

    public boolean supprimer(int id)
            throws SQLException {

        String sql = "DELETE FROM medicaments WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // ==========================
    // 5. Afficher tous
    // ==========================

    public List<Medicament> afficherTous()
            throws SQLException {

        List<Medicament> medicaments = new ArrayList<>();

        String sql = "SELECT * FROM medicaments ORDER BY id";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                medicaments.add(convertirMedicament(rs));
            }
        }

        return medicaments;
    }

    // ==========================
    // Transformer une ligne SQL
    // en objet Medicament
    // ==========================

    private Medicament convertirMedicament(ResultSet rs)
            throws SQLException {

        return new Medicament(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getDouble("prix"),
                rs.getString("code"),
                rs.getString("dosage"),

                FormeMedicament.valueOf(
                        rs.getString("forme")
                ),

                rs.getBoolean("ordonnance_obligatoire"),
                rs.getInt("stock"),

                rs.getObject(
                        "date_expiration",
                        LocalDate.class
                )
        );
    }
}
