package util;

import model.Produit;
import java.util.List;

public class UtilitaireGenerique {

    // Méthode générique
    public static <T> void afficherListe(List<T> liste) {
        liste.forEach(System.out::println);
    }

    // Généricité avec borne supérieure
    public static <T extends Number> double calculerSomme(
            List<T> liste) {

        return liste.stream()
                .mapToDouble(Number::doubleValue)
                .sum();
    }

    // Wildcard : type inconnu
    public static int compterElements(List<?> liste) {
        return liste.size();
    }

    // Wildcard avec extends
    public static double totalPrix(
            List<? extends Produit> produits) {

        return produits.stream()
                .mapToDouble(Produit::getPrix)
                .sum();
    }

    // Wildcard avec super
    public static <T> void copierListe(
            List<? extends T> source,
            List<? super T> destination) {

        destination.addAll(source);
    }
}