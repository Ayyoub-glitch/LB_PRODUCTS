package com.example.gprod.dao;

import com.example.gprod.database.Database;
import com.example.gprod.Models.Produit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAO {

    // CREATE
    public boolean ajouterProduit(Produit p) {
        String sql = "INSERT INTO produits (nom, categorie, prix, quantite, description, disponible) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setString(1, p.getNom());
            stmt.setString(2, p.getCategorie());
            stmt.setDouble(3, p.getPrix());
            stmt.setInt(4, p.getQuantite());
            stmt.setString(5, p.getDescription());
            stmt.setBoolean(6, p.isDisponible());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // READ - tous les produits
    public List<Produit> getAllProduits() {
        List<Produit> liste = new ArrayList<>();
        String sql = "SELECT * FROM produits";

        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Produit p = new Produit(
                        rs.getString("nom"),
                        rs.getString("categorie"),
                        rs.getDouble("prix"),
                        rs.getInt("quantite"),
                        rs.getString("description"),
                        rs.getBoolean("disponible")
                );
                p.setId(rs.getInt("id"));
                liste.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    // READ - recherche par nom ou catégorie (utile pour l'étape 4 plus tard)
    public List<Produit> rechercherProduits(String motCle) {
        List<Produit> liste = new ArrayList<>();
        String sql = "SELECT * FROM produits WHERE nom LIKE ? OR categorie LIKE ?";

        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            String pattern = "%" + motCle + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Produit p = new Produit(
                        rs.getString("nom"),
                        rs.getString("categorie"),
                        rs.getDouble("prix"),
                        rs.getInt("quantite"),
                        rs.getString("description"),
                        rs.getBoolean("disponible")
                );
                p.setId(rs.getInt("id"));
                liste.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    // UPDATE
    public boolean modifierProduit(Produit p) {
        String sql = "UPDATE produits SET nom=?, categorie=?, prix=?, quantite=?, description=?, disponible=? WHERE id=?";

        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setString(1, p.getNom());
            stmt.setString(2, p.getCategorie());
            stmt.setDouble(3, p.getPrix());
            stmt.setInt(4, p.getQuantite());
            stmt.setString(5, p.getDescription());
            stmt.setBoolean(6, p.isDisponible());
            stmt.setInt(7, p.getId());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean supprimerProduit(int id) {
        String sql = "DELETE FROM produits WHERE id = ?";

        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Diminue le stock après une commande (utile à l'étape 3)
    public boolean diminuerStock(int produitId, int quantite) {
        String sql = "UPDATE produits SET quantite = quantite - ? WHERE id = ?";

        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, quantite);
            stmt.setInt(2, produitId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // Filtrage par catégorie
    public List<Produit> filtrerParCategorie(String categorie) {
        List<Produit> liste = new ArrayList<>();
        String sql = "SELECT * FROM produits WHERE categorie = ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setString(1, categorie);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Produit p = new Produit(rs.getString("nom"), rs.getString("categorie"),
                        rs.getDouble("prix"), rs.getInt("quantite"), rs.getString("description"), rs.getBoolean("disponible"));
                p.setId(rs.getInt("id"));
                liste.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // Filtrage par fourchette de prix (pour le Slider)
    public List<Produit> filtrerParPrixMax(double prixMax) {
        List<Produit> liste = new ArrayList<>();
        String sql = "SELECT * FROM produits WHERE prix <= ?";
        try (PreparedStatement stmt = Database.getConnection().prepareStatement(sql)) {
            stmt.setDouble(1, prixMax);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Produit p = new Produit(rs.getString("nom"), rs.getString("categorie"),
                        rs.getDouble("prix"), rs.getInt("quantite"), rs.getString("description"), rs.getBoolean("disponible"));
                p.setId(rs.getInt("id"));
                liste.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    // Statistiques
    public int compterProduits() {
        String sql = "SELECT COUNT(*) FROM produits";
        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int compterStockTotal() {
        String sql = "SELECT SUM(quantite) FROM produits";
        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public java.util.Map<String, Integer> repartitionParCategorie() {
        java.util.Map<String, Integer> map = new java.util.LinkedHashMap<>();
        String sql = "SELECT categorie, COUNT(*) AS nb FROM produits GROUP BY categorie";
        try (Statement stmt = Database.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) map.put(rs.getString("categorie"), rs.getInt("nb"));
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }
}