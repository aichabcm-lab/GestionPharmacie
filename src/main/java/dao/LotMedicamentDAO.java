package dao;

import database.ConnexionDB;
import model.LotMedicament;
import model.Medicament;
import enums.FormeMedicament;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LotMedicamentDAO {

    // 1. AJOUTER

    public void ajouter(LotMedicament lot) throws SQLException {

        String sql = """
                INSERT INTO lots_medicaments
                (id, medicament_id, quantite, date_expiration)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lot.getId());
            ps.setInt(2, lot.getMedicament().getId());
            ps.setInt(3, lot.getQuantite());
            ps.setObject(4, lot.getDateExpiration());

            ps.executeUpdate();
        }
    }

    // 2. RECHERCHER PAR ID

    public Optional<LotMedicament> rechercherParId(int id)
            throws SQLException {

        String sql = """
                SELECT l.id AS lot_id,
                       l.quantite AS lot_quantite,
                       l.date_expiration AS lot_expiration,
                       m.*
                FROM lots_medicaments l
                JOIN medicaments m ON l.medicament_id = m.id
                WHERE l.id = ?
                """;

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

    public boolean modifier(LotMedicament lot)
            throws SQLException {

        String sql = """
                UPDATE lots_medicaments
                SET medicament_id = ?,
                    quantite = ?,
                    date_expiration = ?
                WHERE id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, lot.getMedicament().getId());
            ps.setInt(2, lot.getQuantite());
            ps.setObject(3, lot.getDateExpiration());
            ps.setInt(4, lot.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // 4. SUPPRIMER

    public boolean supprimer(int id) throws SQLException {

        String sql = "DELETE FROM lots_medicaments WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // 5. AFFICHER TOUS

    public List<LotMedicament> afficherTous() throws SQLException {

        List<LotMedicament> lots = new ArrayList<>();

        String sql = """
                SELECT l.id AS lot_id,
                       l.quantite AS lot_quantite,
                       l.date_expiration AS lot_expiration,
                       m.*
                FROM lots_medicaments l
                JOIN medicaments m ON l.medicament_id = m.id
                ORDER BY l.id
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lots.add(convertir(rs));
            }
        }

        return lots;
    }

    // CONVERSION SQL VERS JAVA

    private LotMedicament convertir(ResultSet rs)
            throws SQLException {

        Medicament medicament = new Medicament(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getDouble("prix"),
                rs.getString("code"),
                rs.getString("dosage"),
                FormeMedicament.valueOf(rs.getString("forme")),
                rs.getBoolean("ordonnance_obligatoire"),
                rs.getInt("stock"),
                rs.getObject("date_expiration", LocalDate.class)
        );

        return new LotMedicament(
                rs.getInt("lot_id"),
                medicament,
                rs.getInt("lot_quantite"),
                rs.getObject("lot_expiration", LocalDate.class)
        );
    }

    // STREAM : rechercher les lots expirés

    public List<LotMedicament> lotsExpires()
            throws SQLException {

        return afficherTous().stream()
                .filter(l -> l.getDateExpiration()
                        .isBefore(LocalDate.now()))
                .toList();
    }

    // STREAM : rechercher les lots d'un médicament

    public List<LotMedicament> lotsParMedicament(int id)
            throws SQLException {

        return afficherTous().stream()
                .filter(l -> l.getMedicament().getId() == id)
                .toList();
    }
}