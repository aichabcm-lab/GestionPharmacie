package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Vente {

    private int id;
    private LocalDate dateVente;
    private Client client;
    private Pharmacien pharmacien;
    private List<LigneVente> lignesVente;

    public Vente(int id, LocalDate dateVente,
                 Client client, Pharmacien pharmacien) {
        this.id = id;
        this.dateVente = dateVente;
        this.client = client;
        this.pharmacien = pharmacien;
        this.lignesVente = new ArrayList<>();
    }

    public void ajouterLigne(LigneVente ligne) {
        lignesVente.add(ligne);
    }

    public double calculerTotal() {
        return lignesVente.stream()
                .mapToDouble(LigneVente::calculerTotal)
                .sum();
    }

    public int getId() { return id; }
    public LocalDate getDateVente() { return dateVente; }
    public Client getClient() { return client; }
    public Pharmacien getPharmacien() { return pharmacien; }
    public List<LigneVente> getLignesVente() {
        return lignesVente;
    }

    @Override
    public String toString() {
        return "Vente{id=" + id +
                ", date=" + dateVente +
                ", total=" + calculerTotal() + '}';
    }
}