package app;

import database.HibernateUtil;

import dao.PharmacienDAO;
import dao.LotMedicamentDAO;

import model.*;
import service.*;

import enums.FormeMedicament;
import enums.StatutCommande;

import repository.FichierRepository;
import util.UtilitaireGenerique;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.Arrays;
import java.util.Locale;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final MedicamentService ms = new MedicamentService();
    private static final ClientService cs = new ClientService();
    private static final FournisseurService fs = new FournisseurService();
    private static final CommandeService cms = new CommandeService();
    private static final VenteService vs = new VenteService();
    private static final StockService ss = new StockService();
    private static final StatistiqueService stats = new StatistiqueService();

    private static final PharmacienDAO pd = new PharmacienDAO();
    private static final LotMedicamentDAO ld = new LotMedicamentDAO();

    // =========================================
    // PROGRAMME PRINCIPAL AVEC HIBERNATE
    // =========================================

    public static void main(String[] args) {

        HibernateUtil.getSessionFactory();

        try {

            afficherMenu();

        } finally {

            HibernateUtil.shutdown();
        }
    }

    // =========================================
    // MENU PRINCIPAL
    // =========================================

    private static void afficherMenu() {

        while (true) {

            System.out.println("\n======================================");
            System.out.println("       GESTION DE PHARMACIE");
            System.out.println("======================================");

            System.out.println("1. Gestion des médicaments");
            System.out.println("2. Gestion des clients");
            System.out.println("3. Gestion des fournisseurs");
            System.out.println("4. Gestion des pharmaciens");
            System.out.println("5. Gestion des commandes");
            System.out.println("6. Gestion des ventes");
            System.out.println("7. Configuration des stocks");
            System.out.println("8. Gestion des lots");
            System.out.println("9. Entrée et sortie de stock");
            System.out.println("10. Alertes");
            System.out.println("11. Statistiques");
            System.out.println("12. Exporter les médicaments");
            System.out.println("0. Quitter");

            try {

                switch (lireInt("Votre choix : ")) {

                    case 1 -> menuCRUD(
                            "MEDICAMENTS",
                            ms::ajouter,
                            ms::rechercherParId,
                            ms::modifier,
                            ms::supprimer,
                            ms::afficherTous,
                            Main::creerMedicament
                    );

                    case 2 -> menuCRUD(
                            "CLIENTS",
                            cs::ajouter,
                            cs::rechercherParId,
                            cs::modifier,
                            cs::supprimer,
                            cs::afficherTous,
                            Main::creerClient
                    );

                    case 3 -> menuCRUD(
                            "FOURNISSEURS",
                            fs::ajouter,
                            fs::rechercherParId,
                            fs::modifier,
                            fs::supprimer,
                            fs::afficherTous,
                            Main::creerFournisseur
                    );

                    case 4 -> menuCRUD(
                            "PHARMACIENS",
                            pd::ajouter,
                            pd::rechercherParId,

                            p -> {
                                if (!pd.modifier(p)) {
                                    throw new IllegalArgumentException(
                                            "Pharmacien introuvable");
                                }
                            },

                            pd::supprimer,
                            pd::afficherTous,
                            Main::creerPharmacien
                    );

                    case 5 -> menuCRUD(
                            "COMMANDES",
                            cms::ajouter,
                            cms::rechercherParId,
                            cms::modifier,
                            cms::supprimer,
                            cms::afficherTous,
                            Main::creerCommande
                    );

                    case 6 -> menuCRUD(
                            "VENTES",
                            vs::ajouter,
                            vs::rechercherParId,
                            vs::modifier,
                            vs::supprimer,
                            vs::afficherTous,
                            Main::creerVente
                    );

                    case 7 -> menuCRUD(
                            "STOCKS",
                            ss::ajouter,
                            ss::rechercherParId,
                            ss::modifier,
                            ss::supprimer,
                            ss::afficherTous,
                            Main::creerStock
                    );

                    case 8 -> menuCRUD(
                            "LOTS",
                            ld::ajouter,
                            ld::rechercherParId,

                            l -> {
                                if (!ld.modifier(l)) {
                                    throw new IllegalArgumentException(
                                            "Lot introuvable");
                                }
                            },

                            ld::supprimer,
                            ld::afficherTous,
                            Main::creerLot
                    );

                    case 9 -> mouvementStock();

                    case 10 -> afficherAlertes();

                    case 11 -> stats.afficherStatistiques();

                    case 12 -> exporterMedicaments();

                    case 0 -> {

                        System.out.println("Au revoir !");
                        return;
                    }

                    default ->
                        System.out.println("Choix invalide");
                }

            } catch (Exception e) {

                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    // =========================================
    // INTERFACES FONCTIONNELLES GENERIQUES
    // =========================================

    @FunctionalInterface
    interface Action<T> {

        void executer(T objet) throws Exception;
    }

    @FunctionalInterface
    interface Operation<T, R> {

        R executer(T valeur) throws Exception;
    }

    @FunctionalInterface
    interface Lecture<T> {

        List<T> executer() throws Exception;
    }

    @FunctionalInterface
    interface Fabrique<T> {

        T creer(int id, boolean modification) throws Exception;
    }

    // =========================================
    // MENU CRUD GENERIQUE
    // =========================================

    private static <T> void menuCRUD(
            String titre,
            Action<T> ajouter,
            Operation<Integer, Optional<T>> rechercher,
            Action<T> modifier,
            Operation<Integer, Boolean> supprimer,
            Lecture<T> afficher,
            Fabrique<T> fabrique) {

        while (true) {

            System.out.println("\n===== " + titre + " =====");

            System.out.println("1. Ajouter");
            System.out.println("2. Rechercher");
            System.out.println("3. Modifier");
            System.out.println("4. Supprimer");
            System.out.println("5. Afficher tous");
            System.out.println("0. Retour");

            try {

                switch (lireInt("Votre choix : ")) {

                    // AJOUTER

                    case 1 -> {

                        int id = lireInt("ID : ");

                        if (rechercher.executer(id).isPresent()) {

                            System.out.println("ID déjà utilisé");

                        } else {

                            ajouter.executer(
                                    fabrique.creer(id, false)
                            );

                            System.out.println("Ajout réussi");
                        }
                    }

                    // RECHERCHER

                    case 2 -> {

                        int id = lireInt("ID : ");

                        rechercher.executer(id).ifPresentOrElse(

                                System.out::println,

                                () -> System.out.println("Introuvable")
                        );
                    }

                    // MODIFIER

                    case 3 -> {

                        int id = lireInt("ID à modifier : ");

                        if (rechercher.executer(id).isEmpty()) {

                            System.out.println("Introuvable");

                        } else {

                            modifier.executer(
                                    fabrique.creer(id, true)
                            );

                            System.out.println("Modification réussie");
                        }
                    }

                    // SUPPRIMER

                    case 4 -> {

                        int id = lireInt("ID à supprimer : ");

                        String confirmation =
                                lire("Confirmer (oui/non) : ");

                        if (confirmation.equalsIgnoreCase("oui")) {

                            System.out.println(

                                    supprimer.executer(id)

                                            ? "Suppression réussie"

                                            : "Introuvable"
                            );
                        }
                    }

                    // AFFICHER TOUS

                    case 5 -> {

                        List<T> liste = afficher.executer();

                        UtilitaireGenerique.afficherListe(liste);

                        System.out.println(
                                "Nombre : " + liste.size()
                        );
                    }

                    // RETOUR

                    case 0 -> {

                        return;
                    }

                    default ->

                        System.out.println("Choix invalide");
                }

            } catch (Exception e) {

                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    // =========================================
    // CREATION MEDICAMENT
    // =========================================

    private static Medicament creerMedicament(
            int id, boolean modification) {

        String nom = lire("Nom : ");

        double prix = lireDouble("Prix : ");

        String code = lire("Code : ");

        String dosage = lire("Dosage : ");

        FormeMedicament forme =
                lireEnum(FormeMedicament.class);

        boolean ordonnance = lire(
                "Ordonnance obligatoire (oui/non) : "
        ).equalsIgnoreCase("oui");

        int stock = modification

                ? ms.rechercherParId(id)
                    .orElseThrow().getStock()

                : lireInt("Stock initial : ");

        LocalDate expiration = lireDate(
                "Date expiration (AAAA-MM-JJ) : "
        );

        return new Medicament(
                id,
                nom,
                prix,
                code,
                dosage,
                forme,
                ordonnance,
                stock,
                expiration
        );
    }

    // =========================================
    // CREATION CLIENT
    // =========================================

    private static Client creerClient(
            int id, boolean modification) {

        return new Client(
                id,
                lire("Nom : "),
                lire("Prénom : "),
                lire("Téléphone : "),
                lire("Email : ")
        );
    }

    // =========================================
    // CREATION FOURNISSEUR
    // =========================================

    private static Fournisseur creerFournisseur(
            int id, boolean modification) {

        return new Fournisseur(
                id,
                lire("Nom : "),
                lire("Téléphone : "),
                lire("Email : "),
                lire("Adresse : ")
        );
    }

    // =========================================
    // CREATION PHARMACIEN
    // =========================================

    private static Pharmacien creerPharmacien(
            int id, boolean modification) {

        return new Pharmacien(
                id,
                lire("Nom : "),
                lire("Prénom : "),
                lire("Matricule : ")
        );
    }

    // =========================================
    // CREATION COMMANDE
    // =========================================

    private static Commande creerCommande(
            int id, boolean modification) {

        Fournisseur fournisseur = fs.rechercherParId(
                lireInt("ID fournisseur : ")
        ).orElseThrow(() -> new IllegalArgumentException(
                "Fournisseur introuvable"
        ));

        Commande commande = new Commande(
                id,
                fournisseur,
                LocalDate.now()
        );

        commande.setStatut(
                lireEnum(StatutCommande.class)
        );

        int nombre = lirePositif("Nombre de lignes : ");

        for (int i = 0; i < nombre; i++) {

            Medicament m = rechercherMedicament();

            int quantite = lirePositif("Quantité : ");

            double prix = lireDouble("Prix d'achat : ");

            commande.ajouterLigne(
                    new LigneCommande(
                            m,
                            quantite,
                            prix
                    )
            );
        }

        return commande;
    }

    // =========================================
    // CREATION VENTE
    // =========================================

    private static Vente creerVente(
            int id, boolean modification) throws Exception {

        Client client = cs.rechercherParId(
                lireInt("ID client : ")
        ).orElseThrow(() -> new IllegalArgumentException(
                "Client introuvable"
        ));

        Pharmacien pharmacien = pd.rechercherParId(
                lireInt("ID pharmacien : ")
        ).orElseThrow(() -> new IllegalArgumentException(
                "Pharmacien introuvable"
        ));

        Vente vente = new Vente(
                id,
                LocalDate.now(),
                client,
                pharmacien
        );

        int nombre = lirePositif("Nombre de lignes : ");

        for (int i = 0; i < nombre; i++) {

            Medicament medicament = rechercherMedicament();

            int quantite = lirePositif("Quantité : ");

            vente.ajouterLigne(
                    new LigneVente(
                            medicament,
                            quantite,
                            medicament.getPrix()
                    )
            );
        }

        System.out.println(
                "Total de la vente : "
                        + vente.calculerTotal() + " DH"
        );

        return vente;
    }

    // =========================================
    // CONFIGURATION STOCK
    // =========================================

    private static Stock creerStock(
            int id, boolean modification) {

        Medicament m = ms.rechercherParId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Médicament introuvable"
                ));

        int seuil = lireInt("Seuil d'alerte : ");

        return new Stock(
                m,
                m.getStock(),
                seuil
        );
    }

    // =========================================
    // CREATION LOT
    // =========================================

    private static LotMedicament creerLot(
            int id, boolean modification) {

        Medicament m = rechercherMedicament();

        return new LotMedicament(
                id,
                m,
                lireInt("Quantité du lot : "),
                lireDate("Expiration (AAAA-MM-JJ) : ")
        );
    }

    // =========================================
    // MOUVEMENTS DU STOCK
    // =========================================

    private static void mouvementStock() throws Exception {

        System.out.println("1. Entrée de stock");
        System.out.println("2. Sortie de stock");

        int choix = lireInt("Votre choix : ");

        if (choix != 1 && choix != 2) {

            System.out.println("Choix invalide");
            return;
        }

        Medicament m = rechercherMedicament();

        int quantite = lirePositif("Quantité : ");

        if (choix == 1) {

            ss.ajouterQuantite(m.getId(), quantite);

        } else {

            ss.retirerQuantite(m.getId(), quantite);
        }

        System.out.println(
                "Stock actuel : "
                        + ms.rechercherParId(m.getId())
                            .orElseThrow()
                            .getStock()
        );
    }

    // =========================================
    // GESTION DES ALERTES
    // =========================================

    private static void afficherAlertes() throws Exception {

        // Stocks faibles

        System.out.println("===== STOCKS FAIBLES =====");

        ss.alertesStock()
                .forEach(System.out::println);

        // Ruptures de stock

        System.out.println("===== RUPTURES DE STOCK =====");

        ss.rupturesStock()
                .forEach(System.out::println);

        // Lots expirés

        System.out.println("===== LOTS EXPIRES =====");

        ld.lotsExpires()
                .forEach(System.out::println);
    }

    // =========================================
    // EXPORTATION FICHIER
    // =========================================

    private static void exporterMedicaments() throws Exception {

        FichierRepository<Medicament> repository =
                new FichierRepository<>("medicaments.txt");

        repository.sauvegarder(
                ms.afficherTous()
        );

        System.out.println(
                "Export réussi : data/medicaments.txt"
        );
    }

    // =========================================
    // METHODES UTILITAIRES
    // =========================================

    private static Medicament rechercherMedicament() {

        return ms.rechercherParId(
                lireInt("ID médicament : ")
        ).orElseThrow(() -> new IllegalArgumentException(
                "Médicament introuvable"
        ));
    }

    // Lecture d'une chaîne

    private static String lire(String message) {

        System.out.print(message);

        return scanner.nextLine().trim();
    }

    // Lecture d'un entier

    private static int lireInt(String message) {

        return Integer.parseInt(
                lire(message)
        );
    }

    // Lecture d'une quantité positive

    private static int lirePositif(String message) {

        int valeur = lireInt(message);

        if (valeur <= 0) {

            throw new IllegalArgumentException(
                    "La valeur doit être positive"
            );
        }

        return valeur;
    }

    // Lecture d'un nombre décimal

    private static double lireDouble(String message) {

        return Double.parseDouble(
                lire(message).replace(',', '.')
        );
    }

    // Lecture d'une date

    private static LocalDate lireDate(String message) {

        return LocalDate.parse(
                lire(message)
        );
    }

    // Lecture d'un ENUM

    private static <E extends Enum<E>> E lireEnum(
            Class<E> type) {

        System.out.println(
                Arrays.toString(type.getEnumConstants())
        );

        return Enum.valueOf(
                type,
                lire("Choix : ").toUpperCase(Locale.ROOT)
        );
    }
}
