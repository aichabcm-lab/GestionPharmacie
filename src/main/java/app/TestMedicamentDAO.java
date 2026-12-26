
package app;

import dao.MedicamentDAO;
import model.Medicament;
import enums.FormeMedicament;

import java.time.LocalDate;
import java.sql.SQLException;

public class TestMedicamentDAO {

    public static void main(String[] args) throws SQLException {

        MedicamentDAO dao = new MedicamentDAO();

        // Medicament reserve au test
        Medicament m = new Medicament(
                9001,
                "Medicament Test",
                25.0,
                "TEST-JDBC-9001",
                "500mg",
                FormeMedicament.COMPRIME,
                false,
                100,
                LocalDate.of(2028, 12, 31)
        );

        // Eviter de modifier une donnee existante
        if (dao.rechercherParId(9001).isPresent()) {
            System.out.println("Identifiant de test deja utilise.");
            return;
        }

        // ==========================
        // 1. CREATE
        // ==========================

        System.out.println("===== AJOUT =====");

        dao.ajouter(m);

        // ==========================
        // 2. READ
        // ==========================

        System.out.println("===== RECHERCHE =====");

        System.out.println(dao.rechercherParId(9001));

        // ==========================
        // 3. UPDATE
        // ==========================

        System.out.println("===== MODIFICATION =====");

        m.setPrix(35.0);
        m.setStock(80);

        System.out.println("Modification : " + dao.modifier(m));

        System.out.println(dao.rechercherParId(9001));

        // ==========================
        // 4. AFFICHER TOUS
        // ==========================

        System.out.println("===== LISTE DES MEDICAMENTS =====");

        dao.afficherTous().forEach(System.out::println);

        // ==========================
        // 5. DELETE
        // ==========================

        System.out.println("===== SUPPRESSION =====");

        System.out.println("Suppression : " + dao.supprimer(9001));

        System.out.println("Recherche apres suppression : "
                + dao.rechercherParId(9001));

        System.out.println("===== FIN DU TEST JDBC =====");
    }
}
