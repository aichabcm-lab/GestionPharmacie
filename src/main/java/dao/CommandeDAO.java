package dao;

import database.ConnexionDB;
import model.Commande;
import model.LigneCommande;
import model.Fournisseur;
import model.Medicament;
import enums.StatutCommande;
import enums.FormeMedicament;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.LinkedHashMap;

public class CommandeDAO {

    // 1. AJOUTER UNE COMMANDE

    public void ajouter(Commande commande) throws SQLException {

        String sql = """
                INSERT INTO commandes
                (id, fournisseur_id, date_commande, statut)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = ConnexionDB.getConnection()) {

            conn.setAutoCommit(false);

            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setInt(1, commande.getId());
                    ps.setInt(2, commande.getFournisseur().id());
                    ps.setObject(3, commande.getDateCommande());
                    ps.setString(4, commande.getStatut().name());

                    ps.executeUpdate();
                }

                ajouterLignes(conn, commande);

                conn.commit();

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // AJOUTER LES LIGNES DE COMMANDE

    private void ajouterLignes(Connection conn, Commande commande)
            throws SQLException {

        String sql = """
                INSERT INTO lignes_commande
                (commande_id, medicament_id, quantite, prix_achat)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            for (LigneCommande ligne : commande.getLignesCommande()) {

                ps.setInt(1, commande.getId());
                ps.setInt(2, ligne.medicament().getId());
                ps.setInt(3, ligne.quantite());
                ps.setDouble(4, ligne.prixAchat());

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    // 2. RECHERCHER PAR ID

    public Optional<Commande> rechercherParId(int id)
            throws SQLException {

        return lireCommandes(id).stream().findFirst();
    }

    // 3. MODIFIER UNE COMMANDE

    public boolean modifier(Commande commande)
            throws SQLException {

        String sql = """
                UPDATE commandes
                SET fournisseur_id = ?,
                    date_commande = ?,
                    statut = ?
                WHERE id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int resultat;

                try (PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setInt(1, commande.getFournisseur().id());
                    ps.setObject(2, commande.getDateCommande());
                    ps.setString(3, commande.getStatut().name());
                    ps.setInt(4, commande.getId());

                    resultat = ps.executeUpdate();
                }

                if (resultat == 0) {
                    conn.rollback();
                    return false;
                }

                String suppression = """
                        DELETE FROM lignes_commande
                        WHERE commande_id = ?
                        """;

                try (PreparedStatement ps =
                             conn.prepareStatement(suppression)) {

                    ps.setInt(1, commande.getId());
                    ps.executeUpdate();
                }

                ajouterLignes(conn, commande);

                conn.commit();

                return true;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // 4. SUPPRIMER UNE COMMANDE

    public boolean supprimer(int id) throws SQLException {

        String sql = "DELETE FROM commandes WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // 5. AFFICHER TOUTES LES COMMANDES

    public List<Commande> afficherTous() throws SQLException {

        return lireCommandes(null);
    }

    // LIRE LES COMMANDES ET LEURS LIGNES

    private List<Commande> lireCommandes(Integer id)
            throws SQLException {

        String sql = """
                SELECT c.id AS commande_id,
                       c.date_commande,
                       c.statut,
                       f.id AS fournisseur_id,
                       f.nom AS fournisseur_nom,
                       f.telephone,
                       f.email,
                       f.adresse,
                       lc.id AS ligne_id,
                       lc.quantite,
                       lc.prix_achat,
                       m.*
                FROM commandes c
                JOIN fournisseurs f
                    ON c.fournisseur_id = f.id
                LEFT JOIN lignes_commande lc
                    ON c.id = lc.commande_id
                LEFT JOIN medicaments m
                    ON lc.medicament_id = m.id
                """;

        if (id != null) {
            sql += " WHERE c.id = ?";
        }

        sql += " ORDER BY c.id, lc.id";

        Map<Integer, Commande> commandes = new LinkedHashMap<>();

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (id != null) {
                ps.setInt(1, id);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int commandeId = rs.getInt("commande_id");

                    Commande commande = commandes.get(commandeId);

                    if (commande == null) {

                        Fournisseur fournisseur = new Fournisseur(
                                rs.getInt("fournisseur_id"),
                                rs.getString("fournisseur_nom"),
                                rs.getString("telephone"),
                                rs.getString("email"),
                                rs.getString("adresse")
                        );

                        commande = new Commande(
                                commandeId,
                                fournisseur,
                                rs.getObject(
                                        "date_commande",
                                        LocalDate.class
                                )
                        );

                        commande.setStatut(
                                StatutCommande.valueOf(
                                        rs.getString("statut")
                                )
                        );

                        commandes.put(commandeId, commande);
                    }

                    if (rs.getObject("ligne_id") != null) {

                        Medicament medicament = new Medicament(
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

                        LigneCommande ligne = new LigneCommande(
                                medicament,
                                rs.getInt("quantite"),
                                rs.getDouble("prix_achat")
                        );

                        commande.ajouterLigne(ligne);
                    }
                }
            }
        }

        return new ArrayList<>(commandes.values());
    }
}