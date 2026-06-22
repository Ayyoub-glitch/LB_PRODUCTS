package com.example.gprod.Models;

public class LigneCommande {
    private int produitId;
    private String nomProduit;
    private int quantite;
    private double prixUnitaire;

    public LigneCommande(int produitId, String nomProduit, int quantite, double prixUnitaire) {
        this.produitId = produitId;
        this.nomProduit = nomProduit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
    }

    public int getProduitId() { return produitId; }
    public String getNomProduit() { return nomProduit; }
    public int getQuantite() { return quantite; }
    public double getPrixUnitaire() { return prixUnitaire; }

    public double getSousTotal() {
        return quantite * prixUnitaire;
    }

    // Affichage utilisé directement dans la ListView
    @Override
    public String toString() {
        return nomProduit + "  x" + quantite + "  =  " + String.format("%.2f MAD", getSousTotal());
    }
}