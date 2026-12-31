package dao;

import database.HibernateUtil;

import entity.CommandeEntity;
import entity.LigneCommandeEntity;
import entity.FournisseurEntity;
import entity.MedicamentEntity;

import model.Commande;
import model.LigneCommande;
import enums.StatutCommande;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.LockMode;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class CommandeDAO {

    // ==========================
    // 1. AJOUTER UNE COMMANDE
    // ==========================

    public void ajouter(Commande commande)
            throws SQLException {

        executer(session -> {

            FournisseurEntity fournisseur =
                    rechercherFournisseur(session, commande);

            CommandeEntity entity =
                    new CommandeEntity(commande, fournisseur);

            ajouterLignes(session, entity, commande);

            session.persist(entity);

            return null;
        });
    }

    // ==========================
    // AJOUTER LES LIGNES
    // ==========================

    private void ajouterLignes(
            Session session,
            CommandeEntity entity,
            Commande commande) {

        for (LigneCommande ligne :
                commande.getLignesCommande()) {

            MedicamentEntity medicament = session.get(
                    MedicamentEntity.class,
                    ligne.medicament().getId()
            );

            if (medicament == null) {
                throw new IllegalArgumentException(
                        "Medicament introuvable : "
                                + ligne.medicament().getId()
                );
            }

            LigneCommandeEntity ligneEntity =
                    new LigneCommandeEntity(
                            medicament,
                            ligne.quantite(),
                            BigDecimal.valueOf(ligne.prixAchat())
                    );

            entity.ajouterLigne(ligneEntity);
        }
    }

    // ==========================
    // RECHERCHER LE FOURNISSEUR
    // ==========================

    private FournisseurEntity rechercherFournisseur(
            Session session,
            Commande commande) {

        FournisseurEntity fournisseur = session.get(
                FournisseurEntity.class,
                commande.getFournisseur().id()
        );

        if (fournisseur == null) {
            throw new IllegalArgumentException(
                    "Fournisseur introuvable : "
                            + commande.getFournisseur().id()
            );
        }

        return fournisseur;
    }

    // ==========================
    // 2. RECHERCHER PAR ID
    // ==========================

    public Optional<Commande> rechercherParId(int id)
            throws SQLException {

        return executer(session -> {

            CommandeEntity entity =
                    session.get(CommandeEntity.class, id);

            return Optional.ofNullable(entity)
                    .map(CommandeEntity::versCommande);
        });
    }

    // ==========================
    // 3. MODIFIER UNE COMMANDE
    // ==========================

    public boolean modifier(Commande commande)
            throws SQLException {

        return executer(session -> {

            CommandeEntity entity = session.get(
                    CommandeEntity.class,
                    commande.getId(),
                    LockMode.PESSIMISTIC_WRITE
            );

            if (entity == null) {
                return false;
            }

            FournisseurEntity fournisseur =
                    rechercherFournisseur(session, commande);

            entity.setFournisseur(fournisseur);

            entity.setDateCommande(
                    commande.getDateCommande()
            );

            entity.setStatut(
                    commande.getStatut()
            );

            // Suppression des anciennes lignes
             entity.getLignesCommande().clear();

            session.flush();

            // Ajout des nouvelles lignes

            ajouterLignes(session, entity, commande);

            return true;
        });
    }

    // ==========================
    // 4. SUPPRIMER
    // ==========================

    public boolean supprimer(int id)
            throws SQLException {

        return executer(session -> {

            CommandeEntity entity = session.get(
                    CommandeEntity.class,
                    id,
                    LockMode.PESSIMISTIC_WRITE
            );

            if (entity == null) {
                return false;
            }

            session.remove(entity);

            return true;
        });
    }

    // ==========================
    // 5. AFFICHER TOUTES
    // ==========================

    public List<Commande> afficherTous()
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM CommandeEntity c ORDER BY c.id",
                        CommandeEntity.class
                )
                .list()
                .stream()
                .map(CommandeEntity::versCommande)
                .toList()
        );
    }

    // ==========================
    // 6. RECHERCHE HQL PAR STATUT
    // ==========================

    public List<Commande> commandesParStatut(
            StatutCommande statut)
            throws SQLException {

        return executer(session ->
                session.createQuery(
                        "FROM CommandeEntity c " +
                        "WHERE c.statut = :statut " +
                        "ORDER BY c.id",
                        CommandeEntity.class
                )
                .setParameter("statut", statut)
                .list()
                .stream()
                .map(CommandeEntity::versCommande)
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