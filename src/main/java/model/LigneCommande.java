package model;

public record LigneCommande(
        Medicament medicament,
        int quantite,
        double prixAchat
) {
    public double calculerTotal() {
        return quantite * prixAchat;
    }
}
