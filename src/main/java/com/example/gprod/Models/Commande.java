package com.example.gprod.Models;

import java.time.LocalDate;

public class Commande {
    private int id;
    private String clientNom;
    private String clientAdresse;
    private LocalDate dateCommande;
    private String statut; // "En attente", "Payée", "Annulée"
    private double total;

    public Commande(String clientNom, String clientAdresse, LocalDate dateCommande, String statut, double total) {
        this.clientNom = clientNom;
        this.clientAdresse = clientAdresse;
        this.dateCommande = dateCommande;
        this.statut = statut;
        this.total = total;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }

    public String getClientAdresse() { return clientAdresse; }
    public void setClientAdresse(String clientAdresse) { this.clientAdresse = clientAdresse; }

    public LocalDate getDateCommande() { return dateCommande; }
    public void setDateCommande(LocalDate dateCommande) { this.dateCommande = dateCommande; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}