import gui.AppTheme;
import gui.MainFrame;
import util.DatabaseConnection;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  FAKEDETECT AI - Review Intelligence v6.0  ");
        System.out.println("  12 NLP Algorithms | File Storage | No JAR ");
        System.out.println("==============================================");

        // Initialize DB (creates data/ folder + sample data)
        DatabaseConnection.getInstance();

        // Apply global dark theme
        AppTheme.applyGlobalTheme();

        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
