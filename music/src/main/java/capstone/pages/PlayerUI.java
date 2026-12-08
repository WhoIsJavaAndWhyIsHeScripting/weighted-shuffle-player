package capstone.pages;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;

import capstone.MusicPlayer;
import capstone.Song;

public class PlayerUI extends JPanel {

    public static final Color FRAME_COLOR = Color.MAGENTA;
    public static final Color TEXT_COLOR = Color.CYAN;

    private MusicPlayer musicPlayer;
    private JLabel songImage, songTitle, songArtist;
    private JPanel playbackBtns;
    private JSlider playbackSlider;

    public PlayerUI() {
        setLayout(new GridBagLayout());
        setBackground(FRAME_COLOR);

        // Pass null if MusicPlayer expects a JFrame, or overload MusicPlayer's constructor to accept Component/JPanel
        musicPlayer = new MusicPlayer(null);

        addGUIComponents();
    }

    /**
     * Adds this panel to the top 20% of a target container using GridBagLayout,
     * spanning the full width of that container.
     */
    public void attachToTopRight(Container targetContainer) {
        if (!(targetContainer.getLayout() instanceof GridBagLayout)) {
            targetContainer.setLayout(new GridBagLayout());
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        gbc.gridheight = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 0.20; // Top 20% of the right-side container
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);

        targetContainer.add(this, gbc);
        targetContainer.revalidate();
        targetContainer.repaint();
    }

    private void addGUIComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Artwork (left) + Song Title / Artist (center-left) + Playback Controls (right)
        songImage = new JLabel();
        ImageIcon icon = loadImage("src/assets/record.png");
        if (icon != null && icon.getIconWidth() > 0) {
            Image scaled = icon.getImage().getScaledInstance(56, 56, Image.SCALE_SMOOTH);
            songImage.setIcon(new ImageIcon(scaled));
        } else {
            songImage.setText("♪");
            songImage.setForeground(TEXT_COLOR);
            songImage.setHorizontalAlignment(SwingConstants.CENTER);
        }
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridheight = 2;
        gbc.weightx = 0.0;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        add(songImage, gbc);

        // Title
        songTitle = new JLabel("Song Title");
        songTitle.setFont(new Font("Dialog", Font.BOLD, 16));
        songTitle.setForeground(TEXT_COLOR);
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridheight = 1;
        gbc.weightx = 0.6;
        gbc.weighty = 0.25;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.SOUTHWEST;
        add(songTitle, gbc);

        // Artist
        songArtist = new JLabel("Song Artist");
        songArtist.setFont(new Font("Dialog", Font.PLAIN, 13));
        songArtist.setForeground(TEXT_COLOR);
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.6;
        gbc.weighty = 0.25;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        add(songArtist, gbc);

        // Playback buttons on the right
        addPlaybackBtns();
        gbc.gridx = 2;
        gbc.gridy = 0;
        gbc.gridheight = 2;
        gbc.weightx = 0.0;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        add(playbackBtns, gbc);

        // Row 2: Full-width scrub slider across the bottom of the top 20% bar
        playbackSlider = new JSlider(JSlider.HORIZONTAL, 0, 100, 0);
        playbackSlider.setOpaque(false);
        playbackSlider.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                musicPlayer.pauseSong();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                JSlider source = (JSlider) e.getSource();
                int frame = source.getValue();
                musicPlayer.setCurrentFrame(frame);
                musicPlayer.setCurrentTimeMilliseconds(
                        (int) (frame / musicPlayer.getCurrentSong().getFrameRatePerMilliseconds())
                );
                musicPlayer.playCurrentSong();
                enablePauseButtonDisablePlayButton();
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 3;
        gbc.gridheight = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        add(playbackSlider, gbc);
    }

    private void addPlaybackBtns() {
        playbackBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        playbackBtns.setOpaque(false);

        JButton prevButton = new JButton("Prev");
        JButton playButton = new JButton("Play");
        JButton pauseButton = new JButton("Pause");
        JButton nextButton = new JButton("Next");

        pauseButton.setVisible(false);
        pauseButton.setEnabled(false);

        // Keep indices 1 (play) and 2 (pause) intact for existing helper methods
        playbackBtns.add(prevButton);
        playbackBtns.add(playButton);
        playbackBtns.add(pauseButton);
        playbackBtns.add(nextButton);
    }

    public void setPlaybackSliderValue(int frame) {
        playbackSlider.setValue(frame);
    }

    public void updateSongTitleAndArtist(Song song) {
        songTitle.setText(song.getTitle());
        songArtist.setText(song.getArtist());
    }

    public void updatePlaybackSlider(Song song) {
        playbackSlider.setMaximum(song.getMp3File().getFrameCount());
    }

    public void enablePauseButtonDisablePlayButton() {
        if (playbackBtns.getComponentCount() >= 3) {
            Component playButton = playbackBtns.getComponent(1);
            Component pauseButton = playbackBtns.getComponent(2);
            playButton.setVisible(false);
            playButton.setEnabled(false);
            pauseButton.setVisible(true);
            pauseButton.setEnabled(true);
        }
    }

    public void enablePlayButtonDisablePauseButton() {
        if (playbackBtns.getComponentCount() >= 3) {
            Component playButton = playbackBtns.getComponent(1);
            Component pauseButton = playbackBtns.getComponent(2);
            playButton.setVisible(true);
            playButton.setEnabled(true);
            pauseButton.setVisible(false);
            pauseButton.setEnabled(false);
        }
    }

    private ImageIcon loadImage(String imagePath) {
        try {
            BufferedImage image = ImageIO.read(new File(imagePath));
            return new ImageIcon(image);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}