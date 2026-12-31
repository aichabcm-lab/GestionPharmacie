package entity;

import javax.persistence.*;
import java.math.BigDecimal;
import model.LigneVente;

@Entity
@Table(name = "lignes_vente")
public class LigneVenteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vente_id", nullable = false)
    private VenteEntity vente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medicament_id", nullable = false)
    private MedicamentEntity medicament;

    @Column(name = "quantite", nullable = false)
    private int quantite;

    @Column(name = "prix_unitaire", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal prixUnitaire;

    // Constructeur vide

    public LigneVenteEntity() {
    }

    // Constructeur avec paramètres

    public LigneVenteEntity(
            MedicamentEntity medicament,
            int quantite,
            BigDecimal prixUnitaire) {

        this.medicament = medicament;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
    }

    // Conversion vers le record

    public LigneVente versLigneVente() {

        return new LigneVente(
                medicament.versMedicament(),
                quantite,
                prixUnitaire.doubleValue()
        );
    }

    // Getters

    public Integer getId() {
        return id;
    }

    public VenteEntity getVente() {
        return vente;
    }

    public MedicamentEntity getMedicament() {
        return medicament;
    }

    public int getQuantite() {
        return quantite;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    // Setters

    public void setVente(VenteEntity vente) {
        this.vente = vente;
    }

    public void setMedicament(MedicamentEntity medicament) {
        this.medicament = medicament;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public void setPrixUnitaire(BigDecimal prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }
}