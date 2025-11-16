package ism.mae.entity;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LigneCommande {
    private int id;
    private double quantite;
    private double prixUnitaire;
    private Commande commande;
    private Produit produit;
}