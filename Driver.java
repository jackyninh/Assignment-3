import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/*Driver is the starting point of the whole program.*/
public class Driver {
    public static void main(String[] args) {
        /*
         * Swing GUI code should run on the Event Dispatch Thread.
         * This helps prevent weird GUI bugs while the window is loading.
         */
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    // Nimbus makes the Swing components look a little nicer than the default style.
                    UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
                } catch (Exception ignored) {
                    // If Nimbus is unavailable, Swing will just use the default look and feel.
                }

                // Create and display the main admin window.
                AdminControlPanel panel = new AdminControlPanel();
                panel.setVisible(true);
            }
        });
    }
}
