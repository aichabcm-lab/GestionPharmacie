package app;

import model.Commande;
import model.Fournisseur;
import model.Medicament;
import model.LigneCommande;

import enums.FormeMedicament;
import enums.StatutCommande;

import service.CommandeService;
import service.FournisseurService;
import service.MedicamentService;

import database.HibernateUtil;

import java.time.LocalDate;

public class TestCommandeService {

    public static void main(String[] args) {

        try {
            tester();
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void tester() {

        CommandeService service = new CommandeService();
        FournisseurService fs = new FournisseurService();
        MedicamentService ms = new MedicamentService();

        // Vérifier que les identifiants de test sont libres

        if (fs.rechercherParId(9003).isPresent()
                || ms.rechercherParId(9003).isPresent()
                || service.rechercherParId(9003).isPresent()) {

            System.out.println("Identifiants de test déjà utilisés.");
            return;
        }

        // Créer un fournisseur

        Fournisseur fournisseur = new Fournisseur(
                9003,
                "Pharma Test",
                "0522123456",
                "pharma@example.com",
                "Casablanca"
        );

        fs.ajouter(fournisseur);

        // Créer un médicament

        Medicament medicament = new Medicament(
                9003,
                "Medicament Test",
                25.0,
                "TEST-CMD-9003",
                "500mg",
                FormeMedicament.COMPRIME,
                false,
                100,
                LocalDate.of(2028, 12, 31)
        );

        ms.ajouter(medicament);

        // Créer une commande

        Commande commande = new Commande(
                9003,
                fournisseur,
                LocalDate.now()
        );

        // Ajouter une ligne de commande

        commande.ajouterLigne(
                new LigneCommande(medicament, 20, 15.0)
        );

        // TEST AJOUT

        System.out.println("===== AJOUT =====");

        service.ajouter(commande);

        // TEST RECHERCHE

        System.out.println("===== RECHERCHE =====");

        System.out.println(service.rechercherParId(9003));

        // TEST MODIFICATION

        System.out.println("===== MODIFICATION =====");

        commande.setStatut(StatutCommande.VALIDEE);

        service.modifier(commande);

        System.out.println(service.rechercherParId(9003));

        // TEST STREAMS

        System.out.println("===== STREAMS =====");

        System.out.println("Nombre de commandes : "
                + service.nombreCommandes());

        System.out.println("Identifiants : "
                + service.obtenirIds());

        System.out.println("Commandes validées : "
                + service.commandesParStatut(
                        StatutCommande.VALIDEE));

        service.afficherCommandes();

        // Vérifier les lignes enregistrées

        Commande resultat = service.rechercherParId(9003)
                .orElseThrow();

        System.out.println("Nombre de lignes : "
                + resultat.getLignesCommande().size());

        // TEST SUPPRESSION

        System.out.println("===== SUPPRESSION =====");

        System.out.println("Suppression : "
                + service.supprimer(9003));

        System.out.println("Recherche après suppression : "
                + service.rechercherParId(9003));

        // Nettoyage des données de test

        fs.supprimer(9003);
        ms.supprimer(9003);

        System.out.println("===== FIN DU TEST COMMANDE =====");
    }
}