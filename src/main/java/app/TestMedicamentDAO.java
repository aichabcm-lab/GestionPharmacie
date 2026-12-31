package app;

import dao.MedicamentDAO;
import database.HibernateUtil;
import model.Medicament;
import enums.FormeMedicament;

import java.time.LocalDate;

public class TestMedicamentDAO {

    public static void main(String[] args) throws Exception {

        MedicamentDAO dao = new MedicamentDAO();

        int id = 9001;
        boolean ajoute = false;

        try {

            if (dao.rechercherParId(id).isPresent()) {
                System.out.println("Identifiant déjà utilisé");
                return;
            }

            // AJOUT

            System.out.println("===== AJOUT =====");

            Medicament m = new Medicament(
                    id,
                    "Medicament Test",
                    25.0,
                    "TEST-HIB-9001",
                    "500mg",
                    FormeMedicament.COMPRIME,
                    false,
                    100,
                    LocalDate.of(2028, 12, 31)
            );

            dao.ajouter(m);
            ajoute = true;

            // RECHERCHE

            System.out.println("===== RECHERCHE =====");

            System.out.println(dao.rechercherParId(id));

            // MODIFICATION

            System.out.println("===== MODIFICATION =====");

            Medicament modifie = new Medicament(
                    id,
                    "Medicament Test",
                    35.0,
                    "TEST-HIB-9001",
                    "500mg",
                    FormeMedicament.COMPRIME,
                    false,
                    80,
                    LocalDate.of(2028, 12, 31)
            );

            System.out.println(dao.modifier(modifie));

            System.out.println(dao.rechercherParId(id));

            // AFFICHAGE

            System.out.println("===== AFFICHAGE =====");

            dao.afficherTous().forEach(System.out::println);

            // REQUETE HQL

            System.out.println("===== RECHERCHE HQL =====");

            dao.rechercherParNom("Test")
                    .forEach(System.out::println);

            // STOCK FAIBLE

            System.out.println("===== STOCK FAIBLE =====");

            dao.stockFaible(90)
                    .forEach(System.out::println);

            // SUPPRESSION

            System.out.println("===== SUPPRESSION =====");

            System.out.println(dao.supprimer(id));

            System.out.println(dao.rechercherParId(id));

            ajoute = false;

            System.out.println("===== FIN DU TEST HIBERNATE =====");

        } finally {

            try {
                if (ajoute) {
                    dao.supprimer(id);
                }
            } finally {
                HibernateUtil.shutdown();
            }
        }
    }
}