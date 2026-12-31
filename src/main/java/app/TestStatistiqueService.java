package app;

import model.Medicament;
import enums.FormeMedicament;
import service.MedicamentService;
import service.StatistiqueService;
import database.HibernateUtil;

import java.time.LocalDate;

public class TestStatistiqueService {

    public static void main(String[] args) {

        try {
            tester();
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void tester() {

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

        // ==========================
        // STREAMS INTERMEDIAIRES
        // ==========================

        // 1. filter()

        System.out.println("===== FILTER =====");
        System.out.println(stats.stockFaible(60));

        // 2. map()

        System.out.println("===== MAP =====");
        System.out.println(stats.nomsMedicaments());

        // 3. sorted()

        System.out.println("===== SORTED =====");
        System.out.println(stats.trierParPrix());

        // 4. distinct()

        System.out.println("===== DISTINCT =====");
        System.out.println(stats.nomsDistincts());

        // 5. limit()

        System.out.println("===== LIMIT =====");
        System.out.println(stats.premiersMedicaments(1));

        // 6. skip()

        System.out.println("===== SKIP =====");
        System.out.println(stats.ignorerMedicaments(1));

        // ==========================
        // STREAMS TERMINALES
        // ==========================

        // 1. forEach()

        System.out.println("===== FOREACH =====");
        stats.afficherMedicaments();

        // 2. count()

        System.out.println("===== COUNT =====");
        System.out.println(stats.nombreMedicaments());

        // 3. collect()

        System.out.println("===== COLLECT =====");
        System.out.println(stats.collecterMedicaments());

        // 4. min()

        System.out.println("===== MIN =====");
        System.out.println(stats.medicamentMoinsCher());

        // 5. max()

        System.out.println("===== MAX =====");
        System.out.println(stats.medicamentPlusCher());

        // 6. reduce()

        System.out.println("===== REDUCE =====");
        System.out.println(stats.stockTotal());

        // NETTOYAGE DES DONNEES DE TEST

        ms.supprimer(9010);
        ms.supprimer(9011);

        System.out.println("===== FIN DU TEST STATISTIQUES =====");
    }
}