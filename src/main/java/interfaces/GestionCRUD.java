package interfaces;

import java.util.List;
import java.util.Optional;

public interface GestionCRUD<T> {

    // Ajouter un élément
    void ajouter(T element);

    // Rechercher par ID
    Optional<T> rechercherParId(int id);

    // Modifier un élément
    void modifier(T element);

    // Supprimer par ID
    boolean supprimer(int id);

    // Afficher tous les éléments
    List<T> afficherTous();
}