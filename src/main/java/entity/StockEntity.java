package entity;

import model.Stock;
import javax.persistence.*;

@Entity
@Table(name = "stocks")
public class StockEntity {

    @Id
    @Column(name = "medicament_id")
    private int medicamentId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "medicament_id",
        insertable = false,
        updatable = false
    )
    private MedicamentEntity medicament;

    @Column(name = "seuil_alerte", nullable = false)
    private int seuilAlerte;

    public StockEntity() {
    }

    public StockEntity(
            MedicamentEntity medicament,
            int seuilAlerte) {

        this.medicamentId = medicament.getId();
        this.medicament = medicament;
        this.seuilAlerte = seuilAlerte;
    }

    public Stock versStock() {
        return new Stock(
                medicament.versMedicament(),
                medicament.getStock(),
                seuilAlerte
        );
    }

    public int getMedicamentId() {
        return medicamentId;
    }

    public MedicamentEntity getMedicament() {
        return medicament;
    }

    public int getSeuilAlerte() {
        return seuilAlerte;
    }

    public void setSeuilAlerte(int seuilAlerte) {
        this.seuilAlerte = seuilAlerte;
    }
}
