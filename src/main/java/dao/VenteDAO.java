package dao;

import database.HibernateUtil;

import entity.VenteEntity;
import entity.LigneVenteEntity;
import entity.ClientEntity;
import entity.MedicamentEntity;

import model.Vente;
import model.LigneVente;
import model.Pharmacien;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.LockMode;

import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

public class VenteDAO {

    // 1. Ajouter

    public void ajouter(Vente vente) throws SQLException {

        executer(session -> {

            ClientEntity client =
                    trouverClient(session, vente);

            Pharmacien pharmacien =
                    trouverPharmacien(session, vente);

            VenteEntity entity = new VenteEntity(
                    vente, client, pharmacien
            );

            Map<Integer, Integer> mouvements =
                    new TreeMap<>();

            calculerSorties(vente, mouvements);

            ajusterStock(session, mouvements);

            ajouterLignes(session, entity, vente);

            session.persist(entity);

            return null;
        });
    }

    // 2. Rechercher par ID

    public Optional<Vente> rechercherParId(int id)
            throws SQLException {

        return executer(session ->
                Optional.ofNullable(
                        session.get(VenteEntity.class, id)
                ).map(VenteEntity::versVente)
        );
    }

    // 3. Modifier

    public boolean modifier(Vente vente)
            throws SQLException {

        return executer(session -> {

            VenteEntity entity = session.get(
                    VenteEntity.class,
                    vente.getId(),
                    LockMode.PESSIMISTIC_WRITE
            );

            if (entity == null) {
                return false;
            }

            ClientEntity client =
                    trouverClient(session, vente);

            Pharmacien pharmacien =
                    trouverPharmacien(session, vente);

            Map<Integer, Integer> mouvements =
                    new TreeMap<>();

            calculerRetours(entity, mouvements);
            calculerSorties(vente, mouvements);

            ajusterStock(session, mouvements);

            entity.setClient(client);
            entity.setPharmacien(pharmacien);
            entity.setDateVente(vente.getDateVente());

            entity.getLignesVente().clear();

            ajouterLignes(session, entity, vente);

            return true;
        });
    }

    // 4. Supprimer

    public boolean supprimer(int id)
            throws SQLException {

        return executer(session -> {

            VenteEntity vente = session.get(
                    VenteEntity.class,
                    id,
                    LockMode.PESSIMISTIC_WRITE
            );

            if (vente == null) {
                return false;
            }

            Map<Integer, Integer> mouvements =
                    new TreeMap<>();

            calculerRetours(vente, mouvements);

            ajusterStock(session, mouvements);

            session.remove(vente);

            return true;
        });
    }

    // 5. Afficher toutes les ventes avec HQL

    public List<Vente> afficherTous()
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM VenteEntity v ORDER BY v.id",
                        VenteEntity.class
                )
                .list()
                .stream()
                .map(VenteEntity::versVente)
                .toList()
        );
    }

    // Calculer les sorties de stock

    private void calculerSorties(
            Vente vente,
            Map<Integer, Integer> mouvements) {

        if (vente.getLignesVente().isEmpty()) {
            throw new IllegalArgumentException(
                    "La vente est vide"
            );
        }

        for (LigneVente ligne : vente.getLignesVente()) {

            if (ligne.quantite() <= 0) {
                throw new IllegalArgumentException(
                        "Quantité invalide"
                );
            }

            mouvements.merge(
                    ligne.medicament().getId(),
                    -ligne.quantite(),
                    Math::addExact
            );
        }
    }

    // Calculer les retours en stock

    private void calculerRetours(
            VenteEntity vente,
            Map<Integer, Integer> mouvements) {

        for (LigneVenteEntity ligne :
                vente.getLignesVente()) {

            mouvements.merge(
                    ligne.getMedicament().getId(),
                    ligne.getQuantite(),
                    Math::addExact
            );
        }
    }

    // Mise à jour atomique du stock avec HQL

    private void ajusterStock(
            Session session,
            Map<Integer, Integer> mouvements) {

        for (Map.Entry<Integer, Integer> mouvement :
                mouvements.entrySet()) {

            int id = mouvement.getKey();
            int delta = mouvement.getValue();

            if (delta == 0) {
                continue;
            }

            int resultat = session.createQuery(
                    "UPDATE MedicamentEntity m " +
                    "SET m.stock = m.stock + :delta " +
                    "WHERE m.id = :id " +
                    "AND m.stock + :delta >= 0"
            )
            .setParameter("delta", delta)
            .setParameter("id", id)
            .executeUpdate();

            if (resultat == 0) {

                throw new IllegalStateException(
                        "Stock insuffisant ou médicament introuvable : "
                                + id
                );
            }
        }
    }

    // Rechercher le client

    private ClientEntity trouverClient(
            Session session, Vente vente) {

        ClientEntity client = session.get(
                ClientEntity.class,
                vente.getClient().id()
        );

        if (client == null) {
            throw new IllegalArgumentException(
                    "Client introuvable"
            );
        }

        return client;
    }

    // Rechercher le pharmacien

    private Pharmacien trouverPharmacien(
            Session session, Vente vente) {

        Pharmacien pharmacien = session.get(
                Pharmacien.class,
                vente.getPharmacien().getId()
        );

        if (pharmacien == null) {
            throw new IllegalArgumentException(
                    "Pharmacien introuvable"
            );
        }

        return pharmacien;
    }

    // Ajouter les lignes de vente

    private void ajouterLignes(
            Session session,
            VenteEntity entity,
            Vente vente) {

        for (LigneVente ligne : vente.getLignesVente()) {

            MedicamentEntity medicament = session.get(
                    MedicamentEntity.class,
                    ligne.medicament().getId()
            );

            if (medicament == null) {
                throw new IllegalArgumentException(
                        "Médicament introuvable"
                );
            }

            LigneVenteEntity ligneEntity =
                    new LigneVenteEntity(
                            medicament,
                            ligne.quantite(),
                            BigDecimal.valueOf(
                                    ligne.prixUnitaire())
                    );

            entity.ajouterLigne(ligneEntity);
        }
    }

    // Gestion générique des transactions

    private <T> T executer(Function<Session, T> action)
            throws SQLException {

        try (Session session =
                     HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction =
                    session.beginTransaction();

            try {

                T resultat = action.apply(session);

                transaction.commit();

                return resultat;

            } catch (RuntimeException e) {

                if (transaction.isActive()) {
                    try {
                        transaction.rollback();
                    } catch (RuntimeException rollbackError) {
                        e.addSuppressed(rollbackError);
                    }
                }

                throw e;
            }

        } catch (RuntimeException e) {

            throw new SQLException(
                    "Erreur Hibernate : " + e.getMessage(), e);
        }
    }
}