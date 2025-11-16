package ism.mae.repository.impl;

import ism.mae.config.Database;
import ism.mae.entity.*;
import ism.mae.repository.CommandeRepository;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CommandeRepositoryImpl implements CommandeRepository {

    @Override
    public Commande insertCommande(Commande commande) {
        final String SQL_INSERT_COMMANDE = "INSERT INTO commandes (dateCommande, montantTotal) VALUES (?, ?)";
        final String SQL_INSERT_LIGNE = "INSERT INTO ligne_commandes (quantite, prixUnitaire, commande_id, produit_id) VALUES (?, ?, ?, ?)";
        final String SQL_UPDATE_STOCK = "UPDATE produits SET qteStock = qteStock - ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = Database.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psCommande = conn.prepareStatement(SQL_INSERT_COMMANDE,
                    Statement.RETURN_GENERATED_KEYS)) {
                psCommande.setString(1, commande.getDateCommande().toString()); // LocalDate au format String YYYY-MM-DD
                psCommande.setDouble(2, commande.getMontantTotal());

                int affectedRows = psCommande.executeUpdate();
                if (affectedRows == 0)
                    throw new SQLException("Création de la commande échouée, aucune ligne affectée.");

                try (ResultSet rs = psCommande.getGeneratedKeys()) {
                    if (rs.next()) {
                        commande.setId(rs.getInt(1));
                    }
                }
            }

            try (PreparedStatement psLigne = conn.prepareStatement(SQL_INSERT_LIGNE);
                    PreparedStatement psStock = conn.prepareStatement(SQL_UPDATE_STOCK)) {

                for (LigneCommande ligne : commande.getLignes()) {
                    psLigne.setDouble(1, ligne.getQuantite());
                    psLigne.setDouble(2, ligne.getPrixUnitaire());
                    psLigne.setInt(3, commande.getId());
                    psLigne.setInt(4, ligne.getProduit().getId());
                    psLigne.executeUpdate();

                    // Mise à jour du Stock
                    psStock.setDouble(1, ligne.getQuantite());
                    psStock.setInt(2, ligne.getProduit().getId());
                    psStock.executeUpdate();
                }
            }

            conn.commit(); // Valider la transaction si toutes les opérations ont réussi
            return commande;

        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de l'insertion de la commande : " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback(); // Annuler la transaction en cas d'erreur
                    System.err.println("Transaction annulée.");
                } catch (SQLException rollbackEx) {
                    System.err.println("Erreur lors de l'annulation : " + rollbackEx.getMessage());
                }
            }
            return null; // ou lancer une RuntimeException
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println("Erreur lors du rétablissement de l'auto-commit : " + e.getMessage());
                }
            }
        }
    }

    @Override
    public List<Commande> findAllCommandes() {
        List<Commande> commandes = new ArrayList<>();
        final String SQL_SELECT_ALL = "SELECT id, dateCommande, montantTotal FROM commandes ORDER BY dateCommande DESC";

        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Commande commande = Commande.builder()
                        .id(rs.getInt("id"))
                        .dateCommande(LocalDate.parse(rs.getString("dateCommande")))
                        .montantTotal(rs.getDouble("montantTotal"))
                        .build();
                commandes.add(commande);
            }
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de findAllCommandes: " + e.getMessage());
        }
        return commandes;
    }

    @Override
    public Optional<Commande> findById(int commandeId) {
        Commande commande = null;

        // 1. Récupération de la Commande et des Lignes associées (Double JOIN)
        final String SQL_SELECT_DETAILS = "SELECT " +
                "c.id AS commande_id, c.dateCommande, c.montantTotal, " +
                "lc.id AS ligne_id, lc.quantite, lc.prixUnitaire, " +
                "p.id AS produit_id, p.name AS produit_name " + // Chargement du nom du produit
                "FROM commandes c " +
                "JOIN ligne_commandes lc ON c.id = lc.commande_id " +
                "JOIN produits p ON lc.produit_id = p.id " +
                "WHERE c.id = ?";

        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_SELECT_DETAILS)) {

            ps.setInt(1, commandeId);
            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    if (commande == null) {
                        commande = Commande.builder()
                                .id(rs.getInt("commande_id"))
                                .dateCommande(LocalDate.parse(rs.getString("dateCommande")))
                                .montantTotal(rs.getDouble("montantTotal"))
                                .build();
                    }

                    Produit produit = Produit.builder()
                            .id(rs.getInt("produit_id"))
                            .name(rs.getString("produit_name"))
                            .build();

                    LigneCommande ligne = LigneCommande.builder()
                            .id(rs.getInt("ligne_id"))
                            .quantite(rs.getDouble("quantite"))
                            .prixUnitaire(rs.getDouble("prixUnitaire"))
                            .produit(produit)
                            .commande(commande) 
                            .build();

                    commande.getLignes().add(ligne);
                }
            }

        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de findById: " + e.getMessage());
        }

        return Optional.ofNullable(commande);
    }

}