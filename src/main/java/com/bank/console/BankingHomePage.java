package com.bank.console;

import javax.swing.*;
import java.awt.*;

public class BankingHomePage {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Banking Management System");

            frame.setSize(500, 450);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

            JLabel title = new JLabel(
                "WELCOME TO BANKING SYSTEM",
                SwingConstants.CENTER
            );

            JButton create = new JButton("Create Account");
            JButton deposit = new JButton("Deposit");
            JButton withdraw = new JButton("Withdraw");
            JButton balance = new JButton("Check Balance");
            JButton exit = new JButton("Exit");

            create.addActionListener(e ->
                JOptionPane.showMessageDialog(frame, "Create Account"));

            deposit.addActionListener(e ->
                JOptionPane.showMessageDialog(frame, "Deposit"));

            withdraw.addActionListener(e ->
                JOptionPane.showMessageDialog(frame, "Withdraw"));

            balance.addActionListener(e ->
                JOptionPane.showMessageDialog(frame, "Check Balance"));

            exit.addActionListener(e -> frame.dispose());

            panel.add(title);
            panel.add(create);
            panel.add(deposit);
            panel.add(withdraw);
            panel.add(balance);
            panel.add(exit);

            frame.add(panel);
            frame.setVisible(true);
        });
    }
}