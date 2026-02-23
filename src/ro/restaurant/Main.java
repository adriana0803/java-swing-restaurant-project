package ro.restaurant;

import ro.restaurant.gui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Clasa principala a aplicatiei.
 * Seteaza Look & Feel "Nimbus" si porneste interfata grafica (MainFrame).
 */
public class Main {

    /**
     * Punctul de intrare in aplicatie.
     * Ruleaza GUI-ul pe Event Dispatch Thread (EDT) pentru siguranta.
     *
     * @param args Argumente linie de comanda (nefolosite).
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Seteaza un look & feel mai modern (Nimbus)
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                // Daca Nimbus nu e disponibil, ruleaza cu cel standard
                System.err.println("Nu s-a putut seta Look & Feel Nimbus.");
            }

            // Creaza si afiseaza fereastra principala
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}