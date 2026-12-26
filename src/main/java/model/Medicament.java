package model;

import java.time.LocalDate;

import enums.FormeMedicament;

public class Medicament extends Produit {

    private String code;
    private String dosage;
    private FormeMedicament forme;
    private boolean ordonnanceObligatoire;
    private int stock;
    private LocalDate dateExpiration;

    public Medicament(int id, String nom, double prix,
                      String code, String dosage,
                      FormeMedicament forme,
                      boolean ordonnanceObligatoire,
                      int stock, LocalDate dateExpiration) {

        super(id, nom, prix);
        this.code = code;
        this.dosage = dosage;
        this.forme = forme;
        this.ordonnanceObligatoire = ordonnanceObligatoire;
        this.stock = stock;
        this.dateExpiration = dateExpiration;
    }

    public String getCode() { return code; }
    public String getDosage() { return dosage; }
    public FormeMedicament getForme() { return forme; }
    public boolean isOrdonnanceObligatoire() {
        return ordonnanceObligatoire;
    }
    public int getStock() { return stock; }
    public LocalDate getDateExpiration() {
        return dateExpiration;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setDateExpiration(LocalDate dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    @Override
    public String toString() {
        return "Medicament{" +
                "id=" + getId() +
                ", nom='" + getNom() + '\'' +
                ", prix=" + getPrix() +
                ", code='" + code + '\'' +
                ", dosage='" + dosage + '\'' +
                ", forme=" + forme +
                ", ordonnanceObligatoire=" + ordonnanceObligatoire +
                ", stock=" + stock +
                ", dateExpiration=" + dateExpiration +
                '}';
    }
}