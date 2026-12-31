package entity;

import javax.persistence.*;
import java.math.BigDecimal;
import model.LigneCommande;

@Entity
@Table(name = "lignes_commande")
public class LigneCommandeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "commande_id", nullable = false)
    private CommandeEntity commande;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medicament_id", nullable = false)
    private MedicamentEntity medicament;

    @Column(name = "quantite", nullable = false)
    private int quantite;

    @Column(name = "prix_achat", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal prixAchat;

    public LigneCommandeEntity() {
    }

    public LigneCommandeEntity(
            MedicamentEntity medicament,
            int quantite,
            BigDecimal prixAchat) {

        this.medicament = medicament;
        this.quantite = quantite;
        this.prixAchat = prixAchat;
    }

    public LigneCommande versLigneCommande() {

        return new LigneCommande(
                medicament.versMedicament(),
                quantite,
                prixAchat.doubleValue()
        );
    }

    public Integer getId() {
        return id;
    }

    public CommandeEntity getCommande() {
        return commande;
    }

    public MedicamentEntity getMedicament() {
        return medicament;
    }

    public int getQuantite() {
        return quantite;
    }

    public BigDecimal getPrixAchat() {
        return prixAchat;
    }

    public void setCommande(CommandeEntity commande) {
        this.commande = commande;
    }

    public void setMedicament(MedicamentEntity medicament) {
        this.medicament = medicament;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public void setPrixAchat(BigDecimal prixAchat) {
        this.prixAchat = prixAchat;
    }
}