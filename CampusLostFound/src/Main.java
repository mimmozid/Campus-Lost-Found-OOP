import javax.swing.*;

import data.DataStore;
import gui.MainFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception e) {
                // keep the default look
            }
            try {
                new MainFrame(new DataStore("data")).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Could not load the data files:\n" + e.getMessage());
            }
        });
    }
}
