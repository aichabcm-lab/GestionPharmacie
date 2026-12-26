package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import enums.StatutCommande;

public class Commande {

    private int id;
    private Fournisseur fournisseur;
    private LocalDate dateCommande;
    private StatutCommande statut;
    private List<LigneCommande> lignesCommande;

    public Commande(int id, Fournisseur fournisseur,
                    LocalDate dateCommande) {
        this.id = id;
        this.fournisseur = fournisseur;
        this.dateCommande = dateCommande;
        this.statut = StatutCommande.EN_ATTENTE;
        this.lignesCommande = new ArrayList<>();
    }

    public void ajouterLigne(LigneCommande ligne) {
        lignesCommande.add(ligne);
    }

    public double calculerTotal() {
        return lignesCommande.stream()
                .mapToDouble(LigneCommande::calculerTotal)
                .sum();
    }

    public void setStatut(StatutCommande statut) {
        this.statut = statut;
    }

    public int getId() { return id; }
    public Fournisseur getFournisseur() { return fournisseur; }
    public LocalDate getDateCommande() { return dateCommande; }
    public StatutCommande getStatut() { return statut; }
    public List<LigneCommande> getLignesCommande() {
        return lignesCommande;
    }

    @Override
    public String toString() {
        return "Commande{id=" + id +
                ", fournisseur=" + fournisseur.nom() +
                ", statut=" + statut +
                ", total=" + calculerTotal() + '}';
    }
}