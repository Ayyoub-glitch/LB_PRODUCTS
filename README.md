# LB Products — Gestion de Produits et Commandes

Mini-projet JavaFX — ENSAO, Filière Génie Informatique (GI3)

## Description
Application de gestion d'un magasin de produits (LB Products), permettant de gérer
les produits en stock et les commandes des clients, avec authentification,
statistiques et export de données.

## Entités principales
- **Produit** : nom, catégorie, prix, quantité en stock, disponibilité, description
- **Commande** : client, date, statut (En attente/Payée/Annulée), liste de produits commandés

## Prérequis
- Java JDK 17+
- Maven
- WAMP Server (MySQL + phpMyAdmin)
- IntelliJ IDEA (recommandé)

## Installation
1. Démarrer WAMP (icône verte)
2. Ouvrir phpMyAdmin (`http://localhost/phpmyadmin`)
3. Exécuter le script `init_db.sql` (onglet SQL)
4. Ouvrir le projet dans IntelliJ
5. Vérifier les identifiants MySQL dans `Database.java` (`root` / mot de passe vide)
6. Lancer `App.java`

## Fonctionnalités
- Authentification (Login)
- CRUD complet Produits (ajout, modification, suppression, liste)
- CRUD complet Commandes (création avec panier multi-produits, suppression)
- Recherche et filtrage (par catégorie, par prix)
- Statistiques et tableau de bord
- Export CSV (produits et commandes)

## Architecture
MVC + DAO :
- `Models/` : classes Produit, Commande, LigneCommande
- `dao/` : Database.java + ProduitDAO + CommandeDAO
- `controllers/` : un contrôleur par vue
- `resources/Fxml/` : vues FXML + CSS


## Video de presentation
 https://drive.google.com/file/d/1ROhWxZvjHYySEjvPRhvVqSkpIDkewFkI/view?usp=sharing


## Auteurs
Ayyoub Laarej et Abderrahim Baazizi— ENSAO GI3