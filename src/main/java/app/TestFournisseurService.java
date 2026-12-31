package app;

import dao.FournisseurDAO;
import database.HibernateUtil;
import model.Fournisseur;
import service.FournisseurService;

public class TestFournisseurService {

    public static void main(String[] args) throws Exception {

        FournisseurService service = new FournisseurService();
        FournisseurDAO dao = new FournisseurDAO();

        int id = 9001;
        boolean ajoute = false;

        try {

            if (service.rechercherParId(id).isPresent()) {
                System.out.println("Identifiant déjà utilisé");
                return;
            }

            // AJOUT

            System.out.println("===== AJOUT =====");

            Fournisseur fournisseur = new Fournisseur(
                    id,
                    "Pharma Test",
                    "0522123456",
                    "pharma@example.com",
                    "Casablanca"
            );

            service.ajouter(fournisseur);
            ajoute = true;

            // RECHERCHE

            System.out.println("===== RECHERCHE =====");

            System.out.println(service.rechercherParId(id));

            // MODIFICATION

            System.out.println("===== MODIFICATION =====");

            Fournisseur fournisseurModifie = new Fournisseur(
                    id,
                    "Pharma Test",
                    "0522123456",
                    "pharma@example.com",
                    "Rabat"
            );

            service.modifier(fournisseurModifie);

            System.out.println(service.rechercherParId(id));

            // STREAMS

            System.out.println("===== STREAMS =====");

            System.out.println("Nombre de fournisseurs : "
                    + service.compterFournisseurs());

            System.out.println("Noms : "
                    + service.obtenirNoms());

            service.afficherFournisseurs();

            // HQL

            System.out.println("===== RECHERCHE HQL =====");

            dao.rechercherParNom("Pharma")
                    .forEach(System.out::println);

            // SUPPRESSION

            System.out.println("===== SUPPRESSION =====");

            System.out.println(service.supprimer(id));

            System.out.println("Recherche après suppression : "
                    + service.rechercherParId(id));

            ajoute = false;

            System.out.println("===== FIN DU TEST HIBERNATE =====");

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