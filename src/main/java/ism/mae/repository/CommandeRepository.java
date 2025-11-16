package ism.mae.repository;

import ism.mae.entity.Commande;
import java.util.List;
import java.util.Optional;

public interface CommandeRepository {
    Commande insertCommande(Commande commande);
    List<Commande> findAllCommandes();           
    Optional<Commande> findById(int commandeId); 
}