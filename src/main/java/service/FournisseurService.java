package service;

import dao.FournisseurDAO;
import interfaces.GestionCRUD;
import model.Fournisseur;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class FournisseurService implements GestionCRUD<Fournisseur> {

    private final FournisseurDAO dao = new FournisseurDAO();

    // ==========================
    // CRUD AVEC JDBC
    // ==========================

    @Override
    public void ajouter(Fournisseur f) {
        if (f == null) {
            throw new IllegalArgumentException(
                    "Fournisseur invalide");
        }

        try {
            dao.ajouter(f);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur lors de l'ajout du fournisseur", e);
        }
    }

    @Override
    public Optional<Fournisseur> rechercherParId(int id) {
        try {
            return dao.rechercherParId(id);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur lors de la recherche", e);
        }
    }

    @Override
    public void modifier(Fournisseur f) {
        try {
            if (!dao.modifier(f)) {
                throw new IllegalArgumentException(
                        "Fournisseur introuvable");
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
    public List<Fournisseur> afficherTous() {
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
    public List<Fournisseur> filtrerParNom(String nom) {
        return afficherTous().stream()
                .filter(f -> f.nom().toLowerCase()
                        .contains(nom.toLowerCase()))
                .collect(Collectors.toList());
    }

    // 2. map()
    public List<String> obtenirNoms() {
        return afficherTous().stream()
                .map(Fournisseur::nom)
                .collect(Collectors.toList());
    }

    // 3. sorted()
    public List<Fournisseur> trierParNom() {
        return afficherTous().stream()
                .sorted(Comparator.comparing(Fournisseur::nom))
                .collect(Collectors.toList());
    }

    // 4. distinct()
    public List<String> nomsDistincts() {
        return afficherTous().stream()
                .map(Fournisseur::nom)
                .distinct()
                .collect(Collectors.toList());
    }

    // 5. limit()
    public List<Fournisseur> limiterFournisseurs() {
        return afficherTous().stream()
                .limit(5)
                .collect(Collectors.toList());
    }

    // 6. skip()
    public List<Fournisseur> ignorerPremiers(long n) {
        return afficherTous().stream()
                .skip(n)
                .collect(Collectors.toList());
    }

    // ==========================
    // 6 STREAMS TERMINALES
    // ==========================

    // 1. forEach()
    public void afficherFournisseurs() {
        afficherTous().stream()
                .forEach(System.out::println);
    }

    // 2. count()
    public long compterFournisseurs() {
        return afficherTous().stream().count();
    }

    // 3. collect()
    public List<Fournisseur> collecterFournisseurs() {
        return afficherTous().stream()
                .collect(Collectors.toList());
    }

    // 4. findFirst()
    public Optional<Fournisseur> premierFournisseur() {
        return afficherTous().stream()
                .findFirst();
    }

    // 5. anyMatch()
    public boolean existe(int id) {
        return afficherTous().stream()
                .anyMatch(f -> f.id() == id);
    }

    // 6. reduce()
    public int sommeDesIdentifiants() {
        return afficherTous().stream()
                .map(Fournisseur::id)
                .reduce(0, Integer::sum);
    }
}