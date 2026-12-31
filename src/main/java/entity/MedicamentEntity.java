package entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;

import model.Medicament;
import enums.FormeMedicament;

@Entity
@Table(name = "medicaments")
public class MedicamentEntity {

    @Id
    @Column(name = "id")
    private int id;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "prix", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal prix;

    @Column(name = "code", unique = true,
            nullable = false, length = 50)
    private String code;

    @Column(name = "dosage", length = 50)
    private String dosage;

    @Enumerated(EnumType.STRING)
    @Column(name = "forme", nullable = false, length = 30)
    private FormeMedicament forme;

    @Column(name = "ordonnance_obligatoire")
    private Boolean ordonnanceObligatoire;

    @Column(name = "stock", nullable = false)
    private int stock;

    @Column(name = "date_expiration")
    private LocalDate dateExpiration;

    // Constructeur vide

    public MedicamentEntity() {
    }

    // Conversion du modèle vers l'entité

    public MedicamentEntity(Medicament m) {

        this.id = m.getId();
        this.nom = m.getNom();
        this.prix = BigDecimal.valueOf(m.getPrix());
        this.code = m.getCode();
        this.dosage = m.getDosage();
        this.forme = m.getForme();
        this.ordonnanceObligatoire =
                m.isOrdonnanceObligatoire();
        this.stock = m.getStock();
        this.dateExpiration = m.getDateExpiration();
    }

    // Conversion de l'entité vers le modèle

    public Medicament versMedicament() {

        return new Medicament(
                id,
                nom,
                prix.doubleValue(),
                code,
                dosage,
                forme,
                Boolean.TRUE.equals(ordonnanceObligatoire),
                stock,
                dateExpiration
        );
    }

    // Getters

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public String getCode() {
        return code;
    }

    public String getDosage() {
        return dosage;
    }

    public FormeMedicament getForme() {
        return forme;
    }

    public Boolean getOrdonnanceObligatoire() {
        return ordonnanceObligatoire;
    }

    public int getStock() {
        return stock;
    }

    public LocalDate getDateExpiration() {
        return dateExpiration;
    }

    // Setters

    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setDosage(String dosage) {
        this.dosage = dosage;
    }

    public void setForme(FormeMedicament forme) {
        this.forme = forme;
    }

    public void setOrdonnanceObligatoire(Boolean ordonnance) {
        this.ordonnanceObligatoire = ordonnance;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public void setDateExpiration(LocalDate dateExpiration) {
        this.dateExpiration = dateExpiration;
    }
}