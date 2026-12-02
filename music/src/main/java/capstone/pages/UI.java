package capstone.pages;

import java.awt.CardLayout;
import javax.swing.*;
import javax.swing.border.Border;

import java.io.*;
import java.awt.*;
import java.awt.event.*;

public class UI extends JFrame {
    public final String HOMEPAGE;
    public final String LOGINPAGE;
    public final String IMPORTSONGSPAGE;

    public UI() {

        HOMEPAGE = "Home";
        LOGINPAGE = "Login";
        IMPORTSONGSPAGE = "Import Songs";

        JPanel login = new UserUI();
        JPanel home = new HomePageUI();
        JPanel importSongs = new ImportPageUI();   
        
        JPanel pages = new JPanel(new CardLayout());
        pages.add(login, LOGINPAGE);
        pages.add(home, HOMEPAGE);
        pages.add(importSongs, IMPORTSONGSPAGE);

        setVisible(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int scWidth = (int)screen.getWidth();
        int scHeight = (int)screen.getHeight();
        setSize((int)scWidth, (int)scHeight);
        setLayout(new BorderLayout());

        add(pages, BorderLayout.CENTER);
        CardLayout cl = (CardLayout)(pages.getLayout());
        cl.show(pages, LOGINPAGE);
    } 
}
