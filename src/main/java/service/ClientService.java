
package service;

import dao.ClientDAO;
import model.Client;
import interfaces.GestionCRUD;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ClientService implements GestionCRUD<Client> {

    private final ClientDAO dao = new ClientDAO();

    // ==========================
    // CRUD AVEC JDBC
    // ==========================

    @Override
    public void ajouter(Client client) {

        if (client == null) {
            throw new IllegalArgumentException("Client invalide");
        }

        try {
            dao.ajouter(client);

        } catch (SQLException e) {
            throw new IllegalStateException("Erreur ajout client", e);
        }
    }

    @Override
    public Optional<Client> rechercherParId(int id) {

        try {
            return dao.rechercherParId(id);

        } catch (SQLException e) {
            throw new IllegalStateException("Erreur recherche client", e);
        }
    }

    @Override
    public void modifier(Client client) {

        try {
            if (!dao.modifier(client)) {
                throw new IllegalArgumentException("Client introuvable");
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Erreur modification client", e);
        }
    }

    @Override
    public boolean supprimer(int id) {

        try {
            return dao.supprimer(id);

        } catch (SQLException e) {
            throw new IllegalStateException("Erreur suppression client", e);
        }
    }

    @Override
    public List<Client> afficherTous() {

        try {
            return dao.afficherTous();

        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lecture clients", e);
        }
    }

    // ==========================
    // STREAMS INTERMEDIAIRES
    // ==========================

    // 1. filter()
    public List<Client> filtrerParNom(String nom) {
        return afficherTous().stream()
                .filter(c -> c.nom().equalsIgnoreCase(nom))
                .collect(Collectors.toList());
    }

    // 2. map()
    public List<String> obtenirNoms() {
        return afficherTous().stream()
                .map(Client::nom)
                .collect(Collectors.toList());
    }

    // 3. sorted()
    public List<Client> trierParNom() {
        return afficherTous().stream()
                .sorted(Comparator.comparing(Client::nom))
                .collect(Collectors.toList());
    }

    // 4. distinct()
    public List<String> nomsDistincts() {
        return afficherTous().stream()
                .map(Client::nom)
                .distinct()
                .collect(Collectors.toList());
    }

    // 5. limit()
    public List<Client> limiterClients() {
        return afficherTous().stream()
                .limit(5)
                .collect(Collectors.toList());
    }

    // 6. skip()
    public List<Client> ignorerPremiers(long nombre) {
        return afficherTous().stream()
                .skip(nombre)
                .collect(Collectors.toList());
    }

    // ==========================
    // STREAMS TERMINALES
    // ==========================

    // 1. forEach()
    public void afficherClients() {
        afficherTous().stream()
                .forEach(System.out::println);
    }

    // 2. count()
    public long compterClients() {
        return afficherTous().stream().count();
    }

    // 3. collect()
    public List<Client> collecterClients() {
        return afficherTous().stream()
                .collect(Collectors.toList());
    }

    // 4. findFirst()
    public Optional<Client> premierClient() {
        return afficherTous().stream()
                .findFirst();
    }

    // 5. anyMatch()
    public boolean verifierExistence(int id) {
        return afficherTous().stream()
                .anyMatch(c -> c.id() == id);
    }

    // 6. reduce()
    public int sommeDesIdentifiants() {
        return afficherTous().stream()
                .map(Client::id)
                .reduce(0, Integer::sum);
    }
}
