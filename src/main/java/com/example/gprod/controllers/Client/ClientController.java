package com.example.gprod.controllers.Client;

import com.example.gprod.Models.Produit;
import com.example.gprod.dao.ProduitDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;



public class ClientController {

    // --- Formulaire ---
    @FXML private TextField nomField;
    @FXML private TextField prixField;
    @FXML private Spinner<Integer> quantiteSpinner;
    @FXML private CheckBox disponibleCheck;
    @FXML private TextArea descriptionField;
    @FXML private ComboBox<String> categorieBox;
    @FXML private Label messageLabel;
    @FXML private Button enregistrerBtn;

    // --- Recherche ---
    @FXML private TextField rechercheField;

    // --- Panneaux ---
    @FXML private VBox formPane;
    @FXML private VBox listPane;
    @FXML private Label pageTitle;

    // --- Table ---
    @FXML private TableView<Produit> produitsTable;
    @FXML private TableColumn<Produit, String>  colNom;
    @FXML private TableColumn<Produit, String>  colCategorie;
    @FXML private TableColumn<Produit, Double>  colPrix;
    @FXML private TableColumn<Produit, Integer> colQuantite;
    @FXML private TableColumn<Produit, Boolean> colDisponible;
    @FXML private TableColumn<Produit, String>  colDescription;

    // --- DAO + données ---
    private final ProduitDAO produitDAO = new ProduitDAO();
    private final ObservableList<Produit> produits = FXCollections.observableArrayList();

    // Permet de savoir si on est en mode "Ajout" ou "Modification"
    private Produit produitEnEdition = null;

    @FXML
    public void initialize() {
        categorieBox.setItems(FXCollections.observableArrayList(
                "Alimentaire", "Électronique", "Vêtements", "Hygiène", "Autre"
        ));

        // Spinner : valeurs de 0 à 10000, départ à 0
        SpinnerValueFactory<Integer> valueFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10000, 0);
        quantiteSpinner.setValueFactory(valueFactory);

        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colDisponible.setCellValueFactory(new PropertyValueFactory<>("disponible"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        produitsTable.setItems(produits);
        chargerProduits();
    }

    private void chargerProduits() {
        produits.clear();
        produits.addAll(produitDAO.getAllProduits());
    }

    @FXML
    private void showAddForm() {
        annuler(); // reset le formulaire en mode ajout
        formPane.setVisible(true);
        listPane.setVisible(false);
        pageTitle.setText("Ajouter un Produit");
    }

    @FXML
    private void showList() {
        formPane.setVisible(false);
        listPane.setVisible(true);
        pageTitle.setText("Liste des Produits");
        chargerProduits();
    }

    @FXML
    private void enregistrerProduit() {
        String nom         = nomField.getText().trim();
        String categorie   = categorieBox.getValue();
        String prixStr     = prixField.getText().trim();
        int quantite       = quantiteSpinner.getValue();
        boolean disponible = disponibleCheck.isSelected();
        String description = descriptionField.getText().trim();

        if (nom.isEmpty() || categorie == null || prixStr.isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs incomplets",
                    "Veuillez remplir tous les champs obligatoires (nom, catégorie, prix).");
            return;
        }

        double prix;
        try {
            prix = Double.parseDouble(prixStr);
        } catch (NumberFormatException e) {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur de saisie",
                    "Le prix doit être un nombre valide (ex: 25.50).");
            return;
        }

        boolean success;

        if (produitEnEdition == null) {
            // Mode AJOUT
            Produit p = new Produit(nom, categorie, prix, quantite, description, disponible);
            success = produitDAO.ajouterProduit(p);
        } else {
            // Mode MODIFICATION
            produitEnEdition.setNom(nom);
            produitEnEdition.setCategorie(categorie);
            produitEnEdition.setPrix(prix);
            produitEnEdition.setQuantite(quantite);
            produitEnEdition.setDescription(description);
            produitEnEdition.setDisponible(disponible);
            success = produitDAO.modifierProduit(produitEnEdition);
        }

        if (success) {
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès",
                    produitEnEdition == null ? "Produit ajouté avec succès !" : "Produit modifié avec succès !");
            chargerProduits();
            annuler();
            showList();
        } else {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Erreur lors de l'enregistrement.");
        }
    }

    // Charge le produit sélectionné dans le formulaire pour modification
    @FXML
    private void chargerPourModification() {
        Produit selected = produitsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucune sélection", "Veuillez sélectionner un produit à modifier.");
            return;
        }

        produitEnEdition = selected;

        nomField.setText(selected.getNom());
        categorieBox.setValue(selected.getCategorie());
        prixField.setText(String.valueOf(selected.getPrix()));
        quantiteSpinner.getValueFactory().setValue(selected.getQuantite());
        disponibleCheck.setSelected(selected.isDisponible());
        descriptionField.setText(selected.getDescription());

        formPane.setVisible(true);
        listPane.setVisible(false);
        pageTitle.setText("Modifier le Produit");
        enregistrerBtn.setText("✔  Modifier");
    }

    @FXML
    private void annuler() {
        nomField.clear();
        prixField.clear();
        quantiteSpinner.getValueFactory().setValue(0);
        disponibleCheck.setSelected(true);
        descriptionField.clear();
        categorieBox.setValue(null);
        produitEnEdition = null;
        enregistrerBtn.setText("✔  Enregistrer");
    }

    @FXML
    private void supprimerProduit() {
        Produit selected = produitsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucune sélection", "Veuillez sélectionner un produit à supprimer.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmer la suppression");
        confirmation.setHeaderText(null);
        confirmation.setContentText("Voulez-vous vraiment supprimer \"" + selected.getNom() + "\" ?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                produitDAO.supprimerProduit(selected.getId());
                chargerProduits();
            }
        });
    }

    // Recherche en direct (déclenché par onKeyReleased dans le FXML)
    @FXML
    private void rechercherProduit() {
        String motCle = rechercheField.getText().trim();
        produits.clear();
        if (motCle.isEmpty()) {
            produits.addAll(produitDAO.getAllProduits());
        } else {
            produits.addAll(produitDAO.rechercherProduits(motCle));
        }
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();

        // Garde aussi un message discret dans le label (optionnel, cohérence visuelle)
        messageLabel.setStyle(type == Alert.AlertType.ERROR || type == Alert.AlertType.WARNING
                ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        messageLabel.setText(message);
    }
    @FXML
    private void ouvrirCommandes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Client/Commande.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) pageTitle.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Commandes - LB Products");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    private void ouvrirStatistiques() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Client/Statistiques.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) pageTitle.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Statistiques - LB Products");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        alert.setHeaderText("LB Products - Gestion de Produits et Commandes");
        alert.setContentText("Mini-projet JavaFX - ENSAO GI3\nDéveloppé par Ayyoub Laarej\n2025/2026");
        alert.showAndWait();
    }
}