package dao;

import database.ConnexionDB;
import model.Stock;
import model.Medicament;
import enums.FormeMedicament;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StockDAO {

    // 1. Ajouter une configuration de stock

    public void ajouter(Stock stock) throws SQLException {

        String sql = """
                INSERT INTO stocks
                (medicament_id, seuil_alerte)
                VALUES (?, ?)
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, stock.getMedicament().getId());
            ps.setInt(2, stock.getSeuilAlerte());

            ps.executeUpdate();
        }
    }

    // 2. Rechercher un stock

    public Optional<Stock> rechercherParId(int id)
            throws SQLException {

        String sql = """
                SELECT m.*, s.seuil_alerte
                FROM stocks s
                JOIN medicaments m ON s.medicament_id = m.id
                WHERE m.id = ?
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

    // 3. Modifier le seuil d'alerte

    public boolean modifier(Stock stock) throws SQLException {

        String sql = """
                UPDATE stocks
                SET seuil_alerte = ?
                WHERE medicament_id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, stock.getSeuilAlerte());
            ps.setInt(2, stock.getMedicament().getId());

            return ps.executeUpdate() > 0;
        }
    }

    // 4. Supprimer une configuration de stock

    public boolean supprimer(int id) throws SQLException {

        String sql = """
                DELETE FROM stocks
                WHERE medicament_id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // 5. Afficher tous les stocks

    public List<Stock> afficherTous() throws SQLException {

        List<Stock> stocks = new ArrayList<>();

        String sql = """
                SELECT m.*, s.seuil_alerte
                FROM stocks s
                JOIN medicaments m ON s.medicament_id = m.id
                ORDER BY m.id
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                stocks.add(convertir(rs));
            }
        }

        return stocks;
    }

    // 6. Augmenter la quantité

    public boolean ajouterQuantite(int id, int quantite)
            throws SQLException {

        if (quantite <= 0) {
            throw new IllegalArgumentException("Quantité invalide");
        }

        String sql = """
                UPDATE medicaments
                SET stock = stock + ?
                WHERE id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, quantite);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        }
    }

    // 7. Diminuer la quantité

    public boolean retirerQuantite(int id, int quantite)
            throws SQLException {

        if (quantite <= 0) {
            throw new IllegalArgumentException("Quantité invalide");
        }

        String sql = """
                UPDATE medicaments
                SET stock = stock - ?
                WHERE id = ? AND stock >= ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, quantite);
            ps.setInt(2, id);
            ps.setInt(3, quantite);

            return ps.executeUpdate() > 0;
        }
    }

    // Convertir une ligne SQL en objet Stock

    private Stock convertir(ResultSet rs) throws SQLException {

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

        return new Stock(
                medicament,
                rs.getInt("stock"),
                rs.getInt("seuil_alerte")
        );
    }
}