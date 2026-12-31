package entity;

import javax.persistence.*;
import model.Fournisseur;

@Entity
@Table(name = "fournisseurs")
public class FournisseurEntity {

    @Id
    @Column(name = "id")
    private int id;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "telephone", length = 30)
    private String telephone;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "adresse", length = 200)
    private String adresse;

    // Constructeur vide pour Hibernate

    public FournisseurEntity() {
    }

    // Constructeur avec paramètres

    public FournisseurEntity(int id, String nom,
                             String telephone, String email,
                             String adresse) {

        this.id = id;
        this.nom = nom;
        this.telephone = telephone;
        this.email = email;
        this.adresse = adresse;
    }

    // Conversion du record vers l'entité

    public FournisseurEntity(Fournisseur fournisseur) {

        this(
                fournisseur.id(),
                fournisseur.nom(),
                fournisseur.telephone(),
                fournisseur.email(),
                fournisseur.adresse()
        );
    }

    // Conversion de l'entité vers le record

    public Fournisseur versFournisseur() {

        return new Fournisseur(
                id, nom, telephone, email, adresse
        );
    }

    // Getters

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getEmail() {
        return email;
    }

    public String getAdresse() {
        return adresse;
    }

    // Setters

    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }
}