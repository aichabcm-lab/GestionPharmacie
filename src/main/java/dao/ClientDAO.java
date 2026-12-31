package dao;

import database.HibernateUtil;
import entity.ClientEntity;
import model.Client;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Locale;
import java.util.function.Function;

public class ClientDAO {

    // 1. Ajouter

    public void ajouter(Client client) throws SQLException {

        executer(session -> {

            session.persist(new ClientEntity(client));

            return null;
        });
    }

    // 2. Rechercher par ID

    public Optional<Client> rechercherParId(int id)
            throws SQLException {

        return executer(session ->
                Optional.ofNullable(
                        session.get(ClientEntity.class, id)
                ).map(ClientEntity::versClient)
        );
    }

    // 3. Modifier

    public boolean modifier(Client client)
            throws SQLException {

        return executer(session -> {

            ClientEntity existant = session.get(
                    ClientEntity.class, client.id());

            if (existant == null) {
                return false;
            }

            session.merge(new ClientEntity(client));

            return true;
        });
    }

    // 4. Supprimer

    public boolean supprimer(int id)
            throws SQLException {

        return executer(session -> {

            ClientEntity client =
                    session.get(ClientEntity.class, id);

            if (client == null) {
                return false;
            }

            session.remove(client);

            return true;
        });
    }

    // 5. Afficher tous avec HQL

    public List<Client> afficherTous()
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM ClientEntity c ORDER BY c.id",
                        ClientEntity.class
                )
                .list()
                .stream()
                .map(ClientEntity::versClient)
                .toList()
        );
    }

    // 6. Rechercher par nom avec HQL

    public List<Client> rechercherParNom(String nom)
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM ClientEntity c WHERE LOWER(c.nom) LIKE :nom",
                        ClientEntity.class
                )
                .setParameter(
                        "nom",
                        "%" + nom.toLowerCase(Locale.ROOT) + "%"
                )
                .list()
                .stream()
                .map(ClientEntity::versClient)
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