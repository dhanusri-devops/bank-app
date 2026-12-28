package com.bank.console;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Scanner;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/BankingDB";
    private static final String USER = "root";

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Enter MySQL root password (press Enter if blank): ");
            String password = scanner.nextLine();

            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection connection = DriverManager.getConnection(URL, USER, password)) {
                System.out.println("MySQL Connected Successfully!");
                System.out.println("Connected database: " + connection.getCatalog());
            }
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Connector/J not found. Put mysql-connector-java-8.0.17.jar inside the lib folder.");
        } catch (Exception e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
    }
}
