package model;

public record LigneVente(
        Medicament medicament,
        int quantite,
        double prixUnitaire
) {
    public double calculerTotal() {
        return quantite * prixUnitaire;
    }
}