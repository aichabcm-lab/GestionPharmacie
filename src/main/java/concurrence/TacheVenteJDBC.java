package concurrence;

import model.Vente;
import service.VenteService;

public class TacheVenteJDBC implements Runnable {

    private final Vente vente;

    public TacheVenteJDBC(Vente vente) {
        this.vente = vente;
    }

    @Override
    public void run() {

        VenteService service = new VenteService();

        try {
            service.ajouter(vente);

            System.out.println(
                    Thread.currentThread().getName()
                    + " : Vente réussie"
            );

        } catch (IllegalStateException e) {

            System.out.println(
                    Thread.currentThread().getName()
                    + " : " + e.getMessage()
            );
        }
    }
}