package model;

public class Pharmacien {

    private int id;
    private String nom;
    private String prenom;
    private String matricule;

    public Pharmacien(int id, String nom,
                      String prenom, String matricule) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.matricule = matricule;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getMatricule() { return matricule; }

    @Override
    public String toString() {
        return "Pharmacien{id=" + id +
                ", nom='" + nom +
                "', prenom='" + prenom +
                "', matricule='" + matricule + "'}";
    }
}