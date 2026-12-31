package entity;

import javax.persistence.*;
import model.Client;

@Entity
@Table(name = "clients")
public class ClientEntity {

    @Id
    @Column(name = "id")
    private int id;

    @Column(name = "nom", nullable = false, length = 100)
    private String nom;

    @Column(name = "prenom", nullable = false, length = 100)
    private String prenom;

    @Column(name = "telephone", length = 30)
    private String telephone;

    @Column(name = "email", length = 150)
    private String email;

    // Constructeur vide pour Hibernate
    public ClientEntity() {
    }

    // Constructeur avec paramètres
    public ClientEntity(int id, String nom, String prenom,
                        String telephone, String email) {

        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.email = email;
    }

    // Conversion du record vers une entité

    public ClientEntity(Client client) {

        this(
                client.id(),
                client.nom(),
                client.prenom(),
                client.telephone(),
                client.email()
        );
    }

    // Conversion de l'entité vers le record

    public Client versClient() {

        return new Client(
                id, nom, prenom, telephone, email
        );
    }

    // Getters

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getEmail() {
        return email;
    }

    // Setters

    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}