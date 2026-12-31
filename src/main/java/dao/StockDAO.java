package dao;

import database.HibernateUtil;
import entity.StockEntity;
import entity.MedicamentEntity;
import model.Stock;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class StockDAO {

    // Gestion des transactions Hibernate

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
                    transaction.rollback();
                }

                throw e;
            }

        } catch (RuntimeException e) {

            throw new SQLException(
                    "Erreur Hibernate : " + e.getMessage(), e);
        }
    }

    // AJOUT

    public void ajouter(Stock stock) throws SQLException {

        executer(session -> {

            MedicamentEntity medicament = session.get(
                    MedicamentEntity.class,
                    stock.getMedicament().getId()
            );

            if (medicament == null) {
                throw new IllegalArgumentException(
                        "Medicament introuvable");
            }

            if (stock.getSeuilAlerte() < 0) {
                throw new IllegalArgumentException(
                        "Seuil invalide");
            }

            StockEntity entity = new StockEntity(
                    medicament,
                    stock.getSeuilAlerte()
            );

            session.persist(entity);

            return null;
        });
    }

    // RECHERCHE

    public Optional<Stock> rechercherParId(int id)
            throws SQLException {

        return executer(session ->
                Optional.ofNullable(
                        session.get(StockEntity.class, id))
                        .map(StockEntity::versStock)
        );
    }

    // MODIFICATION

    public boolean modifier(Stock stock)
            throws SQLException {

        return executer(session -> {

            StockEntity entity = session.get(
                    StockEntity.class,
                    stock.getMedicament().getId()
            );

            if (entity == null) {
                return false;
            }

            if (stock.getSeuilAlerte() < 0) {
                throw new IllegalArgumentException(
                        "Seuil invalide");
            }

            entity.setSeuilAlerte(stock.getSeuilAlerte());

            return true;
        });
    }

    // SUPPRESSION

    public boolean supprimer(int id)
            throws SQLException {

        return executer(session -> {

            StockEntity entity =
                    session.get(StockEntity.class, id);

            if (entity == null) {
                return false;
            }

            session.remove(entity);

            return true;
        });
    }

    // AFFICHAGE AVEC HQL

    public List<Stock> afficherTous()
            throws SQLException {

        return executer(session -> session.createQuery(
                        "FROM StockEntity s ORDER BY s.medicamentId",
                        StockEntity.class
                )
                .list()
                .stream()
                .map(StockEntity::versStock)
                .toList()
        );
    }

    // ENTREE DE STOCK

    public boolean ajouterQuantite(int id, int quantite)
            throws SQLException {

        if (quantite <= 0) {
            throw new IllegalArgumentException(
                    "Quantite invalide");
        }

        return executer(session -> session.createQuery(
                        "UPDATE MedicamentEntity m " +
                        "SET m.stock = m.stock + :quantite " +
                        "WHERE m.id = :id"
                )
                .setParameter("quantite", quantite)
                .setParameter("id", id)
                .executeUpdate() > 0
        );
    }

    // SORTIE DE STOCK

    public boolean retirerQuantite(int id, int quantite)
            throws SQLException {

        if (quantite <= 0) {
            throw new IllegalArgumentException(
                    "Quantite invalide");
        }

        return executer(session -> session.createQuery(
                        "UPDATE MedicamentEntity m " +
                        "SET m.stock = m.stock - :quantite " +
                        "WHERE m.id = :id " +
                        "AND m.stock >= :quantite"
                )
                .setParameter("quantite", quantite)
                .setParameter("id", id)
                .executeUpdate() > 0
        );
    }
}