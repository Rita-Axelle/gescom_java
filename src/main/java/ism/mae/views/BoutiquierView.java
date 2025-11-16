package ism.mae.views;

import ism.mae.entity.Commande;
import ism.mae.entity.LigneCommande;
import ism.mae.entity.Produit;
import ism.mae.service.CommandeService;
import ism.mae.service.ProduitService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BoutiquierView {

    private final CommandeService commandeService;
    private final ProduitService produitService;

    private final Scanner scanner = new Scanner(System.in);

    public void main() {
        int choix;
        do {
            System.out.println("\n=============================================");
            System.out.println("  ESPACE BOUTIQUIER");
            System.out.println("=============================================");
            System.out.println("1. Enregistrer une commande");
            System.out.println("2. Lister les commandes");
            System.out.println("3. Afficher les détails d'une commande");
            System.out.println("4. Déconnexion");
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
                case 1:
                    enregistrerCommande();
                    break;
                case 2:
                    listerCommandes();
                    break;
                case 3:
                    afficherDetailsCommande();
                    break;
                case 4:
                    System.out.println("A Bientôt");
                    break;
                default:
                    if (choix != -1)
                        System.out.println("Choix invalide. Veuillez réessayer.");
                    break;
            }
        } while (choix != 4);
    }

    // Logique d'Enregistrement de Commande (Panier)

    private void enregistrerCommande() {
        System.out.println("\n--- NOUVELLE COMMANDE ---");
        List<LigneCommande> lignes = new ArrayList<>();
        double totalGlobal = 0.0;
        int produitId = -1;

        // Boucle pour ajouter des produits au panier
        do {
            // Afficher le stock pour que l'utilisateur puisse choisir un produit
            afficherStockDisponible();

            System.out.print("\nEntrez l'ID du produit à ajouter (0 pour terminer) : ");
            if (scanner.hasNextInt()) {
                produitId = scanner.nextInt();
                scanner.nextLine();
            } else {
                scanner.nextLine();
                continue;
            }

            if (produitId == 0)
                break;

            Optional<Produit> optProduit = produitService.getProduitById(produitId);

            if (optProduit.isEmpty()) {
                System.out.println("Produit introuvable.");
                continue;
            }

            Produit produitChoisi = optProduit.get();
            System.out.printf("Produit sélectionné : %s (Stock: %.2f, PU: %.2f)\n",
                    produitChoisi.getName(), produitChoisi.getQteStock(), produitChoisi.getPu());

            System.out.print("Entrez la quantité désirée : ");
            double quantite;
            if (scanner.hasNextDouble()) {
                quantite = scanner.nextDouble();
                scanner.nextLine();
            } else {
                System.out.println("Quantité invalide. Recommencez.");
                scanner.nextLine();
                continue;
            }

            // Création de la Ligne de Commande
            LigneCommande ligne = LigneCommande.builder()
                    .produit(Produit.builder().id(produitChoisi.getId()).build())
                    .quantite(quantite)
                    .prixUnitaire(produitChoisi.getPu()) // Fixer le prix au moment de la vente
                    .build();

            lignes.add(ligne);
            totalGlobal += quantite * produitChoisi.getPu();
            System.out.println("Article ajouté au panier.");

        } while (true);

        if (lignes.isEmpty()) {
            System.out.println("Commande annulée (panier vide).");
            return;
        }

        // Préparation de l'objet Commande
        Commande commande = Commande.builder()
                .dateCommande(LocalDate.now())
                .montantTotal(totalGlobal)
                .lignes(lignes)
                .build();

        System.out.printf("\nMontant total de la commande : %.2f\n", totalGlobal);
        System.out.println("Validation de la commande...");

        if (commandeService.createCommande(commande)) {
            System.out.println("COMMANDE ENREGISTRÉE AVEC SUCCÈS ! Stock mis à jour.");
        } else {
            System.out.println("ÉCHEC de l'enregistrement de la commande.");
        }
    }

    private void afficherStockDisponible() {
        System.out.println("\nSTOCK DISPONIBLE (Pour commande) :");
        List<Produit> produits = produitService.getAllProduits();

        System.out.printf("%-5s | %-30s | %-10s | %-10s\n", "ID", "NOM PRODUIT", "PRIX UNIT.", "QTE STOCK");
        System.out.println("------------------------------------------------------------------");
        for (Produit p : produits) {
            System.out.printf("%-5d | %-30s | %-10.2f | %-10.2f\n",
                    p.getId(), p.getName(), p.getPu(), p.getQteStock());
        }
    }

    private void listerCommandes() {
        System.out.println("\n--- LISTE DES COMMANDES ---");
        List<Commande> commandes = commandeService.getAllCommandes();

        if (commandes.isEmpty()) {
            System.out.println("Aucune commande enregistrée.");
            return;
        }

        System.out.printf("%-5s | %-12s | %-15s\n", "ID", "DATE", "MONTANT TOTAL");
        System.out.println("----------------------------------------");
        for (Commande c : commandes) {
            System.out.printf("%-5d | %-12s | %-15.2f\n",
                    c.getId(), c.getDateCommande(), c.getMontantTotal());
        }
    }

    private void afficherDetailsCommande() {
        System.out.print("Entrez l'ID de la commande à afficher : ");
        if (!scanner.hasNextInt()) {
            System.out.println("ID invalide.");
            scanner.nextLine();
            return;
        }
        int commandeId = scanner.nextInt();
        scanner.nextLine();

        Optional<Commande> optCommande = commandeService.getCommandeDetails(commandeId);

        if (optCommande.isEmpty()) {
            System.out.println("Commande non trouvée.");
            return;
        }

        Commande c = optCommande.get();
        System.out.println("\n--- DÉTAILS DE LA COMMANDE N°" + c.getId() + " ---");
        System.out.println("Date : " + c.getDateCommande());
        System.out.printf("Montant Total : %.2f\n", c.getMontantTotal());
        System.out.println("----------------------------------------");

        System.out.printf("%-5s | %-30s | %-10s | %-10s\n", "LIGNE", "PRODUIT", "P. UNIT.", "QTE");
        System.out.println("---------------------------------------------------------------");

        for (LigneCommande lc : c.getLignes()) {
            String productName = (lc.getProduit() != null) ? lc.getProduit().getName() : "Inconnu";
            System.out.printf("%-5d | %-30s | %-10.2f | %-10.2f\n",
                    lc.getId(), productName, lc.getPrixUnitaire(), lc.getQuantite());
        }
    }
}