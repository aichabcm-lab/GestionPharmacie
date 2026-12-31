package app;

import dao.ClientDAO;
import database.HibernateUtil;
import model.Client;
import service.ClientService;

public class TestClientService {

    public static void main(String[] args) throws Exception {

        ClientService service = new ClientService();
        ClientDAO dao = new ClientDAO();

        int id = 9001;
        boolean ajoute = false;

        try {

            if (service.rechercherParId(id).isPresent()) {
                System.out.println("Identifiant déjà utilisé");
                return;
            }

            // AJOUT

            System.out.println("===== AJOUT =====");

            Client client = new Client(
                    id,
                    "Alami",
                    "Ahmed",
                    "0612345678",
                    "ahmed@example.com"
            );

            service.ajouter(client);
            ajoute = true;

            // RECHERCHE

            System.out.println("===== RECHERCHE =====");

            System.out.println(service.rechercherParId(id));

            // MODIFICATION

            System.out.println("===== MODIFICATION =====");

            Client clientModifie = new Client(
                    id,
                    "Alami",
                    "Ahmed",
                    "0699999999",
                    "ahmed@example.com"
            );

            service.modifier(clientModifie);

            System.out.println(service.rechercherParId(id));

            // STREAMS

            System.out.println("===== STREAMS =====");

            System.out.println("Nombre de clients : "
                    + service.compterClients());

            System.out.println("Noms : "
                    + service.obtenirNoms());

            service.afficherClients();

            // HQL

            System.out.println("===== RECHERCHE HQL =====");

            dao.rechercherParNom("Alami")
                    .forEach(System.out::println);

            // SUPPRESSION

            System.out.println("===== SUPPRESSION =====");

            System.out.println(service.supprimer(id));

            System.out.println("Recherche après suppression : "
                    + service.rechercherParId(id));

            ajoute = false;

            System.out.println("===== FIN DU TEST =====");

        } finally {

            try {
                if (ajoute) {
                    service.supprimer(id);
                }
            } finally {
                HibernateUtil.shutdown();
            }
        }
    }
}