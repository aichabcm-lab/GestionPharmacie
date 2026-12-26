package service;

import dao.VenteDAO;
import interfaces.GestionCRUD;
import model.Vente;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class VenteService implements GestionCRUD<Vente> {

    private final VenteDAO dao = new VenteDAO();

    // ==========================
    // CRUD AVEC JDBC
    // ==========================

    @Override
    public void ajouter(Vente vente) {
        try {
            dao.ajouter(vente);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur lors de la vente : " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Vente> rechercherParId(int id) {
        try {
            return dao.rechercherParId(id);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur lors de la recherche", e);
        }
    }

    @Override
    public void modifier(Vente vente) {
        try {
            if (!dao.modifier(vente)) {
                throw new IllegalArgumentException(
                        "Vente introuvable");
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur lors de la modification : "
                            + e.getMessage(), e);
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
    public List<Vente> afficherTous() {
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
    public List<Vente> filtrerVentes(int idMinimum) {
        return afficherTous().stream()
                .filter(v -> v.getId() >= idMinimum)
                .collect(Collectors.toList());
    }

    // 2. map()
    public List<Integer> obtenirIds() {
        return afficherTous().stream()
                .map(Vente::getId)
                .collect(Collectors.toList());
    }

    // 3. sorted()
    public List<Vente> trierParId() {
        return afficherTous().stream()
                .sorted(Comparator.comparingInt(Vente::getId))
                .collect(Collectors.toList());
    }

    // 4. distinct()
    public List<Vente> ventesDistinctes() {
        return afficherTous().stream()
                .distinct()
                .collect(Collectors.toList());
    }

    // 5. limit()
    public List<Vente> limiterVentes(int nombre) {
        return afficherTous().stream()
                .limit(nombre)
                .collect(Collectors.toList());
    }

    // 6. skip()
    public List<Vente> ignorerVentes(int nombre) {
        return afficherTous().stream()
                .skip(nombre)
                .collect(Collectors.toList());
    }

    // ==========================
    // 6 STREAMS TERMINALES
    // ==========================

    // 1. forEach()
    public void afficherVentes() {
        afficherTous().stream()
                .forEach(System.out::println);
    }

    // 2. count()
    public long nombreVentes() {
        return afficherTous().stream().count();
    }

    // 3. collect()
    public List<Vente> collecterVentes() {
        return afficherTous().stream()
                .collect(Collectors.toList());
    }

    // 4. min()
    public Optional<Vente> venteMinId() {
        return afficherTous().stream()
                .min(Comparator.comparingInt(Vente::getId));
    }

    // 5. max()
    public Optional<Vente> venteMaxId() {
        return afficherTous().stream()
                .max(Comparator.comparingInt(Vente::getId));
    }

    // 6. reduce()
    public int sommeIdsVentes() {
        return afficherTous().stream()
                .map(Vente::getId)
                .reduce(0, Integer::sum);
    }

    // ==========================
    // STATISTIQUES SUPPLEMENTAIRES
    // ==========================

    public double chiffreAffaires() {
        return afficherTous().stream()
                .map(Vente::calculerTotal)
                .reduce(0.0, Double::sum);
    }

    public double montantMoyenVente() {
        return afficherTous().stream()
                .mapToDouble(Vente::calculerTotal)
                .average()
                .orElse(0.0);
    }
}