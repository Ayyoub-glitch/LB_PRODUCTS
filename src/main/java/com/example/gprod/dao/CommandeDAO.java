package com.example.gprod.dao;

import com.example.gprod.database.Database;
import com.example.gprod.Models.Commande;
import com.example.gprod.Models.LigneCommande;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;
import java.sql.ResultSet;


public class CommandeDAO {

    private final ProduitDAO produitDAO = new ProduitDAO();

    // CREATE - crée la commande + ses lignes + décrémente le stock
    public boolean creerCommande(Commande c, List<LigneCommande> lignes) {
        String sqlCommande = "INSERT INTO commandes (client_nom, client_adresse, date_commande, statut, total) VALUES (?, ?, ?, ?, ?)";
        String sqlLigne = "INSERT INTO commande_produit (commande_id, produit_id, quantite_commandee, prix_unitaire) VALUES (?, ?, ?, ?)";

        Connection conn = Database.getConnection();

        try {
            conn.setAutoCommit(false); // transaction : tout ou rien

            PreparedStatement stmtCommande = conn.prepareStatement(sqlCommande, Statement.RETURN_GENERATED_KEYS);
            stmtCommande.setString(1, c.getClientNom());
            stmtCommande.setString(2, c.getClientAdresse());
            stmtCommande.setDate(3, Date.valueOf(c.getDateCommande()));
            stmtCommande.setString(4, c.getStatut());
            stmtCommande.setDouble(5, c.getTotal());
            stmtCommande.executeUpdate();

            ResultSet keys = stmtCommande.getGeneratedKeys();
            int commandeId = 0;
            if (keys.next()) {
                commandeId = keys.getInt(1);
            }

            PreparedStatement stmtLigne = conn.prepareStatement(sqlLigne);
            for (LigneCommande ligne : lignes) {
                stmtLigne.setInt(1, commandeId);
                stmtLigne.setInt(2, ligne.getProduitId());
                stmtLigne.setInt(3, ligne.getQuantite());
                stmtLigne.setDouble(4, ligne.getPrixUnitaire());
                stmtLigne.addBatch();

                // Décrémente le stock du produit
                produitDAO.diminuerStock(ligne.getProduitId(), ligne.getQuantite());
            }
            stmtLigne.executeBatch();

            conn.commit();
            conn.setAutoCommit(true);
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            try { conn.rollback(); conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
            return false;
        }
    }

    // READ - toutes les commandes
    public List<Commande> getAllCommandes() {
        List<Commande> liste = new ArrayList<>();
        String sql = "SELECT * FROM commandes ORDER BY date_commande DESC";

        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Commande c = new Commande(
                        rs.getString("client_nom"),
                        rs.getString("client_adresse"),
                        rs.getDate("date_commande").toLocalDate(),
                        rs.getString("statut"),
                        rs.getDouble("total")
                );
                c.setId(rs.getInt("id"));
                liste.add(c);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    // READ - filtrer par statut
    public List<Commande> filtrerParStatut(String statut) {
        List<Commande> liste = new ArrayList<>();
        String sql = "SELECT * FROM commandes WHERE statut = ? ORDER BY date_commande DESC";

        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setString(1, statut);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Commande c = new Commande(
                        rs.getString("client_nom"),
                        rs.getString("client_adresse"),
                        rs.getDate("date_commande").toLocalDate(),
                        rs.getString("statut"),
                        rs.getDouble("total")
                );
                c.setId(rs.getInt("id"));
                liste.add(c);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    // UPDATE - changer le statut (ex: passer "En attente" -> "Payée")
    public boolean modifierStatut(int commandeId, String nouveauStatut) {
        String sql = "UPDATE commandes SET statut = ? WHERE id = ?";

        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setString(1, nouveauStatut);
            stmt.setInt(2, commandeId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean supprimerCommande(int id) {
        String sql = "DELETE FROM commandes WHERE id = ?";

        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Récupère les lignes (produits) d'une commande spécifique
    public List<LigneCommande> getLignesParCommande(int commandeId) {
        List<LigneCommande> lignes = new ArrayList<>();
        String sql = "SELECT cp.produit_id, p.nom, cp.quantite_commandee, cp.prix_unitaire " +
                "FROM commande_produit cp JOIN produits p ON cp.produit_id = p.id " +
                "WHERE cp.commande_id = ?";

        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, commandeId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                lignes.add(new LigneCommande(
                        rs.getInt("produit_id"),
                        rs.getString("nom"),
                        rs.getInt("quantite_commandee"),
                        rs.getDouble("prix_unitaire")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lignes;
    }
    public int compterCommandes() {
        String sql = "SELECT COUNT(*) FROM commandes";
        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public double sommeTotalCommandes() {
        String sql = "SELECT SUM(total) FROM commandes WHERE statut = 'Payée'";
        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}