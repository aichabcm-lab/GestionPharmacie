package service;

import dao.StockDAO;
import interfaces.GestionCRUD;
import model.Stock;
import exception.StockInsuffisantException;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class StockService implements GestionCRUD<Stock> {

    private final StockDAO dao = new StockDAO();

    // ==========================
    // CRUD AVEC JDBC
    // ==========================

    @Override
    public void ajouter(Stock stock) {
        try {
            dao.ajouter(stock);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur ajout stock", e);
        }
    }

    @Override
    public Optional<Stock> rechercherParId(int id) {
        try {
            return dao.rechercherParId(id);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur recherche stock", e);
        }
    }

    @Override
    public void modifier(Stock stock) {
        try {
            if (!dao.modifier(stock)) {
                throw new IllegalArgumentException(
                        "Stock introuvable");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur modification stock", e);
        }
    }

    @Override
    public boolean supprimer(int id) {
        try {
            return dao.supprimer(id);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur suppression stock", e);
        }
    }

    @Override
    public List<Stock> afficherTous() {
        try {
            return dao.afficherTous();
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur lecture stocks", e);
        }
    }

    // ==========================
    // GESTION DES QUANTITES
    // ==========================

    public void ajouterQuantite(int id, int quantite) {
        try {
            if (!dao.ajouterQuantite(id, quantite)) {
                throw new IllegalArgumentException(
                        "Médicament introuvable");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur entrée stock", e);
        }
    }

    public void retirerQuantite(int id, int quantite)
            throws StockInsuffisantException {

        try {
            if (!dao.retirerQuantite(id, quantite)) {
                throw new StockInsuffisantException(
                        "Stock insuffisant ou médicament introuvable");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur sortie stock", e);
        }
    }

    // ==========================
    // 6 STREAMS INTERMEDIAIRES
    // ==========================

    // 1. filter()
    public List<Stock> stockFaible(int seuil) {
        return afficherTous().stream()
                .filter(s -> s.getQuantite() < seuil)
                .collect(Collectors.toList());
    }

    // 2. map()
    public List<Integer> obtenirQuantites() {
        return afficherTous().stream()
                .map(Stock::getQuantite)
                .collect(Collectors.toList());
    }

    // 3. sorted()
    public List<Stock> trierParQuantite() {
        return afficherTous().stream()
                .sorted(Comparator.comparingInt(Stock::getQuantite))
                .collect(Collectors.toList());
    }

    // 4. distinct()
    public List<Stock> stocksDistincts() {
        return afficherTous().stream()
                .distinct()
                .collect(Collectors.toList());
    }

    // 5. limit()
    public List<Stock> limiterStocks(int nombre) {
        return afficherTous().stream()
                .limit(nombre)
                .collect(Collectors.toList());
    }

    // 6. skip()
    public List<Stock> ignorerStocks(int nombre) {
        return afficherTous().stream()
                .skip(nombre)
                .collect(Collectors.toList());
    }

    // ==========================
    // 6 STREAMS TERMINALES
    // ==========================

    // 1. forEach()
    public void afficherStocks() {
        afficherTous().stream()
                .forEach(System.out::println);
    }

    // 2. count()
    public long nombreStocks() {
        return afficherTous().stream().count();
    }

    // 3. collect()
    public List<Stock> collecterStocks() {
        return afficherTous().stream()
                .collect(Collectors.toList());
    }

    // 4. min()
    public Optional<Stock> stockMinimum() {
        return afficherTous().stream()
                .min(Comparator.comparingInt(Stock::getQuantite));
    }

    // 5. max()
    public Optional<Stock> stockMaximum() {
        return afficherTous().stream()
                .max(Comparator.comparingInt(Stock::getQuantite));
    }

    // 6. reduce()
    public int quantiteTotale() {
        return afficherTous().stream()
                .map(Stock::getQuantite)
                .reduce(0, Integer::sum);
    }

    // ==========================
    // ALERTES DE STOCK
    // ==========================

    public List<Stock> alertesStock() {
        return afficherTous().stream()
                .filter(s -> s.getQuantite() < s.getSeuilAlerte())
                .toList();
    }

    public List<Stock> rupturesStock() {
        return afficherTous().stream()
                .filter(s -> s.getQuantite() == 0)
                .toList();
    }
}