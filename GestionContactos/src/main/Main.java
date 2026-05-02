package main;

import com.universidad.gestion.controller.ContactoController;
import com.universidad.gestion.model.ContactoDAO;
import com.universidad.gestion.view.VentanaPrincipal;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Establecer el aspecto del sistema operativo (Opcional, mejora la UI)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Ejecutar la interfaz en el hilo de despacho de eventos de Swing
        SwingUtilities.invokeLater(() -> {
                    ContactoDAO modelo = new ContactoDAO();

                    VentanaPrincipal vista = new VentanaPrincipal();

                    new ContactoController(vista, modelo);

            vista.setVisible(true);
        });
    }
}