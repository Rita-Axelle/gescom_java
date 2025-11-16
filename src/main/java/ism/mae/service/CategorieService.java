package ism.mae.service;

import ism.mae.entity.Categorie;
import java.util.List;

public interface CategorieService {
    Categorie createCategorie(Categorie categorie);
    List<Categorie> getAllCategories();
}