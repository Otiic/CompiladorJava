package ui;

import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la aplicación
 */
public class CompilerApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Configurar look and feel
            Utils.setModernLookAndFeel();

            // Crear y mostrar la ventana principal
            CompilerFrame frame = new CompilerFrame();
            frame.setVisible(true);
        });
    }
}
