package ism.mae.entity;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Produit {
    private int id;
    private String name;
    private double qteStock;
    private double pu; 
        private Categorie categorie; 
}