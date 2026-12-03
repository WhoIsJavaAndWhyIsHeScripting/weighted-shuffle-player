package capstone.pages;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.swing.*;

import capstone.SQLiteDB;

public class UserUI extends JPanel {
    private int scWidth;
    private int scHeight;
    private JTextField usernameInput;
    private JTextField passwordInput;
    private boolean incorrectPopup;
    public UserUI() {
        incorrectPopup = false;
        setVisible(true);
        setLayout(new GridBagLayout());

        UIManager.put("Label.font", new Font("Futura-Medium", Font.PLAIN, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(20,20,20,20);

        JLabel userLabel = new JLabel();
        userLabel.setText("Username:");
        c.gridx = 0;
        c.gridy = 0;
        add(userLabel, c);

        JLabel passLabel = new JLabel();
        passLabel.setText("Password:");
        c.gridx = 0;
        c.gridy = 1;
        add(passLabel, c);

        usernameInput = new JTextField(30);
        c.gridx = 1;
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 0.5;
        add(usernameInput, c);

        passwordInput = new JPasswordField(30);
        c.gridx = 1;
        c.gridy = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 0.5;
        add(passwordInput, c);

        JButton loginButton = new JButton();
        loginButton.setText("Login");
        c.gridx = 0;
        c.gridy = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.ipadx = 20;
        c.ipady = 20;
        c.gridwidth = 2;
        loginButton.addActionListener(e -> {
            String user = usernameInput.getText();
            String pass = passwordInput.getText();
            boolean loginAttempt = SQLiteDB.loginUser(user, pass);
            if (loginAttempt == true) {
                setVisible(false);
                // switch to home page later
                HomePageUI h = new HomePageUI();
                h.homePageLayout();
            } else {
                loginFailPopup();
            }
        });
        add(loginButton, c);
        revalidate();
        repaint();
    }

    public void loginFailPopup() {
        if (!incorrectPopup) {
            JLabel popup = new JLabel("Incorrect Password");
            popup.setSize(250, 50);
            popup.setBackground(new Color(255, 100, 100));
            
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = 3;
            c.weightx = 1;
            c.weighty = 0.25;
            c.fill = GridBagConstraints.HORIZONTAL;
            add(popup, c);
            // prevent more popups from showing up
            incorrectPopup = true;
            revalidate();
            repaint();
        }
    }
}
