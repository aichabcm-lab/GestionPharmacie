package service;

import dao.CommandeDAO;
import enums.StatutCommande;
import interfaces.GestionCRUD;
import model.Commande;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class CommandeService implements GestionCRUD<Commande> {

    private final CommandeDAO dao = new CommandeDAO();

    // ==========================
    // CRUD AVEC JDBC
    // ==========================

    @Override
    public void ajouter(Commande commande) {
        try {
            dao.ajouter(commande);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur lors de l'ajout", e);
        }
    }

    @Override
    public Optional<Commande> rechercherParId(int id) {
        try {
            return dao.rechercherParId(id);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur lors de la recherche", e);
        }
    }

    @Override
    public void modifier(Commande commande) {
        try {
            if (!dao.modifier(commande)) {
                throw new IllegalArgumentException(
                        "Commande introuvable");
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur lors de la modification", e);
        }
    }

    @Override
    public boolean supprimer(int id) {
        try {
            return dao.supprimer(id);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur lors de la suppression", e);
        }
    }

    @Override
    public List<Commande> afficherTous() {
        try {
            return dao.afficherTous();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur lors de la lecture", e);
        }
    }

    // ==========================
    // 6 STREAMS INTERMEDIAIRES
    // ==========================

    // 1. filter()
    public List<Commande> commandesParStatut(
            StatutCommande statut) {

        return afficherTous().stream()
                .filter(c -> c.getStatut() == statut)
                .collect(Collectors.toList());
    }

    // 2. map()
    public List<Integer> obtenirIds() {
        return afficherTous().stream()
                .map(Commande::getId)
                .collect(Collectors.toList());
    }

    // 3. sorted()
    public List<Commande> trierParId() {
        return afficherTous().stream()
                .sorted(Comparator.comparingInt(Commande::getId))
                .collect(Collectors.toList());
    }

    // 4. distinct()
    public List<Commande> commandesDistinctes() {
        return afficherTous().stream()
                .distinct()
                .collect(Collectors.toList());
    }

    // 5. limit()
    public List<Commande> limiterCommandes(int nombre) {
        return afficherTous().stream()
                .limit(nombre)
                .collect(Collectors.toList());
    }

    // 6. skip()
    public List<Commande> ignorerCommandes(int nombre) {
        return afficherTous().stream()
                .skip(nombre)
                .collect(Collectors.toList());
    }

    // ==========================
    // 6 STREAMS TERMINALES
    // ==========================

    // 1. forEach()
    public void afficherCommandes() {
        afficherTous().stream()
                .forEach(System.out::println);
    }

    // 2. count()
    public long nombreCommandes() {
        return afficherTous().stream().count();
    }

    // 3. collect()
    public List<Commande> collecterCommandes() {
        return afficherTous().stream()
                .collect(Collectors.toList());
    }

    // 4. min()
    public Optional<Commande> commandeMinId() {
        return afficherTous().stream()
                .min(Comparator.comparingInt(Commande::getId));
    }

    // 5. max()
    public Optional<Commande> commandeMaxId() {
        return afficherTous().stream()
                .max(Comparator.comparingInt(Commande::getId));
    }

    // 6. reduce()
    public int sommeDesIds() {
        return afficherTous().stream()
                .map(Commande::getId)
                .reduce(0, Integer::sum);
    }
}