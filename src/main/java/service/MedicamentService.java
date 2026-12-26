
package service;
import dao.MedicamentDAO;
import enums.FormeMedicament;
import interfaces.GestionCRUD;
import model.Medicament;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class MedicamentService implements GestionCRUD<Medicament> {

    private final MedicamentDAO dao = new MedicamentDAO();

    // ==========================
    // CRUD AVEC JDBC
    // ==========================

    // CREATE
    @Override
    public void ajouter(Medicament medicament) {

        if (medicament == null) {
            throw new IllegalArgumentException("Medicament invalide");
        }

        try {
            dao.ajouter(medicament);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur ajout medicament", e);
        }
    }

    // READ
    @Override
    public Optional<Medicament> rechercherParId(int id) {

        try {
            return dao.rechercherParId(id);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur recherche medicament", e);
        }
    }

    // UPDATE
    @Override
    public void modifier(Medicament medicament) {

        try {
            if (!dao.modifier(medicament)) {
                throw new IllegalArgumentException(
                        "Medicament introuvable");
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur modification medicament", e);
        }
    }

    // DELETE
    @Override
    public boolean supprimer(int id) {

        try {
            return dao.supprimer(id);

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur suppression medicament", e);
        }
    }

    // Afficher tous les medicaments
    @Override
    public List<Medicament> afficherTous() {

        try {
            return dao.afficherTous();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur lecture medicaments", e);
        }
    }

    // ==========================
    // 6 STREAMS INTERMEDIAIRES
    // ==========================

    // 1. filter()
    public List<Medicament> filtrerParPrix(double prixMinimum) {
        return afficherTous().stream()
                .filter(m -> m.getPrix() >= prixMinimum)
                .collect(Collectors.toList());
    }

    // 2. map()
    public List<String> obtenirNoms() {
        return afficherTous().stream()
                .map(Medicament::getNom)
                .collect(Collectors.toList());
    }

    // 3. sorted()
    public List<Medicament> trierParPrix() {
        return afficherTous().stream()
                .sorted(Comparator.comparingDouble(
                        Medicament::getPrix))
                .collect(Collectors.toList());
    }

    // 4. distinct()
    public List<FormeMedicament> formesDistinctes() {
        return afficherTous().stream()
                .map(Medicament::getForme)
                .distinct()
                .collect(Collectors.toList());
    }

    // 5. limit()
    public List<Medicament> top5PlusChers() {
        return afficherTous().stream()
                .sorted(Comparator.comparingDouble(
                        Medicament::getPrix).reversed())
                .limit(5)
                .collect(Collectors.toList());
    }

    // 6. skip()
    public List<Medicament> ignorerPremiers(long nombre) {
        return afficherTous().stream()
                .skip(nombre)
                .collect(Collectors.toList());
    }

    // ==========================
    // 6 STREAMS TERMINALES
    // ==========================

    // 1. forEach()
    public void afficherMedicaments() {
        afficherTous().stream()
                .forEach(System.out::println);
    }

    // 2. count()
    public long compterMedicaments() {
        return afficherTous().stream().count();
    }

    // 3. collect()
    public List<Medicament> collecterMedicaments() {
        return afficherTous().stream()
                .collect(Collectors.toList());
    }

    // 4. min()
    public Optional<Medicament> moinsCher() {
        return afficherTous().stream()
                .min(Comparator.comparingDouble(
                        Medicament::getPrix));
    }

    // 5. max()
    public Optional<Medicament> plusCher() {
        return afficherTous().stream()
                .max(Comparator.comparingDouble(
                        Medicament::getPrix));
    }

    // 6. reduce()
    public double sommeDesPrix() {
        return afficherTous().stream()
                .map(Medicament::getPrix)
                .reduce(0.0, Double::sum);
    }
}
