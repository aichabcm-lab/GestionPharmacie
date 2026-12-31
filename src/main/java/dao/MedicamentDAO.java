package dao;

import database.HibernateUtil;
import entity.MedicamentEntity;
import model.Medicament;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Locale;
import java.util.function.Function;

public class MedicamentDAO {

    // 1. Ajouter

    public void ajouter(Medicament medicament)
            throws SQLException {

        executer(session -> {

            session.persist(
                    new MedicamentEntity(medicament)
            );

            return null;
        });
    }

    // 2. Rechercher par ID

    public Optional<Medicament> rechercherParId(int id)
            throws SQLException {

        return executer(session ->
                Optional.ofNullable(
                        session.get(MedicamentEntity.class, id)
                ).map(MedicamentEntity::versMedicament)
        );
    }

    // 3. Modifier

    public boolean modifier(Medicament medicament)
            throws SQLException {

        return executer(session -> {

            MedicamentEntity existant = session.get(
                    MedicamentEntity.class,
                    medicament.getId()
            );

            if (existant == null) {
                return false;
            }

            session.merge(
                    new MedicamentEntity(medicament)
            );

            return true;
        });
    }

    // 4. Supprimer

    public boolean supprimer(int id)
            throws SQLException {

        return executer(session -> {

            MedicamentEntity medicament =
                    session.get(MedicamentEntity.class, id);

            if (medicament == null) {
                return false;
            }

            session.remove(medicament);

            return true;
        });
    }

    // 5. Afficher tous avec HQL

    public List<Medicament> afficherTous()
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM MedicamentEntity m ORDER BY m.id",
                        MedicamentEntity.class
                )
                .list()
                .stream()
                .map(MedicamentEntity::versMedicament)
                .toList()
        );
    }

    // 6. Rechercher par nom avec HQL

    public List<Medicament> rechercherParNom(String nom)
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM MedicamentEntity m WHERE LOWER(m.nom) LIKE :nom",
                        MedicamentEntity.class
                )
                .setParameter(
                        "nom",
                        "%" + nom.toLowerCase(Locale.ROOT) + "%"
                )
                .list()
                .stream()
                .map(MedicamentEntity::versMedicament)
                .toList()
        );
    }

    // 7. Rechercher les médicaments en stock faible

    public List<Medicament> stockFaible(int seuil)
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM MedicamentEntity m WHERE m.stock < :seuil",
                        MedicamentEntity.class
                )
                .setParameter("seuil", seuil)
                .list()
                .stream()
                .map(MedicamentEntity::versMedicament)
                .toList()
        );
    }

    // Méthode générique de gestion des transactions

    private <T> T executer(Function<Session, T> action)
            throws SQLException {

        try (Session session =
                     HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction = session.beginTransaction();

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