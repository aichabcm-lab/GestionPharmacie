package model;

import java.time.LocalDate;

public class LotMedicament {

    private int id;
    private Medicament medicament;
    private int quantite;
    private LocalDate dateExpiration;

    public LotMedicament(int id, Medicament medicament,
                         int quantite, LocalDate dateExpiration) {
        this.id = id;
        this.medicament = medicament;
        this.quantite = quantite;
        this.dateExpiration = dateExpiration;
    }

    public boolean estExpire() {
        return dateExpiration.isBefore(LocalDate.now());
    }

    public int getId() { return id; }
    public Medicament getMedicament() { return medicament; }
    public int getQuantite() { return quantite; }
    public LocalDate getDateExpiration() {
        return dateExpiration;
    }

    @Override
    public String toString() {
        return "LotMedicament{id=" + id +
                ", medicament=" + medicament.getNom() +
                ", quantite=" + quantite +
                ", dateExpiration=" + dateExpiration + '}';
    }
}
