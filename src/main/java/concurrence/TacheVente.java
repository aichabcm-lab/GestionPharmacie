package concurrence;

import exception.StockInsuffisantException;
import model.Stock;

public class TacheVente implements Runnable {

    private final Stock stock;
    private final int quantite;

    // Constructeur
    public TacheVente(Stock stock, int quantite) {
        this.stock = stock;
        this.quantite = quantite;
    }

    @Override
    public void run() {

        try {
            stock.retirerStock(quantite);

            System.out.println(
                Thread.currentThread().getName()
                + " : vente réussie de "
                + quantite + " boîtes"
            );

        } catch (StockInsuffisantException e) {

            System.out.println(
                Thread.currentThread().getName()
                + " : " + e.getMessage()
            );
        }
    }
}