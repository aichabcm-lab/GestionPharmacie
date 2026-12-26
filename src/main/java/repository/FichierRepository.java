package repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class FichierRepository<T> {

    private final Path chemin;

    // Constructeur
    public FichierRepository(String nomFichier) {
        this.chemin = Path.of("data", nomFichier);
    }

    // Enregistrer les informations sous forme de texte
    public void sauvegarder(List<T> elements)
            throws IOException {

        Files.createDirectories(chemin.getParent());

        List<String> lignes = elements.stream()
                .map(Object::toString)
                .toList();

        Files.write(chemin, lignes);
    }

    // Lire les informations enregistrées
    public List<String> lire() throws IOException {

        if (!Files.exists(chemin)) {
            return List.of();
        }

        return Files.readAllLines(chemin);
    }

    // Vérifier si le fichier existe
    public boolean existe() {
        return Files.exists(chemin);
    }
}