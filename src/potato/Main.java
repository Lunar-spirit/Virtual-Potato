package potato;

import potato.model.Potato;
import potato.storage.SaveManager;
import potato.ui.GameWindow;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;

/**
 * Starts the game.
 * If there is a saved potato, it asks whether to continue with it.
 * Otherwise it asks for a new potato.
 */
public class Main {

    public static void main(String[] args) {
        // Swing windows should be created on the Swing thread
        SwingUtilities.invokeLater(() -> start());
    }

    private static void start() {
        SaveManager saveManager = new SaveManager("potato-save.txt");
        Potato potato = null;

        if (saveManager.hasSave()) {
            try {
                Potato saved = saveManager.load();
                if (saved.isAlive()) {
                    int choice = JOptionPane.showConfirmDialog(null,
                            "Continue with " + saved + "?", "Welcome back!", JOptionPane.YES_NO_OPTION);
                    if (choice == JOptionPane.YES_OPTION) {
                        potato = saved;
                    }
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, e.getMessage() + "\nStarting a new game.");
            }
        }

        if (potato == null) {
            potato = GameWindow.askForNewPotato(null);
        }
        if (potato == null) {
            System.exit(0);   // the player clicked Cancel
        }

        new GameWindow(potato, saveManager).setVisible(true);
    }
}
