package dao;

import database.HibernateUtil;
import model.Pharmacien;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Locale;
import java.util.function.Function;

public class PharmacienDAO {

    // 1. Ajouter

    public void ajouter(Pharmacien pharmacien)
            throws SQLException {

        executer(session -> {

            session.persist(pharmacien);

            return null;
        });
    }

    // 2. Rechercher par ID

    public Optional<Pharmacien> rechercherParId(int id)
            throws SQLException {

        return executer(session ->
                Optional.ofNullable(
                        session.get(Pharmacien.class, id)
                )
        );
    }

    // 3. Modifier

    public boolean modifier(Pharmacien pharmacien)
            throws SQLException {

        return executer(session -> {

            Pharmacien existant = session.get(
                    Pharmacien.class, pharmacien.getId());

            if (existant == null) {
                return false;
            }

            session.merge(pharmacien);

            return true;
        });
    }

    // 4. Supprimer

    public boolean supprimer(int id)
            throws SQLException {

        return executer(session -> {

            Pharmacien pharmacien =
                    session.get(Pharmacien.class, id);

            if (pharmacien == null) {
                return false;
            }

            session.remove(pharmacien);

            return true;
        });
    }

    // 5. Afficher tous avec HQL

    public List<Pharmacien> afficherTous()
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM Pharmacien p ORDER BY p.id",
                        Pharmacien.class
                ).list()
        );
    }

    // 6. Rechercher par nom avec HQL

    public List<Pharmacien> rechercherParNom(String nom)
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM Pharmacien p WHERE LOWER(p.nom) LIKE :nom",
                        Pharmacien.class
                )
                .setParameter(
                        "nom",
                        "%" + nom.toLowerCase(Locale.ROOT) + "%"
                )
                .list()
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