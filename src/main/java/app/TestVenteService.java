package app;

import database.HibernateUtil;
import dao.PharmacienDAO;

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

public class TestVenteService {

    public static void main(String[] args) throws Exception {

        try {
            tester();
        } finally {
            HibernateUtil.shutdown();
        }
    }

    public static void tester() throws Exception {

        ClientService cs = new ClientService();
        MedicamentService ms = new MedicamentService();
        PharmacienDAO pd = new PharmacienDAO();
        VenteService vs = new VenteService();

        int id = 9005;

        // Vérifier les identifiants

        if (cs.rechercherParId(id).isPresent()
                || ms.rechercherParId(id).isPresent()
                || pd.rechercherParId(id).isPresent()
                || vs.rechercherParId(id).isPresent()) {

            System.out.println("Identifiants déjà utilisés");
            return;
        }

        // Créer un client

        Client client = new Client(
                id, "Alami", "Ahmed",
                "0612345678", "test@example.com"
        );

        cs.ajouter(client);

        // Créer un pharmacien

        Pharmacien pharmacien = new Pharmacien(
                id, "Amrani", "Sara", "PH-TEST-9005"
        );

        pd.ajouter(pharmacien);

        // Créer un médicament

        Medicament medicament = new Medicament(
                id,
                "Medicament Test",
                25.0,
                "TEST-VENTE-9005",
                "500mg",
                FormeMedicament.COMPRIME,
                false,
                100,
                LocalDate.of(2028, 12, 31)
        );

        ms.ajouter(medicament);

        // STOCK INITIAL

        System.out.println("===== STOCK INITIAL =====");

        System.out.println(ms.rechercherParId(id)
                .orElseThrow().getStock());

        // AJOUT VENTE

        System.out.println("===== AJOUT VENTE =====");

        Vente vente = new Vente(
                id, LocalDate.now(), client, pharmacien
        );

        vente.ajouterLigne(
                new LigneVente(medicament, 20, 25.0)
        );

        vs.ajouter(vente);

        System.out.println(vs.rechercherParId(id));

        System.out.println("Stock après vente : "
                + ms.rechercherParId(id)
                    .orElseThrow().getStock());

        // MODIFICATION

        System.out.println("===== MODIFICATION =====");

        Vente venteModifiee = new Vente(
                id, LocalDate.now(), client, pharmacien
        );

        venteModifiee.ajouterLigne(
                new LigneVente(medicament, 30, 25.0)
        );

        vs.modifier(venteModifiee);

        System.out.println(vs.rechercherParId(id));

        System.out.println("Stock après modification : "
                + ms.rechercherParId(id)
                    .orElseThrow().getStock());

        // STREAMS

        System.out.println("===== STREAMS =====");

        System.out.println("Nombre de ventes : "
                + vs.nombreVentes());

        System.out.println("Chiffre d'affaires : "
                + vs.chiffreAffaires());

        System.out.println("Montant moyen : "
                + vs.montantMoyenVente());

        vs.afficherVentes();

        // STOCK INSUFFISANT

        System.out.println("===== STOCK INSUFFISANT =====");

        Vente venteImpossible = new Vente(
                id, LocalDate.now(), client, pharmacien
        );

        venteImpossible.ajouterLigne(
                new LigneVente(medicament, 200, 25.0)
        );

        boolean erreurDetectee = false;

        try {

            vs.modifier(venteImpossible);

        } catch (IllegalStateException e) {

            erreurDetectee = true;
            System.out.println(e.getMessage());
        }

        if (!erreurDetectee) {

            throw new IllegalStateException(
                    "Le contrôle du stock a échoué"
            );
        }

        int stock = ms.rechercherParId(id)
                .orElseThrow().getStock();

        System.out.println("Stock après rollback : " + stock);

        if (stock != 70) {

            throw new IllegalStateException(
                    "Erreur rollback"
            );
        }

        // SUPPRESSION

        System.out.println("===== SUPPRESSION =====");

        System.out.println(vs.supprimer(id));

        System.out.println("Stock après suppression : "
                + ms.rechercherParId(id)
                    .orElseThrow().getStock());

        System.out.println(vs.rechercherParId(id));

        // Nettoyage des données de test

        ms.supprimer(id);
        cs.supprimer(id);
        pd.supprimer(id);

        System.out.println("===== FIN DU TEST HIBERNATE =====");
    }
}