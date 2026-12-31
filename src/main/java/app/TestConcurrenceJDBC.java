package app;

import concurrence.TacheVenteJDBC;
import dao.PharmacienDAO;
import database.HibernateUtil;

import model.Client;
import model.Pharmacien;
import model.Medicament;
import model.Vente;
import model.LigneVente;

import enums.FormeMedicament;

import service.ClientService;
import service.MedicamentService;
import service.VenteService;

import java.time.LocalDate;

public class TestConcurrenceJDBC {

    public static void main(String[] args) throws Exception {

        try {
            tester();
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void tester() throws Exception {

        MedicamentService ms = new MedicamentService();
        ClientService cs = new ClientService();
        PharmacienDAO pd = new PharmacienDAO();
        VenteService vs = new VenteService();

        // Vérifier les identifiants

        if (ms.rechercherParId(9012).isPresent()
                || cs.rechercherParId(9012).isPresent()
                || pd.rechercherParId(9012).isPresent()
                || pd.rechercherParId(9013).isPresent()
                || vs.rechercherParId(9012).isPresent()
                || vs.rechercherParId(9013).isPresent()) {

            System.out.println("Identifiants déjà utilisés");
            return;
        }

        // Créer le médicament

        Medicament medicament = new Medicament(
                9012,
                "Medicament Test Concurrence",
                25.0,
                "TEST-THREAD-9012",
                "500mg",
                FormeMedicament.COMPRIME,
                false,
                10,
                LocalDate.of(2028, 12, 31)
        );

        ms.ajouter(medicament);

        // Créer le client

        Client client = new Client(
                9012,
                "Alami",
                "Ahmed",
                "0612345678",
                "test@example.com"
        );

        cs.ajouter(client);

        // Créer deux pharmaciens

        Pharmacien p1 = new Pharmacien(
                9012, "Alami", "Sara", "PH-TEST-9012"
        );

        Pharmacien p2 = new Pharmacien(
                9013, "Amrani", "Salma", "PH-TEST-9013"
        );

        pd.ajouter(p1);
        pd.ajouter(p2);

        // Première vente : 7 boîtes

        Vente v1 = new Vente(
                9012, LocalDate.now(), client, p1
        );

        v1.ajouterLigne(
                new LigneVente(medicament, 7, 25.0)
        );

        // Deuxième vente : 7 boîtes

        Vente v2 = new Vente(
                9013, LocalDate.now(), client, p2
        );

        v2.ajouterLigne(
                new LigneVente(medicament, 7, 25.0)
        );

        System.out.println("===== STOCK INITIAL =====");
        System.out.println("Stock : 10");

        // CREATION DES THREADS

        Thread t1 = new Thread(
                new TacheVenteJDBC(v1),
                "Pharmacien 1"
        );

        Thread t2 = new Thread(
                new TacheVenteJDBC(v2),
                "Pharmacien 2"
        );

        System.out.println("===== VENTES CONCURRENTES =====");

        // Démarrer les threads

        t1.start();
        t2.start();

        // Attendre la fin des threads

        t1.join();
        t2.join();

        // Vérifier le stock final

        int stockFinal = ms.rechercherParId(9012)
                .orElseThrow().getStock();

        System.out.println("===== STOCK FINAL =====");

        System.out.println("Stock restant : " + stockFinal);

        // Compter les ventes réussies

        long ventesReussies = vs.afficherTous().stream()
                .filter(v -> v.getId() == 9012
                        || v.getId() == 9013)
                .count();

        System.out.println("Ventes réussies : " + ventesReussies);

        // Vérification du résultat

        if (stockFinal == 3 && ventesReussies == 1) {

            System.out.println("Test de concurrence réussi !");

        } else {

            throw new IllegalStateException(
                    "Erreur de gestion de concurrence");
        }

        // NETTOYAGE DES DONNEES DE TEST

        vs.supprimer(9012);
        vs.supprimer(9013);

        cs.supprimer(9012);

        pd.supprimer(9012);
        pd.supprimer(9013);

        ms.supprimer(9012);

        System.out.println("===== FIN DU TEST =====");
    }
}