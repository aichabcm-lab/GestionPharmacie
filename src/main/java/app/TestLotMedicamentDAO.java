package app;

import dao.LotMedicamentDAO;
import model.LotMedicament;
import model.Medicament;
import service.MedicamentService;
import enums.FormeMedicament;
import database.HibernateUtil;

import java.time.LocalDate;

public class TestLotMedicamentDAO {

    public static void main(String[] args) throws Exception {

        try {
            tester();
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void tester() throws Exception {

        LotMedicamentDAO dao = new LotMedicamentDAO();
        MedicamentService ms = new MedicamentService();

        if (ms.rechercherParId(9007).isPresent()
                || dao.rechercherParId(9007).isPresent()
                || dao.rechercherParId(9008).isPresent()) {

            System.out.println("Identifiants déjà utilisés");
            return;
        }

        Medicament m = new Medicament(
                9007,
                "Medicament Test Lot",
                25.0,
                "TEST-LOT-9007",
                "500mg",
                FormeMedicament.COMPRIME,
                false,
                100,
                LocalDate.now().plusYears(2)
        );

        ms.ajouter(m);

        // AJOUT

        System.out.println("===== AJOUT LOTS =====");

        LotMedicament lot1 = new LotMedicament(
                9007, m, 60, LocalDate.now().plusYears(2)
        );

        LotMedicament lot2 = new LotMedicament(
                9008, m, 40, LocalDate.now().minusDays(10)
        );

        dao.ajouter(lot1);
        dao.ajouter(lot2);

        // RECHERCHE

        System.out.println("===== RECHERCHE =====");

        System.out.println(dao.rechercherParId(9007));

        // MODIFICATION

        System.out.println("===== MODIFICATION =====");

        LotMedicament lotModifie = new LotMedicament(
                9007, m, 60, LocalDate.now().plusYears(1)
        );

        System.out.println(dao.modifier(lotModifie));

        // RECHERCHE HQL ET STREAMS

        System.out.println("===== LOTS DU MEDICAMENT =====");

        dao.lotsParMedicament(9007)
                .forEach(System.out::println);

        // LOTS EXPIRES

        System.out.println("===== LOTS EXPIRES =====");

        dao.lotsExpires()
                .forEach(System.out::println);

        // SUPPRESSION

        System.out.println("===== SUPPRESSION =====");

        System.out.println(dao.supprimer(9007));
        System.out.println(dao.supprimer(9008));

        System.out.println(dao.rechercherParId(9007));

        // NETTOYAGE DES DONNEES DE TEST

        ms.supprimer(9007);

        System.out.println("===== FIN DU TEST LOTS =====");
    }
}