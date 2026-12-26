
package app;

import model.Fournisseur;
import service.FournisseurService;

public class TestFournisseurService {

    public static void main(String[] args) {

        FournisseurService service =
                new FournisseurService();

        if (service.rechercherParId(9001).isPresent()) {
            System.out.println("ID de test deja utilise.");
            return;
        }

        Fournisseur f1 = new Fournisseur(
                9001,
                "Pharma Test",
                "0522123456",
                "pharma@example.com",
                "Casablanca"
        );

        // CREATE
        service.ajouter(f1);

        // READ
        System.out.println("===== RECHERCHE =====");

        System.out.println(service.rechercherParId(9001));

        // UPDATE
        Fournisseur nouveau = new Fournisseur(
                9001,
                "Pharma Test",
                "0522123456",
                "pharma@example.com",
                "Rabat"
        );

        service.modifier(nouveau);

        System.out.println("===== MODIFICATION =====");

        System.out.println(service.rechercherParId(9001));

        // STREAMS
        System.out.println("===== STREAMS =====");

        System.out.println("Nombre de fournisseurs : "
                + service.compterFournisseurs());

        System.out.println("Noms : "
                + service.obtenirNoms());

        service.afficherFournisseurs();

        // DELETE
        System.out.println("Suppression : "
                + service.supprimer(9001));

        System.out.println("Recherche apres suppression : "
                + service.rechercherParId(9001));

        System.out.println("===== FIN DU TEST =====");
    }
}
