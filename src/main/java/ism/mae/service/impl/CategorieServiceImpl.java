package ism.mae.service.impl;

import ism.mae.entity.Categorie;
import ism.mae.repository.CategorieRepository;
import ism.mae.service.CategorieService;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CategorieServiceImpl implements CategorieService {
    
    private final CategorieRepository categorieRepository;

    @Override
    public Categorie createCategorie(Categorie categorie) {
        return categorieRepository.insert(categorie);
    }

    @Override
    public List<Categorie> getAllCategories() {
        return categorieRepository.findAll();
    }
}