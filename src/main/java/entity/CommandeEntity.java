package entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Commande;
import enums.StatutCommande;

@Entity
@Table(name = "commandes")
public class CommandeEntity {

    @Id
    private int id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fournisseur_id", nullable = false)
    private FournisseurEntity fournisseur;

    @Column(name = "date_commande", nullable = false)
    private LocalDate dateCommande;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutCommande statut;

    @OneToMany(
            mappedBy = "commande",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("id ASC")
    private List<LigneCommandeEntity> lignesCommande =
            new ArrayList<>();

    // Constructeur vide

    public CommandeEntity() {
    }

    // Constructeur avec paramètres

    public CommandeEntity(Commande commande,
                          FournisseurEntity fournisseur) {

        this.id = commande.getId();
        this.fournisseur = fournisseur;
        this.dateCommande = commande.getDateCommande();
        this.statut = commande.getStatut();
    }

    // Ajouter une ligne

    public void ajouterLigne(LigneCommandeEntity ligne) {

        lignesCommande.add(ligne);
        ligne.setCommande(this);
    }

    // Conversion vers le modèle métier

    public Commande versCommande() {

        Commande commande = new Commande(
                id,
                fournisseur.versFournisseur(),
                dateCommande
        );

        commande.setStatut(statut);

        for (LigneCommandeEntity ligne : lignesCommande) {

            commande.ajouterLigne(
                    ligne.versLigneCommande()
            );
        }

        return commande;
    }

    // Getters

    public int getId() {
        return id;
    }

    public FournisseurEntity getFournisseur() {
        return fournisseur;
    }

    public LocalDate getDateCommande() {
        return dateCommande;
    }

    public StatutCommande getStatut() {
        return statut;
    }

    public List<LigneCommandeEntity> getLignesCommande() {
        return lignesCommande;
    }

    // Setters

    public void setFournisseur(FournisseurEntity fournisseur) {
        this.fournisseur = fournisseur;
    }

    public void setDateCommande(LocalDate dateCommande) {
        this.dateCommande = dateCommande;
    }

    public void setStatut(StatutCommande statut) {
        this.statut = statut;
    }
}