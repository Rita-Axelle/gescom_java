package ism.mae.service;

import ism.mae.entity.Produit;
import java.util.List;
import java.util.Optional;

public interface ProduitService {
    Produit createProduit(Produit produit);
    List<Produit> getAllProduits();
    Optional<Produit> getProduitById(int id);
}