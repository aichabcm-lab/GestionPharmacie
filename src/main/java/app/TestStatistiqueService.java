package app;

import model.Medicament;
import enums.FormeMedicament;
import service.MedicamentService;
import service.StatistiqueService;

import java.time.LocalDate;

public class TestStatistiqueService {

    public static void main(String[] args) {

        MedicamentService ms = new MedicamentService();
        StatistiqueService stats = new StatistiqueService();

        // Vérification des identifiants

        if (ms.rechercherParId(9010).isPresent()
                || ms.rechercherParId(9011).isPresent()) {

            System.out.println("Identifiants déjà utilisés");
            return;
        }

        // Création des médicaments

        Medicament m1 = new Medicament(
                9010,
                "Medicament Test A",
                25.0,
                "TEST-STAT-9010",
                "500mg",
                FormeMedicament.COMPRIME,
                false,
                100,
                LocalDate.of(2028, 12, 31)
        );

        Medicament m2 = new Medicament(
                9011,
                "Medicament Test B",
                80.0,
                "TEST-STAT-9011",
                "1g",
                FormeMedicament.COMPRIME,
                true,
                50,
                LocalDate.of(2028, 12, 31)
        );

        ms.ajouter(m1);
        ms.ajouter(m2);

        // STATISTIQUES GENERALES

        stats.afficherStatistiques();

        // STREAMS INTERMEDIAIRES

        System.out.println("===== FILTER =====");
        System.out.println(stats.stockFaible(60));

        System.out.println("===== MAP =====");
        System.out.println(stats.nomsMedicaments());

        System.out.println("===== SORTED =====");
        System.out.println(stats.trierParPrix());

        System.out.println("===== DISTINCT =====");
        System.out.println(stats.nomsDistincts());

        System.out.println("===== LIMIT =====");
        System.out.println(stats.premiersMedicaments(1));

        System.out.println("===== SKIP =====");
        System.out.println(stats.ignorerMedicaments(1));

        // STREAMS TERMINALES

        System.out.println("===== FOREACH =====");
        stats.afficherMedicaments();

        System.out.println("===== COUNT =====");
        System.out.println(stats.nombreMedicaments());

        System.out.println("===== COLLECT =====");
        System.out.println(stats.collecterMedicaments());

        System.out.println("===== MIN =====");
        System.out.println(stats.medicamentMoinsCher());

        System.out.println("===== MAX =====");
        System.out.println(stats.medicamentPlusCher());

        System.out.println("===== REDUCE =====");
        System.out.println(stats.stockTotal());

        // NETTOYAGE DES DONNEES DE TEST

        ms.supprimer(9010);
        ms.supprimer(9011);

        System.out.println("===== FIN DU TEST STATISTIQUES =====");
    }
}