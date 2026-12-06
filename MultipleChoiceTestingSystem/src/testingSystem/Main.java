
package testingSystem;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        DatabaseManager.loadData();

        SwingUtilities.invokeLater(() -> {
            LoginScreen login = new LoginScreen();
            login.setVisible(true);
        });
    }
}
