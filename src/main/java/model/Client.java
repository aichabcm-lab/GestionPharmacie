package model;

public record Client(
        int id,
        String nom,
        String prenom,
        String telephone,
        String email
) {}
