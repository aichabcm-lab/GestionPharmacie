
package model;

import exception.StockInsuffisantException;

public class Stock {

    private final Medicament medicament;
    private int quantite;
    private int seuilAlerte;

    public Stock(Medicament medicament,
                 int quantite, int seuilAlerte) {

        if (quantite < 0 || seuilAlerte < 0) {
            throw new IllegalArgumentException(
                "Quantité ou seuil invalide");
        }

        this.medicament = medicament;
        this.quantite = quantite;
        this.seuilAlerte = seuilAlerte;
    }

    public Medicament getMedicament() {
        return medicament;
    }

    public synchronized int getQuantite() {
        return quantite;
    }

    public int getSeuilAlerte() {
        return seuilAlerte;
    }

    // Entrée de stock
    public synchronized void ajouterStock(int nombre) {

        if (nombre <= 0) {
            throw new IllegalArgumentException(
                "Quantité invalide");
        }

        quantite += nombre;
    }

    // Sortie de stock sécurisée
    public synchronized void retirerStock(int nombre)
            throws StockInsuffisantException {

        if (nombre <= 0) {
            throw new IllegalArgumentException(
                "Quantité invalide");
        }

        if (nombre > quantite) {
            throw new StockInsuffisantException(
                "Stock insuffisant");
        }

        quantite -= nombre;
    }

    public synchronized boolean stockFaible() {
        return quantite <= seuilAlerte;
    }

    @Override
    public synchronized String toString() {
        return "Stock{medicament="
                + medicament.getNom()
                + ", quantite=" + quantite
                + ", seuilAlerte=" + seuilAlerte
                + "}";
    }
}
