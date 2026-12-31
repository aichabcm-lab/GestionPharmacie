package dao;

import database.HibernateUtil;
import entity.LotMedicamentEntity;
import entity.MedicamentEntity;
import model.LotMedicament;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class LotMedicamentDAO {

    // ==========================
    // 1. AJOUTER
    // ==========================

    public void ajouter(LotMedicament lot)
            throws SQLException {

        executer(session -> {

            MedicamentEntity medicament = session.get(
                    MedicamentEntity.class,
                    lot.getMedicament().getId()
            );

            if (medicament == null) {
                throw new IllegalArgumentException(
                        "Medicament introuvable");
            }

            LotMedicamentEntity entity =
                    new LotMedicamentEntity(lot, medicament);

            session.persist(entity);

            return null;
        });
    }

    // ==========================
    // 2. RECHERCHER PAR ID
    // ==========================

    public Optional<LotMedicament> rechercherParId(int id)
            throws SQLException {

        return executer(session -> {

            LotMedicamentEntity entity = session.get(
                    LotMedicamentEntity.class, id
            );

            return Optional.ofNullable(entity)
                    .map(LotMedicamentEntity::versLotMedicament);
        });
    }

    // ==========================
    // 3. MODIFIER
    // ==========================

    public boolean modifier(LotMedicament lot)
            throws SQLException {

        return executer(session -> {

            LotMedicamentEntity entity = session.get(
                    LotMedicamentEntity.class,
                    lot.getId()
            );

            if (entity == null) {
                return false;
            }

            MedicamentEntity medicament = session.get(
                    MedicamentEntity.class,
                    lot.getMedicament().getId()
            );

            if (medicament == null) {
                throw new IllegalArgumentException(
                        "Medicament introuvable");
            }

            entity.setMedicament(medicament);
            entity.setQuantite(lot.getQuantite());
            entity.setDateExpiration(lot.getDateExpiration());

            return true;
        });
    }

    // ==========================
    // 4. SUPPRIMER
    // ==========================

    public boolean supprimer(int id)
            throws SQLException {

        return executer(session -> {

            LotMedicamentEntity entity = session.get(
                    LotMedicamentEntity.class, id
            );

            if (entity == null) {
                return false;
            }

            session.remove(entity);

            return true;
        });
    }

    // ==========================
    // 5. AFFICHER TOUS
    // ==========================

    public List<LotMedicament> afficherTous()
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM LotMedicamentEntity l ORDER BY l.id",
                        LotMedicamentEntity.class
                )
                .list()
                .stream()
                .map(LotMedicamentEntity::versLotMedicament)
                .toList()
        );
    }

    // ==========================
    // 6. LOTS EXPIRES AVEC HQL
    // ==========================

    public List<LotMedicament> lotsExpires()
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM LotMedicamentEntity l " +
                        "WHERE l.dateExpiration < :date",
                        LotMedicamentEntity.class
                )
                .setParameter("date", LocalDate.now())
                .list()
                .stream()
                .map(LotMedicamentEntity::versLotMedicament)
                .toList()
        );
    }

    // ==========================
    // 7. LOTS PAR MEDICAMENT
    // ==========================

    public List<LotMedicament> lotsParMedicament(int id)
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM LotMedicamentEntity l " +
                        "WHERE l.medicament.id = :id " +
                        "ORDER BY l.id",
                        LotMedicamentEntity.class
                )
                .setParameter("id", id)
                .list()
                .stream()
                .map(LotMedicamentEntity::versLotMedicament)
                .toList()
        );
    }

    // ==========================
    // GESTION DES TRANSACTIONS
    // ==========================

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
                    "Erreur Hibernate : " + e.getMessage(), e
            );
        }
    }
}