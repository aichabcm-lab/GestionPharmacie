package dao;

import database.ConnexionDB;
import model.Vente;
import model.LigneVente;
import model.Client;
import model.Pharmacien;
import model.Medicament;
import enums.FormeMedicament;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Optional;

public class VenteDAO {

    // 1. AJOUTER UNE VENTE

    public void ajouter(Vente vente) throws SQLException {

        String sql = """
                INSERT INTO ventes
                (id, date_vente, client_id, pharmacien_id)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = ConnexionDB.getConnection()) {

            conn.setAutoCommit(false);

            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setInt(1, vente.getId());
                    ps.setObject(2, vente.getDateVente());
                    ps.setInt(3, vente.getClient().id());
                    ps.setInt(4, vente.getPharmacien().getId());

                    ps.executeUpdate();
                }

                ajouterLignes(conn, vente);

                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // AJOUTER LES LIGNES ET DIMINUER LE STOCK

    private void ajouterLignes(Connection conn, Vente vente)
            throws SQLException {

        if (vente.getLignesVente().isEmpty()) {
            throw new SQLException("La vente est vide");
        }

        String sql = """
                INSERT INTO lignes_vente
                (vente_id, medicament_id, quantite, prix_unitaire)
                VALUES (?, ?, ?, ?)
                """;

        String sqlStock = """
                UPDATE medicaments
                SET stock = stock - ?
                WHERE id = ? AND stock >= ?
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql);
             PreparedStatement psStock =
                     conn.prepareStatement(sqlStock)) {

            for (LigneVente ligne : vente.getLignesVente()) {

                int id = ligne.medicament().getId();
                int quantite = ligne.quantite();

                if (quantite <= 0) {
                    throw new SQLException("Quantité invalide");
                }

                // Diminuer le stock

                psStock.setInt(1, quantite);
                psStock.setInt(2, id);
                psStock.setInt(3, quantite);

                if (psStock.executeUpdate() == 0) {
                    throw new SQLException(
                            "Stock insuffisant ou médicament introuvable : "
                                    + id);
                }

                // Enregistrer la ligne de vente

                ps.setInt(1, vente.getId());
                ps.setInt(2, id);
                ps.setInt(3, quantite);
                ps.setDouble(4, ligne.prixUnitaire());

                ps.executeUpdate();
            }
        }
    }

    // 2. RECHERCHER UNE VENTE

    public Optional<Vente> rechercherParId(int id)
            throws SQLException {

        return lireVentes(id).stream().findFirst();
    }

    // 3. MODIFIER UNE VENTE

    public boolean modifier(Vente vente) throws SQLException {

        String sql = """
                UPDATE ventes
                SET date_vente = ?,
                    client_id = ?,
                    pharmacien_id = ?
                WHERE id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int resultat;

                try (PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setObject(1, vente.getDateVente());
                    ps.setInt(2, vente.getClient().id());
                    ps.setInt(3, vente.getPharmacien().getId());
                    ps.setInt(4, vente.getId());

                    resultat = ps.executeUpdate();
                }

                if (resultat == 0) {
                    conn.rollback();
                    return false;
                }

                // Restaurer les anciennes quantités

                restaurerStock(conn, vente.getId());

                // Supprimer les anciennes lignes

                String suppression = """
                        DELETE FROM lignes_vente
                        WHERE vente_id = ?
                        """;

                try (PreparedStatement ps =
                             conn.prepareStatement(suppression)) {

                    ps.setInt(1, vente.getId());
                    ps.executeUpdate();
                }

                // Ajouter les nouvelles lignes

                ajouterLignes(conn, vente);

                conn.commit();

                return true;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // RESTAURER LE STOCK

    private void restaurerStock(Connection conn, int venteId)
            throws SQLException {

        String sql = """
                UPDATE medicaments m
                SET stock = m.stock + l.quantite_totale
                FROM (
                    SELECT medicament_id,
                           SUM(quantite) AS quantite_totale
                    FROM lignes_vente
                    WHERE vente_id = ?
                    GROUP BY medicament_id
                ) l
                WHERE m.id = l.medicament_id
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, venteId);
            ps.executeUpdate();
        }
    }

    // 4. SUPPRIMER UNE VENTE

    public boolean supprimer(int id) throws SQLException {

        try (Connection conn = ConnexionDB.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Verrouiller la vente pendant la transaction

                String verification = """
                        SELECT id FROM ventes
                        WHERE id = ? FOR UPDATE
                        """;

                try (PreparedStatement ps =
                             conn.prepareStatement(verification)) {

                    ps.setInt(1, id);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                // Remettre les médicaments en stock

                restaurerStock(conn, id);

                String sql = "DELETE FROM ventes WHERE id = ?";

                try (PreparedStatement ps =
                             conn.prepareStatement(sql)) {

                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                conn.commit();

                return true;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // 5. AFFICHER TOUTES LES VENTES

    public List<Vente> afficherTous() throws SQLException {

        return lireVentes(null);
    }

    // LIRE LES VENTES ET LEURS LIGNES

    private List<Vente> lireVentes(Integer id)
            throws SQLException {

        String sql = """
                SELECT v.id AS vente_id,
                       v.date_vente,
                       c.id AS client_id,
                       c.nom AS client_nom,
                       c.prenom AS client_prenom,
                       c.telephone,
                       c.email,
                       p.id AS pharmacien_id,
                       p.nom AS pharmacien_nom,
                       p.prenom AS pharmacien_prenom,
                       p.matricule,
                       lv.id AS ligne_id,
                       lv.quantite,
                       lv.prix_unitaire,
                       m.*
                FROM ventes v
                JOIN clients c ON v.client_id = c.id
                JOIN pharmaciens p ON v.pharmacien_id = p.id
                LEFT JOIN lignes_vente lv ON v.id = lv.vente_id
                LEFT JOIN medicaments m ON lv.medicament_id = m.id
                """;

        if (id != null) {
            sql += " WHERE v.id = ?";
        }

        sql += " ORDER BY v.id, lv.id";

        Map<Integer, Vente> ventes = new LinkedHashMap<>();

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (id != null) {
                ps.setInt(1, id);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int venteId = rs.getInt("vente_id");

                    Vente vente = ventes.get(venteId);

                    if (vente == null) {

                        Client client = new Client(
                                rs.getInt("client_id"),
                                rs.getString("client_nom"),
                                rs.getString("client_prenom"),
                                rs.getString("telephone"),
                                rs.getString("email")
                        );

                        Pharmacien pharmacien = new Pharmacien(
                                rs.getInt("pharmacien_id"),
                                rs.getString("pharmacien_nom"),
                                rs.getString("pharmacien_prenom"),
                                rs.getString("matricule")
                        );

                        vente = new Vente(
                                venteId,
                                rs.getObject(
                                        "date_vente",
                                        LocalDate.class),
                                client,
                                pharmacien
                        );

                        ventes.put(venteId, vente);
                    }

                    if (rs.getObject("ligne_id") != null) {

                        Medicament medicament = new Medicament(
                                rs.getInt("id"),
                                rs.getString("nom"),
                                rs.getDouble("prix"),
                                rs.getString("code"),
                                rs.getString("dosage"),
                                FormeMedicament.valueOf(
                                        rs.getString("forme")),
                                rs.getBoolean(
                                        "ordonnance_obligatoire"),
                                rs.getInt("stock"),
                                rs.getObject(
                                        "date_expiration",
                                        LocalDate.class)
                        );

                        LigneVente ligne = new LigneVente(
                                medicament,
                                rs.getInt("quantite"),
                                rs.getDouble("prix_unitaire")
                        );

                        vente.ajouterLigne(ligne);
                    }
                }
            }
        }

        return new ArrayList<>(ventes.values());
    }
}