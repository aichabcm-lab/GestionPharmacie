package app;

import model.Stock;
import model.Medicament;
import enums.FormeMedicament;
import service.StockService;
import service.MedicamentService;
import exception.StockInsuffisantException;
import database.HibernateUtil;

import java.time.LocalDate;

public class TestStockService {

    public static void main(String[] args) throws Exception {

        try {
            tester();
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void tester() throws Exception {

        StockService ss = new StockService();
        MedicamentService ms = new MedicamentService();

        int id = 9006;

        if (ms.rechercherParId(id).isPresent()) {
            System.out.println("Identifiant de test déjà utilisé");
            return;
        }

        Medicament m = new Medicament(
                id,
                "Medicament Test Stock",
                30.0,
                "TEST-STOCK-9006",
                "500mg",
                FormeMedicament.COMPRIME,
                false,
                100,
                LocalDate.of(2028, 12, 31)
        );

        ms.ajouter(m);

        // AJOUT

        System.out.println("===== AJOUT STOCK =====");

        Stock stock = new Stock(m, 100, 20);

        ss.ajouter(stock);

        System.out.println(ss.rechercherParId(id));

        // MODIFICATION DU SEUIL

        System.out.println("===== MODIFICATION SEUIL =====");

        ss.modifier(new Stock(m, 100, 15));

        System.out.println(ss.rechercherParId(id));

        // ENTREE DE STOCK

        System.out.println("===== ENTREE STOCK =====");

        ss.ajouterQuantite(id, 5);

        System.out.println("Quantité : "
                + ss.rechercherParId(id)
                    .orElseThrow().getQuantite());

        // SORTIE DE STOCK

        System.out.println("===== SORTIE STOCK =====");

        ss.retirerQuantite(id, 100);

        System.out.println("Quantité : "
                + ss.rechercherParId(id)
                    .orElseThrow().getQuantite());

        // STREAMS

        System.out.println("===== STREAMS =====");

        System.out.println("Nombre de stocks : "
                + ss.nombreStocks());

        System.out.println("Quantité totale : "
                + ss.quantiteTotale());

        System.out.println("Alertes : "
                + ss.alertesStock());

        ss.afficherStocks();

        // EXCEPTION

        System.out.println("===== STOCK INSUFFISANT =====");

        try {

            ss.retirerQuantite(id, 50);

            throw new IllegalStateException(
                    "Le contrôle du stock a échoué");

        } catch (StockInsuffisantException e) {

            System.out.println(e.getMessage());
        }

        System.out.println("Quantité conservée : "
                + ss.rechercherParId(id)
                    .orElseThrow().getQuantite());

        // SUPPRESSION

        System.out.println("===== SUPPRESSION =====");

        System.out.println("Suppression : "
                + ss.supprimer(id));

        System.out.println(ss.rechercherParId(id));

        // VERIFICATION DU MEDICAMENT

        System.out.println("Médicament conservé : "
                + ms.rechercherParId(id).isPresent());

        // NETTOYAGE DES DONNEES DE TEST

        ms.supprimer(id);

        System.out.println("===== FIN DU TEST STOCK =====");
    }
}