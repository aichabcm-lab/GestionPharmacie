package model;

public record Fournisseur(
        int id,
        String nom,
        String telephone,
        String email,
        String adresse
) {}