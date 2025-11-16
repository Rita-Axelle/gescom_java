package ism.mae.service;

import ism.mae.entity.Commande;
import java.util.List;
import java.util.Optional;

public interface CommandeService {
    boolean createCommande(Commande commande); 
    List<Commande> getAllCommandes();
    Optional<Commande> getCommandeDetails(int commandeId);
}