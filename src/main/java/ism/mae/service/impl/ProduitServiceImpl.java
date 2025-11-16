package ism.mae.service.impl;

import ism.mae.entity.Categorie; 
import ism.mae.entity.Produit;
import ism.mae.repository.CategorieRepository; 
import ism.mae.repository.ProduitRepository;
import ism.mae.service.ProduitService;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ProduitServiceImpl implements ProduitService {

    private final ProduitRepository produitRepository;
    private final CategorieRepository categorieRepository; 

    @Override
    public Produit createProduit(Produit produit) {
        
        if (produit.getCategorie() == null || produit.getCategorie().getId() == 0) {
            System.err.println("Erreur métier : Un produit doit être associé à une catégorie valide (ID non nul).");
            return null;
        }
        
        int categorieId = produit.getCategorie().getId();
        Optional<Categorie> optCategorie = categorieRepository.findById(categorieId); 

        if (optCategorie.isEmpty()) {
            System.err.println("Erreur métier : La catégorie avec l'ID " + categorieId + " n'existe pas en base de données.");
            return null; 
        }
        
        produit.setCategorie(optCategorie.get());

        return produitRepository.insertProduit(produit);
    }

    @Override
    public List<Produit> getAllProduits() {
        return produitRepository.findAllProduits();
    }
    
    @Override
    public Optional<Produit> getProduitById(int id) {
        return produitRepository.findById(id);
    }
}