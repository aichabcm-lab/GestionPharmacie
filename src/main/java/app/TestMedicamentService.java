package app;

import model.Medicament;
import enums.FormeMedicament;
import service.MedicamentService;

import java.time.LocalDate;

public class TestMedicamentService {

    public static void main(String[] args) {

        MedicamentService service = new MedicamentService();

        Medicament m = new Medicament(
                9002, "Medicament Test", 25.0,
                "TEST-SERVICE-9002", "500mg",
                FormeMedicament.COMPRIME,
                false, 100,
                LocalDate.of(2028, 12, 31)
        );

        if (service.rechercherParId(9002).isPresent()) {
            System.out.println("ID de test deja utilise.");
            return;
        }

        // CREATE
        service.ajouter(m);

        // READ
        System.out.println(service.rechercherParId(9002));

        // UPDATE
        m.setPrix(30.0);
        service.modifier(m);

        System.out.println(service.rechercherParId(9002));

        // STREAMS
        System.out.println("===== STREAMS =====");

        System.out.println("Noms : "
                + service.obtenirNoms());

        System.out.println("Nombre : "
                + service.compterMedicaments());

        System.out.println("Tri : "
                + service.trierParPrix());

        System.out.println("Somme des prix : "
                + service.sommeDesPrix());

        // DELETE
        System.out.println("Suppression : "
                + service.supprimer(9002));

        System.out.println("Recherche apres suppression : "
                + service.rechercherParId(9002));

        System.out.println("===== FIN DU TEST =====");
    }
}