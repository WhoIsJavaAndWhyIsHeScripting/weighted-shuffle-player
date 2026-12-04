package capstone.pages;

import javax.swing.*;
import javax.swing.border.Border;

import java.io.*;
import java.awt.*;
import java.awt.event.*;

public class UI extends JFrame {
    public static final String HOMEPAGE;
    public static final String LOGINPAGE;
    public static final String IMPORTSONGSPAGE;
    private static final CardLayout CL;
    private static final JPanel pages;
    
    static {
        HOMEPAGE = "Home";
        LOGINPAGE = "Login";
        IMPORTSONGSPAGE = "Import Songs";

        pages = new JPanel(new CardLayout());
        CL = (CardLayout)(pages.getLayout());
    }
    
    public UI() {
        JPanel login = new UserUI();
        JPanel home = new HomePageUI();
        JPanel importSongs = new ImportPageUI();
        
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
        CL.show(pages, LOGINPAGE);
    } 

    public static void switchPage(String page) {
        CL.show(pages, page);
    }
}
