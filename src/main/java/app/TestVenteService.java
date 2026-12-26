package app;

import dao.PharmacienDAO;
import dao.ClientDAO;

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

        ClientService cs = new ClientService();
        MedicamentService ms = new MedicamentService();
        PharmacienDAO pd = new PharmacienDAO();
        ClientDAO cd = new ClientDAO();
        VenteService vs = new VenteService();

        // Vérifier les identifiants de test

        if (cd.rechercherParId(9005).isPresent()
                || ms.rechercherParId(9005).isPresent()
                || pd.rechercherParId(9005).isPresent()
                || vs.rechercherParId(9005).isPresent()) {

            System.out.println("Identifiants de test déjà utilisés");
            return;
        }

        // Créer un client

        Client client = new Client(
                9005,
                "Alami",
                "Ahmed",
                "0612345678",
                "test@example.com"
        );

        cs.ajouter(client);

        // Vérifier que le client existe dans PostgreSQL

        if (cd.rechercherParId(9005).isEmpty()) {
            throw new IllegalStateException(
                    "ClientService n'enregistre pas le client dans PostgreSQL");
        }

        // Créer un pharmacien

        Pharmacien pharmacien = new Pharmacien(
                9005,
                "Amrani",
                "Sara",
                "PH-TEST-9005"
        );

        pd.ajouter(pharmacien);

        // Créer un médicament

        Medicament medicament = new Medicament(
                9005,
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

        // Vérifier le stock initial

        System.out.println("===== STOCK INITIAL =====");

        System.out.println(ms.rechercherParId(9005)
                .orElseThrow().getStock());

        // Créer une vente

        Vente vente = new Vente(
                9005,
                LocalDate.now(),
                client,
                pharmacien
        );

        vente.ajouterLigne(
                new LigneVente(medicament, 20, 25.0)
        );

        // TEST AJOUT

        System.out.println("===== AJOUT VENTE =====");

        vs.ajouter(vente);

        System.out.println(vs.rechercherParId(9005));

        System.out.println("Stock après vente : "
                + ms.rechercherParId(9005)
                        .orElseThrow().getStock());

        // TEST MODIFICATION

        System.out.println("===== MODIFICATION =====");

        Vente venteModifiee = new Vente(
                9005,
                LocalDate.now(),
                client,
                pharmacien
        );

        venteModifiee.ajouterLigne(
                new LigneVente(medicament, 30, 25.0)
        );

        vs.modifier(venteModifiee);

        System.out.println(vs.rechercherParId(9005));

        System.out.println("Stock après modification : "
                + ms.rechercherParId(9005)
                        .orElseThrow().getStock());

        // TEST STREAMS

        System.out.println("===== STREAMS =====");

        System.out.println("Nombre de ventes : "
                + vs.nombreVentes());

        System.out.println("Identifiants : "
                + vs.obtenirIds());

        System.out.println("Chiffre d'affaires : "
                + vs.chiffreAffaires());

        System.out.println("Montant moyen : "
                + vs.montantMoyenVente());

        vs.afficherVentes();

        // TEST STOCK INSUFFISANT

        System.out.println("===== STOCK INSUFFISANT =====");

        Vente venteImpossible = new Vente(
                9005,
                LocalDate.now(),
                client,
                pharmacien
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
                    "Le contrôle du stock a échoué");
        }

        int stock = ms.rechercherParId(9005)
                .orElseThrow().getStock();

        System.out.println("Stock après rollback : " + stock);

        if (stock != 70) {
            throw new IllegalStateException(
                    "Le rollback du stock a échoué");
        }

        // TEST SUPPRESSION

        System.out.println("===== SUPPRESSION =====");

        System.out.println("Suppression : "
                + vs.supprimer(9005));

        System.out.println("Stock après suppression : "
                + ms.rechercherParId(9005)
                        .orElseThrow().getStock());

        System.out.println("Recherche après suppression : "
                + vs.rechercherParId(9005));

        // Nettoyage des données de test

        ms.supprimer(9005);
        cd.supprimer(9005);
        pd.supprimer(9005);

        System.out.println("===== FIN DU TEST VENTE =====");
    }
}