package entity;

import model.LotMedicament;
import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "lots_medicaments")
public class LotMedicamentEntity {

    @Id
    private int id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medicament_id", nullable = false)
    private MedicamentEntity medicament;

    @Column(nullable = false)
    private int quantite;

    @Column(name = "date_expiration", nullable = false)
    private LocalDate dateExpiration;

    public LotMedicamentEntity() {
    }

    public LotMedicamentEntity(
            LotMedicament lot,
            MedicamentEntity medicament) {

        this.id = lot.getId();
        this.medicament = medicament;
        this.quantite = lot.getQuantite();
        this.dateExpiration = lot.getDateExpiration();
    }

    public LotMedicament versLotMedicament() {

        return new LotMedicament(
                id,
                medicament.versMedicament(),
                quantite,
                dateExpiration
        );
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public MedicamentEntity getMedicament() {
        return medicament;
    }

    public void setMedicament(MedicamentEntity medicament) {
        this.medicament = medicament;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public LocalDate getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(LocalDate dateExpiration) {
        this.dateExpiration = dateExpiration;
    }
}