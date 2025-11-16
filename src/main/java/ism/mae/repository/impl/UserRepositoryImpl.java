package ism.mae.repository.impl;

import ism.mae.config.Database;
import ism.mae.entity.User;
import ism.mae.repository.UserRepository;
import java.sql.*;
import java.util.Optional;

public class UserRepositoryImpl implements UserRepository {

    @Override
    public Optional<User> findByLoginAndPassword(String login, String password) {
        final String SQL = "SELECT id, name, login, role FROM users WHERE login = ? AND password = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL)) {
            
            ps.setString(1, login);
            ps.setString(2, password); 
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = User.builder()
                        .id(rs.getInt("id"))
                        .name(rs.getString("name"))
                        .login(rs.getString("login"))
                        .role(rs.getString("role"))
                        .build();
                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de l'authentification: " + e.getMessage());
        }
        return Optional.empty();
    }
}