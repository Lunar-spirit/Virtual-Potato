package potato.ui;

import potato.model.Potato;
import potato.model.PotatoDeadException;
import potato.storage.SaveManager;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.Random;

/**
 * The main game window (Swing GUI).
 * It shows the potato, its stats, the buttons and a message log.
 * A Timer calls nextTick() once every second.
 */
public class GameWindow extends JFrame {

    /** Reach this age (in seconds) to win. */
    public static final int WIN_AGE = 120;

    private Potato potato;
    private SaveManager saveManager;
    private Random random = new Random();
    private boolean hasWon = false;

    // Screen parts
    private PotatoPanel potatoPanel;
    private JLabel nameLabel = new JLabel();
    private JLabel ageLabel = new JLabel();
    private JProgressBar waterBar = new JProgressBar(0, 100);
    private JProgressBar sunBar = new JProgressBar(0, 100);
    private JProgressBar happinessBar = new JProgressBar(0, 100);
    private JProgressBar healthBar = new JProgressBar(0, 100);
    private JTextArea log = new JTextArea(6, 40);

    public GameWindow(Potato potato, SaveManager saveManager) {
        super("Virtual Potato");
        this.potato = potato;
        this.saveManager = saveManager;
        potatoPanel = new PotatoPanel(potato);

        // ----- Right side: name, age and stat bars -----
        JPanel statsPanel = new JPanel(new GridLayout(6, 1, 5, 5));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        statsPanel.add(nameLabel);
        statsPanel.add(ageLabel);
        statsPanel.add(waterBar);
        statsPanel.add(sunBar);
        statsPanel.add(happinessBar);
        statsPanel.add(healthBar);
        for (JProgressBar bar : new JProgressBar[] {waterBar, sunBar, happinessBar, healthBar}) {
            bar.setStringPainted(true);   // show text on the bar
        }

        // ----- Buttons -----
        // "e -> ..." is a lambda: the code that runs when the button is clicked.
        JButton waterButton = new JButton("Water");
        waterButton.addActionListener(e -> doAction("water"));
        JButton sunButton = new JButton("Sunbathe");
        sunButton.addActionListener(e -> doAction("sun"));
        JButton petButton = new JButton("Pet");
        petButton.addActionListener(e -> doAction("pet"));
        JButton newButton = new JButton("New Potato");
        newButton.addActionListener(e -> startNewPotato());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(waterButton);
        buttonPanel.add(sunButton);
        buttonPanel.add(petButton);
        buttonPanel.add(newButton);

        // ----- Message log -----
        log.setEditable(false);
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(new JScrollPane(log), BorderLayout.CENTER);

        // ----- Put everything in the window -----
        setLayout(new BorderLayout());
        add(potatoPanel, BorderLayout.CENTER);
        add(statsPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Save the game when the window is closed
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveAndExit();
            }
        });

        // The game clock: runs nextTick() every 1000 ms (1 second)
        Timer timer = new Timer(1000, e -> nextTick());
        timer.start();

        addLog("Say hi to " + potato + "! Keep it alive until age " + WIN_AGE + ".");
        updateScreen();
        pack();
        setLocationRelativeTo(null);   // open in the middle of the screen
    }

    /** Runs when the player clicks Water, Sunbathe or Pet. */
    private void doAction(String action) {
        try {
            String message;
            if (action.equals("water")) {
                message = potato.water();
            } else if (action.equals("sun")) {
                message = potato.sunbathe();
            } else {
                message = potato.pet();
            }
            addLog(message);
        } catch (PotatoDeadException ex) {
            addLog(ex.getMessage());   // our own exception, caught here
        }
        updateScreen();
    }

    /** Runs once every second. */
    private void nextTick() {
        if (!potato.isAlive()) {
            return;
        }
        potato.tick();

        if (!potato.isAlive()) {
            addLog(potato.getName() + " has died. Click 'New Potato' to try again.");
        } else {
            // Small chance of a random event
            int roll = random.nextInt(100);
            if (roll < 4) {
                addLog("It rained! " + potato.water(15));
            } else if (roll < 7) {
                addLog("A kid said your potato is cute! " + potato.pet(10));
            }

            if (!hasWon && potato.getAge() >= WIN_AGE) {
                hasWon = true;
                addLog("YOU WIN! " + potato.getName() + " is now a LEGENDARY potato!");
            }
        }
        updateScreen();
    }

    private void startNewPotato() {
        Potato newPotato = askForNewPotato(this);
        if (newPotato != null) {
            potato = newPotato;
            hasWon = false;
            potatoPanel.setPotato(potato);
            addLog("Say hi to " + potato + "!");
            updateScreen();
        }
    }

    /** Shows the latest values on the screen. */
    private void updateScreen() {
        nameLabel.setText(potato.toString());
        ageLabel.setText("Age: " + potato.getAge() + " / " + WIN_AGE + "    Mood: " + potato.getMood());
        showBar(waterBar, "Water", potato.getWater(), potato.getWater() < 20 || potato.getWater() > 90);
        showBar(sunBar, "Sun", potato.getSun(), potato.getSun() < 20 || potato.getSun() > 90);
        showBar(happinessBar, "Happiness", potato.getHappiness(), potato.getHappiness() < 20);
        showBar(healthBar, "Health", potato.getHealth(), potato.getHealth() < 40);
        potatoPanel.repaint();
    }

    /** Fills one bar. Red means danger, green means OK. */
    private void showBar(JProgressBar bar, String label, int value, boolean danger) {
        bar.setValue(value);
        bar.setString(label + ": " + value);
        if (danger) {
            bar.setForeground(new Color(200, 50, 50));
        } else {
            bar.setForeground(new Color(60, 160, 60));
        }
    }

    private void addLog(String message) {
        log.append(message + "\n");
        log.setCaretPosition(log.getDocument().getLength());   // scroll to the bottom
    }

    private void saveAndExit() {
        try {
            saveManager.save(potato);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save the game: " + e.getMessage());
        }
        System.exit(0);
    }

    /** Asks for a name and a type. Returns null if the player clicks Cancel. */
    public static Potato askForNewPotato(Component parent) {
        while (true) {
            String name = JOptionPane.showInputDialog(parent, "Name your potato:");
            if (name == null) {
                return null;   // Cancel was clicked
            }
            String[] types = {"Regular Potato", "Sweet Potato"};
            String type = (String) JOptionPane.showInputDialog(parent, "Pick a type:", "New Potato",
                    JOptionPane.QUESTION_MESSAGE, null, types, types[0]);
            if (type == null) {
                return null;
            }
            try {
                return Potato.create(type, name);
            } catch (IllegalArgumentException e) {
                // For example an empty name: show the problem and ask again
                JOptionPane.showMessageDialog(parent, e.getMessage());
            }
        }
    }
}
