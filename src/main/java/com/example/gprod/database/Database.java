package com.example.gprod.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String URL = "jdbc:mysql://localhost:3306/gprod_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection connection;

    public static Connection getConnection() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✔ Connexion MySQL réussie !");
            } catch (SQLException e) {
                System.out.println("✖ Erreur connexion : " + e.getMessage());
                e.printStackTrace();
            }
        }
        return connection;
    }
}