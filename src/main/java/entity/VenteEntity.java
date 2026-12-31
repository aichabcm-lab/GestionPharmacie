package entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Vente;
import model.Pharmacien;

@Entity
@Table(name = "ventes")
public class VenteEntity {

    @Id
    private int id;

    @Column(name = "date_vente", nullable = false)
    private LocalDate dateVente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientEntity client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pharmacien_id", nullable = false)
    private Pharmacien pharmacien;

    @OneToMany(
            mappedBy = "vente",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("id ASC")
    private List<LigneVenteEntity> lignesVente =
            new ArrayList<>();

    // Constructeur vide

    public VenteEntity() {
    }

    // Constructeur avec paramètres

    public VenteEntity(Vente vente,
                      ClientEntity client,
                      Pharmacien pharmacien) {

        this.id = vente.getId();
        this.dateVente = vente.getDateVente();
        this.client = client;
        this.pharmacien = pharmacien;
    }

    // Ajouter une ligne

    public void ajouterLigne(LigneVenteEntity ligne) {

        lignesVente.add(ligne);
        ligne.setVente(this);
    }

    // Conversion vers le modèle métier

    public Vente versVente() {

        Pharmacien p = new Pharmacien(
                pharmacien.getId(),
                pharmacien.getNom(),
                pharmacien.getPrenom(),
                pharmacien.getMatricule()
        );

        Vente vente = new Vente(
                id,
                dateVente,
                client.versClient(),
                p
        );

        for (LigneVenteEntity ligne : lignesVente) {

            vente.ajouterLigne(
                    ligne.versLigneVente()
            );
        }

        return vente;
    }

    // Getters

    public int getId() {
        return id;
    }

    public LocalDate getDateVente() {
        return dateVente;
    }

    public ClientEntity getClient() {
        return client;
    }

    public Pharmacien getPharmacien() {
        return pharmacien;
    }

    public List<LigneVenteEntity> getLignesVente() {
        return lignesVente;
    }

    // Setters

    public void setDateVente(LocalDate dateVente) {
        this.dateVente = dateVente;
    }

    public void setClient(ClientEntity client) {
        this.client = client;
    }

    public void setPharmacien(Pharmacien pharmacien) {
        this.pharmacien = pharmacien;
    }
}
