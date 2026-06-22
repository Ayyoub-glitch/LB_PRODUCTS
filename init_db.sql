-- ============================================
-- Script d'initialisation - Base de données GProd
-- ============================================

DROP DATABASE IF EXISTS gprod_db;
CREATE DATABASE gprod_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gprod_db;

-- ============================================
-- Table : produits
-- ============================================
CREATE TABLE produits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    categorie VARCHAR(50) NOT NULL,
    prix DECIMAL(10,2) NOT NULL,
    quantite INT NOT NULL DEFAULT 0,
    description TEXT,
    disponible BOOLEAN NOT NULL DEFAULT TRUE
);

-- ============================================
-- Table : commandes
-- ============================================
CREATE TABLE commandes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    client_nom VARCHAR(100) NOT NULL,
    client_adresse VARCHAR(150),
    date_commande DATE NOT NULL,
    statut ENUM('En attente', 'Payée', 'Annulée') NOT NULL DEFAULT 'En attente',
    total DECIMAL(10,2) NOT NULL DEFAULT 0
);

-- ============================================
-- Table de liaison : commande_produit (many-to-many)
-- ============================================
CREATE TABLE commande_produit (
    id INT AUTO_INCREMENT PRIMARY KEY,
    commande_id INT NOT NULL,
    produit_id INT NOT NULL,
    quantite_commandee INT NOT NULL,
    prix_unitaire DECIMAL(10,2) NOT NULL,

    FOREIGN KEY (commande_id) REFERENCES commandes(id) ON DELETE CASCADE,
    FOREIGN KEY (produit_id) REFERENCES produits(id) ON DELETE CASCADE
);

-- ============================================
-- Données de test
-- ============================================
INSERT INTO produits (nom, categorie, prix, quantite, description, disponible) VALUES
('Tomate', 'Alimentaire', 8.50, 150, 'Tomates fraîches du marché', TRUE),
('Sucre', 'Alimentaire', 12.00, 80, 'Sucre blanc 1kg', TRUE),
('T-shirt', 'Vêtements', 79.90, 40, 'T-shirt coton taille M', TRUE),
('Savon', 'Hygiène', 15.00, 60, 'Savon naturel à l''huile d''olive', TRUE),
('Câble USB-C', 'Électronique', 35.00, 25, 'Câble de charge rapide 1m', TRUE);

INSERT INTO commandes (client_nom, client_adresse, date_commande, statut, total) VALUES
('Ahmed Bennani', 'Oujda, Maroc', '2026-06-15', 'Payée', 150.50),
('Salma Idrissi', 'Casablanca, Maroc', '2026-06-18', 'En attente', 79.90);

INSERT INTO commande_produit (commande_id, produit_id, quantite_commandee, prix_unitaire) VALUES
(1, 1, 10, 8.50),
(1, 4, 4, 15.00),
(2, 3, 1, 79.90);