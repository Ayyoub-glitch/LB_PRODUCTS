package com.example.gprod.controllers.Client;

import com.example.gprod.Models.Commande;
import com.example.gprod.Models.LigneCommande;
import com.example.gprod.Models.Produit;
import com.example.gprod.dao.CommandeDAO;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CommandeController {

    // --- Formulaire ---
    @FXML private TextField clientNomField;
    @FXML private TextField clientAdresseField;
    @FXML private DatePicker dateCommandePicker;
    @FXML private RadioButton radioEnAttente;
    @FXML private RadioButton radioPayee;
    @FXML private RadioButton radioAnnulee;

    @FXML private ComboBox<Produit> produitBox;
    @FXML private Spinner<Integer> quantiteSpinner;
    @FXML private ListView<LigneCommande> panierListView;
    @FXML private Label totalLabel;
    @FXML private VBox formPane;

    // --- Table commandes ---
    @FXML private TableView<Commande> commandesTable;
    @FXML private TableColumn<Commande, String> colClient;
    @FXML private TableColumn<Commande, String> colAdresse;
    @FXML private TableColumn<Commande, LocalDate> colDate;
    @FXML private TableColumn<Commande, String> colStatut;
    @FXML private TableColumn<Commande, Double> colTotal;

    private final CommandeDAO commandeDAO = new CommandeDAO();
    private final ProduitDAO produitDAO = new ProduitDAO();

    private final ObservableList<Commande> commandes = FXCollections.observableArrayList();
    private final ObservableList<LigneCommande> panier = FXCollections.observableArrayList();

    private ToggleGroup statutGroup;

    @FXML
    public void initialize() {
        // Regrouper les RadioButton (un seul choix possible)
        statutGroup = new ToggleGroup();
        radioEnAttente.setToggleGroup(statutGroup);
        radioPayee.setToggleGroup(statutGroup);
        radioAnnulee.setToggleGroup(statutGroup);

        // Spinner quantité (1 à 1000)
        quantiteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1000, 1));

        // ComboBox produits
        produitBox.setItems(FXCollections.observableArrayList(produitDAO.getAllProduits()));

        // Date par défaut = aujourd'hui
        dateCommandePicker.setValue(LocalDate.now());

        // Panier
        panierListView.setItems(panier);

        // Table commandes
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientNom"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("clientAdresse"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateCommande"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        commandesTable.setItems(commandes);
        chargerCommandes();
    }

    private void chargerCommandes() {
        commandes.clear();
        commandes.addAll(commandeDAO.getAllCommandes());
    }

    @FXML
    private void ajouterLigne() {
        Produit produit = produitBox.getValue();
        int quantite = quantiteSpinner.getValue();

        if (produit == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucun produit", "Veuillez choisir un produit.");
            return;
        }

        if (quantite > produit.getQuantite()) {
            afficherAlerte(Alert.AlertType.ERROR, "Stock insuffisant",
                    "Stock disponible : " + produit.getQuantite() + " unités seulement.");
            return;
        }

        LigneCommande ligne = new LigneCommande(produit.getId(), produit.getNom(), quantite, produit.getPrix());
        panier.add(ligne);
        mettreAJourTotal();
    }

    private void mettreAJourTotal() {
        double total = panier.stream().mapToDouble(LigneCommande::getSousTotal).sum();
        totalLabel.setText(String.format("Total : %.2f MAD", total));
    }

    @FXML
    private void validerCommande() {
        String nom = clientNomField.getText().trim();
        String adresse = clientAdresseField.getText().trim();
        LocalDate date = dateCommandePicker.getValue();

        if (nom.isEmpty() || date == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs incomplets", "Le nom du client et la date sont obligatoires.");
            return;
        }

        if (panier.isEmpty()) {
            afficherAlerte(Alert.AlertType.WARNING, "Panier vide", "Ajoutez au moins un produit à la commande.");
            return;
        }

        RadioButton selected = (RadioButton) statutGroup.getSelectedToggle();
        String statut = selected.getText();

        double total = panier.stream().mapToDouble(LigneCommande::getSousTotal).sum();

        Commande commande = new Commande(nom, adresse, date, statut, total);
        List<LigneCommande> lignes = new ArrayList<>(panier);

        boolean success = commandeDAO.creerCommande(commande, lignes);

        if (success) {
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Commande créée avec succès !");
            annulerFormulaire();
            chargerCommandes();
            // Recharger les produits (stock mis à jour)
            produitBox.setItems(FXCollections.observableArrayList(produitDAO.getAllProduits()));
        } else {
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Erreur lors de la création de la commande.");
        }
    }

    @FXML
    private void annulerFormulaire() {
        clientNomField.clear();
        clientAdresseField.clear();
        dateCommandePicker.setValue(LocalDate.now());
        radioEnAttente.setSelected(true);
        panier.clear();
        mettreAJourTotal();
    }

    @FXML
    private void supprimerCommande() {
        Commande selected = commandesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucune sélection", "Sélectionnez une commande à supprimer.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmer la suppression");
        confirmation.setContentText("Supprimer la commande de " + selected.getClientNom() + " ?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                commandeDAO.supprimerCommande(selected.getId());
                chargerCommandes();
            }
        });
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    @FXML
    private void retourAccueil() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Client/Client.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) commandesTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("LB Products");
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
            Stage stage = (Stage) commandesTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Statistiques - LB Products");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}