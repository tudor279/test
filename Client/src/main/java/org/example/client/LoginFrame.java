package org.example.client;

import org.example.model.Player;
import org.example.network.jsonprotocol.ServicesJsonProxy;
import org.example.services.AppException;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class LoginFrame extends JFrame {

    private final JTextField aliasField = new JTextField(15);
    private final JTextField hostField = new JTextField("localhost", 15);
    private final JTextField portField = new JTextField("9090", 6);

    public LoginFrame() {
        super("MutariMPP - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        form.add(new JLabel("Alias:"));
        form.add(aliasField);
        form.add(new JLabel("Host:"));
        form.add(hostField);
        form.add(new JLabel("Port:"));
        form.add(portField);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> doLogin());

        JPanel south = new JPanel();
        south.add(loginButton);

        add(form, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String alias = aliasField.getText().trim();
        if (alias.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Introduceti aliasul.", "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int port = Integer.parseInt(portField.getText().trim());
            ServicesJsonProxy proxy = new ServicesJsonProxy(hostField.getText().trim(), port);
            Player player = proxy.login(new Player(alias));
            dispose();
            new GameFrame(proxy, player).setVisible(true);
        } catch (AppException | IOException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Eroare login", JOptionPane.ERROR_MESSAGE);
        }
    }
}
