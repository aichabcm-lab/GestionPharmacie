package app;

import model.Client;
import service.ClientService;

public class TestClientService {

    public static void main(String[] args) {

        ClientService service = new ClientService();

        if (service.rechercherParId(9001).isPresent()) {
            System.out.println("ID de test deja utilise.");
            return;
        }

        Client c1 = new Client(
                9001, "Alami", "Ahmed",
                "0612345678",
                "ahmed@example.com"
        );

        // CREATE
        service.ajouter(c1);

        // READ
        System.out.println(service.rechercherParId(9001));

        // UPDATE
        Client nouveauClient = new Client(
                9001, "Alami", "Ahmed",
                "0699999999",
                "ahmed@example.com"
        );

        service.modifier(nouveauClient);

        System.out.println(service.rechercherParId(9001));

        // STREAMS
        System.out.println("Nombre de clients : "
                + service.compterClients());

        System.out.println("Noms : "
                + service.obtenirNoms());

        service.afficherClients();

        // DELETE
        System.out.println("Suppression : "
                + service.supprimer(9001));

        System.out.println("Recherche apres suppression : "
                + service.rechercherParId(9001));

        System.out.println("===== FIN DU TEST CLIENT =====");
    }
}