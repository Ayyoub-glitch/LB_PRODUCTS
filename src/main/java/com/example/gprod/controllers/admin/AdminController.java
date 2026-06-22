package com.example.gprod.controllers.admin;

import com.example.gprod.Models.Produit;
import com.example.gprod.dao.ProduitDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class AdminController {

    @FXML private ComboBox<Produit> produitBox;
    @FXML private Spinner<Integer> quantiteSpinner;
    @FXML private Label messageLabel;

    @FXML private TableView<Produit> produitsTable;
    @FXML private TableColumn<Produit, String> colNom;
    @FXML private TableColumn<Produit, String> colCategorie;
    @FXML private TableColumn<Produit, Integer> colQuantite;
    @FXML private TableColumn<Produit, Boolean> colDisponible;

    private final ProduitDAO produitDAO = new ProduitDAO();
    private final ObservableList<Produit> produits = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        quantiteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10000, 1));

        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colDisponible.setCellValueFactory(new PropertyValueFactory<>("disponible"));

        produitsTable.setItems(produits);
        chargerDonnees();
    }

    private void chargerDonnees() {
        produits.clear();
        produits.addAll(produitDAO.getAllProduits());
        produitBox.setItems(FXCollections.observableArrayList(produitDAO.getAllProduits()));
    }

    // Correspond au cas d'utilisation "gererStock()" du diagramme de classes
    @FXML
    private void reapprovisionner() {
        Produit selected = produitBox.getValue();
        int quantite = quantiteSpinner.getValue();

        if (selected == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucun produit", "Veuillez choisir un produit à réapprovisionner.");
            return;
        }

        selected.setQuantite(selected.getQuantite() + quantite);
        boolean success = produitDAO.modifierProduit(selected);

        if (success) {
            afficherAlerte(Alert.AlertType.INFORMATION, "Stock mis à jour",
                    "Le stock de \"" + selected.getNom() + "\" est maintenant de " + selected.getQuantite() + " unités.");
            chargerDonnees();
        } else {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la mise à jour du stock.");
        }
    }

    @FXML
    private void rafraichir() {
        chargerDonnees();
    }

    @FXML
    private void quitterApplication() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Quitter");
        confirmation.setContentText("Voulez-vous vraiment quitter l'application ?");
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                javafx.application.Platform.exit();
            }
        });
    }

    @FXML
    private void afficherAPropos() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("À propos");
        alert.setHeaderText("LB Products - Espace Administrateur");
        alert.setContentText("Mini-projet JavaFX - ENSAO GI3\n2025/2026");
        alert.showAndWait();
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}