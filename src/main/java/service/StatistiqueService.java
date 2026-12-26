package service;

import model.Medicament;

import java.util.List;
import java.util.Optional;
import java.util.Comparator;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class StatistiqueService {

    private final Supplier<List<Medicament>> source;

    // Constructeur avec JDBC

    public StatistiqueService() {
        MedicamentService service = new MedicamentService();
        this.source = service::afficherTous;
    }

    // Ancien constructeur conservé pour les tests

    public StatistiqueService(List<Medicament> medicaments) {
        this.source = () -> medicaments;
    }

    private List<Medicament> medicaments() {
        return source.get();
    }

    // ==========================
    // 6 STREAMS INTERMEDIAIRES
    // ==========================

    // 1. filter()
    public List<Medicament> stockFaible(int seuil) {
        return medicaments().stream()
                .filter(m -> m.getStock() < seuil)
                .collect(Collectors.toList());
    }

    // 2. map()
    public List<String> nomsMedicaments() {
        return medicaments().stream()
                .map(Medicament::getNom)
                .collect(Collectors.toList());
    }

    // 3. sorted()
    public List<Medicament> trierParPrix() {
        return medicaments().stream()
                .sorted(Comparator.comparingDouble(Medicament::getPrix))
                .collect(Collectors.toList());
    }

    // 4. distinct()
    public List<String> nomsDistincts() {
        return medicaments().stream()
                .map(Medicament::getNom)
                .distinct()
                .collect(Collectors.toList());
    }

    // 5. limit()
    public List<Medicament> premiersMedicaments(int nombre) {
        return medicaments().stream()
                .limit(nombre)
                .collect(Collectors.toList());
    }

    // 6. skip()
    public List<Medicament> ignorerMedicaments(int nombre) {
        return medicaments().stream()
                .skip(nombre)
                .collect(Collectors.toList());
    }

    // ==========================
    // 6 STREAMS TERMINALES
    // ==========================

    // 1. forEach()
    public void afficherMedicaments() {
        medicaments().stream()
                .forEach(System.out::println);
    }

    // 2. count()
    public long nombreMedicaments() {
        return medicaments().stream().count();
    }

    // 3. collect()
    public List<Medicament> collecterMedicaments() {
        return medicaments().stream()
                .collect(Collectors.toList());
    }

    // 4. min()
    public Optional<Medicament> medicamentMoinsCher() {
        return medicaments().stream()
                .min(Comparator.comparingDouble(Medicament::getPrix));
    }

    // 5. max()
    public Optional<Medicament> medicamentPlusCher() {
        return medicaments().stream()
                .max(Comparator.comparingDouble(Medicament::getPrix));
    }

    // 6. reduce()
    public int stockTotal() {
        return medicaments().stream()
                .map(Medicament::getStock)
                .reduce(0, Integer::sum);
    }

    // ==========================
    // AUTRES STATISTIQUES
    // ==========================

    public double prixMoyen() {
        return medicaments().stream()
                .mapToDouble(Medicament::getPrix)
                .average()
                .orElse(0.0);
    }

    public double valeurStock() {
        return medicaments().stream()
                .mapToDouble(m -> m.getPrix() * m.getStock())
                .sum();
    }

    public long nombreRuptures() {
        return medicaments().stream()
                .filter(m -> m.getStock() == 0)
                .count();
    }

    public double chiffreAffaires() {
        return new VenteService().chiffreAffaires();
    }

    public long nombreVentes() {
        return new VenteService().nombreVentes();
    }

    // AFFICHAGE DES STATISTIQUES

    public void afficherStatistiques() {

        System.out.println("===== STATISTIQUES PHARMACIE =====");

        System.out.println("Nombre de médicaments : "
                + nombreMedicaments());

        System.out.println("Stock total : "
                + stockTotal());

        System.out.println("Prix moyen : "
                + prixMoyen());

        System.out.println("Valeur du stock : "
                + valeurStock() + " DH");

        System.out.println("Médicaments en rupture : "
                + nombreRuptures());

        System.out.println("Médicament moins cher : "
                + medicamentMoinsCher().orElse(null));

        System.out.println("Médicament plus cher : "
                + medicamentPlusCher().orElse(null));

        System.out.println("Nombre de ventes : "
                + nombreVentes());

        System.out.println("Chiffre d'affaires : "
                + chiffreAffaires() + " DH");

        System.out.println("==================================");
    }
}