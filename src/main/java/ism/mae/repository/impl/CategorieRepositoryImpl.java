package ism.mae.repository.impl;

import ism.mae.entity.Categorie;
import ism.mae.repository.CategorieRepository;
import ism.mae.config.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategorieRepositoryImpl implements CategorieRepository {

    @Override
    public Categorie insert(Categorie categorie) {
        final String SQL_INSERT = "INSERT INTO categories (name) VALUES (?)";

        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, categorie.getName());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        categorie.setId(rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de l'insertion de la catégorie: " + e.getMessage());
        }
        return categorie;
    }

    @Override
    public List<Categorie> findAll() {
        List<Categorie> categories = new ArrayList<>();
        final String SQL_SELECT_ALL = "SELECT id, name FROM categories ORDER BY name";

        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Categorie categorie = Categorie.builder()
                        .id(rs.getInt("id"))
                        .name(rs.getString("name"))
                        .build();
                categories.add(categorie);
            }
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de findAll Catégories: " + e.getMessage());
        }
        return categories;
    }

    @Override
    public Optional<Categorie> findById(int id) {
        final String SQL_SELECT_BY_ID = "SELECT id, name FROM categories WHERE id = ?";

        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Categorie categorie = Categorie.builder()
                            .id(rs.getInt("id"))
                            .name(rs.getString("name"))
                            .build();
                    return Optional.of(categorie);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de findById Catégorie: " + e.getMessage());
        }
        return Optional.empty();
    }
}