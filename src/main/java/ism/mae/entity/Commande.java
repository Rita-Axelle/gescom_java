package ism.mae.entity;

import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Commande {
    private int id;
    private LocalDate dateCommande;
    private double montantTotal;
    @Builder.Default
    private List<LigneCommande> lignes = new ArrayList<>();
}