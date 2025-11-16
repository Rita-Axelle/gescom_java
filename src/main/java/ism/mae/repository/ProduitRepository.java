package ism.mae.repository;

import ism.mae.entity.Produit;
import java.util.List;
import java.util.Optional;

public interface ProduitRepository {
    Produit insertProduit(Produit produit);
    List<Produit> findAllProduits();
    Optional<Produit> findById(int id);
    Produit updateStock(Produit produit);
}