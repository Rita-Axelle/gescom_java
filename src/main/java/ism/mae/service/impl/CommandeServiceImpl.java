package ism.mae.service.impl; // <--- PACKAGE CORRIGÉ

import ism.mae.entity.Commande;
import ism.mae.entity.LigneCommande;
import ism.mae.entity.Produit;
import ism.mae.repository.CommandeRepository;
import ism.mae.repository.ProduitRepository;
import ism.mae.service.CommandeService;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor; // Utilisé pour générer le constructeur

@RequiredArgsConstructor 
public class CommandeServiceImpl implements CommandeService {

    // Injection des dépendances (les interfaces, pour respecter le DIP)
    private final CommandeRepository commandeRepository;
    private final ProduitRepository produitRepository; 

    @Override
    public boolean createCommande(Commande commande) {
        
        // Vérification de Stock 
        for (LigneCommande ligne : commande.getLignes()) {

            Optional<Produit> optProduit = produitRepository.findById(ligne.getProduit().getId());
            
            if (optProduit.isEmpty()) {
                System.err.println("Erreur: Le produit avec ID " + ligne.getProduit().getId() + " n'existe pas ou est introuvable.");
                return false; 
            }
            
            Produit produitEnStock = optProduit.get();
            
            if (produitEnStock.getQteStock() < ligne.getQuantite()) {
                System.err.printf("Erreur: Stock insuffisant pour %s. Demandé: %.2f, Disponible: %.2f\n", 
                                  produitEnStock.getName(), ligne.getQuantite(), produitEnStock.getQteStock());
                return false; 
            }
            
            ligne.setProduit(produitEnStock);
        }
        
        Commande insertedCommande = commandeRepository.insertCommande(commande);
        
        return insertedCommande != null; 
    }
    
    @Override
    public List<Commande> getAllCommandes() {
        return commandeRepository.findAllCommandes();
    }
    
    @Override
    public Optional<Commande> getCommandeDetails(int commandeId) {
        return commandeRepository.findById(commandeId);
    }
}