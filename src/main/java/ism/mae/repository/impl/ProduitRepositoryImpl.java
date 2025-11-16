package ism.mae.repository.impl;

import ism.mae.config.Database;
import ism.mae.entity.Categorie;
import ism.mae.entity.Produit;
import ism.mae.repository.ProduitRepository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitRepositoryImpl implements ProduitRepository {

    @Override
    public List<Produit> findAllProduits() {
        List<Produit> produits = new ArrayList<>();
        final String SQL_SELECT_ALL = "SELECT p.*, c.name AS categorie_name FROM produits p LEFT JOIN categories c ON p.categorie_id = c.id";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Categorie categorie = Categorie.builder()
                        .id(rs.getInt("categorie_id"))
                        .name(rs.getString("categorie_name"))
                        .build();

                Produit produit = Produit.builder()
                        .id(rs.getInt("id"))
                        .name(rs.getString("name"))
                        .qteStock(rs.getDouble("qteStock"))
                        .pu(rs.getDouble("pu"))
                        .categorie(categorie)
                        .build();

                produits.add(produit);
            }
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de findAllProduits: " + e.getMessage());
        }
        return produits;
    }

    @Override
    public Produit insertProduit(Produit produit) {
        final String SQL_INSERT = "INSERT INTO produits (name, qteStock, pu, categorie_id) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produit.getName());
            ps.setDouble(2, produit.getQteStock());
            ps.setDouble(3, produit.getPu());
            ps.setInt(4, produit.getCategorie().getId()); 

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        produit.setId(rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de l'insertion du produit: " + e.getMessage());
        }
        return produit;
    }
    
    // RECHERCHE PAR ID 
    @Override
    public Optional<Produit> findById(int id) {
        
        final String SQL_SELECT = "SELECT id, name, qteStock, pu, categorie_id FROM produits WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT)) {
            
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                     Produit produit = Produit.builder()
                        .id(rs.getInt("id"))
                        .name(rs.getString("name"))
                        .qteStock(rs.getDouble("qteStock"))
                        .pu(rs.getDouble("pu"))

                        .categorie(Categorie.builder().id(rs.getInt("categorie_id")).build()) 
                        .build();
                    return Optional.of(produit);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de findById: " + e.getMessage());
        }
        return Optional.empty();
    }
    
    @Override
    public Produit updateStock(Produit produit) {
        final String SQL_UPDATE = "UPDATE produits SET qteStock = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
            
            ps.setDouble(1, produit.getQteStock());
            ps.setInt(2, produit.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de updateStock: " + e.getMessage());
        }
        return produit;
    }
}