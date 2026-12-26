package app;

import dao.PharmacienDAO;
import model.Pharmacien;

import java.sql.SQLException;

public class TestPharmacienDAO {

    public static void main(String[] args) throws SQLException {

        PharmacienDAO dao = new PharmacienDAO();

        // Vérifier si l'identifiant de test est disponible

        if (dao.rechercherParId(9004).isPresent()) {
            System.out.println("Identifiant déjà utilisé");
            return;
        }

        // 1. AJOUT

        System.out.println("===== AJOUT =====");

        Pharmacien p = new Pharmacien(
                9004,
                "Alami",
                "Sara",
                "PH-TEST-9004"
        );

        dao.ajouter(p);

        System.out.println("Pharmacien ajouté avec succès");

        // 2. RECHERCHE

        System.out.println("===== RECHERCHE =====");

        System.out.println(dao.rechercherParId(9004));

        // 3. MODIFICATION

        System.out.println("===== MODIFICATION =====");

        Pharmacien pModifie = new Pharmacien(
                9004,
                "Alami",
                "Salma",
                "PH-TEST-9004"
        );

        System.out.println("Modification : "
                + dao.modifier(pModifie));

        System.out.println(dao.rechercherParId(9004));

        // 4. AFFICHAGE

        System.out.println("===== AFFICHAGE =====");

        dao.afficherTous().forEach(System.out::println);

        // 5. SUPPRESSION

        System.out.println("===== SUPPRESSION =====");

        System.out.println("Suppression : "
                + dao.supprimer(9004));

        System.out.println("Recherche après suppression : "
                + dao.rechercherParId(9004));

        System.out.println("===== FIN DU TEST =====");
    }
}