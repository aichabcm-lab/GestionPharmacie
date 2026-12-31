package dao;

import database.HibernateUtil;
import entity.FournisseurEntity;
import model.Fournisseur;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Locale;
import java.util.function.Function;

public class FournisseurDAO {

    // 1. Ajouter

    public void ajouter(Fournisseur fournisseur)
            throws SQLException {

        executer(session -> {

            session.persist(
                    new FournisseurEntity(fournisseur)
            );

            return null;
        });
    }

    // 2. Rechercher par ID

    public Optional<Fournisseur> rechercherParId(int id)
            throws SQLException {

        return executer(session ->
                Optional.ofNullable(
                        session.get(FournisseurEntity.class, id)
                ).map(FournisseurEntity::versFournisseur)
        );
    }

    // 3. Modifier

    public boolean modifier(Fournisseur fournisseur)
            throws SQLException {

        return executer(session -> {

            FournisseurEntity existant = session.get(
                    FournisseurEntity.class, fournisseur.id());

            if (existant == null) {
                return false;
            }

            session.merge(
                    new FournisseurEntity(fournisseur)
            );

            return true;
        });
    }

    // 4. Supprimer

    public boolean supprimer(int id)
            throws SQLException {

        return executer(session -> {

            FournisseurEntity fournisseur =
                    session.get(FournisseurEntity.class, id);

            if (fournisseur == null) {
                return false;
            }

            session.remove(fournisseur);

            return true;
        });
    }

    // 5. Afficher tous avec HQL

    public List<Fournisseur> afficherTous()
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM FournisseurEntity f ORDER BY f.id",
                        FournisseurEntity.class
                )
                .list()
                .stream()
                .map(FournisseurEntity::versFournisseur)
                .toList()
        );
    }

    // 6. Rechercher par nom avec HQL

    public List<Fournisseur> rechercherParNom(String nom)
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM FournisseurEntity f WHERE LOWER(f.nom) LIKE :nom",
                        FournisseurEntity.class
                )
                .setParameter(
                        "nom",
                        "%" + nom.toLowerCase(Locale.ROOT) + "%"
                )
                .list()
                .stream()
                .map(FournisseurEntity::versFournisseur)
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