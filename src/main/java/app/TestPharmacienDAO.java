package app;

import dao.PharmacienDAO;
import database.HibernateUtil;
import model.Pharmacien;

public class TestPharmacienDAO {

    public static void main(String[] args) throws Exception {

        PharmacienDAO dao = new PharmacienDAO();

        int id = 9004;
        boolean ajoute = false;

        try {

            if (dao.rechercherParId(id).isPresent()) {
                System.out.println("Identifiant déjà utilisé");
                return;
            }

            // AJOUT

            System.out.println("===== AJOUT =====");

            Pharmacien p = new Pharmacien(
                    id, "Alami", "Sara", "PH-TEST-9004"
            );

            dao.ajouter(p);
            ajoute = true;

            // RECHERCHE

            System.out.println("===== RECHERCHE =====");

            System.out.println(dao.rechercherParId(id));

            // MODIFICATION

            System.out.println("===== MODIFICATION =====");

            p.setPrenom("Salma");

            System.out.println(dao.modifier(p));

            System.out.println(dao.rechercherParId(id));

            // AFFICHAGE

            System.out.println("===== AFFICHAGE =====");

            dao.afficherTous().forEach(System.out::println);

            // RECHERCHE HQL

            System.out.println("===== RECHERCHE HQL =====");

            dao.rechercherParNom("Alami")
                    .forEach(System.out::println);

            // SUPPRESSION

            System.out.println("===== SUPPRESSION =====");

            System.out.println(dao.supprimer(id));

            System.out.println("Recherche après suppression : "
                    + dao.rechercherParId(id));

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
