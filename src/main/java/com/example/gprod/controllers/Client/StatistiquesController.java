package com.example.gprod.controllers.Client;

import com.example.gprod.Models.Commande;
import com.example.gprod.Models.Produit;
import com.example.gprod.dao.CommandeDAO;
import com.example.gprod.dao.ProduitDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class StatistiquesController {

    @FXML private Label totalProduitsLabel;
    @FXML private Label stockTotalLabel;
    @FXML private Label totalCommandesLabel;
    @FXML private Label caLabel;
    @FXML private VBox repartitionBox;

    @FXML private ComboBox<String> filtreCategorieBox;
    @FXML private Slider prixSlider;
    @FXML private Label prixSliderLabel;
    @FXML private ProgressBar exportProgress;

    private final ProduitDAO produitDAO = new ProduitDAO();
    private final CommandeDAO commandeDAO = new CommandeDAO();

    @FXML
    public void initialize() {
        chargerStatistiques();

        filtreCategorieBox.setItems(FXCollections.observableArrayList(
                "Alimentaire", "Électronique", "Vêtements", "Hygiène", "Autre"
        ));

        // Slider : met à jour le label en direct
        prixSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                prixSliderLabel.setText(String.format("%.0f MAD", newVal.doubleValue()))
        );
    }

    private void chargerStatistiques() {
        totalProduitsLabel.setText(String.valueOf(produitDAO.compterProduits()));
        stockTotalLabel.setText(String.valueOf(produitDAO.compterStockTotal()));
        totalCommandesLabel.setText(String.valueOf(commandeDAO.compterCommandes()));
        caLabel.setText(String.format("%.2f MAD", commandeDAO.sommeTotalCommandes()));

        repartitionBox.getChildren().clear();
        Map<String, Integer> repartition = produitDAO.repartitionParCategorie();
        int total = produitDAO.compterProduits();

        for (Map.Entry<String, Integer> entry : repartition.entrySet()) {
            HBox ligne = new HBox(10);
            Label nomCat = new Label(entry.getKey());
            nomCat.setPrefWidth(120);

            ProgressBar bar = new ProgressBar(total > 0 ? (double) entry.getValue() / total : 0);
            bar.setPrefWidth(300);
            bar.setStyle("-fx-accent: #1a3d1a;");

            Label nbLabel = new Label(entry.getValue() + " produit(s)");

            ligne.getChildren().addAll(nomCat, bar, nbLabel);
            repartitionBox.getChildren().add(ligne);
        }
    }

    @FXML
    private void filtrerParCategorie() {
        String categorie = filtreCategorieBox.getValue();
        double prixMax = prixSlider.getValue();

        List<Produit> resultats;
        if (categorie != null) {
            resultats = produitDAO.filtrerParCategorie(categorie);
        } else {
            resultats = produitDAO.filtrerParPrixMax(prixMax);
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Résultat du filtre");
        alert.setHeaderText(null);
        alert.setContentText(resultats.size() + " produit(s) trouvé(s) correspondant au filtre.");
        alert.showAndWait();
    }

    @FXML
    private void exporterProduitsCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter les produits en CSV");
        fileChooser.setInitialFileName("produits_export.csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier CSV", "*.csv"));

        java.io.File file = fileChooser.showSaveDialog(repartitionBox.getScene().getWindow());
        if (file == null) return;

        exportProgress.setVisible(true);
        exportProgress.setProgress(-1); // mode indéterminé

        try (FileWriter writer = new FileWriter(file)) {
            writer.write("ID,Nom,Catégorie,Prix,Quantité,Disponible,Description\n");
            for (Produit p : produitDAO.getAllProduits()) {
                writer.write(String.format("%d,%s,%s,%.2f,%d,%s,%s\n",
                        p.getId(), p.getNom(), p.getCategorie(), p.getPrix(),
                        p.getQuantite(), p.isDisponible() ? "Oui" : "Non",
                        p.getDescription().replace(",", ";")));
            }
            exportProgress.setProgress(1);
            afficherInfo("Export réussi", "Les produits ont été exportés vers : " + file.getName());
        } catch (IOException e) {
            e.printStackTrace();
            afficherInfo("Erreur", "Erreur lors de l'export CSV.");
        } finally {
            exportProgress.setVisible(false);
        }
    }

    @FXML
    private void exporterCommandesCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter les commandes en CSV");
        fileChooser.setInitialFileName("commandes_export.csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier CSV", "*.csv"));

        java.io.File file = fileChooser.showSaveDialog(repartitionBox.getScene().getWindow());
        if (file == null) return;

        exportProgress.setVisible(true);
        exportProgress.setProgress(-1);

        try (FileWriter writer = new FileWriter(file)) {
            writer.write("ID,Client,Adresse,Date,Statut,Total\n");
            for (Commande c : commandeDAO.getAllCommandes()) {
                writer.write(String.format("%d,%s,%s,%s,%s,%.2f\n",
                        c.getId(), c.getClientNom(), c.getClientAdresse(),
                        c.getDateCommande(), c.getStatut(), c.getTotal()));
            }
            exportProgress.setProgress(1);
            afficherInfo("Export réussi", "Les commandes ont été exportées vers : " + file.getName());
        } catch (IOException e) {
            e.printStackTrace();
            afficherInfo("Erreur", "Erreur lors de l'export CSV.");
        } finally {
            exportProgress.setVisible(false);
        }
    }

    private void afficherInfo(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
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
            Stage stage = (Stage) totalProduitsLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("LB Products");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void ouvrirCommandes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/Client/Commande.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) totalProduitsLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Commandes - LB Products");
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}