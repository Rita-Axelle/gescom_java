package ism.mae.views;

import ism.mae.entity.Categorie;
import ism.mae.entity.Produit;
import ism.mae.service.CategorieService;
import ism.mae.service.ProduitService;
import java.util.List;
import java.util.Scanner;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor 
public class RsView {
    
    private final CategorieService categorieService;
    private final ProduitService produitService;
    
    private final Scanner scanner = new Scanner(System.in);

    public void main() {
        int choix;
        do {
            System.out.println("\n=============================================");
            System.out.println("  ESPACE RESPONSABLE STOCK");
            System.out.println("=============================================");
            System.out.println("1. Gérer les catégories");
            System.out.println("2. Gérer les produits");
            System.out.println("3. Afficher le stock");
            System.out.println("4. Retour au menu principal (Déconnexion)");
            System.out.print("Votre choix : ");
            
            if (scanner.hasNextInt()) {
                choix = scanner.nextInt();
                scanner.nextLine();
            } else {
                System.out.println("Erreur: Veuillez entrer un nombre.");
                scanner.nextLine();
                choix = -1;
            }

            switch (choix) {
                case 1: gestionCategories(); break;
                case 2: gestionProduits(); break;
                case 3: afficherStock(); break;
                case 4: 
                    System.out.println("Déconnexion de l'espace Responsable Stock.");
                    break;
                default:
                    if (choix != -1) System.out.println("Choix invalide. Veuillez réessayer.");
                    break;
            }
        } while (choix != 4);
    }

    private void gestionCategories() {
        System.out.println("\nGESTION DES CATÉGORIES");
        System.out.println("1. Lister les catégories");
        System.out.println("2. Ajouter une catégorie");
        System.out.print("Votre choix : ");
        
        int choix = scanner.nextInt();
        scanner.nextLine();

        if (choix == 1) {
            listerCategories();
        } else if (choix == 2) {
            ajouterCategorie();
        }
    }

    private void listerCategories() {
        System.out.println("\n--- LISTE DES CATÉGORIES ---");
        List<Categorie> categories = categorieService.getAllCategories();
        if (categories.isEmpty()) {
            System.out.println("Aucune catégorie enregistrée.");
            return;
        }
        System.out.printf("%-5s | %-30s\n", "ID", "NOM");
        System.out.println("---------------------------------");
        for (Categorie c : categories) {
            System.out.printf("%-5d | %-30s\n", c.getId(), c.getName());
        }
    }

    private void ajouterCategorie() {
        System.out.print("Nom de la nouvelle catégorie : ");
        String name = scanner.nextLine();
        
        Categorie newCat = Categorie.builder().name(name).build();
        Categorie insertedCat = categorieService.createCategorie(newCat);
        
        if (insertedCat != null && insertedCat.getId() > 0) {
            System.out.println("Catégorie '" + insertedCat.getName() + "' insérée avec l'ID: " + insertedCat.getId());
        } else {
            System.out.println("Échec de l'insertion de la catégorie.");
        }
    }

    private void gestionProduits() {
        System.out.println("\nGESTION DES PRODUITS");
        System.out.println("1. Ajouter un produit");
        System.out.print("Votre choix : ");
        
        int choix = scanner.nextInt();
        scanner.nextLine();

        if (choix == 1) {
            ajouterProduit();
        }
    }
    
    private void ajouterProduit() {
        System.out.println("\n--- AJOUTER UN PRODUIT ---");
        
        // Demander le nom
        System.out.print("Nom du produit : ");
        String name = scanner.nextLine();
        
        // Demander la quantité
        System.out.print("Quantité initiale en stock : ");
        double qte = scanner.nextDouble();
        scanner.nextLine();
        
        // Demander le prix
        System.out.print("Prix unitaire : ");
        double pu = scanner.nextDouble();
        scanner.nextLine();
        
        // Demander la catégorie 
        listerCategories(); // Afficher la liste des IDs
        System.out.print("ID de la catégorie (requis) : ");
        int catId = scanner.nextInt();
        scanner.nextLine();
        
        // Préparer l'objet
        Produit newProd = Produit.builder()
            .name(name)
            .qteStock(qte)
            .pu(pu)
            .categorie(Categorie.builder().id(catId).build()) 
            .build();
            
        // Envoyer au service
        Produit insertedProd = produitService.createProduit(newProd);
        
        if (insertedProd != null && insertedProd.getId() > 0) {
            System.out.println("Produit '" + insertedProd.getName() + "' inséré avec l'ID: " + insertedProd.getId());
        } else {
            System.out.println("Échec de l'insertion du produit.");
        }
    }


    // AFFICHAGE DU STOCK 
    private void afficherStock() {
        System.out.println("\n=============================================");
        System.out.println("  STOCK ACTUEL");
        System.out.println("=============================================");
        List<Produit> produits = produitService.getAllProduits(); // Appel au service

        if (produits.isEmpty()) {
            System.out.println("Aucun produit en stock.");
            return;
        }

        System.out.printf("%-5s | %-30s | %-10s | %-10s | %-20s\n", "ID", "NOM PRODUIT", "PRIX UNIT.", "QTE STOCK", "CATÉGORIE");
        System.out.println("----------------------------------------------------------------------------------");

        for (Produit p : produits) {
            String catName = (p.getCategorie() != null) ? p.getCategorie().getName() : "Non classé";
            System.out.printf("%-5d | %-30s | %-10.2f | %-10.2f | %-20s\n", 
                p.getId(), p.getName(), p.getPu(), p.getQteStock(), catName);
        }
    }
}